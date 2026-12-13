package cl.elprofecarreno.app.controller;

import cl.elprofecarreno.app.App;
import cl.elprofecarreno.app.controller.dto.*;
import cl.elprofecarreno.app.dao.*;
import cl.elprofecarreno.app.dao.entity.*;
import cl.elprofecarreno.app.dao.excepcion.DAOException;
import cl.elprofecarreno.app.util.ReglasNegocio;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class HomeController {

    private final LoteDAO loteDAO = new LoteDAOImpl();
    private final ObservableList<LoteDTO> lotes = FXCollections.observableArrayList();
    private FilteredList<LoteDTO> filtrados;

    @FXML private TextField txtBusqueda;
    @FXML private ComboBox<String> cmbFiltroTipo;

    @FXML private TableView<LoteDTO> tblLotes;
    @FXML private TableColumn<LoteDTO, String> colCodigo;
    @FXML private TableColumn<LoteDTO, String> colTipo;
    @FXML private TableColumn<LoteDTO, String> colProducto;
    @FXML private TableColumn<LoteDTO, String> colCliente;
    @FXML private TableColumn<LoteDTO, String> colEstado;
    @FXML private TableColumn<LoteDTO, String> colCosto;

    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    @FXML private Label lblDescuentoInfo;

    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnAvanzar;

    @FXML private void initialize() {
        // Columnas
        colCodigo  .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo    .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colProducto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreProducto()));
        colCliente .setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getClienteNombre() + " (" + c.getValue().getClienteRut() + ")"));
        colEstado  .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colCosto   .setCellValueFactory(c -> new SimpleStringProperty(
                String.format("$%,.0f", c.getValue().getCostoProduccion())));

        // I2: color de fila por estado
        tblLotes.setRowFactory(tv -> new TableRow<>() {
            @Override protected void updateItem(LoteDTO item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("row-en-preparacion","row-en-reposo","row-listo","row-vendido");
                if (!empty && item != null) {
                    switch (item.getEstado()) {
                        case "En preparacion"   -> getStyleClass().add("row-en-preparacion");
                        case "En reposo"        -> getStyleClass().add("row-en-reposo");
                        case "Listo para venta" -> getStyleClass().add("row-listo");
                        case "Vendido"          -> getStyleClass().add("row-vendido");
                    }
                }
            }
        });

        // RF3 + I3: búsqueda combinada con filtro por tipo
        filtrados = new FilteredList<>(lotes, p -> true);
        tblLotes.setItems(filtrados);

        cmbFiltroTipo.setItems(FXCollections.observableArrayList(
                "Todos", LoteConAzucar.TIPO, LoteSinAzucar.TIPO));
        cmbFiltroTipo.setValue("Todos");

        txtBusqueda.textProperty().addListener((o,a,b) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((o,a,b) -> aplicarFiltros());

        // Botones dependientes de selección + R1 (bloqueo en VENDIDO)
        var sel = tblLotes.getSelectionModel().selectedItemProperty();
        btnEditar.disableProperty().bind(sel.isNull().or(
                javafx.beans.binding.Bindings.createBooleanBinding(
                        () -> sel.get() != null && "Vendido".equals(sel.get().getEstado()), sel)));
        btnEliminar.disableProperty().bind(sel.isNull().or(
                javafx.beans.binding.Bindings.createBooleanBinding(
                        () -> sel.get() != null && "Vendido".equals(sel.get().getEstado()), sel)));
        btnAvanzar.disableProperty().bind(sel.isNull().or(
                javafx.beans.binding.Bindings.createBooleanBinding(
                        () -> sel.get() != null && "Vendido".equals(sel.get().getEstado()), sel)));

        recargar();
    }

    private void aplicarFiltros() {
        String q = txtBusqueda.getText() == null ? "" : txtBusqueda.getText().trim().toLowerCase();
        String tipo = cmbFiltroTipo.getValue();
        filtrados.setPredicate(l -> {
            if (tipo != null && !"Todos".equals(tipo) && !l.getTipo().equals(tipo)) return false;
            if (q.isEmpty()) return true;
            return l.getCodigo().toLowerCase().contains(q)
                || l.getClienteRut().toLowerCase().contains(q)
                || l.getClienteNombre().toLowerCase().contains(q);
        });
    }

    private void recargar() {
        try {
            List<Lote> todos = loteDAO.findAll();
            Map<Integer, Long> porCliente = todos.stream()
                    .collect(Collectors.groupingBy(l -> l.getCliente().getId(), Collectors.counting()));

            lotes.setAll(todos.stream().map(l -> toDTO(l, porCliente)).toList());
            actualizarIndicadores();
            aplicarFiltros();
        } catch (DAOException e) {
            alerta(Alert.AlertType.ERROR, "Base de datos", e.getMessage());
        }
    }

    private LoteDTO toDTO(Lote l, Map<Integer, Long> porCliente) {
        long cantCliente = porCliente.getOrDefault(l.getCliente().getId(), 0L);
        boolean descuento = cantCliente >= ReglasNegocio.LOTES_PARA_DESCUENTO;
        double costo = l.calcularCostoProduccion();
        if (descuento) costo *= (1 - ReglasNegocio.PORCENTAJE_DESCUENTO);

        LoteDTO base;
        if (l instanceof LoteConAzucar la) {
            base = LoteConAzucarDTO.builder()
                    .cantidadAzucarGramos(la.getCantidadAzucarGramos())
                    .tipoAzucar(la.getTipoAzucar().getValor())
                    .build();
        } else {
            LoteSinAzucar ls = (LoteSinAzucar) l;
            base = LoteSinAzucarDTO.builder()
                    .edulcorante(ls.getEdulcorante().getValor())
                    .nivelDulzor(ls.getNivelDulzor())
                    .build();
        }
        base.setId(l.getId());
        base.setCodigo(l.getCodigo());
        base.setTipo(l.getTipo());
        base.setNombreProducto(l.getNombreProducto());
        base.setPesoNetoGramos(l.getPesoNetoGramos());
        base.setPorcentajeCacao(l.getPorcentajeCacao());
        base.setPrecioBase(l.getPrecioBase());
        base.setEstado(l.getEstado().getEtiqueta());
        base.setClienteId(l.getCliente().getId());
        base.setClienteRut(l.getCliente().getRut());
        base.setClienteNombre(l.getCliente().getNombreCompleto());
        base.setClienteTelefono(l.getCliente().getTelefono());
        base.setCostoProduccion(costo);
        base.setDescuentoAplicado(descuento);
        return base;
    }

    private void actualizarIndicadores() {
        // I4: indicadores permanentes
        lblCantidad.setText("Lotes: " + lotes.size());
        double total = lotes.stream().mapToDouble(LoteDTO::getCostoProduccion).sum();
        lblTotal.setText(String.format("Total: $%,.0f", total));
        long conDesc = lotes.stream().filter(LoteDTO::isDescuentoAplicado).count();
        lblDescuentoInfo.setText(conDesc == 0 ? ""
                : "(Descuento 10% aplicado a " + conDesc + " lotes)");
    }

    @FXML private void abrirNuevo() {
        abrirFormulario(null);
    }

    @FXML private void abrirEditar() {
        LoteDTO sel = tblLotes.getSelectionModel().getSelectedItem();
        if (sel == null) { alerta(Alert.AlertType.WARNING, "Editar", "Seleccione un lote."); return; }
        abrirFormulario(sel);
    }

    private void abrirFormulario(LoteDTO lote) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/views/form-lote.fxml"));
            Parent root = loader.load();
            FormLoteController ctrl = loader.getController();
            ctrl.init(this, lote);

            Stage modal = new Stage();
            modal.initOwner(tblLotes.getScene().getWindow());
            modal.initModality(Modality.WINDOW_MODAL);
            modal.setTitle(lote == null ? "Nuevo lote" : "Editar lote " + lote.getCodigo());
            Scene sc = new Scene(root);
            sc.getStylesheets().add(App.class.getResource("/styles/styles.css").toExternalForm());
            modal.setScene(sc);
            modal.showAndWait();
        } catch (Exception e) {
            alerta(Alert.AlertType.ERROR, "Formulario", "No se pudo abrir: " + e.getMessage());
        }
    }

    @FXML private void eliminar() {
        LoteDTO sel = tblLotes.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        Alert c = new Alert(Alert.AlertType.CONFIRMATION,
                "Eliminar el lote \"" + sel.getCodigo() + " - " + sel.getNombreProducto() + "\"?",
                ButtonType.YES, ButtonType.NO);
        c.setTitle("Eliminar"); c.setHeaderText(null);
        if (c.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;
        try { loteDAO.delete(sel.getId()); recargar(); }
        catch (DAOException e) { alerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage()); }
    }

    /** R1: avanza solo al siguiente estado, no desde Vendido. */
    @FXML private void avanzarEstado() {
        LoteDTO sel = tblLotes.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        try {
            Lote lote = loteDAO.findById(sel.getId())
                    .orElseThrow(() -> new DAOException("Lote no encontrado."));
            EstadoLote sig = lote.getEstado().siguiente();
            if (sig == null) {
                alerta(Alert.AlertType.WARNING, "Estado", "El lote ya está en el estado final.");
                return;
            }
            lote.setEstado(sig);
            loteDAO.update(lote);
            recargar();
        } catch (DAOException | IllegalArgumentException e) {
            alerta(Alert.AlertType.ERROR, "Error", e.getMessage());
        }
    }

    /** Llamado por el formulario al guardar con éxito. */
    public void recargarDesdeFormulario() { recargar(); }

    private void alerta(Alert.AlertType t, String titulo, String msg) {
        Alert a = new Alert(t, msg, ButtonType.OK);
        a.setTitle(titulo); a.setHeaderText(null); a.showAndWait();
    }
}