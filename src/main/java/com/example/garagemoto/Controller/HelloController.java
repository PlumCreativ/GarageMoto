package com.example.garagemoto.Controller;

import com.example.garagemoto.Model.BD;
import com.example.garagemoto.View.ViewTableManager;
import com.example.garagemoto.View.ViewTablePieces;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class HelloController implements Initializable {

    @FXML
    private TextField motifField;

    @FXML
    private TextArea commentField;

    @FXML
    private TextField clientField;

    @FXML
    private TextField mailField;

    @FXML
    private TextField adresseField;

    @FXML
    private ChoiceBox<ViewTablePieces> choicePiece;

    @FXML
    private TableView<ViewTableManager> tableView;

    @FXML
    private TableColumn<ViewTableManager, String> tableMotif;

    @FXML
    private TableColumn<ViewTableManager, String> tableComment;

    @FXML
    private TableColumn<ViewTableManager, String> tableUserName;

    @FXML
    private TableColumn<ViewTableManager, String> tableUserEmail;

    @FXML
    private TableColumn<ViewTableManager, String> tableUserAdresse;

    @FXML
    private TableColumn<ViewTableManager, Integer> tableTelephoneNumber;

    @FXML
    private TableColumn<ViewTableManager, String> tablePieceName;

    @FXML
    private TableColumn<ViewTableManager, Integer> tablePiecePrix;

    @FXML
    private TableColumn<ViewTableManager, Integer> tablePieceType;

    @FXML
    private TableColumn<ViewTableManager, String> tableMessGarage;

    @FXML
    private TableColumn<ViewTableManager, String> tableMessUser;

    private final BD database = new BD();
    private final ObservableList<ViewTableManager> appointments = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        tableMotif.setCellValueFactory(new PropertyValueFactory<>("requestMotif"));
        tableComment.setCellValueFactory(new PropertyValueFactory<>("requestComment"));
        tableUserName.setCellValueFactory(new PropertyValueFactory<>("userName"));
        tableUserEmail.setCellValueFactory(new PropertyValueFactory<>("mail"));
        tableUserAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        tableTelephoneNumber.setCellValueFactory(new PropertyValueFactory<>("telephoneNumber"));
        tablePieceName.setCellValueFactory(new PropertyValueFactory<>("pieceName"));
        tablePiecePrix.setCellValueFactory(new PropertyValueFactory<>("piecePrix"));
        tablePieceType.setCellValueFactory(new PropertyValueFactory<>("pieceType"));
        tableMessGarage.setCellValueFactory(new PropertyValueFactory<>("mess_Garage"));
        tableMessUser.setCellValueFactory(new PropertyValueFactory<>("mess_User"));

        tableView.setItems(appointments);
        loadPieces();
        refreshTable();

        tableView.getSelectionModel().selectedItemProperty().addListener(
            (observable, previous, selected) -> fillForm(selected)
        );
    }

    @FXML
    private void onSave() {
        String motif = textOrEmpty(motifField);
        if (motif.isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Motif manquant", "Saisis un motif avant d'enregistrer le rendez-vous.");
            return;
        }

        database.addRDVRequest(motif, textOrEmpty(commentField), selectedPieceId());
        refreshTable();
        clearForm();
    }

    @FXML
    private void onUpdate() {
        ViewTableManager selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.INFORMATION, "Aucune selection", "Choisis un rendez-vous dans le tableau pour le modifier.");
            return;
        }

        String motif = textOrEmpty(motifField);
        if (motif.isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Motif manquant", "Le motif ne peut pas etre vide.");
            return;
        }

        database.updateRDVRequest(
            selected.getRequestId(),
            motif,
            textOrEmpty(commentField),
            selectedPieceId()
        );
        refreshTable();
    }

    @FXML
    private void onDelete() {
        ViewTableManager selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.INFORMATION, "Aucune selection", "Choisis un rendez-vous dans le tableau pour le supprimer.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Supprimer le rendez-vous");
        confirm.setHeaderText("Supprimer ce rendez-vous ?");
        confirm.setContentText(selected.getMotif());
        Optional<ButtonType> answer = confirm.showAndWait();
        if (answer.isEmpty() || answer.get() != ButtonType.OK) {
            return;
        }

        database.delateRequest(selected.getRequestId());
        refreshTable();
        clearForm();
    }

    private void loadPieces() {
        choicePiece.getItems().setAll(database.getPiecesRequests());
    }

    private void refreshTable() {
        appointments.setAll(BD.getAllRequest());
    }

    private void fillForm(ViewTableManager selected) {
        if (selected == null) {
            return;
        }
        motifField.setText(nullToEmpty(selected.getMotif()));
        commentField.setText(nullToEmpty(selected.getComment()));
        clientField.setText(nullToEmpty(selected.getUserName()));
        mailField.setText(nullToEmpty(selected.getMaile()));
        adresseField.setText(nullToEmpty(selected.getAdresse()));
        selectPieceById(selected.getPieceId());
    }

    private void selectPieceById(int pieceId) {
        if (pieceId == 0) {
            choicePiece.getSelectionModel().clearSelection();
            return;
        }
        for (ViewTablePieces piece : choicePiece.getItems()) {
            if (piece.getRequest_piecesId() == pieceId) {
                choicePiece.setValue(piece);
                return;
            }
        }
        choicePiece.getSelectionModel().clearSelection();
    }

    private Integer selectedPieceId() {
        ViewTablePieces piece = choicePiece.getValue();
        if (piece == null) {
            return null;
        }
        return piece.getRequest_piecesId();
    }

    private void clearForm() {
        motifField.clear();
        commentField.clear();
        clientField.clear();
        mailField.clear();
        adresseField.clear();
        choicePiece.getSelectionModel().clearSelection();
        tableView.getSelectionModel().clearSelection();
    }

    private static String textOrEmpty(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private static String textOrEmpty(TextArea field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
