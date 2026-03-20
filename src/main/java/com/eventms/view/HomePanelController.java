package com.eventms.view;

import com.eventms.controller.EventController;
import com.eventms.controller.UserController;
import com.eventms.model.Event;
import com.eventms.util.Session;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * FXML Controller for HomePanel.fxml
 */
public class HomePanelController {

    @FXML private Label welcomeLabel;
    @FXML private Label statTotalEvents;
    @FXML private Label statUpcoming;
    @FXML private Label statRegistrations;
    @FXML private Label statParticipants;
    @FXML private Label guideText;
    @FXML private VBox  upcomingList;

    private final EventController eventController = new EventController();
    private final UserController  userController  = new UserController();

    public void init() {
        welcomeLabel.setText(Session.getCurrentUser().getDashboardTitle());

        statTotalEvents.setText(String.valueOf(eventController.getTotalEvents()));
        statUpcoming.setText(String.valueOf(eventController.getUpcomingEvents().size()));
        statRegistrations.setText(String.valueOf(eventController.getTotalRegistrations()));
        statParticipants.setText(String.valueOf(userController.getAllParticipants().size()));

        if (Session.isAdmin()) {
            guideText.setText(
                "• Go to Events to view and manage all events.\n" +
                "• Use Create Event to add new events.\n" +
                "• View All Registrations to manage participants and attendance.\n" +
                "• Check Reports for event analytics."
            );
        } else {
            guideText.setText(
                "• Go to Events to browse and register for available events.\n" +
                "• Check My Registrations to see events you've joined.\n" +
                "• View Reports for a summary of your activity."
            );
        }

        buildUpcomingList();
    }

    private void buildUpcomingList() {
        upcomingList.getChildren().clear();
        var upcoming = eventController.getUpcomingEvents();

        if (upcoming.isEmpty()) {
            Label none = new Label("No upcoming events.");
            none.getStyleClass().add("label-muted");
            upcomingList.getChildren().add(none);
            return;
        }

        upcoming.stream().limit(5).forEach(e -> {
            HBox row = new HBox(16);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 8; -fx-padding: 12;");

            VBox info = new VBox(3);
            Label name = new Label(e.getEventName());
            name.setFont(Font.font("System", FontWeight.BOLD, 14));
            name.setTextFill(Color.web("#1E293B"));

            Label detail = new Label(
                e.getEventDate() + "  •  " + e.getVenue() + "  •  " + e.getEventType()
            );
            detail.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
            info.getChildren().addAll(name, detail);
            HBox.setHgrow(info, Priority.ALWAYS);

            Label price = new Label("NPR " + String.format("%.0f", e.getPrice()));
            price.setFont(Font.font("System", FontWeight.BOLD, 14));
            price.setTextFill(Color.web("#2563EB"));

            row.getChildren().addAll(info, price);
            upcomingList.getChildren().add(row);
        });
    }
}
