package co.edu.poli.actividad1.controlador;

import co.edu.poli.actividad1.model.*;
import co.edu.poli.actividad1.servicios.ImplOperacionesCRUD;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

import java.util.Optional;

public class FormularioControlador {

    @FXML private TextField txtId, txtTratamiento, txtInventario;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TableView<Medicamento> tblMedicamentos;
    @FXML private TableColumn<Medicamento, String> colId, colTratamiento, colInventario, colTipo;
    @FXML private Button btnCrear, btnActualizar, btnEliminar, btnGuardarArchivo, btnCargarArchivo;

    private ImplOperacionesCRUD crud;
    private ObservableList<Medicamento> listaMedicamentos;

    @FXML
    public void initialize() {
        crud = new ImplOperacionesCRUD();
        listaMedicamentos = FXCollections.observableArrayList();

        cmbTipo.setItems(FXCollections.observableArrayList("Natural", "Analgésico"));

        // Inicializar columnas de la tabla
        colId.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigoUnico()));
        colTratamiento.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTratamiento()));
        colInventario.setCellValueFactory(cell -> new SimpleStringProperty(String.valueOf(cell.getValue().getInventario())));
        colTipo.setCellValueFactory(cell -> {
            String tipo = (cell.getValue() instanceof MedicamentoNatural) ? "Natural" : "Analgésico";
            return new SimpleStringProperty(tipo);
        });

        cargarDatosDesdeArchivo();
        tblMedicamentos.setItems(listaMedicamentos);
    }

    private void cargarDatosDesdeArchivo() {
        listaMedicamentos.clear();
        boolean cargado = crud.deserializar();
        if (cargado) {
            for (Medicamento m : crud.readAll()) {
                if (m != null) listaMedicamentos.add(m);
            }
        }
    }

    @FXML
    void crearMedicamento(ActionEvent event) {
        try {
            String id = txtId.getText().trim();
            String tratamiento = txtTratamiento.getText().trim();
            String tipo = cmbTipo.getValue();
            double inventario = Double.parseDouble(txtInventario.getText());

            if (id.isEmpty() || tratamiento.isEmpty() || tipo == null) {
                mostrarAlerta(Alert.AlertType.WARNING, "Debe completar todos los campos");
                return;
            }

            Receta receta = new Receta("R01", 1, 1, "MedicamentoX", "Desconocido", "Oral", 2023);
            Comprador comprador = new Comprador("C001", "Necesidad genérica", "Nombre genérico", 30,
                    "email@correo.com", "Ciudad", "0000000000", receta);
            Pais pais = new Pais("P001", "País genérico");
            Proveedor proveedor = new Proveedor("0001", "Origen genérico", "Producto genérico", "CertificadoX", pais);
            Presentacion[] presentaciones = {};
            Observacion[] observaciones = {};

            Medicamento nuevo;
            if ("Natural".equals(tipo)) {
                nuevo = new MedicamentoNatural(comprador, tratamiento, receta, proveedor, "General",
                        1000, 2020, inventario, "REG-001", presentaciones,
                        "Genérico natural", observaciones, "Planta genérica", id);
            } else {
                nuevo = new Analgesico(comprador, tratamiento, receta, proveedor, "General",
                        1001, 2020, inventario, "REG-002", presentaciones,
                        "Genérico analgésico", observaciones, "Dolor genérico", id);
            }

            if (crud.create(nuevo)) {
                listaMedicamentos.add(nuevo);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Medicamento creado exitosamente");
                limpiarCampos();
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "No se pudo crear el medicamento");
            }

        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Inventario debe ser un número válido");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error: " + e.getMessage());
        }
    }

    @FXML
    void actualizarMedicamento(ActionEvent event) {
        Medicamento seleccionado = tblMedicamentos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccione un medicamento");
            return;
        }
        try {
            seleccionado.setTratamiento(txtTratamiento.getText().trim());
            seleccionado.setInventario(Double.parseDouble(txtInventario.getText()));

            if (crud.update(seleccionado.getCodigoUnico(), seleccionado)) {
                tblMedicamentos.refresh();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Medicamento actualizado");
                limpiarCampos();
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "No se pudo actualizar el medicamento");
            }

        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Inventario debe ser un número válido");
        }
    }

    @FXML
    void eliminarMedicamento(ActionEvent event) {
        Medicamento seleccionado = tblMedicamentos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccione un medicamento");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Desea eliminar el medicamento?", ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (crud.delete(seleccionado.getCodigoUnico())) {
                listaMedicamentos.remove(seleccionado);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Medicamento eliminado");
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar el medicamento");
            }
        }
    }

    @FXML
    void guardarArchivo(ActionEvent event) {
        if (crud.serializar()) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Medicamentos guardados correctamente");
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar medicamentos");
        }
    }

    @FXML
    void cargarArchivo(ActionEvent event) {
        cargarDatosDesdeArchivo();
        tblMedicamentos.refresh();
        mostrarAlerta(Alert.AlertType.INFORMATION, "Medicamentos cargados desde archivo");
    }

    @FXML
    void seleccionarMedicamento(MouseEvent event) {
        Medicamento m = tblMedicamentos.getSelectionModel().getSelectedItem();
        if (m != null) {
            txtId.setText(m.getCodigoUnico());
            txtTratamiento.setText(m.getTratamiento());
            txtInventario.setText(String.valueOf(m.getInventario()));
            cmbTipo.setValue((m instanceof MedicamentoNatural) ? "Natural" : "Analgésico");
        }
    }

    private void limpiarCampos() {
        txtId.clear();
        txtTratamiento.clear();
        txtInventario.clear();
        cmbTipo.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert a = new Alert(tipo, mensaje);
        a.showAndWait();
    }
}
