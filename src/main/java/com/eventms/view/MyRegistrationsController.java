package com.eventms.view;

import com.eventms.controller.EventController;
import com.eventms.model.Registration;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * FXML Controller for MyRegistrations.fxml
 */
public class MyRegistrationsController {

    @FXML private HBox                          summaryRow;
    @FXML private TableView<Registration>       table;
    @FXML private TableColumn<Registration, String> colEvent;
    @FXML private TableColumn<Registration, String> colDate;
    @FXML private TableColumn<Registration, String> colPayment;
    @FXML private TableColumn<Registration, String> colAttend;
    @FXML private VBox                          emptyBox;

    private final EventController controller = new EventController();

    public void init() {
        List<Registration> regs = controller.getMyRegistrations();

        if (regs.isEmpty()) {
            table.setVisible(false);
            table.setManaged(false);
            summaryRow.setVisible(false);
            summaryRow.setManaged(false);
            emptyBox.setVisible(true);
            emptyBox.setManaged(true);
            return;
        }

        buildSummaryChips(regs);
        setupColumns();
        table.setItems(FXCollections.observableArrayList(regs));
    }

    private void buildSummaryChips(List<Registration> regs) {
        long paid     = regs.stream().filter(r -> "PAID".equals(r.getPaymentStatus())).count();
        long attended = regs.stream().filter(Registration::isAttended).count();

        summaryRow.getChildren().addAll(
            chip("Total Registered", String.valueOf(regs.size()), "#2563EB"),
            chip("Paid",             String.valueOf(paid),         "#16A34A"),
            chip("Attended",         String.valueOf(attended),     "#7C3AED")
        );
    }

    private VBox chip(String label, String value, String color) {
        VBox chip = new VBox(2);
        chip.setAlignment(Pos.CENTER_LEFT);
        chip.setStyle("-fx-background-color: " + color +
                      "; -fx-background-radius: 10; -fx-padding: 12 20;");
        Label val = new Label(value);
        val.setFont(Font.font("System", FontWeight.BOLD, 22));
        val.setTextFill(Color.WHITE);
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: rgba(255,255,255,0.85);");
        chip.getChildren().addAll(val, lbl);
        return chip;
    }

    private void setupColumns() {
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

        colAttend.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().isAttended() ? "✅ Yes" : "—"));
    }
}
