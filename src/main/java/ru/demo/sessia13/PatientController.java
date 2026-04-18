package ru.demo.sessia13;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import ru.demo.sessia13.model.Patient;
import ru.demo.sessia13.repository.PatientDao;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class PatientController implements Initializable {

    @FXML public TableColumn<Patient, String> numberpp;
    @FXML public TableColumn<Patient, String> patientCode;
    @FXML public TableColumn<Patient, String> insuranceNumber;
    @FXML public TableColumn<Patient, String> organization;
    @FXML public TableView<Patient> tableView;
    @FXML private TextField searchInsuranceField;
    @FXML private ComboBox<String> organizationFilterComboBox;
    @FXML private ComboBox<String> sortComboBox;

    private PatientDao patientDao = new PatientDao();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setCellTable();
        initOrganizationComboBox();
        initSortComboBox();
        setupListeners();
        filterData();
    }

    private void setCellTable() {
        numberpp.setCellValueFactory(new PropertyValueFactory<>("id"));
        patientCode.setCellValueFactory(new PropertyValueFactory<>("patientCode"));
        insuranceNumber.setCellValueFactory(new PropertyValueFactory<>("insuranceNumber"));
        organization.setCellValueFactory(new PropertyValueFactory<>("organization"));
    }

    private void initOrganizationComboBox() {
        organizationFilterComboBox.getItems().add("Все организации");
        List<Patient> all = patientDao.findAll();
        List<String> uniqueOrgs = all.stream()
                .map(Patient::getOrganization)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        organizationFilterComboBox.getItems().addAll(uniqueOrgs);
        organizationFilterComboBox.setValue("Все организации");
    }

    private void initSortComboBox() {
        sortComboBox.getItems().addAll("Без сортировки", "По возрастанию", "По убыванию");
        sortComboBox.setValue("Без сортировки");
    }

    private void setupListeners() {
        searchInsuranceField.textProperty().addListener((obs, old, val) -> filterData());
        organizationFilterComboBox.valueProperty().addListener((obs, old, val) -> filterData());
        sortComboBox.valueProperty().addListener((obs, old, val) -> filterData());
    }

    private void filterData() {
        List<Patient> patients = patientDao.findAll();

        // Поиск по номеру страхового полиса
        String searchText = searchInsuranceField.getText();
        if (searchText != null && !searchText.isEmpty()) {
            patients = patients.stream()
                    .filter(p -> p.getInsuranceNumber() != null &&
                            p.getInsuranceNumber().toLowerCase().contains(searchText.toLowerCase()))
                    .collect(Collectors.toList());
        }

        // Фильтрация по организации
        String selectedOrg = organizationFilterComboBox.getValue();
        if (selectedOrg != null && !selectedOrg.equals("Все организации")) {
            patients = patients.stream()
                    .filter(p -> p.getOrganization().equals(selectedOrg))
                    .collect(Collectors.toList());
        }

        // Сортировка по коду пациента
        String sortValue = sortComboBox.getValue();
        if (sortValue != null) {
            if (sortValue.equals("По возрастанию")) {
                patients.sort((p1, p2) -> p1.getPatientCode().compareToIgnoreCase(p2.getPatientCode()));
            } else if (sortValue.equals("По убыванию")) {
                patients.sort((p1, p2) -> p2.getPatientCode().compareToIgnoreCase(p1.getPatientCode()));
            }
        }

        tableView.getItems().clear();
        tableView.getItems().addAll(patients);
    }

    @FXML
    public void onAddClick(ActionEvent event) {
        showAddDialog();
        refreshOrganizationComboBox();
        filterData();
    }

    @FXML
    public void onRemoveClick(ActionEvent event) {
        Patient selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите запись для удаления", Alert.AlertType.ERROR);
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение удаления");
        alert.setHeaderText("Удаление записи");
        alert.setContentText("Вы действительно хотите удалить пациента с кодом \"" + selected.getPatientCode() + "\"?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            patientDao.delete(selected);
            refreshOrganizationComboBox();
            filterData();
            showAlert("Успех", "Запись успешно удалена", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    public void onUpdateClick(ActionEvent event) {
        Patient selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Ошибка", "Выберите запись для изменения", Alert.AlertType.ERROR);
            return;
        }
        showEditDialog(selected);
        refreshOrganizationComboBox();
        filterData();
    }

    private void refreshOrganizationComboBox() {
        List<Patient> all = patientDao.findAll();
        List<String> uniqueOrgs = all.stream()
                .map(Patient::getOrganization)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        String currentValue = organizationFilterComboBox.getValue();
        organizationFilterComboBox.getItems().clear();
        organizationFilterComboBox.getItems().add("Все организации");
        organizationFilterComboBox.getItems().addAll(uniqueOrgs);
        if (uniqueOrgs.contains(currentValue)) {
            organizationFilterComboBox.setValue(currentValue);
        } else {
            organizationFilterComboBox.setValue("Все организации");
        }
    }

    private void showAddDialog() {
        Dialog<Patient> dialog = new Dialog<>();
        dialog.setTitle("Добавление пациента");
        dialog.setHeaderText("Введите данные пациента");

        TextField patientCodeField = new TextField();
        patientCodeField.setPromptText("Код пациента");
        TextField insuranceNumberField = new TextField();
        insuranceNumberField.setPromptText("Номер страхового полиса");
        TextField organizationField = new TextField();
        organizationField.setPromptText("Организация");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        grid.add(new Label("Код пациента:"), 0, 0);
        grid.add(patientCodeField, 1, 0);
        grid.add(new Label("Номер страхового полиса:"), 0, 1);
        grid.add(insuranceNumberField, 1, 1);
        grid.add(new Label("Организация:"), 0, 2);
        grid.add(organizationField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == saveBtn) {
                return new Patient(patientCodeField.getText(), insuranceNumberField.getText(), organizationField.getText());
            }
            return null;
        });

        dialog.showAndWait().ifPresent(patient -> {
            patientDao.save(patient);
            showAlert("Успех", "Пациент успешно добавлен", Alert.AlertType.INFORMATION);
        });
    }

    private void showEditDialog(Patient patient) {
        Dialog<Patient> dialog = new Dialog<>();
        dialog.setTitle("Редактирование пациента");
        dialog.setHeaderText("Измените данные пациента");

        TextField patientCodeField = new TextField(patient.getPatientCode());
        TextField insuranceNumberField = new TextField(patient.getInsuranceNumber());
        TextField organizationField = new TextField(patient.getOrganization());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20));
        grid.add(new Label("Код пациента:"), 0, 0);
        grid.add(patientCodeField, 1, 0);
        grid.add(new Label("Номер страхового полиса:"), 0, 1);
        grid.add(insuranceNumberField, 1, 1);
        grid.add(new Label("Организация:"), 0, 2);
        grid.add(organizationField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        ButtonType saveBtn = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        dialog.setResultConverter(button -> {
            if (button == saveBtn) {
                patient.setPatientCode(patientCodeField.getText());
                patient.setInsuranceNumber(insuranceNumberField.getText());
                patient.setOrganization(organizationField.getText());
                return patient;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(updated -> {
            patientDao.update(updated);
            showAlert("Успех", "Пациент успешно обновлен", Alert.AlertType.INFORMATION);
        });
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}