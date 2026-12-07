package com.petshelter.service;

import com.petshelter.enums.AdoptionStatus;
import com.petshelter.enums.AnimalStatus;
import com.petshelter.exception.AdoptionNotFoundException;
import com.petshelter.exception.AnimalNotAvailableException;
import com.petshelter.exception.DuplicateAdoptionException;
import com.petshelter.exception.ShelterException;
import com.petshelter.exception.UnauthorizedActionException;
import com.petshelter.model.Adoption;
import com.petshelter.model.Animal;
import com.petshelter.model.Client;
import com.petshelter.model.User;
import com.petshelter.repository.AdoptionRepository;
import com.petshelter.repository.AnimalRepository;
import com.petshelter.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Adoption workflow orchestration.
@Service
public class AdoptionService {
    private static final List<AdoptionStatus> ACTIVE_STATUSES =
        List.of(AdoptionStatus.PENDING, AdoptionStatus.APPROVED, AdoptionStatus.COMPLETED);

    private final AdoptionRepository adoptionRepo;
    private final AnimalRepository animalRepo;
    private final UserRepository userRepo;
    private final AnimalService animalService;
    private final AuthService authService;

    public AdoptionService(AdoptionRepository adoptionRepo, AnimalRepository animalRepo, UserRepository userRepo,
           AnimalService animalService, AuthService authService) {
        this.adoptionRepo = adoptionRepo;
        this.animalRepo = animalRepo;
        this.userRepo = userRepo;
        this.animalService = animalService;
        this.authService = authService;
    }

    // REQUEST
    public Adoption request(User actor, int animalId) throws ShelterException {
        return request(actor, animalId, null);
    }

    @Transactional(rollbackFor=ShelterException.class)
    public Adoption request(User actor, int animalId, String notes) throws ShelterException {
        if (!(actor instanceof Client)) {
            throw new UnauthorizedActionException("request adoption", actor.getRole().name());
        }

        // Verify the animal exists and is available
        Animal animal = animalRepo.findById(animalId).orElseThrow(
            () -> new com.petshelter.exception.AnimalNotFoundException(animalId));

        if (animal.getStatus() != AnimalStatus.AVAILABLE) {
            throw new AnimalNotAvailableException(animalId, animal.getStatus().name());
        }

        // Prevent duplicate active adoptions on the same animal
        if (adoptionRepo.existsByAnimal_IdAndStatusIn(animalId, ACTIVE_STATUSES)) {
            throw new DuplicateAdoptionException(animalId, actor.getId());
        }

        Adoption adoption = new Adoption(animal, (Client) actor);
        adoption.setNotes(notes);
        adoption.setStatus(AdoptionStatus.PENDING);
        return adoptionRepo.save(adoption);
    }

    // APPROVE / REJECT / COMPLETE
    @Transactional(rollbackFor=ShelterException.class)
    public Adoption approve(User actor, int adoptionId) throws ShelterException {
        authService.requireAdmin(actor, "approve adoption");
        Adoption adoption = requireExisting(adoptionId);

        if (adoption.getStatus() != AdoptionStatus.PENDING) {
            throw new ShelterException("Одобрить можно только заявки в статусе PENDING (текущий: " + adoption.getStatus() + ")");
        }

        adoption.setStatus(AdoptionStatus.APPROVED);
        adoption.setApprovedBy(actor);
        Adoption updated = adoptionRepo.save(adoption);

        // Move the animal from AVAILABLE → PENDING
        animalService.markPending(actor, adoption.getAnimalId());
        return updated;
    }

    @Transactional(rollbackFor=ShelterException.class)
    public Adoption reject(User actor, int adoptionId, String reason) throws ShelterException {
        authService.requireAdmin(actor, "reject adoption");
        Adoption adoption = requireExisting(adoptionId);

        if (adoption.getStatus() != AdoptionStatus.PENDING) {
            throw new ShelterException("Отклонить можно только заявки в статусе PENDING (текущий: " + adoption.getStatus() + ")");
        }

        adoption.setStatus(AdoptionStatus.REJECTED);
        adoption.setApprovedBy(actor);

        if (reason != null && !reason.isBlank()) {
            String existing = adoption.getNotes() == null ? "" : adoption.getNotes() + "\n";
            adoption.setNotes(existing + "[Rejected] " + reason);
        }
        return adoptionRepo.save(adoption);
    }

