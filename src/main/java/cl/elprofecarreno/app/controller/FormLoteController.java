package cl.elprofecarreno.app.controller;

import cl.elprofecarreno.app.controller.dto.*;
import cl.elprofecarreno.app.dao.ClienteDAO;
import cl.elprofecarreno.app.dao.LoteDAO;
import cl.elprofecarreno.app.dao.LoteDAOImpl;
import cl.elprofecarreno.app.dao.ClienteDAOImpl;
import cl.elprofecarreno.app.dao.entity.*;
import cl.elprofecarreno.app.dao.excepcion.DAOException;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class FormLoteController {

    private final LoteDAO loteDAO = new LoteDAOImpl();
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private HomeController homeController;
    private LoteDTO loteExistente;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombreProducto;
    @FXML private TextField txtPeso;
    @FXML private TextField txtCacao;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtClienteRut;
    @FXML private TextField txtClienteNombre;
    @FXML private TextField txtClienteTelefono;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCantidadAzucar;
    @FXML private ComboBox<String> cmbTipoAzucar;
    @FXML private ComboBox<String> cmbEdulcorante;
    @FXML private TextField txtNivelDulzor;

    @FXML private void initialize() {
        cmbTipo.getItems().setAll(LoteConAzucar.TIPO, LoteSinAzucar.TIPO);
        cmbTipoAzucar.getItems().setAll("refinada", "rubia", "organica");
        cmbEdulcorante.getItems().setAll("stevia", "sucralosa", "eritritol", "monk fruit");
        cmbTipo.setOnAction(e -> actualizarCamposTipo());
    }

    public void init(HomeController homeController, LoteDTO lote) {
        this.homeController = homeController;
        this.loteExistente = lote;
        if (lote == null) {
            cmbTipo.setValue(LoteConAzucar.TIPO);
            cmbTipoAzucar.setValue("refinada");
            cmbEdulcorante.setValue("stevia");
        } else {
            txtCodigo.setText(lote.getCodigo());
            txtCodigo.setDisable(true);
            txtNombreProducto.setText(lote.getNombreProducto());
            txtPeso.setText(String.valueOf(lote.getPesoNetoGramos()));
            txtCacao.setText(String.valueOf(lote.getPorcentajeCacao()));
            txtPrecio.setText(String.valueOf(lote.getPrecioBase()));
            txtClienteRut.setText(lote.getClienteRut());
            txtClienteNombre.setText(lote.getClienteNombre());
            txtClienteTelefono.setText(lote.getClienteTelefono());
            cmbTipo.setValue(lote.getTipo());
            if (lote instanceof LoteConAzucarDTO conAzucar) {
                txtCantidadAzucar.setText(String.valueOf(conAzucar.getCantidadAzucarGramos()));
                cmbTipoAzucar.setValue(conAzucar.getTipoAzucar());
            } else if (lote instanceof LoteSinAzucarDTO sinAzucar) {
                cmbEdulcorante.setValue(sinAzucar.getEdulcorante());
                txtNivelDulzor.setText(String.valueOf(sinAzucar.getNivelDulzor()));
            }
        }
        actualizarCamposTipo();
    }

    @FXML private void guardar() {
        try {
            Cliente cliente = clienteDAO.saveOrGet(new Cliente(
                    txtClienteRut.getText(), txtClienteNombre.getText(), txtClienteTelefono.getText()));
            Lote lote = crearLote(cliente);
            if (loteExistente == null) {
                loteDAO.save(lote);
            } else {
                lote.setId(loteExistente.getId());
                lote.setEstado(EstadoLote.fromEtiqueta(loteExistente.getEstado()));
                loteDAO.update(lote);
            }
            homeController.recargarDesdeFormulario();
            cerrar();
        } catch (DAOException | IllegalArgumentException e) {
            alerta(Alert.AlertType.ERROR, "No se pudo guardar", e.getMessage());
        }
    }

    private Lote crearLote(Cliente cliente) {
        String codigo = txtCodigo.getText();
        String nombre = txtNombreProducto.getText();
        int peso = Integer.parseInt(txtPeso.getText());
        int cacao = Integer.parseInt(txtCacao.getText());
        double precio = Double.parseDouble(txtPrecio.getText());
        if (LoteConAzucar.TIPO.equals(cmbTipo.getValue())) {
            return new LoteConAzucar(codigo, nombre, peso, cacao, precio, cliente,
                    Integer.parseInt(txtCantidadAzucar.getText()),
                    TipoAzucar.fromValor(cmbTipoAzucar.getValue()));
        }
        return new LoteSinAzucar(codigo, nombre, peso, cacao, precio, cliente,
                Edulcorante.fromValor(cmbEdulcorante.getValue()),
                Integer.parseInt(txtNivelDulzor.getText()));
    }

    private void actualizarCamposTipo() {
        boolean conAzucar = LoteConAzucar.TIPO.equals(cmbTipo.getValue());
        txtCantidadAzucar.setDisable(!conAzucar);
        cmbTipoAzucar.setDisable(!conAzucar);
        cmbEdulcorante.setDisable(conAzucar);
        txtNivelDulzor.setDisable(conAzucar);
    }

    @FXML private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    private void alerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo, mensaje, ButtonType.OK);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
