package com.petshelter.web;

import com.petshelter.service.AdoptionService;
import com.sun.net.httpserver.HttpServer;

import com.petshelter.enums.AdoptionStatus;
import com.petshelter.enums.AnimalStatus;
import com.petshelter.repository.AdoptionRepository;
import com.petshelter.repository.AnimalRepository;
import com.petshelter.repository.UserRepository;
import com.petshelter.service.AnimalService;
import com.petshelter.service.AuthService;
import com.petshelter.web.controller.AnimalController;
import com.petshelter.web.controller.AuthController;
import com.petshelter.web.http.Response;
import com.petshelter.web.middleware.Guards;
import com.petshelter.web.routing.Router;
import com.petshelter.web.session.CurrentUser;
import com.petshelter.web.session.SessionManager;
import com.petshelter.web.view.AdminDashboardView;
import com.petshelter.web.view.BrowseView;
import com.petshelter.web.view.HomeView;
import com.petshelter.service.UserService;
import com.petshelter.web.controller.UserController;
import com.petshelter.web.controller.AdoptionController;
import com.petshelter.web.controller.ClientController;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.InetSocketAddress;

@Component
public class WebServer {
    private final int port;
    private final SessionManager sessions = new SessionManager();
    private final Router router = new Router(sessions);

    private final AnimalRepository animalRepo;
    private final AdoptionRepository adoptionRepo;

    private final UserController userController;
    private final AdoptionController adoptionController;
    private final AuthController authController;
    private final AnimalController animalController;
    private final ClientController clientController;

    private HttpServer server;

    public WebServer(@Value("${server.port}") int port, AnimalRepository animalRepo, UserRepository userRepo, AdoptionRepository adoptionRepo) {
        this.port = port;
        this.animalRepo = animalRepo;
        this.adoptionRepo = adoptionRepo;

        AuthService authService = new AuthService(userRepo);
        AnimalService animalService = new AnimalService(animalRepo, authService);
        UserService userService = new UserService(userRepo, authService);
        AdoptionService adoptionService = new AdoptionService(adoptionRepo, animalRepo, userRepo, animalService, authService);

        this.userController = new UserController(userService, sessions);
        this.adoptionController = new AdoptionController(adoptionService, sessions);
        this.authController = new AuthController(authService, sessions);
        this.animalController = new AnimalController(animalService, sessions);
        this.clientController = new ClientController(animalService, adoptionService, sessions);

        registerRoutes();
    }

    private void registerRoutes() {
        router.get("/", req -> new Response(req.exchange()).html(
            HomeView.render(CurrentUser.from(req, sessions).orElse(null))
        ));

        // Auth
        router.get("/login", authController::showLogin);
        router.post("/login", authController::doLogin);
        router.get("/register", authController::showRegister);
        router.post("/register", authController::doRegister);
        router.post("/logout", authController::logout);

        // Admin dashboard
        router.get("/admin", Guards.adminOnly(sessions, req -> {
            var current = CurrentUser.from(req, sessions).orElseThrow();
            long total = animalRepo.count();
            long avail = animalRepo.countByStatus(AnimalStatus.AVAILABLE);
            long adopted = animalRepo.countByStatus(AnimalStatus.ADOPTED);
            long pending = adoptionRepo.findByStatus(AdoptionStatus.PENDING).size();
            return new Response(req.exchange()).html(AdminDashboardView.render(current, total, avail, adopted, pending));
        }));

        // Admin animals CRUD
        router.get("/admin/animals", Guards.adminOnly(sessions, animalController::list));
        router.get("/admin/animals/new", Guards.adminOnly(sessions, animalController::newForm));
        router.post("/admin/animals/new", Guards.adminOnly(sessions, animalController::create));
        router.get("/admin/animals/:id/edit", Guards.adminOnly(sessions, animalController::editForm));
        router.post("/admin/animals/:id/edit", Guards.adminOnly(sessions, animalController::update));
        router.post("/admin/animals/:id/delete", Guards.adminOnly(sessions, animalController::delete));

        // Admin user management
        router.get("/admin/users", Guards.adminOnly(sessions, userController::list));
        router.post("/admin/users/:id/delete", Guards.adminOnly(sessions, userController::delete));

        // Admin adoption approval
        router.get("/admin/adoptions", Guards.adminOnly(sessions, adoptionController::list));
        router.post("/admin/adoptions/:id/approve", Guards.adminOnly(sessions, adoptionController::approve));
        router.post("/admin/adoptions/:id/reject", Guards.adminOnly(sessions, adoptionController::reject));
        router.post("/admin/adoptions/:id/complete", Guards.adminOnly(sessions, adoptionController::complete));

        // Client routes
        router.get("/browse", Guards.authenticated(sessions, clientController::browse));
        router.get("/animals/:id", Guards.authenticated(sessions, clientController::detail));
        router.post("/animals/:id/adopt", Guards.authenticated(sessions, clientController::requestAdoption));
        router.get("/my-adoptions", Guards.authenticated(sessions, clientController::myAdoptions));
        router.post("/my-adoptions/:id/cancel", Guards.authenticated(sessions, clientController::cancelAdoption));
    }

    @PostConstruct
    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/public", new StaticHandler("/public"));
        server.createContext("/", router);
        server.setExecutor(null);
        server.start();
        System.out.println("[Веб] Сервер запущен на http://localhost:" + port);
    }

    @PreDestroy
    public void stop() {
        if (server != null) {
            server.stop(0);
            System.out.println("[Веб] Сервер остановлен.");
        }
    }
}
