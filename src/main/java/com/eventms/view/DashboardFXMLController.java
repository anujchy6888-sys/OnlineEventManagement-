package com.eventms.view;

import com.eventms.model.User;
import com.eventms.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * FXML Controller for Dashboard.fxml
 * Acts as the main shell — swaps panels inside contentArea.
 */
public class DashboardFXMLController {

    @FXML private Label     roleLabel;
    @FXML private Label     usernameLabel;
    @FXML private Label     emailLabel;

    @FXML private StackPane contentArea;
    @FXML private VBox      menuBox;

    @FXML private Button btnHome;
    @FXML private Button btnEvents;
    @FXML private Button btnCreateEvent;
    @FXML private Button btnAllRegs;
    @FXML private Button btnParticipants;
    @FXML private Button btnMyRegs;
    @FXML private Button btnReports;

    private Button activeBtn;

    /** Called by LoginFXMLController after successful login */
    public void init(User user) {
        usernameLabel.setText("👤 " + user.getUsername());
        emailLabel.setText(user.getEmail() != null ? user.getEmail() : "");
        roleLabel.setText(user.getRole());

        // Show/hide admin-only buttons
        boolean isAdmin = Session.isAdmin();
        btnCreateEvent.setVisible(isAdmin);
        btnCreateEvent.setManaged(isAdmin);
        btnAllRegs.setVisible(isAdmin);
        btnAllRegs.setManaged(isAdmin);
        btnParticipants.setVisible(isAdmin);
        btnParticipants.setManaged(isAdmin);
        btnMyRegs.setVisible(!isAdmin);
        btnMyRegs.setManaged(!isAdmin);

        // Default to Home
        setActive(btnHome);
        navHome();
    }

    // ── Navigation ──────────────────────────────────────────────────────────

    @FXML public void navHome() {
        setActive(btnHome);
        SceneManager.LoadResult<HomePanelController> r = SceneManager.loadPanel("HomePanel.fxml");
        r.controller().init();
        setContent(r.root());
    }

    @FXML public void navEvents() {
        setActive(btnEvents);
        SceneManager.LoadResult<EventListController> r = SceneManager.loadPanel("EventList.fxml");
        r.controller().init(this);
        setContent(r.root());
    }

    @FXML public void navCreateEvent() {
        setActive(btnCreateEvent);
        SceneManager.LoadResult<CreateEventController> r = SceneManager.loadPanel("CreateEvent.fxml");
        r.controller().init(this);
        setContent(r.root());
    }

    @FXML public void navAllRegistrations() {
        setActive(btnAllRegs);
        SceneManager.LoadResult<RegistrationsPanelController> r = SceneManager.loadPanel("RegistrationsPanel.fxml");
        r.controller().init();
        setContent(r.root());
    }

    @FXML public void navParticipants() {
        setActive(btnParticipants);
        SceneManager.LoadResult<ParticipantsPanelController> r = SceneManager.loadPanel("ParticipantsPanel.fxml");
        r.controller().init();
        setContent(r.root());
    }

    @FXML public void navMyRegistrations() {
        setActive(btnMyRegs);
        SceneManager.LoadResult<MyRegistrationsController> r = SceneManager.loadPanel("MyRegistrations.fxml");
        r.controller().init();
        setContent(r.root());
    }

    @FXML public void navReports() {
        setActive(btnReports);
        SceneManager.LoadResult<ReportsPanelController> r = SceneManager.loadPanel("ReportsPanel.fxml");
        r.controller().init();
        setContent(r.root());
    }

    /** Load EventDetail panel for a specific event */
    public void navEventDetail(int eventId) {
        SceneManager.LoadResult<EventDetailController> r = SceneManager.loadPanel("EventDetail.fxml");
        r.controller().init(eventId, this);
        setContent(r.root());
    }

    @FXML
    private void handleLogout() {
        Session.clearSession();
        SceneManager.goToLogin();
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private void setContent(javafx.scene.Parent node) {
        contentArea.getChildren().setAll(node);
    }

    private void setActive(Button btn) {
        if (activeBtn != null) {
            activeBtn.getStyleClass().remove("sidebar-btn-active");
            if (!activeBtn.getStyleClass().contains("sidebar-btn"))
                activeBtn.getStyleClass().add("sidebar-btn");
        }
        btn.getStyleClass().remove("sidebar-btn");
        if (!btn.getStyleClass().contains("sidebar-btn-active"))
            btn.getStyleClass().add("sidebar-btn-active");
        activeBtn = btn;
    }
}
