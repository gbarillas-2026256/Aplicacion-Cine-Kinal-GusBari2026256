package org.cinekinal.system.controller;

import java.awt.Desktop;
import java.io.IOException;
import java.math.RoundingMode;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.cinekinal.system.model.Action;
import org.cinekinal.system.model.AttemptResult;
import org.cinekinal.system.model.Customer;
import org.cinekinal.system.model.Employee;
import org.cinekinal.system.model.Showtime;
import org.cinekinal.system.model.Ticket;
import org.cinekinal.system.repository.ReportRepository;
import org.cinekinal.system.repository.ShowtimeRepository;
import org.cinekinal.system.repository.TicketRepository;
import org.cinekinal.system.service.PermissionService;
import org.cinekinal.system.service.RequestService;
import org.cinekinal.system.utils.AlertInformation;
import org.cinekinal.system.utils.PosterLoader;
import org.cinekinal.system.utils.Session;
import org.cinekinal.system.utils.ThemeManager;
import org.cinekinal.system.utils.ViewFactory;

/**
 * Hub view reached after user login.
 * The sidebar is built dynamically according to the user's role and hierarchy level.
 */
public class MainMenuController implements Initializable {

    @FXML
    private Label lblWelcome;
    @FXML
    private Label lblAccountType;
    @FXML
    private VBox vboxSidebar;

    // Cabecera y barra lateral
    @FXML
    private Label lblDate;
    @FXML
    private Label lblAvatar;
    @FXML
    private Label lblSidebarUser;
    @FXML
    private Label lblSidebarRole;
    @FXML
    private HBox userChip;

    // Indicadores del panel
    @FXML
    private Label lblKpiMovies;
    @FXML
    private Label lblKpiShowtimes;
    @FXML
    private Label lblKpiTickets;
    @FXML
    private Label lblKpiRevenue;
    @FXML
    private Label lblBannerMovies;
    @FXML
    private HBox featuredMovies;
    @FXML
    private Button btnQuickMyTickets;

    private final PermissionService permissionService = new PermissionService();
    private final RequestService requestService = new RequestService();
    private final ShowtimeRepository showtimeRepo = new ShowtimeRepository();
    private final TicketRepository ticketRepo = new TicketRepository();
    private final ReportRepository reportRepo = new ReportRepository();
    private final AlertInformation alertInfo = new AlertInformation();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        vboxSidebar.getChildren().clear();
        if (userChip != null) {
            Tooltip.install(userChip, new Tooltip("Abrir mi CV / portafolio"));
        }

        if (lblDate != null) {
            lblDate.setText(formatToday());
        }

        if (Session.isEmployee()) {
            Employee employee = Session.getCurrentEmployee();
            String position = employee.getPositionName() != null && !employee.getPositionName().isBlank()
                    ? employee.getPositionName() : "Empleado";
            lblWelcome.setText("Bienvenido, " + employee.getFirstName());
            lblAccountType.setText(position + " · Cine Kinal");
            updateSessionChip(employee.getFirstName() + " " + employee.getLastName(), position);
            buildEmployeeMenu(employee);
        } else if (Session.isCustomer()) {
            Customer customer = Session.getCurrentCustomer();
            lblWelcome.setText("Bienvenido, " + customer.getFirstName());
            lblAccountType.setText(customer.isVip() ? "Cliente VIP" : "Cliente");
            updateSessionChip(customer.getFullName(), customer.isVip() ? "Cliente VIP" : "Cliente");
            buildCustomerMenu();
        }

        loadDashboardMetrics();
        loadFeaturedMovies();

