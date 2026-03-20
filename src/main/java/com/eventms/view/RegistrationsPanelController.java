package com.eventms.view;

import com.eventms.controller.EventController;
import com.eventms.model.Registration;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.util.List;

/**
 * FXML Controller for RegistrationsPanel.fxml
 */
public class RegistrationsPanelController {

    @FXML private TextField                      searchField;
    @FXML private TableView<Registration>        table;
    @FXML private TableColumn<Registration, String> colId;
    @FXML private TableColumn<Registration, String> colParticipant;
    @FXML private TableColumn<Registration, String> colEvent;
    @FXML private TableColumn<Registration, String> colDate;
    @FXML private TableColumn<Registration, String> colPayment;
    @FXML private TableColumn<Registration, String> colAttended;
    @FXML private TableColumn<Registration, Void>   colAction;

    private final EventController controller = new EventController();

    public void init() {
        setupColumns();
        refresh("");
    }

    private void setupColumns() {
        colId.setCellValueFactory(c ->
            new SimpleStringProperty(String.valueOf(c.getValue().getRegistrationId())));
        colParticipant.setCellValueFactory(new PropertyValueFactory<>("participantName"));
        colEvent.setCellValueFactory(new PropertyValueFactory<>("eventName"));
        colDate.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().getRegistrationDate().toString()));

        colPayment.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        colPayment.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle("-fx-font-weight: bold; -fx-text-fill: " +
                    ("PAID".equals(item) ? "#16A34A" : "#D97706") + ";");
            }
        });

        colAttended.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().isAttended() ? "✅ Yes" : "❌ No"));

        colAction.setCellFactory(col -> new TableCell<>() {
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
                    refresh(searchField.getText());
                });
                payBtn.setOnAction(e -> {
                    controller.updatePayment(reg.getRegistrationId(), "PAID");
                    refresh(searchField.getText());
                });
                setGraphic(box);
            }
        });
    }

    @FXML
    private void applyFilter() {
        refresh(searchField.getText());
    }

    private void refresh(String keyword) {
        String kw = keyword == null ? "" : keyword.toLowerCase().trim();
        List<Registration> filtered = controller.getAllRegistrations().stream()
            .filter(r -> kw.isEmpty()
                || (r.getParticipantName() != null && r.getParticipantName().toLowerCase().contains(kw))
                || (r.getEventName()       != null && r.getEventName().toLowerCase().contains(kw)))
            .toList();
        table.setItems(FXCollections.observableArrayList(filtered));
    }
}
