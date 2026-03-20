package com.eventms.view;

import com.eventms.controller.UserController;
import com.eventms.model.Participant;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;

/**
 * FXML Controller for ParticipantsPanel.fxml
 */
public class ParticipantsPanelController {

    @FXML private TextField              searchField;
    @FXML private Label                  countLabel;
    @FXML private TableView<Participant> table;

    @FXML private TableColumn<Participant, String> colId;
    @FXML private TableColumn<Participant, String> colUsername;
    @FXML private TableColumn<Participant, String> colEmail;
    @FXML private TableColumn<Participant, String> colPhone;
    @FXML private TableColumn<Participant, String> colCity;

    private final UserController controller = new UserController();
    private ArrayList<Participant> allParticipants;

    public void init() {
        allParticipants = controller.getAllParticipants();

        colId.setCellValueFactory(c ->
            new SimpleStringProperty(String.valueOf(c.getValue().getUserId())));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colCity.setCellValueFactory(new PropertyValueFactory<>("city"));

        countLabel.setText("Total: " + allParticipants.size() + " participants");
        table.setItems(FXCollections.observableArrayList(allParticipants));
    }

    @FXML
    private void applyFilter() {
        String kw = searchField.getText().toLowerCase().trim();
        if (kw.isEmpty()) {
            table.setItems(FXCollections.observableArrayList(allParticipants));
        } else {
            table.setItems(FXCollections.observableArrayList(
                allParticipants.stream().filter(p ->
                    p.getUsername().toLowerCase().contains(kw)
                    || (p.getEmail() != null && p.getEmail().toLowerCase().contains(kw))
                    || (p.getCity()  != null && p.getCity().toLowerCase().contains(kw))
                ).toList()
            ));
        }
    }
}
