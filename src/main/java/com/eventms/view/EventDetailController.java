package com.eventms.view;

import com.eventms.controller.EventController;
import com.eventms.model.Event;
import com.eventms.model.Registration;
import com.eventms.util.Session;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * FXML Controller for EventDetail.fxml
 */
public class EventDetailController {

    @FXML private Label              eventNameLabel;
    @FXML private Label              typeBadge;
    @FXML private Label              statusBadge;
    @FXML private Label              descLabel;
    @FXML private Label              dateLabel;
    @FXML private Label              venueLabel;
    @FXML private Label              priceLabel;
    @FXML private Label              capacityLabel;
    @FXML private HBox               actionRow;
    @FXML private VBox                          registrationsCard;

    @FXML private TableView<Registration>   regsTable;
    @FXML private TableColumn<Registration, String> regColName;
    @FXML private TableColumn<Registration, String> regColDate;
    @FXML private TableColumn<Registration, String> regColPayment;
    @FXML private TableColumn<Registration, String> regColAttend;
    @FXML private TableColumn<Registration, Void>   regColAction;

    private final EventController controller = new EventController();
    private DashboardFXMLController dashboard;
    private int eventId;

    public void init(int eventId, DashboardFXMLController dashboard) {
        this.eventId   = eventId;
        this.dashboard = dashboard;

        Event event = controller.getAllEvents().stream()
            .filter(e -> e.getEventId() == eventId)
            .findFirst().orElse(null);

        if (event == null) return;

        populateHeader(event);
        populateActionRow(event);

        if (Session.isAdmin()) {
            setupRegistrationsTable();
            refreshRegsTable();
        } else {
            registrationsCard.setVisible(false);
            registrationsCard.setManaged(false);
        }
    }

    private void populateHeader(Event event) {
        eventNameLabel.setText(event.getEventName());

        typeBadge.setText("  " + event.getEventType() + "  ");

        statusBadge.setText("  " + event.getStatus() + "  ");
        String badgeClass = switch (event.getStatus()) {
            case "UPCOMING"  -> "badge-green";
            case "ONGOING"   -> "badge-yellow";
            case "CANCELLED" -> "badge-red";
            default          -> "badge-gray";
        };
        statusBadge.getStyleClass().setAll(badgeClass);

        descLabel.setText(event.getDescription() != null
            ? event.getDescription() : "No description provided.");
        dateLabel.setText(event.getEventDate().toString());
        venueLabel.setText(event.getVenue() != null ? event.getVenue() : "—");
        priceLabel.setText("NPR " + String.format("%.0f", event.getPrice()));

        int regCount = controller.getRegistrationsByEvent(eventId).size();
        capacityLabel.setText(regCount + " / " + event.getCapacity() + " registered");
    }

    private void populateActionRow(Event event) {
        actionRow.getChildren().clear();

        if (Session.isAdmin()) {
            Button deleteBtn = new Button("🗑 Delete Event");
            deleteBtn.getStyleClass().addAll("btn-danger");
            deleteBtn.setOnAction(e -> {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Delete \"" + event.getEventName() + "\"? This cannot be undone.",
                    ButtonType.YES, ButtonType.NO);
                confirm.setHeaderText("Confirm Deletion");
                confirm.showAndWait().ifPresent(bt -> {
                    if (bt == ButtonType.YES) {
                        controller.deleteEvent(eventId);
                        dashboard.navEvents();
                    }
                });
            });
            actionRow.getChildren().add(deleteBtn);

        } else {
            boolean alreadyRegistered = controller.getMyRegistrations().stream()
                .anyMatch(r -> r.getEventId() == eventId);

            if (alreadyRegistered) {
                Label lbl = new Label("✅ You are registered for this event.");
                lbl.setStyle("-fx-text-fill: #16A34A; -fx-font-weight: bold; -fx-font-size: 14px;");
                actionRow.getChildren().add(lbl);

            } else if ("UPCOMING".equals(event.getStatus())) {
                Button regBtn = new Button("Register for this Event");
                regBtn.getStyleClass().add("btn-success");

                Label msgLabel = new Label();

                regBtn.setOnAction(e -> {
                    String error = controller.registerForEvent(eventId);
                    if (error != null) {
                        msgLabel.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 13px;");
                        msgLabel.setText("⚠ " + error);
                    } else {
                        msgLabel.setStyle("-fx-text-fill: #16A34A; -fx-font-size: 13px; -fx-font-weight: bold;");
                        msgLabel.setText("✅ Successfully registered!");
                        regBtn.setDisable(true);
                    }
                });
                actionRow.getChildren().addAll(regBtn, msgLabel);
            }
        }
    }

    private void setupRegistrationsTable() {
        regColName.setCellValueFactory(new PropertyValueFactory<>("participantName"));
        regColDate.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().getRegistrationDate().toString()));

        regColPayment.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        regColPayment.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle("-fx-font-weight: bold; -fx-text-fill: " +
                    ("PAID".equals(item) ? "#16A34A" : "#D97706") + ";");
            }
        });

        regColAttend.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().isAttended() ? "✅ Yes" : "❌ No"));

        regColAction.setCellFactory(col -> new TableCell<>() {
            private final Button attendBtn = new Button("Toggle Attend");
            private final Button payBtn    = new Button("Mark Paid");
            private final HBox   box       = new HBox(6, attendBtn, payBtn);
            {
                attendBtn.getStyleClass().addAll("btn-secondary", "btn-small");
                payBtn.getStyleClass().addAll("btn-success", "btn-small");
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                Registration reg = getTableView().getItems().get(getIndex());
                attendBtn.setOnAction(e -> {
                    controller.markAttendance(reg.getRegistrationId(), !reg.isAttended());
                    refreshRegsTable();
                });
                payBtn.setOnAction(e -> {
                    controller.updatePayment(reg.getRegistrationId(), "PAID");
                    refreshRegsTable();
                });
                setGraphic(box);
            }
        });
    }

    private void refreshRegsTable() {
        regsTable.setItems(FXCollections.observableArrayList(
            controller.getRegistrationsByEvent(eventId)));
    }

    @FXML
    private void handleBack() {
        dashboard.navEvents();
    }
}
