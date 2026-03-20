package com.eventms.view;

import com.eventms.controller.EventController;
import com.eventms.model.Event;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.paint.Color;

import java.util.List;

/**
 * FXML Controller for EventList.fxml
 */
public class EventListController {

    @FXML private TextField          searchField;
    @FXML private ComboBox<String>   statusFilter;
    @FXML private TableView<Event>   eventsTable;

    @FXML private TableColumn<Event, String> colName;
    @FXML private TableColumn<Event, String> colType;
    @FXML private TableColumn<Event, String> colDate;
    @FXML private TableColumn<Event, String> colVenue;
    @FXML private TableColumn<Event, String> colPrice;
    @FXML private TableColumn<Event, String> colCap;
    @FXML private TableColumn<Event, String> colStatus;
    @FXML private TableColumn<Event, Void>   colAction;

    private final EventController controller = new EventController();
    private DashboardFXMLController dashboard;

    public void init(DashboardFXMLController dashboard) {
        this.dashboard = dashboard;
        setupColumns();
        statusFilter.getItems().addAll("All", "UPCOMING", "ONGOING", "COMPLETED", "CANCELLED");
        statusFilter.setValue("All");
        statusFilter.setOnAction(e -> applyFilter());
        refresh();
    }

    private void setupColumns() {
        colName.setCellValueFactory(new PropertyValueFactory<>("eventName"));
        colType.setCellValueFactory(new PropertyValueFactory<>("eventType"));
        colDate.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().getEventDate().toString()));
        colVenue.setCellValueFactory(new PropertyValueFactory<>("venue"));
        colPrice.setCellValueFactory(c ->
            new SimpleStringProperty(String.format("%.0f", c.getValue().getPrice())));
        colCap.setCellValueFactory(c ->
            new SimpleStringProperty(String.valueOf(c.getValue().getCapacity())));

        // Status column with colour coding
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                String color = switch (item) {
                    case "UPCOMING"  -> "#2563EB";
                    case "ONGOING"   -> "#16A34A";
                    case "COMPLETED" -> "#64748B";
                    case "CANCELLED" -> "#DC2626";
                    default          -> "#1E293B";
                };
                setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
            }
        });

        // Action column — View Details button
        colAction.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("View Details");
            {
                btn.getStyleClass().addAll("btn-primary", "btn-small");
                btn.setOnAction(e -> {
                    Event ev = getTableView().getItems().get(getIndex());
                    dashboard.navEventDetail(ev.getEventId());
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
    }

    @FXML
    private void applyFilter() {
        String keyword = searchField.getText().toLowerCase().trim();
        String status  = statusFilter.getValue();

        List<Event> filtered = controller.getAllEvents().stream()
            .filter(e -> keyword.isEmpty()
                || e.getEventName().toLowerCase().contains(keyword)
                || e.getEventType().toLowerCase().contains(keyword))
            .filter(e -> "All".equals(status) || status.equals(e.getStatus()))
            .toList();

        eventsTable.setItems(FXCollections.observableArrayList(filtered));
    }

    private void refresh() {
        eventsTable.setItems(FXCollections.observableArrayList(controller.getAllEvents()));
    }
}
