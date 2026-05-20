package org.example;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;


public class Main extends Application {

    private TableView<Empleado> tableView;

    // listaMaestra guarda todos los registros cargados de la BBDD
    private ObservableList<Empleado> listaMaestra = FXCollections.observableArrayList();

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Ejercicio 25 - Filtrar empleados");

        tableView = new TableView<>();

        // Definir columnas
        TableColumn<Empleado, Integer> idCol = new TableColumn<>("ID");
        TableColumn<Empleado, String> nombreCol = new TableColumn<>("Nombre");
        TableColumn<Empleado, Integer> salarioCol = new TableColumn<>("Salario");

        // Asignar las propiedades del modelo a las columnas
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        nombreCol.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        salarioCol.setCellValueFactory(new PropertyValueFactory<>("salario"));

        tableView.getColumns().addAll(idCol, nombreCol, salarioCol);

        // FilteredList envuelve la lista maestra; el TableView muestra esta vista filtrada
        FilteredList<Empleado> listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        tableView.setItems(listaFiltrada);

        // Campos de busqueda
        TextField buscarNombre  = new TextField();
        buscarNombre.setPromptText("Buscar por nombre...");

        TextField buscarSalario = new TextField();
        buscarSalario.setPromptText("Salario mínimo...");

        // Escuchar cambios en ambos campos y actualizar el predicado del filtro
        buscarNombre.textProperty().addListener((obs, anterior, nuevo) ->
                aplicarFiltro(listaFiltrada, buscarNombre.getText(), buscarSalario.getText()));

        buscarSalario.textProperty().addListener((obs, anterior, nuevo) ->
                aplicarFiltro(listaFiltrada, buscarNombre.getText(), buscarSalario.getText()));

        // Boton para cargar datos desde la BBDD
        Button btnCargar = new Button("Cargar datos");
        btnCargar.setOnAction(event -> cargarDatos());

        HBox barraBusqueda = new HBox(10,
                new Label("Nombre:"), buscarNombre,
                new Label("Salario mín:"), buscarSalario);

        VBox vbox = new VBox(10, btnCargar, barraBusqueda, tableView);
        vbox.setStyle("-fx-padding: 20;");
        Scene scene = new Scene(vbox, 520, 420);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void cargarDatos() {
        String url      = "jdbc:oracle:thin:@localhost:1521:xe";
        String user     = "RIBERA";
        String password = "ribera";

        listaMaestra.clear();

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            Statement stmt = conn.createStatement();
            ResultSet rs   = stmt.executeQuery("SELECT id, nombre, salario FROM EJEMPLOCONEXION");

            while (rs.next()) {
                int    id      = rs.getInt("id");
                String nombre  = rs.getString("nombre");
                int    salario = rs.getInt("salario");
                listaMaestra.add(new Empleado(id, nombre, salario));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Aplica filtro combinado: nombre contiene el texto Y salario >= minimo
    private void aplicarFiltro(FilteredList<Empleado> lista, String textNombre, String textSalario) {
        lista.setPredicate(emp -> {
            // Filtro por nombre (insensible a mayusculas)
            boolean coincideNombre = textNombre == null || textNombre.isBlank()
                    || emp.getNombre().toLowerCase().contains(textNombre.toLowerCase().trim());

            // Filtro por salario minimo
            boolean coincideSalario = true;
            if (textSalario != null && !textSalario.isBlank()) {
                try {
                    int minimo = Integer.parseInt(textSalario.trim());
                    coincideSalario = emp.getSalario() >= minimo;
                } catch (NumberFormatException e) {
                    coincideSalario = true; // si el valor no es numero, no filtrar
                }
            }
            return coincideNombre && coincideSalario;
        });
    }

    public static void main(String[] args) {
        launch(args);
    }

    public static class Empleado {
        private final int    id;
        private final String nombre;
        private final int    salario;

        public Empleado(int id, String nombre, int salario) {
            this.id      = id;
            this.nombre  = nombre;
            this.salario = salario;
        }

        public int    getId()      { return id; }
        public String getNombre()  { return nombre; }
        public int    getSalario() { return salario; }
    }
}