package com.petshelter.model;

import com.petshelter.enums.AdoptionStatus;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

// Links a Client to an Animal.
@Entity
@Table(name = "adoptions")
public class Adoption {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "animal_id")
    private Animal animal;
    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id")
    private Client client;
    private LocalDate adoptionDate;
    @Enumerated(EnumType.STRING)
    private AdoptionStatus status;
    private String notes;
    @ManyToOne
    @JoinColumn(name = "approved_by")
    private User approvedBy;          // admin who approved or rejected

    protected Adoption() {}

    public Adoption(Animal animal, Client client) {
        this.animal = Objects.requireNonNull(animal, "animal cannot be null");
        this.client = Objects.requireNonNull(client, "client cannot be null");
        this.adoptionDate = LocalDate.now();
        this.status = AdoptionStatus.PENDING;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Animal getAnimal() { return animal; }
    public void setAnimal(Animal animal) { this.animal = animal; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public Integer getAnimalId() { return animal.getId(); }
    public Integer getClientId() { return client.getId(); }

    public LocalDate getAdoptionDate() { return adoptionDate; }
    public void setAdoptionDate(LocalDate adoptionDate) { this.adoptionDate = adoptionDate; }

    public AdoptionStatus getStatus() { return status; }
    public void setStatus(AdoptionStatus status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public User getApprovedBy() { return approvedBy; }
    public void setApprovedBy(User approvedBy) { this.approvedBy = approvedBy; }

    public Receipt buildReceipt(Animal animal, User client) {
        return new Receipt(this, animal, client);
    }

    public static class Receipt {
        private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMMM d, yyyy");

        private final Adoption adoption;
        private final Animal animal;
        private final User client;

        public Receipt(Adoption adoption, Animal animal, User client) {
            this.adoption = adoption;
            this.animal = animal;
            this.client = client;
        }

        public String format() {
            StringBuilder sb = new StringBuilder();
            sb.append("====================================\n");
            sb.append("       ADOPTION RECEIPT\n");
            sb.append("====================================\n");
            sb.append("Receipt #: ").append(adoption.getId() != null ? adoption.getId() : "PENDING").append("\n");
            sb.append("Date:      ").append(adoption.getAdoptionDate().format(DATE_FMT)).append("\n");
            sb.append("Status:    ").append(adoption.getStatus()).append("\n");
            sb.append("------------------------------------\n");
            sb.append("Adopter:   ").append(client.getDisplayName()).append("\n");
            sb.append("Email:     ").append(client.getEmail()).append("\n");
            sb.append("------------------------------------\n");
            sb.append("Animal:    ").append(animal.getInfo()).append("\n");
            sb.append("Sound:     ").append(animal.makeSound()).append("\n");
            sb.append("Care:      ").append(animal.getCareInstructions()).append("\n");
            sb.append("====================================\n");
            if (adoption.getNotes() != null && !adoption.getNotes().isEmpty()) {
                sb.append("Notes: ").append(adoption.getNotes()).append("\n");
            }
            return sb.toString();
        }

        @Override
        public String toString() {
            return format();
        }
    }
}