    @Transactional(rollbackFor=ShelterException.class)
    public Adoption complete(User actor, int adoptionId) throws ShelterException {
        authService.requireAdmin(actor, "complete adoption");
        Adoption adoption = requireExisting(adoptionId);
        if (adoption.getStatus() != AdoptionStatus.APPROVED) {
            throw new ShelterException("Завершить можно только заявки в статусе APPROVED (текущий: " + adoption.getStatus() + ")");
        }

        adoption.setStatus(AdoptionStatus.COMPLETED);
        Adoption updated = adoptionRepo.save(adoption);

        animalService.markAdopted(actor, adoption.getAnimalId());
        return updated;
    }

    @Transactional(rollbackFor=ShelterException.class)
    public Adoption cancel(User actor, int adoptionId) throws ShelterException {
        Adoption adoption = requireExisting(adoptionId);

        // Either the client who created it, or an admin, can cancel
        boolean isOwner = adoption.getClientId().equals(actor.getId());
        boolean isAdmin = authService.isAdmin(actor);
        if (!isOwner && !isAdmin) {
            throw new UnauthorizedActionException("cancel adoption", actor.getRole().name());
        }

        // If the animal was moved to PENDING because of this adoption, revert it
        if (adoption.getStatus() == AdoptionStatus.APPROVED) {
            Animal animal = adoption.getAnimal();
            animal.setStatus(AnimalStatus.AVAILABLE);
            animalRepo.save(animal);
        }

        adoption.setStatus(AdoptionStatus.REJECTED);
        String existing = adoption.getNotes() == null ? "" : adoption.getNotes() + "\n";
        adoption.setNotes(existing + "[Cancelled by " + actor.getUsername() + "]");
        return adoptionRepo.save(adoption);
    }

    // READ
    public Adoption getById(int id) throws ShelterException {
        return requireExisting(id);
    }

    public List<Adoption> getAll(User actor) throws ShelterException {
        authService.requireAdmin(actor, "view all adoptions");
        return adoptionRepo.findAllByOrderByAdoptionDateDescIdDesc();
    }

    public List<Adoption> getPending(User actor) throws ShelterException {
        authService.requireAdmin(actor, "view pending adoptions");
        return adoptionRepo.findByStatusOrderByAdoptionDateDesc(AdoptionStatus.PENDING);
    }

    public List<Adoption> getMyAdoptions(User actor) throws ShelterException {
        if (actor == null || actor.getId() == null) {
            throw new UnauthorizedActionException("view own adoptions");
        }
        return adoptionRepo.findByClient_IdOrderByAdoptionDateDesc(actor.getId());
    }

    // STATISTICS
    public long countAll() throws ShelterException {
        return adoptionRepo.count();
    }

    public long countByStatus(AdoptionStatus status) throws ShelterException {
        return adoptionRepo.countByStatus(status);
    }

    public long countAdoptions(int clientId) throws ShelterException {
        return adoptionRepo.findByClient_IdOrderByAdoptionDateDesc(clientId).size();
    }

    public String buildHistoryTrail(int clientId, int animalId) throws ShelterException {
        List<Adoption> filtered = adoptionRepo.findByClient_IdOrderByAdoptionDateDesc(clientId).stream()
            .filter(a -> a.getAnimalId().equals(animalId))
            .collect(java.util.stream.Collectors.toList());

        if (filtered.isEmpty()) {
            return "(no prior adoption requests)";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < filtered.size(); i++) {
            Adoption a = filtered.get(i);
            sb.append("  Attempt #").append(i + 1).append(" on ").append(a.getAdoptionDate())
                .append(" — ").append(a.getStatus()).append("\n");
        }
        return sb.toString();
    }

    // PRIVATE HELPERS
    private Adoption requireExisting(int id) throws ShelterException {
        return adoptionRepo.findById(id).orElseThrow(() -> new AdoptionNotFoundException(id));
    }
}
