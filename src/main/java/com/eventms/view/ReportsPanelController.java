package com.eventms.view;

import com.eventms.controller.EventController;
import com.eventms.controller.UserController;
import com.eventms.model.Event;
import com.eventms.model.Registration;
import com.eventms.util.Session;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * FXML Controller for ReportsPanel.fxml
 */
public class ReportsPanelController {

    @FXML private Label subtitleLabel;
    @FXML private HBox  statsRow1;
    @FXML private HBox  statsRow2;
    @FXML private VBox  breakdownCard;
    @FXML private Label breakdownTitle;
    @FXML private VBox  breakdownList;

    private final EventController eventController = new EventController();
    private final UserController  userController  = new UserController();

    public void init() {
        if (Session.isAdmin()) {
            subtitleLabel.setText("System-wide event and registration analytics.");
            buildAdminReport();
        } else {
            subtitleLabel.setText("Your personal event summary.");
            statsRow2.setVisible(false);
            statsRow2.setManaged(false);
            buildParticipantReport();
        }
    }

    // ── Admin ────────────────────────────────────────────────────────────────

    private void buildAdminReport() {
        List<Event> allEvents = eventController.getAllEvents();
        long upcoming  = allEvents.stream().filter(e -> "UPCOMING".equals(e.getStatus())).count();
        long completed = allEvents.stream().filter(e -> "COMPLETED".equals(e.getStatus())).count();
        long cancelled = allEvents.stream().filter(e -> "CANCELLED".equals(e.getStatus())).count();
        int  totalRegs = eventController.getTotalRegistrations();
        int  totalParts= userController.getAllParticipants().size();

        statsRow1.getChildren().addAll(
            statCard("📅 Total Events", String.valueOf(allEvents.size()), "stat-card-blue"),
            statCard("🔔 Upcoming",     String.valueOf(upcoming),         "stat-card-purple"),
            statCard("✅ Completed",    String.valueOf(completed),        "stat-card-green"),
            statCard("❌ Cancelled",    String.valueOf(cancelled),        "stat-card-red")
        );
        statsRow2.getChildren().addAll(
            statCard("📝 Registrations", String.valueOf(totalRegs),   "stat-card-cyan"),
            statCard("👥 Participants",  String.valueOf(totalParts),  "stat-card-orange")
        );
        for (var n : statsRow1.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);
        for (var n : statsRow2.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        breakdownTitle.setText("Event-by-Event Breakdown");
        buildAdminBreakdown(allEvents);
    }

    private void buildAdminBreakdown(List<Event> allEvents) {
        breakdownList.getChildren().clear();
        for (Event e : allEvents) {
            List<Registration> regs = eventController.getRegistrationsByEvent(e.getEventId());
            long   paid     = regs.stream().filter(r -> "PAID".equals(r.getPaymentStatus())).count();
            long   attended = regs.stream().filter(Registration::isAttended).count();
            double revenue  = paid * e.getPrice();
            double fillRate = e.getCapacity() > 0 ? (regs.size() * 100.0 / e.getCapacity()) : 0;

            VBox row = new VBox(8);
            row.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 8; -fx-padding: 14;");

            // Name row
            HBox nameRow = new HBox(10);
            nameRow.setAlignment(Pos.CENTER_LEFT);
            Label eName = new Label(e.getEventName());
            eName.setFont(Font.font("System", FontWeight.BOLD, 14));
            eName.setTextFill(Color.web("#1E293B"));

            Label eType = new Label(e.getEventType());
            eType.getStyleClass().add("badge-blue");

            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);

            Label eStatus = new Label(e.getStatus());
            eStatus.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
            nameRow.getChildren().addAll(eName, eType, sp, eStatus);

            // Stats mini row
            HBox statsRow = new HBox(30);
            statsRow.getChildren().addAll(
                miniStat("Registrations", regs.size() + " / " + e.getCapacity()),
                miniStat("Fill Rate",     String.format("%.0f%%", fillRate)),
                miniStat("Paid",          String.valueOf(paid)),
                miniStat("Attended",      String.valueOf(attended)),
                miniStat("Revenue",       "NPR " + String.format("%.0f", revenue))
            );

            // Progress bar
            ProgressBar bar = new ProgressBar(Math.min(fillRate / 100.0, 1.0));
            bar.setMaxWidth(Double.MAX_VALUE);
            bar.setPrefHeight(8);
            bar.setStyle("-fx-accent: " + (fillRate >= 80 ? "#16A34A" : "#2563EB") + ";");

            row.getChildren().addAll(nameRow, statsRow, bar);
            breakdownList.getChildren().add(row);
        }
    }

    // ── Participant ──────────────────────────────────────────────────────────

    private void buildParticipantReport() {
        List<Registration> regs = eventController.getMyRegistrations();
        long paid    = regs.stream().filter(r -> "PAID".equals(r.getPaymentStatus())).count();
        long pending = regs.stream().filter(r -> "PENDING".equals(r.getPaymentStatus())).count();
        long attended= regs.stream().filter(Registration::isAttended).count();

        statsRow1.getChildren().addAll(
            statCard("📝 Registered", String.valueOf(regs.size()), "stat-card-blue"),
            statCard("✅ Paid",       String.valueOf(paid),         "stat-card-green"),
            statCard("⏳ Pending",    String.valueOf(pending),      "stat-card-orange"),
            statCard("🏟 Attended",   String.valueOf(attended),     "stat-card-purple")
        );
        for (var n : statsRow1.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        breakdownTitle.setText("Your Events");
        breakdownList.getChildren().clear();

        if (regs.isEmpty()) {
            Label none = new Label("No events registered yet.");
            none.getStyleClass().add("label-muted");
            breakdownList.getChildren().add(none);
            return;
        }

        for (Registration r : regs) {
            HBox itemRow = new HBox(16);
            itemRow.setAlignment(Pos.CENTER_LEFT);
            itemRow.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 8; -fx-padding: 12;");

            Label evName = new Label(r.getEventName());
            evName.setFont(Font.font("System", FontWeight.BOLD, 14));
            evName.setTextFill(Color.web("#1E293B"));
            HBox.setHgrow(evName, Priority.ALWAYS);

            Label payBadge = new Label(r.getPaymentStatus());
            payBadge.getStyleClass().add("PAID".equals(r.getPaymentStatus()) ? "badge-green" : "badge-yellow");

            Label attBadge = new Label(r.isAttended() ? "✅ Attended" : "—");
            attBadge.setStyle("-fx-font-size: 12px; -fx-text-fill: " +
                (r.isAttended() ? "#16A34A" : "#64748B") + ";");

            itemRow.getChildren().addAll(evName, payBadge, attBadge);
            breakdownList.getChildren().add(itemRow);
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private VBox statCard(String label, String value, String styleClass) {
        VBox card = new VBox(6);
        card.getStyleClass().add(styleClass);
        card.setAlignment(Pos.TOP_LEFT);
        Label val = new Label(value);
        val.getStyleClass().add("stat-value");
        Label lbl = new Label(label);
        lbl.getStyleClass().add("stat-label");
        card.getChildren().addAll(val, lbl);
        return card;
    }

    private VBox miniStat(String label, String value) {
        VBox box = new VBox(2);
        Label l = new Label(label);
        l.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748B;");
        Label v = new Label(value);
        v.setFont(Font.font("System", FontWeight.BOLD, 14));
        v.setTextFill(Color.web("#1E293B"));
        box.getChildren().addAll(l, v);
        return box;
    }
}