        if (btnQuickMyTickets != null && Session.isEmployee()) {
            btnQuickMyTickets.setVisible(false);
            btnQuickMyTickets.setManaged(false);
        }
    }

    private void updateSessionChip(String fullName, String role) {
        if (lblSidebarUser != null && fullName != null && !fullName.isBlank()) {
            lblSidebarUser.setText(fullName);
        }
        if (lblSidebarRole != null) {
            lblSidebarRole.setText(role);
        }
        if (lblAvatar != null && fullName != null && !fullName.isBlank()) {
            lblAvatar.setText(initials(fullName));
        }
    }

    private String initials(String fullName) {
        String[] parts = fullName.trim().split("\\s+");
        StringBuilder initials = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty() && initials.length() < 2) {
                initials.append(Character.toUpperCase(part.charAt(0)));
            }
        }
        return initials.length() == 0 ? "CK" : initials.toString();
    }

    private String formatToday() {
        Locale spanish = new Locale("es", "GT");
        String formatted = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM, yyyy", spanish));
        if (formatted.isEmpty()) {
            return formatted;
        }
        return Character.toUpperCase(formatted.charAt(0)) + formatted.substring(1);
    }

    private void loadDashboardMetrics() {
        String movies = "—";
        String functionsToday = "—";
        String tickets = "—";
        String revenue = "Q —";
        try {
            List<Showtime> billboard = showtimeRepo.getBillboard();
            Set<String> movieKeys = new LinkedHashSet<>();
            LocalDate today = LocalDate.now();
            int todayShowtimes = 0;
            for (Showtime showtime : billboard) {
                String movieKey = showtime.getMovieId() != null
                        ? showtime.getMovieId() : showtime.getMovieTitle();
                if (movieKey != null) {
                    movieKeys.add(movieKey);
                }
                if (showtime.getDate() != null && showtime.getDate().toLocalDate().equals(today)) {
                    todayShowtimes++;
                }
            }
            movies = String.valueOf(movieKeys.size());
            functionsToday = String.valueOf(todayShowtimes);
            if (lblBannerMovies != null) {
                if (movieKeys.isEmpty()) {
                    lblBannerMovies.setText("SIN FUNCIONES PROGRAMADAS");
                } else {
                    lblBannerMovies.setText(movieKeys.size() == 1
                            ? "1 PELÍCULA EN CARTELERA"
                            : movieKeys.size() + " PELÍCULAS EN CARTELERA");
                }
            }

            ReportRepository.TodaySummary summary = reportRepo.getTodaySummary();
            tickets = String.valueOf(summary.getTicketsToday());
            revenue = "Q " + summary.getIncomeToday().setScale(2, RoundingMode.HALF_UP);
        } catch (Exception e) {
            System.out.println("Aviso al calcular los indicadores del panel: " + e.getMessage());
        }

        if (lblKpiMovies != null) {
            lblKpiMovies.setText(movies);
        }
        if (lblKpiShowtimes != null) {
            lblKpiShowtimes.setText(functionsToday);
        }
        if (lblKpiTickets != null) {
            lblKpiTickets.setText(tickets);
        }
        if (lblKpiRevenue != null) {
            lblKpiRevenue.setText(revenue);
        }
    }

    private void loadFeaturedMovies() {
        if (featuredMovies == null) {
            return;
        }
        featuredMovies.getChildren().clear();
        try {
            List<Showtime> billboard = showtimeRepo.getBillboard();
            Set<String> seen = new LinkedHashSet<>();
            int count = 0;
            for (Showtime showtime : billboard) {
                String movieKey = showtime.getMovieId() != null
                        ? showtime.getMovieId() : showtime.getMovieTitle();
                if (movieKey == null || !seen.add(movieKey)) {
                    continue;
                }
                featuredMovies.getChildren().add(buildFeaturedCard(showtime));
                if (++count >= 3) {
                    break;
                }
            }
        } catch (Exception e) {
            System.out.println("Aviso al cargar la cartelera destacada: " + e.getMessage());
        }

        if (featuredMovies.getChildren().isEmpty()) {
            VBox emptyState = new VBox(6);
            emptyState.setAlignment(Pos.CENTER_LEFT);
            emptyState.setPadding(new javafx.geometry.Insets(10, 0, 10, 0));
            Label emptyTitle = new Label("Sin funciones programadas");
            emptyTitle.getStyleClass().add("empty-state-title");
            Label emptyText = new Label(
                    "Cuando el equipo programe nuevas funciones, aparecerán aquí con su póster y horario.");
            emptyText.getStyleClass().add("empty-state-text");
            emptyText.setWrapText(true);
            emptyText.setMaxWidth(420);
            emptyState.getChildren().addAll(emptyTitle, emptyText);
            featuredMovies.getChildren().add(emptyState);
        }
    }

    private VBox buildFeaturedCard(Showtime showtime) {
        VBox card = new VBox();
        card.getStyleClass().add("featured-card");
        card.setAlignment(Pos.TOP_LEFT);
        card.setMinWidth(176);
        card.setPrefWidth(176);
        card.setMaxWidth(176);

        HBox row = new HBox(9);
        row.setAlignment(Pos.TOP_LEFT);

        ImageView poster = new ImageView();
        poster.setFitWidth(58);
        poster.setFitHeight(84);
        poster.setPreserveRatio(true);
        PosterLoader.load(poster, showtime.getPosterUrl(), showtime.getMovieTitle());

        VBox info = new VBox(3);
        info.setAlignment(Pos.TOP_LEFT);
        info.setMaxWidth(104);

        Label title = new Label(showtime.getMovieTitle());
        title.getStyleClass().add("featured-title");
        title.setWrapText(true);
        title.setMaxWidth(104);

        Label meta = new Label(showtime.getGenre() != null && !showtime.getGenre().isBlank()
                ? showtime.getGenre() : "Cine");
        meta.getStyleClass().add("featured-meta");
        meta.setWrapText(true);
        meta.setMaxWidth(104);

        Label time = new Label(formatShowtime(showtime));
        time.getStyleClass().add("featured-time");

        info.getChildren().addAll(title, meta, time);
        row.getChildren().addAll(poster, info);
        card.getChildren().add(row);
        card.setOnMouseClicked(event -> new ViewFactory().viewBuyTickets());
        return card;
    }

    private String formatShowtime(Showtime showtime) {
        String date = showtime.getDate() != null
                ? showtime.getDate().toLocalDate().format(DateTimeFormatter.ofPattern("dd/MM"))
                : "--/--";
        String hour = "--:--";
        if (showtime.getTime() != null) {
            hour = String.format("%02d:%02d",
                    showtime.getTime().getHours(), showtime.getTime().getMinutes());
        }
        return date + " · " + hour;
    }

    private void buildEmployeeMenu(Employee employee) {
        addActionButton(employee, Action.VIEW_BILLBOARD, () -> new ViewFactory().viewBuyTickets());
        addActionButton(employee, Action.VERIFY_ENTRY, () -> new ViewFactory().viewVerifyEntry());
        addActionButton(employee, Action.BOX_OFFICE_SALE, () -> new ViewFactory().viewBoxOfficeSale());

        if (employee.getHierarchyLevel() > 1) {
            addActionButton(employee, Action.CASH_CLOSING, () -> new ViewFactory().viewCashClosing());
        }

        addActionButton(employee, Action.MANAGE_SHOWTIMES_THEATERS, () -> new ViewFactory().viewManageShowtimesTheaters());
        addActionButton(employee, Action.MANAGE_MOVIES, () -> new ViewFactory().viewManageMovies());
        addActionButton(employee, Action.VIEW_REPORTS, () -> new ViewFactory().viewReports());
        addActionButton(employee, Action.VIEW_EARNINGS, () -> new ViewFactory().viewEarnings());

        if (permissionService.canView(employee, Action.CHANGE_PRICE)) {
            Button btnChangePrice = createSidebarButton(Action.CHANGE_PRICE.getDescription());
            btnChangePrice.setOnAction(e -> new ViewFactory().viewChangePrice());
            vboxSidebar.getChildren().add(btnChangePrice);
        }

        if (employee.getHierarchyLevel() == 1) {
            Button btnManageUsers = createSidebarButton("Gestión de empleados");
            btnManageUsers.setOnAction(e -> new ViewFactory().viewManageUsers());
            vboxSidebar.getChildren().add(btnManageUsers);

            Button btnRequests = createSidebarButton("Solicitudes pendientes");
            btnRequests.setOnAction(e -> new ViewFactory().viewRequests());
            vboxSidebar.getChildren().add(btnRequests);
        }

        Button btnMyRequests = createSidebarButton("Mis solicitudes");
        btnMyRequests.setOnAction(e -> new ViewFactory().viewMyRequests());
        vboxSidebar.getChildren().add(btnMyRequests);

        Button btnMessages = createSidebarButton("Mensajes");
        btnMessages.setOnAction(e -> new ViewFactory().viewMessages());
        vboxSidebar.getChildren().add(btnMessages);
    }

    private void buildCustomerMenu() {
        Button btnBuy = createSidebarButton("Comprar boletos");
        btnBuy.setOnAction(e -> new ViewFactory().viewBuyTickets());
        vboxSidebar.getChildren().add(btnBuy);

        Customer customer = Session.getCurrentCustomer();
        if (customer != null) {
            try {
                List<Ticket> tickets = ticketRepo.getTicketsByCustomer(customer.getIdCustomer());
                if (!tickets.isEmpty()) {
                    String buttonText = tickets.size() == 1 ? "Ver mi boleto" : "Mis boletos (" + tickets.size() + ")";
                    Button btnMyTickets = createSidebarButton(buttonText);
                    btnMyTickets.setOnAction(e -> new ViewFactory().viewMyTickets());
                    vboxSidebar.getChildren().add(btnMyTickets);
                }
            } catch (Exception e) {
                System.out.println("Aviso al consultar boletos del cliente: " + e.getMessage());
            }
        }
    }

    private void addActionButton(Employee employee, Action action, Runnable onExecute) {
        if (!permissionService.canView(employee, action)) {
            return;
        }
        Button button = createSidebarButton(action.getDescription());
        button.setOnAction(e -> handleSensitiveAction(employee, action, onExecute));
        vboxSidebar.getChildren().add(button);
    }

    private void handleSensitiveAction(Employee employee, Action action, Runnable onExecute) {
        String reason = "";

        if (permissionService.needsRequest(employee, action)) {
            Optional<String> promptResult = promptReason(action);
            if (promptResult.isEmpty()) {
                return;
            }
            reason = promptResult.get();
        }

        AttemptResult result = requestService.attempt(employee, action, reason, onExecute);
        switch (result) {
            case EXECUTED -> {
            }
            case REQUESTED -> alertInfo.viewAlert("INFORMATION", "SOLICITUD ENVIADA",
                    "Pendiente de aprobación del Dueño",
                    "Tu nivel actual no permite ejecutar \"" + action.getDescription()
                    + "\" directamente. Se envió tu solicitud con el motivo indicado -- puedes revisar "
                    + "su estado más tarde en \"Mis solicitudes\".");
            case UNAUTHORIZED -> alertInfo.viewAlert("ERROR", "SIN PERMISO",
                    "Acción no autorizada",
                    "No tienes permiso para realizar esta acción.");
        }
    }

    private Optional<String> promptReason(Action action) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("EXPLICA TU SOLICITUD");
        dialog.setHeaderText("\"" + action.getDescription() + "\" necesita aprobación del Dueño");
        dialog.setContentText("¿Por qué necesitas realizar esta acción?");

        Optional<String> response = dialog.showAndWait();
        if (response.isEmpty()) {
            return Optional.empty();
        }
        String reason = response.get().trim();
        if (reason.isEmpty()) {
            alertInfo.viewAlert("WARNING", "MOTIVO REQUERIDO", "Explica el motivo",
                    "Escribe una breve razón antes de enviar la solicitud.");
            return Optional.empty();
        }
        return Optional.of(reason);
    }

    private Button createSidebarButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setWrapText(true);
        button.setAlignment(Pos.CENTER_LEFT);
        button.getStyleClass().add("sidebar-btn");
        return button;
    }

    @FXML
    public void onGoCartelera(MouseEvent event) {
        new ViewFactory().viewBuyTickets();
    }

    @FXML
    public void onGoMyTickets(MouseEvent event) {
        new ViewFactory().viewMyTickets();
    }

    @FXML
    public void onToggleTheme(MouseEvent event) {
        ThemeManager.toggle();
        if (vboxSidebar != null && vboxSidebar.getScene() != null) {
            ThemeManager.apply(vboxSidebar.getScene().getRoot());
        }
    }

    /**
     * Abre el CV del autor incluido en el portafolio local. Se usa desde el
     * chip de usuario del sidebar y desde el nombre del encabezado.
     */
    @FXML
    public void onOpenPortfolio(MouseEvent event) {
        Path portfolioDir = Path.of(System.getProperty("user.home"), "Desktop", "PORTAFOLIOS");
        Path cvSpanish = portfolioDir.resolve("cv-interactivo").resolve("pdf").resolve("Gustavo-Barillas-CV-ES.pdf");
        Path cvEnglish = portfolioDir.resolve("cv-interactivo").resolve("pdf").resolve("Gustavo-Barillas-CV-EN.pdf");
        Path webPortfolio = portfolioDir.resolve("cv-interactivo").resolve("index.html");

        try {
            if (Files.isRegularFile(cvSpanish)) {
                openPath(cvSpanish);
            } else if (Files.isRegularFile(cvEnglish)) {
                openPath(cvEnglish);
            } else if (Files.isRegularFile(webPortfolio)) {
                browsePath(webPortfolio);
            } else if (Files.isDirectory(portfolioDir)) {
                openPath(portfolioDir);
            } else {
                alertInfo.viewAlert("WARNING", "PORTAFOLIO NO ENCONTRADO",
                        "No se encontró el CV",
                        "No se encontró el archivo del CV en:\n" + cvSpanish);
            }
        } catch (Exception e) {
            alertInfo.viewAlert("ERROR", "NO SE PUDO ABRIR EL CV",
                    "Error al abrir el portafolio",
                    "No fue posible abrir el CV.\nRuta: " + cvSpanish
                    + "\nDetalle: " + e.getMessage());
        }
    }

    private void openPath(Path path) throws IOException {
        if (!Desktop.isDesktopSupported()) {
            throw new IOException("El escritorio no está disponible en este equipo.");
        }
        Desktop.getDesktop().open(path.toFile());
    }

    private void browsePath(Path path) throws IOException {
        if (!Desktop.isDesktopSupported()) {
            throw new IOException("El escritorio no está disponible en este equipo.");
        }
        Desktop.getDesktop().browse(path.toUri());
    }

    @FXML
    public void onLogout(MouseEvent event) {
        Session.logout();
        new ViewFactory().viewLogin();
    }

    public void onCerrarSesion(MouseEvent event) {
        onLogout(event);
    }
}
