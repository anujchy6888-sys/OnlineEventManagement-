package com.eventms.view;

import com.eventms.controller.EventController;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;

/**
 * FXML Controller for CreateEvent.fxml
 */
public class CreateEventController {

    @FXML private TextField        nameField;
    @FXML private ComboBox<String> typeBox;
    @FXML private TextArea         descField;
    @FXML private DatePicker       datePicker;
    @FXML private TextField        venueField;
    @FXML private TextField        capacityField;
    @FXML private TextField        priceField;
    @FXML private Label            errorLabel;

    private final EventController controller = new EventController();
    private DashboardFXMLController dashboard;

    public void init(DashboardFXMLController dashboard) {
        this.dashboard = dashboard;
        typeBox.getItems().addAll(
            "Conference", "Workshop", "Seminar",
            "Cultural Program", "Webinar", "Other"
        );
        typeBox.setValue("Conference");
        datePicker.setValue(LocalDate.now().plusDays(7));
    }

    @FXML
    private void handleCreate() {
        errorLabel.setText("");

        String name = nameField.getText();
        String type = typeBox.getValue();
        String desc = descField.getText();
        LocalDate date = datePicker.getValue();
        String venue = venueField.getText();

        int capacity = 100;
        double price = 0;
        try { capacity = Integer.parseInt(capacityField.getText().trim()); }
        catch (NumberFormatException ignored) {}
        try { price = Double.parseDouble(priceField.getText().trim()); }
        catch (NumberFormatException ignored) {}

        if (type == null || type.isBlank()) {
            errorLabel.setText("⚠ Please select an event type.");
            return;
        }

        String error = controller.createEvent(name, type, desc, date, venue, capacity, price);
        if (error != null) {
            errorLabel.setText("⚠ " + error);
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText("Event Created!");
            alert.setContentText("\"" + name + "\" has been added successfully.");
            alert.showAndWait();
            dashboard.navEvents();
        }
    }

    @FXML
    private void handleCancel() {
        dashboard.navEvents();
    }
}
