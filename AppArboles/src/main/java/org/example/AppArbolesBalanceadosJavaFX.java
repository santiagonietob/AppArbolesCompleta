package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Queue;

public class AppArbolesBalanceadosJavaFX extends Application {

    private TipoArbol tipoActual = TipoArbol.BST;
    private ArbolEstudio arbol = new ArbolBST();

    private final ComboBox<TipoArbol> selectorTipo = new ComboBox<>();
    private final TextField datoInput = new TextField();
    private final TextArea salida = new TextArea();
    private final VBox pasosGraficosBox = new VBox(12);
    private final ScrollPane scrollPasos = new ScrollPane();
    private final ArbolPane vistaArbol = new ArbolPane();
    private final Label resumen = new Label();

    private final Deque<EstadoArbol> historialDeshacer = new ArrayDeque<>();
    private Button btnDeshacer;

    @Override
    public void start(Stage stage) {
        Label titulo = new Label("Árboles BST, AVL y Rojo-Negro");
        titulo.setFont(Font.font(24));
        titulo.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b;");

        selectorTipo.getItems().addAll(TipoArbol.values());
        selectorTipo.setValue(tipoActual);
        selectorTipo.setPrefWidth(190);
        selectorTipo.setOnAction(e -> cambiarTipo(selectorTipo.getValue()));

        datoInput.setPromptText("Ej: 10 o 10, 20, 30");
        datoInput.setPrefWidth(230);

        Button btnInsertar = crearBotonPrincipal("Insertar dato(s)");
        Button btnEliminar = crearBoton("Eliminar dato");
        Button btnExiste = crearBoton("Existe dato");
        Button btnNivel = crearBoton("Obtener nivel");

        btnInsertar.setOnAction(e -> insertarDesdeEntrada());

        btnEliminar.setOnAction(e -> ejecutarConDato("eliminar", valor -> {
            if (!arbol.existe(valor)) {
                mostrar("No se pudo eliminar: " + valor);
                return;
            }

            guardarEstadoParaDeshacer();

            boolean eliminado = arbol.eliminar(valor);
            mostrar(eliminado ? "Dato eliminado: " + valor + ". Puedes presionar Deshacer." : "No se pudo eliminar: " + valor);
            refrescarTodo();
        }));

        btnExiste.setOnAction(e -> ejecutarConDato("buscar", valor ->
                mostrar(arbol.existe(valor) ? "Sí existe el dato: " + valor : "No existe el dato: " + valor)
        ));

        btnNivel.setOnAction(e -> ejecutarConDato("nivel", valor -> {
            int nivel = arbol.obtenerNivel(valor);
            mostrar(nivel >= 0 ? "Nivel de " + valor + ": " + nivel : "El dato no existe en el árbol.");
        }));

        HBox filaTipo = new HBox(10, new Label("Tipo de árbol:"), selectorTipo);
        filaTipo.setAlignment(Pos.CENTER_LEFT);

        HBox entrada = new HBox(10, datoInput, btnInsertar, btnEliminar, btnExiste, btnNivel);
        entrada.setAlignment(Pos.CENTER_LEFT);

        Button btnVacio = crearBoton("estaVacio");
        Button btnInorden = crearBoton("Inorden");
        Button btnPreorden = crearBoton("Preorden");
        Button btnPostorden = crearBoton("Postorden");
        Button btnPeso = crearBoton("Peso");
        Button btnAltura = crearBoton("Altura");
        Button btnHojas = crearBoton("Hojas");
        Button btnMenor = crearBoton("Menor");
        Button btnMayor = crearBoton("Mayor");
        Button btnAmplitud = crearBoton("Amplitud");
        Button btnDemo = crearBoton("Cargar demo");
        btnDeshacer = crearBoton("Deshacer");
        btnDeshacer.setDisable(true);
        Button btnBorrar = crearBotonPeligro("Borrar árbol");

        btnVacio.setOnAction(e -> mostrar(arbol.estaVacio() ? "El árbol está vacío." : "El árbol NO está vacío."));
        btnInorden.setOnAction(e -> mostrar("Inorden: " + arbol.inorden()));
        btnPreorden.setOnAction(e -> mostrar("Preorden: " + arbol.preorden()));
        btnPostorden.setOnAction(e -> mostrar("Postorden: " + arbol.postorden()));
        btnPeso.setOnAction(e -> mostrar("Peso del árbol: " + arbol.obtenerPeso()));
        btnAltura.setOnAction(e -> mostrar("Altura del árbol: " + arbol.obtenerAltura()));
        btnHojas.setOnAction(e -> mostrar("Cantidad de hojas: " + arbol.contarHojas()));
        btnMenor.setOnAction(e -> mostrar(arbol.estaVacio() ? "El árbol está vacío." : "Menor dato: " + arbol.obtenerMenor()));
        btnMayor.setOnAction(e -> mostrar(arbol.estaVacio() ? "El árbol está vacío." : "Mayor dato: " + arbol.obtenerMayor()));
        btnAmplitud.setOnAction(e -> mostrar("Recorrido por amplitud: " + arbol.imprimirAmplitud()));
        btnDemo.setOnAction(e -> cargarDemo());
        btnDeshacer.setOnAction(e -> deshacerUltimaAccion());
        btnBorrar.setOnAction(e -> {
            if (arbol.estaVacio()) {
                mostrar("El árbol ya está vacío.");
                return;
            }

            guardarEstadoParaDeshacer();

            arbol.borrarArbol();
            mostrar("Árbol borrado correctamente. Puedes presionar Deshacer.");
            refrescarTodo();
        });

        FlowPane operaciones = new FlowPane(10, 10,
                btnVacio, btnInorden, btnPreorden, btnPostorden, btnPeso, btnAltura,
                btnHojas, btnMenor, btnMayor, btnAmplitud, btnDemo, btnDeshacer, btnBorrar
        );
        operaciones.setPadding(new Insets(5));

        salida.setEditable(false);
        salida.setWrapText(true);
        salida.setPrefRowCount(9);
        salida.setStyle(areaStyle());

        pasosGraficosBox.setPadding(new Insets(10));
        pasosGraficosBox.setStyle("-fx-background-color: #f8fafc;");

        scrollPasos.setContent(pasosGraficosBox);
        scrollPasos.setFitToWidth(true);
        scrollPasos.setPrefHeight(440);
        scrollPasos.setStyle("-fx-background: #f8fafc; -fx-border-color: #cbd5e1; -fx-border-radius: 8;");

        TabPane tabs = new TabPane();
        Tab tabSalida = new Tab("Salida", salida);
        Tab tabPasos = new Tab("Pasos gráficos", scrollPasos);
        tabSalida.setClosable(false);
        tabPasos.setClosable(false);
        tabs.getTabs().addAll(tabSalida, tabPasos);

        Label ayuda = new Label("AVL: cada nodo muestra altura y FE. Rojo-Negro: los nodos rojos aparecen en rojo. En la pestaña Pasos gráficos verás mini árboles: inserción, error detectado y árbol corregido.");
        ayuda.setWrapText(true);
        ayuda.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px;");

        VBox panelIzquierdo = new VBox(12, titulo, filaTipo, entrada, operaciones, new Separator(), ayuda, tabs);
        panelIzquierdo.setPadding(new Insets(16));
        panelIzquierdo.setPrefWidth(690);
        panelIzquierdo.setStyle("-fx-background-color: #ffffff;");

        Label labelVista = new Label("Vista gráfica del árbol");
        labelVista.setFont(Font.font(17));
        labelVista.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");

        resumen.setWrapText(true);
        resumen.setStyle("-fx-text-fill: #475569; -fx-font-size: 13px;");

        vistaArbol.setPrefSize(700, 560);
        refrescarTodo();

        VBox panelDerecho = new VBox(10, labelVista, resumen, vistaArbol);
        panelDerecho.setPadding(new Insets(16));
        panelDerecho.setPrefWidth(720);
        panelDerecho.setStyle("-fx-background-color: #f1f5f9;");

        BorderPane root = new BorderPane();
        root.setLeft(panelIzquierdo);
        root.setCenter(panelDerecho);

        Scene scene = new Scene(root, 1410, 720);
        stage.setTitle("Estudio de árboles BST, AVL y Rojo-Negro - JavaFX");
        stage.setScene(scene);
        stage.show();
    }

    private static NodoVista clonarNodoVista(NodoVista nodo) {
        if (nodo == null) {
            return null;
        }

        NodoVista copia = new NodoVista(nodo.dato, nodo.rojo, nodo.extra);
        copia.izquierdo = clonarNodoVista(nodo.izquierdo);
        copia.derecho = clonarNodoVista(nodo.derecho);
        return copia;
    }

    private String areaStyle() {
        return """
                -fx-control-inner-background: #f8fafc;
                -fx-font-size: 13px;
                -fx-border-color: #cbd5e1;
                -fx-border-radius: 8;
                """;
    }

    private void cambiarTipo(TipoArbol nuevoTipo) {
        if (nuevoTipo == null || nuevoTipo == tipoActual) {
            return;
        }

        guardarEstadoParaDeshacer();

        tipoActual = nuevoTipo;
        arbol = crearArbol(tipoActual);
        salida.clear();
        mostrar("Cambiaste a: " + tipoActual);
        mostrar("Se creó un árbol nuevo para estudiar desde cero. Puedes presionar Deshacer.");
        refrescarTodo();
    }

    private ArbolEstudio crearArbol(TipoArbol tipo) {
        return switch (tipo) {
            case BST -> new ArbolBST();
            case AVL -> new ArbolAVL();
            case ROJO_NEGRO -> new ArbolRojoNegro();
        };
    }

    private void insertarDesdeEntrada() {
        String texto = datoInput.getText().trim();
        if (texto.isEmpty()) {
            mostrar("Error: ingrese uno o varios enteros. Ejemplo: 10, 20, 30");
            return;
        }

        String[] partes = texto.split("[\\s,;]+");
        List<Integer> valoresValidos = new ArrayList<>();

        for (String parte : partes) {
            if (parte.isBlank()) {
                continue;
            }
            try {
                valoresValidos.add(Integer.parseInt(parte.trim()));
            } catch (NumberFormatException ex) {
                mostrar("Se ignoró un valor no válido: " + parte);
            }
        }

        boolean cambioRealizado = false;
        boolean estadoGuardado = false;

        for (int valor : valoresValidos) {
            if (arbol.existe(valor)) {
                mostrar("El dato ya existe: " + valor);
                continue;
            }

            if (!estadoGuardado) {
                guardarEstadoParaDeshacer();
                estadoGuardado = true;
            }

            boolean agregado = arbol.insertar(valor);
            if (agregado) {
                cambioRealizado = true;
                mostrar("Insertado: " + valor);
            } else {
                mostrar("El dato ya existe: " + valor);
            }
        }

        datoInput.clear();

        if (cambioRealizado) {
            mostrar("Puedes presionar Deshacer para revertir la inserción.");
            refrescarTodo();
        } else {
            actualizarBotonDeshacer();
        }
    }

    private void cargarDemo() {
        guardarEstadoParaDeshacer();

        arbol.borrarArbol();
        int[] datos;
        switch (tipoActual) {
            case BST -> datos = new int[]{50, 30, 70, 20, 40, 60, 80};
            case AVL -> datos = new int[]{30, 10, 20, 40, 50, 25};
            case ROJO_NEGRO -> datos = new int[]{10, 5, 15, 1, 6, 7, 8};
            default -> datos = new int[0];
        }
        mostrar("Demo cargada para " + tipoActual + ":");
        for (int dato : datos) {
            arbol.insertar(dato);
            mostrar("  + " + dato);
        }
        refrescarTodo();
    }

    private void ejecutarConDato(String accion, AccionEntero accionEntero) {
        try {
            int valor = Integer.parseInt(datoInput.getText().trim());
            accionEntero.ejecutar(valor);
            datoInput.clear();
        } catch (NumberFormatException ex) {
            mostrar("Error: ingrese un número entero válido para " + accion + ".");
        }
    }

    private void mostrar(String texto) {
        salida.appendText(texto + "\n");
    }

    private void guardarEstadoParaDeshacer() {
        historialDeshacer.push(new EstadoArbol(tipoActual, arbol.copiarArbol()));
        actualizarBotonDeshacer();
    }

    private void deshacerUltimaAccion() {
        if (historialDeshacer.isEmpty()) {
            mostrar("No hay acciones para deshacer.");
            actualizarBotonDeshacer();
            return;
        }

        EstadoArbol estadoAnterior = historialDeshacer.pop();

        tipoActual = estadoAnterior.tipo;
        arbol = estadoAnterior.arbol;

        selectorTipo.setOnAction(null);
        selectorTipo.setValue(tipoActual);
        selectorTipo.setOnAction(e -> cambiarTipo(selectorTipo.getValue()));

        mostrar("Se deshizo la última acción.");
        refrescarTodo();
        actualizarBotonDeshacer();
    }

    private void actualizarBotonDeshacer() {
        if (btnDeshacer != null) {
            btnDeshacer.setDisable(historialDeshacer.isEmpty());
        }
    }

    private void refrescarTodo() {
        vistaArbol.mostrarArbol(arbol.obtenerRaizVista());
        actualizarPasosGraficos();
        resumen.setText("Tipo: " + tipoActual
                + " | Peso: " + arbol.obtenerPeso()
                + " | Altura: " + arbol.obtenerAltura()
                + " | Hojas: " + arbol.contarHojas()
                + " | Inorden: " + arbol.inorden());
    }

    private void actualizarPasosGraficos() {
        pasosGraficosBox.getChildren().clear();

        List<Paso> listaPasos = arbol.obtenerPasos();
        if (listaPasos.isEmpty()) {
            Label vacio = new Label("Todavía no hay pasos. Inserta un dato para comenzar.");
            vacio.setStyle("-fx-text-fill: #64748b; -fx-font-size: 13px; -fx-font-weight: bold;");
            pasosGraficosBox.getChildren().add(vacio);
            return;
        }

        for (int i = 0; i < listaPasos.size(); i++) {
            PasoVisualCard card = new PasoVisualCard(i + 1, listaPasos.get(i));
            card.setMaxWidth(Double.MAX_VALUE);
            pasosGraficosBox.getChildren().add(card);
        }
    }

    private Button crearBoton(String texto) {
        Button boton = new Button(texto);
        boton.setStyle("""
                -fx-background-color: #e2e8f0;
                -fx-text-fill: #0f172a;
                -fx-font-weight: bold;
                -fx-background-radius: 8;
                -fx-border-radius: 8;
                -fx-cursor: hand;
                """);
        return boton;
    }

    private Button crearBotonPrincipal(String texto) {
        Button boton = crearBoton(texto);
        boton.setStyle("""
                -fx-background-color: #2563eb;
                -fx-text-fill: white;
                -fx-font-weight: bold;
                -fx-background-radius: 8;
                -fx-border-radius: 8;
                -fx-cursor: hand;
                """);
        return boton;
    }

    private Button crearBotonPeligro(String texto) {
        Button boton = crearBoton(texto);
        boton.setStyle("""
                -fx-background-color: #dc2626;
                -fx-text-fill: white;
                -fx-font-weight: bold;
                -fx-background-radius: 8;
                -fx-border-radius: 8;
                -fx-cursor: hand;
                """);
        return boton;
    }

    static class EstadoArbol {
        final TipoArbol tipo;
        final ArbolEstudio arbol;

        EstadoArbol(TipoArbol tipo, ArbolEstudio arbol) {
            this.tipo = tipo;
            this.arbol = arbol;
        }
    }

    @FunctionalInterface
    private interface AccionEntero {
        void ejecutar(int valor);
    }

    enum TipoArbol {
        BST("Binario de búsqueda"),
        AVL("AVL"),
        ROJO_NEGRO("Rojo-Negro");

        private final String etiqueta;

        TipoArbol(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    interface ArbolEstudio {
        boolean insertar(int dato);
        boolean eliminar(int dato);
        boolean existe(int dato);
        boolean estaVacio();
        int obtenerPeso();
        int obtenerAltura();
        int obtenerNivel(int dato);
        int contarHojas();
        int obtenerMenor();
        int obtenerMayor();
        List<Integer> inorden();
        List<Integer> preorden();
        List<Integer> postorden();
        List<Integer> imprimirAmplitud();
        void borrarArbol();
        NodoVista obtenerRaizVista();
        String obtenerPasosTexto();
        List<Paso> obtenerPasos();
        ArbolEstudio copiarArbol();
    }

    static class Paso {
        final String titulo;
        final String detalle;
        final NodoVista estadoArbol;

        Paso(String titulo, String detalle, NodoVista estadoArbol) {
            this.titulo = titulo;
            this.detalle = detalle;
            this.estadoArbol = estadoArbol;
        }
    }

    static class NodoVista {
        int dato;
        NodoVista izquierdo;
        NodoVista derecho;
        boolean rojo;
        String extra;
        double posXTemporal;
        double posYTemporal;

        NodoVista(int dato, boolean rojo, String extra) {
            this.dato = dato;
            this.rojo = rojo;
            this.extra = extra;
        }
    }

    static abstract class ArbolBase implements ArbolEstudio {
        protected final List<Paso> pasos = new ArrayList<>();

        protected void registrar(String titulo, String detalle) {
            pasos.add(new Paso(titulo, detalle, clonarNodoVista(obtenerRaizVista())));
        }

        @Override
        public String obtenerPasosTexto() {
            if (pasos.isEmpty()) {
                return "Todavía no hay pasos. Inserta un dato para comenzar.";
            }

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < pasos.size(); i++) {
                Paso paso = pasos.get(i);
                sb.append("PASO ").append(i + 1).append("\n");
                sb.append("• ").append(paso.titulo).append("\n");
                sb.append(paso.detalle).append("\n");
                sb.append(UtilArbol.snapshot(paso.estadoArbol)).append("\n");

            }
            return sb.toString();
        }

        @Override
        public List<Paso> obtenerPasos() {
            return pasos;
        }

        protected int alturaVista(NodoVista nodo) {
            if (nodo == null) {
                return 0;
            }
            return 1 + Math.max(alturaVista(nodo.izquierdo), alturaVista(nodo.derecho));
        }

        protected int pesoVista(NodoVista nodo) {
            if (nodo == null) {
                return 0;
            }
            return 1 + pesoVista(nodo.izquierdo) + pesoVista(nodo.derecho);
        }

        protected int hojasVista(NodoVista nodo) {
            if (nodo == null) {
                return 0;
            }
            if (nodo.izquierdo == null && nodo.derecho == null) {
                return 1;
            }
            return hojasVista(nodo.izquierdo) + hojasVista(nodo.derecho);
        }

        protected int nivelVista(NodoVista nodo, int dato, int nivelActual) {
            if (nodo == null) {
                return -1;
            }
            if (nodo.dato == dato) {
                return nivelActual;
            }
            return dato < nodo.dato
                    ? nivelVista(nodo.izquierdo, dato, nivelActual + 1)
                    : nivelVista(nodo.derecho, dato, nivelActual + 1);
        }

        protected void inordenVista(NodoVista nodo, List<Integer> resultado) {
            if (nodo != null) {
                inordenVista(nodo.izquierdo, resultado);
                resultado.add(nodo.dato);
                inordenVista(nodo.derecho, resultado);
            }
        }

        protected void preordenVista(NodoVista nodo, List<Integer> resultado) {
            if (nodo != null) {
                resultado.add(nodo.dato);
                preordenVista(nodo.izquierdo, resultado);
                preordenVista(nodo.derecho, resultado);
            }
        }

        protected void postordenVista(NodoVista nodo, List<Integer> resultado) {
            if (nodo != null) {
                postordenVista(nodo.izquierdo, resultado);
                postordenVista(nodo.derecho, resultado);
                resultado.add(nodo.dato);
            }
        }

        @Override
        public boolean estaVacio() {
            return obtenerRaizVista() == null;
        }

        @Override
        public int obtenerPeso() {
            return pesoVista(obtenerRaizVista());
        }

        @Override
        public int obtenerAltura() {
            return alturaVista(obtenerRaizVista());
        }

        @Override
        public int obtenerNivel(int dato) {
            return nivelVista(obtenerRaizVista(), dato, 0);
        }

        @Override
        public int contarHojas() {
            return hojasVista(obtenerRaizVista());
        }

        @Override
        public int obtenerMenor() {
            NodoVista actual = obtenerRaizVista();
            if (actual == null) {
                throw new NoSuchElementException("El árbol está vacío.");
            }
            while (actual.izquierdo != null) {
                actual = actual.izquierdo;
            }
            return actual.dato;
        }

        @Override
        public int obtenerMayor() {
            NodoVista actual = obtenerRaizVista();
            if (actual == null) {
                throw new NoSuchElementException("El árbol está vacío.");
            }
            while (actual.derecho != null) {
                actual = actual.derecho;
            }
            return actual.dato;
        }

        @Override
        public List<Integer> inorden() {
            List<Integer> resultado = new ArrayList<>();
            inordenVista(obtenerRaizVista(), resultado);
            return resultado;
        }

        @Override
        public List<Integer> preorden() {
            List<Integer> resultado = new ArrayList<>();
            preordenVista(obtenerRaizVista(), resultado);
            return resultado;
        }

        @Override
        public List<Integer> postorden() {
            List<Integer> resultado = new ArrayList<>();
            postordenVista(obtenerRaizVista(), resultado);
            return resultado;
        }

        @Override
        public List<Integer> imprimirAmplitud() {
            List<Integer> resultado = new ArrayList<>();
            NodoVista raiz = obtenerRaizVista();
            if (raiz == null) {
                return resultado;
            }
            Queue<NodoVista> cola = new LinkedList<>();
            cola.add(raiz);
            while (!cola.isEmpty()) {
                NodoVista actual = cola.poll();
                resultado.add(actual.dato);
                if (actual.izquierdo != null) {
                    cola.add(actual.izquierdo);
                }
                if (actual.derecho != null) {
                    cola.add(actual.derecho);
                }
            }
            return resultado;
        }
    }

    static class ArbolBST extends ArbolBase {
        private NodoBST raiz;

        @Override
        public boolean insertar(int dato) {
            registrar("Inicio de inserción BST", "Se intenta insertar " + dato + ".");
            if (raiz == null) {
                raiz = new NodoBST(dato);
                registrar("Nodo raíz creado", dato + " queda como raíz del árbol.");
                return true;
            }

            NodoBST actual = raiz;
            NodoBST padre = null;
            while (actual != null) {
                padre = actual;
                if (dato == actual.dato) {
                    registrar("Duplicado detectado", dato + " ya existe; no se inserta otra vez.");
                    return false;
                }
                if (dato < actual.dato) {
                    registrar("Comparación", dato + " < " + actual.dato + ": se avanza a la izquierda.");
                    actual = actual.izquierdo;
                } else {
                    registrar("Comparación", dato + " > " + actual.dato + ": se avanza a la derecha.");
                    actual = actual.derecho;
                }
            }

            if (dato < padre.dato) {
                padre.izquierdo = new NodoBST(dato);
                registrar("Inserción realizada", dato + " se inserta como hijo izquierdo de " + padre.dato + ".");
            } else {
                padre.derecho = new NodoBST(dato);
                registrar("Inserción realizada", dato + " se inserta como hijo derecho de " + padre.dato + ".");
            }
            registrar("BST terminado", "Un BST no se balancea automáticamente; solo mantiene izquierda < raíz < derecha.");
            return true;
        }

        @Override
        public boolean eliminar(int dato) {
            if (!existe(dato)) {
                registrar("Eliminación BST", dato + " no existe en el árbol.");
                return false;
            }
            raiz = eliminarRec(raiz, dato);
            registrar("Eliminación BST", "Se eliminó " + dato + ".");
            return true;
        }

        private NodoBST eliminarRec(NodoBST actual, int dato) {
            if (actual == null) {
                return null;
            }
            if (dato < actual.dato) {
                actual.izquierdo = eliminarRec(actual.izquierdo, dato);
            } else if (dato > actual.dato) {
                actual.derecho = eliminarRec(actual.derecho, dato);
            } else {
                if (actual.izquierdo == null) {
                    return actual.derecho;
                }
                if (actual.derecho == null) {
                    return actual.izquierdo;
                }
                NodoBST sucesor = menorDesde(actual.derecho);
                actual.dato = sucesor.dato;
                actual.derecho = eliminarRec(actual.derecho, sucesor.dato);
            }
            return actual;
        }

        private NodoBST menorDesde(NodoBST nodo) {
            NodoBST actual = nodo;
            while (actual.izquierdo != null) {
                actual = actual.izquierdo;
            }
            return actual;
        }

        @Override
        public boolean existe(int dato) {
            return buscar(raiz, dato) != null;
        }

        private NodoBST buscar(NodoBST actual, int dato) {
            if (actual == null || actual.dato == dato) {
                return actual;
            }
            return dato < actual.dato ? buscar(actual.izquierdo, dato) : buscar(actual.derecho, dato);
        }

        @Override
        public void borrarArbol() {
            raiz = null;
            pasos.clear();
        }

        @Override
        public NodoVista obtenerRaizVista() {
            return copiar(raiz);
        }

        private NodoVista copiar(NodoBST nodo) {
            if (nodo == null) {
                return null;
            }
            NodoVista vista = new NodoVista(nodo.dato, false, "BST");
            vista.izquierdo = copiar(nodo.izquierdo);
            vista.derecho = copiar(nodo.derecho);
            return vista;
        }

        @Override
        public ArbolEstudio copiarArbol() {
            ArbolBST copia = new ArbolBST();
            copia.raiz = copiarNodo(raiz);
            for (Paso paso : pasos) {
                copia.pasos.add(new Paso(paso.titulo, paso.detalle, clonarNodoVista(paso.estadoArbol)));
            }
            return copia;
        }

        private NodoBST copiarNodo(NodoBST nodo) {
            if (nodo == null) {
                return null;
            }

            NodoBST copia = new NodoBST(nodo.dato);
            copia.izquierdo = copiarNodo(nodo.izquierdo);
            copia.derecho = copiarNodo(nodo.derecho);
            return copia;
        }

        static class NodoBST {
            int dato;
            NodoBST izquierdo;
            NodoBST derecho;

            NodoBST(int dato) {
                this.dato = dato;
            }
        }
    }

    static class ArbolAVL extends ArbolBase {
        private NodoAVL raiz;

        @Override
        public boolean insertar(int dato) {
            registrar("Inicio de inserción AVL", "Se intenta insertar " + dato + ".");
            if (raiz == null) {
                raiz = new NodoAVL(dato);
                registrar("Nodo raíz creado", dato + " queda como raíz. Altura = 1, FE = 0.");
                return true;
            }

            NodoAVL actual = raiz;
            NodoAVL padre = null;
            while (actual != null) {
                padre = actual;
                if (dato == actual.dato) {
                    registrar("Duplicado detectado", dato + " ya existe; no se inserta otra vez.");
                    return false;
                }
                if (dato < actual.dato) {
                    registrar("Comparación", dato + " < " + actual.dato + ": se baja por la izquierda.");
                    actual = actual.izquierdo;
                } else {
                    registrar("Comparación", dato + " > " + actual.dato + ": se baja por la derecha.");
                    actual = actual.derecho;
                }
            }

            NodoAVL nuevo = new NodoAVL(dato);
            nuevo.padre = padre;
            if (dato < padre.dato) {
                padre.izquierdo = nuevo;
                registrar("Inserción como hoja", dato + " se inserta a la izquierda de " + padre.dato + ".");
            } else {
                padre.derecho = nuevo;
                registrar("Inserción como hoja", dato + " se inserta a la derecha de " + padre.dato + ".");
            }

            rebalancearDesde(padre, dato);
            registrar("AVL terminado", "La inserción de " + dato + " finalizó. Todos los nodos quedan con FE entre -1 y 1.");
            return true;
        }

        private void rebalancearDesde(NodoAVL actual, int datoInsertado) {
            while (actual != null) {
                actualizarAltura(actual);
                int fe = factorEquilibrio(actual);

                registrar("Revisión AVL",
                        "Nodo " + actual.dato
                                + ": altura = " + actual.altura
                                + ", FE = altura(der) - altura(izq) = " + fe + ".");

                // Con FE = derecha - izquierda:
                // FE < -1 significa cargado a la izquierda.
                if (fe < -1) {
                    registrar("Desnivel AVL detectado",
                            "Nodo " + actual.dato + " está cargado a la izquierda (FE = " + fe + ").");

                    if (factorEquilibrio(actual.izquierdo) <= 0) {
                        registrar("Caso LL",
                                "El subárbol izquierdo también está cargado a la izquierda o balanceado. "
                                        + "Se aplica rotación simple a la derecha sobre " + actual.dato + ".");

                        NodoAVL nuevoSubArbol = rotarDerecha(actual);
                        registrar("Después de rotación derecha",
                                "Nueva raíz del subárbol: " + nuevoSubArbol.dato + ".");
                        actual = nuevoSubArbol.padre;
                    } else {
                        registrar("Caso LR",
                                "El subárbol izquierdo está cargado a la derecha. "
                                        + "Primero rotación izquierda sobre " + actual.izquierdo.dato + ".");

                        rotarIzquierda(actual.izquierdo);
                        registrar("Después de primera rotación LR",
                                "Ahora se prepara la rotación derecha sobre " + actual.dato + ".");

                        NodoAVL nuevoSubArbol = rotarDerecha(actual);
                        registrar("Después de segunda rotación LR",
                                "Nueva raíz del subárbol: " + nuevoSubArbol.dato + ".");
                        actual = nuevoSubArbol.padre;
                    }

                // FE > 1 significa cargado a la derecha.
                } else if (fe > 1) {
                    registrar("Desnivel AVL detectado",
                            "Nodo " + actual.dato + " está cargado a la derecha (FE = " + fe + ").");

                    if (factorEquilibrio(actual.derecho) >= 0) {
                        registrar("Caso RR",
                                "El subárbol derecho también está cargado a la derecha o balanceado. "
                                        + "Se aplica rotación simple a la izquierda sobre " + actual.dato + ".");

                        NodoAVL nuevoSubArbol = rotarIzquierda(actual);
                        registrar("Después de rotación izquierda",
                                "Nueva raíz del subárbol: " + nuevoSubArbol.dato + ".");
                        actual = nuevoSubArbol.padre;
                    } else {
                        registrar("Caso RL",
                                "El subárbol derecho está cargado a la izquierda. "
                                        + "Primero rotación derecha sobre " + actual.derecho.dato + ".");

                        rotarDerecha(actual.derecho);
                        registrar("Después de primera rotación RL",
                                "Ahora se prepara la rotación izquierda sobre " + actual.dato + ".");

                        NodoAVL nuevoSubArbol = rotarIzquierda(actual);
                        registrar("Después de segunda rotación RL",
                                "Nueva raíz del subárbol: " + nuevoSubArbol.dato + ".");
                        actual = nuevoSubArbol.padre;
                    }
                } else {
                    actual = actual.padre;
                }
            }
        }

        private NodoAVL rotarDerecha(NodoAVL y) {
            NodoAVL x = y.izquierdo;
            NodoAVL t2 = x.derecho;
            NodoAVL padreAnterior = y.padre;

            x.derecho = y;
            y.padre = x;
            y.izquierdo = t2;
            if (t2 != null) {
                t2.padre = y;
            }

            x.padre = padreAnterior;
            if (padreAnterior == null) {
                raiz = x;
            } else if (padreAnterior.izquierdo == y) {
                padreAnterior.izquierdo = x;
            } else {
                padreAnterior.derecho = x;
            }

            actualizarAltura(y);
            actualizarAltura(x);
            return x;
        }

        private NodoAVL rotarIzquierda(NodoAVL x) {
            NodoAVL y = x.derecho;
            NodoAVL t2 = y.izquierdo;
            NodoAVL padreAnterior = x.padre;

            y.izquierdo = x;
            x.padre = y;
            x.derecho = t2;
            if (t2 != null) {
                t2.padre = x;
            }

            y.padre = padreAnterior;
            if (padreAnterior == null) {
                raiz = y;
            } else if (padreAnterior.izquierdo == x) {
                padreAnterior.izquierdo = y;
            } else {
                padreAnterior.derecho = y;
            }

            actualizarAltura(x);
            actualizarAltura(y);
            return y;
        }

        @Override
        public boolean eliminar(int dato) {
            NodoAVL nodo = buscar(raiz, dato);
            if (nodo == null) {
                registrar("Eliminación AVL", dato + " no existe en el árbol.");
                return false;
            }
            NodoAVL desde = eliminarNodo(nodo);
            registrar("Eliminación AVL", "Se eliminó " + dato + ". Se revisa el balance desde el ancestro afectado.");
            rebalancearEliminacion(desde);
            return true;
        }

        private NodoAVL eliminarNodo(NodoAVL nodo) {
            if (nodo.izquierdo != null && nodo.derecho != null) {
                NodoAVL sucesor = menorDesde(nodo.derecho);
                nodo.dato = sucesor.dato;
                return eliminarNodo(sucesor);
            }

            NodoAVL hijo = nodo.izquierdo != null ? nodo.izquierdo : nodo.derecho;
            NodoAVL padre = nodo.padre;
            if (hijo != null) {
                hijo.padre = padre;
            }
            if (padre == null) {
                raiz = hijo;
            } else if (padre.izquierdo == nodo) {
                padre.izquierdo = hijo;
            } else {
                padre.derecho = hijo;
            }
            return padre;
        }

        private void rebalancearEliminacion(NodoAVL actual) {
            while (actual != null) {
                actualizarAltura(actual);
                int fe = factorEquilibrio(actual);

                registrar("Revisión por eliminación AVL",
                        "Nodo " + actual.dato
                                + ": altura = " + actual.altura
                                + ", FE = altura(der) - altura(izq) = " + fe + ".");

                // Con FE = derecha - izquierda:
                // FE < -1 significa cargado a la izquierda.
                if (fe < -1) {
                    if (factorEquilibrio(actual.izquierdo) <= 0) {
                        registrar("Eliminación AVL - Caso LL",
                                "El nodo " + actual.dato + " quedó cargado a la izquierda. "
                                        + "Se aplica rotación simple a la derecha.");

                        NodoAVL nuevo = rotarDerecha(actual);
                        registrar("Rotación derecha por eliminación",
                                "Nueva raíz del subárbol: " + nuevo.dato + ".");
                        actual = nuevo.padre;
                    } else {
                        registrar("Eliminación AVL - Caso LR",
                                "El nodo " + actual.dato + " quedó cargado a la izquierda, "
                                        + "pero su hijo izquierdo está cargado a la derecha. Se aplica rotación LR.");

                        rotarIzquierda(actual.izquierdo);
                        NodoAVL nuevo = rotarDerecha(actual);
                        registrar("Rotación LR por eliminación",
                                "Nueva raíz del subárbol: " + nuevo.dato + ".");
                        actual = nuevo.padre;
                    }

                // FE > 1 significa cargado a la derecha.
                } else if (fe > 1) {
                    if (factorEquilibrio(actual.derecho) >= 0) {
                        registrar("Eliminación AVL - Caso RR",
                                "El nodo " + actual.dato + " quedó cargado a la derecha. "
                                        + "Se aplica rotación simple a la izquierda.");

                        NodoAVL nuevo = rotarIzquierda(actual);
                        registrar("Rotación izquierda por eliminación",
                                "Nueva raíz del subárbol: " + nuevo.dato + ".");
                        actual = nuevo.padre;
                    } else {
                        registrar("Eliminación AVL - Caso RL",
                                "El nodo " + actual.dato + " quedó cargado a la derecha, "
                                        + "pero su hijo derecho está cargado a la izquierda. Se aplica rotación RL.");

                        rotarDerecha(actual.derecho);
                        NodoAVL nuevo = rotarIzquierda(actual);
                        registrar("Rotación RL por eliminación",
                                "Nueva raíz del subárbol: " + nuevo.dato + ".");
                        actual = nuevo.padre;
                    }
                } else {
                    actual = actual.padre;
                }
            }
        }

        private NodoAVL menorDesde(NodoAVL nodo) {
            NodoAVL actual = nodo;
            while (actual.izquierdo != null) {
                actual = actual.izquierdo;
            }
            return actual;
        }

        private int altura(NodoAVL nodo) {
            return nodo == null ? 0 : nodo.altura;
        }

        private void actualizarAltura(NodoAVL nodo) {
            if (nodo != null) {
                nodo.altura = 1 + Math.max(altura(nodo.izquierdo), altura(nodo.derecho));
            }
        }

        private int factorEquilibrio(NodoAVL nodo) {
            return nodo == null ? 0 : altura(nodo.derecho) - altura(nodo.izquierdo);
        }

        @Override
        public boolean existe(int dato) {
            return buscar(raiz, dato) != null;
        }

        private NodoAVL buscar(NodoAVL actual, int dato) {
            if (actual == null || actual.dato == dato) {
                return actual;
            }
            return dato < actual.dato ? buscar(actual.izquierdo, dato) : buscar(actual.derecho, dato);
        }

        @Override
        public void borrarArbol() {
            raiz = null;
            pasos.clear();
        }

        @Override
        public NodoVista obtenerRaizVista() {
            return copiar(raiz);
        }

        private NodoVista copiar(NodoAVL nodo) {
            if (nodo == null) {
                return null;
            }
            NodoVista vista = new NodoVista(nodo.dato, false, "h=" + nodo.altura + " FE=" + factorEquilibrio(nodo));
            vista.izquierdo = copiar(nodo.izquierdo);
            vista.derecho = copiar(nodo.derecho);
            return vista;
        }

        @Override
        public ArbolEstudio copiarArbol() {
            ArbolAVL copia = new ArbolAVL();
            copia.raiz = copiarNodo(raiz, null);
            for (Paso paso : pasos) {
                copia.pasos.add(new Paso(paso.titulo, paso.detalle, clonarNodoVista(paso.estadoArbol)));
            }
            return copia;
        }

        private NodoAVL copiarNodo(NodoAVL nodo, NodoAVL padre) {
            if (nodo == null) {
                return null;
            }

            NodoAVL copia = new NodoAVL(nodo.dato);
            copia.altura = nodo.altura;
            copia.padre = padre;
            copia.izquierdo = copiarNodo(nodo.izquierdo, copia);
            copia.derecho = copiarNodo(nodo.derecho, copia);
            return copia;
        }

        static class NodoAVL {
            int dato;
            int altura = 1;
            NodoAVL izquierdo;
            NodoAVL derecho;
            NodoAVL padre;

            NodoAVL(int dato) {
                this.dato = dato;
            }
        }
    }

    static class ArbolRojoNegro extends ArbolBase {
        private NodoRN raiz;

        @Override
        public boolean insertar(int dato) {
            registrar("Inicio de inserción Rojo-Negro", "Se intenta insertar " + dato + ". Todo nodo nuevo entra ROJO.");
            if (raiz == null) {
                raiz = new NodoRN(dato);
                raiz.rojo = false;
                registrar("Nodo raíz creado", dato + " entra como raíz y se pinta NEGRO por regla Rojo-Negro.");
                return true;
            }

            NodoRN actual = raiz;
            NodoRN padre = null;
            while (actual != null) {
                padre = actual;
                if (dato == actual.dato) {
                    registrar("Duplicado detectado", dato + " ya existe; no se inserta otra vez.");
                    return false;
                }
                if (dato < actual.dato) {
                    registrar("Comparación", dato + " < " + actual.dato + ": se baja por la izquierda.");
                    actual = actual.izquierdo;
                } else {
                    registrar("Comparación", dato + " > " + actual.dato + ": se baja por la derecha.");
                    actual = actual.derecho;
                }
            }

            NodoRN nuevo = new NodoRN(dato);
            nuevo.padre = padre;
            if (dato < padre.dato) {
                padre.izquierdo = nuevo;
                registrar("Inserción como ROJO", dato + " se inserta a la izquierda de " + padre.dato + " y queda ROJO.");
            } else {
                padre.derecho = nuevo;
                registrar("Inserción como ROJO", dato + " se inserta a la derecha de " + padre.dato + " y queda ROJO.");
            }

            corregirInsercion(nuevo);
            registrar("Rojo-Negro terminado", "La raíz queda negra y no quedan dos nodos rojos consecutivos.");
            return true;
        }

        private void corregirInsercion(NodoRN nodo) {
            while (nodo != raiz && esRojo(padre(nodo))) {
                NodoRN padre = padre(nodo);
                NodoRN abuelo = padre(padre);

                registrar("Dos rojos seguidos", "Violación: padre " + padre.dato + " es ROJO y nodo " + nodo.dato + " también es ROJO.");

                if (padre == abuelo.izquierdo) {
                    NodoRN tio = abuelo.derecho;
                    if (esRojo(tio)) {
                        registrar("Caso 1: tío rojo", "Padre " + padre.dato + " y tío " + tio.dato + " se pintan NEGRO; abuelo " + abuelo.dato + " se pinta ROJO.");
                        padre.rojo = false;
                        tio.rojo = false;
                        abuelo.rojo = true;
                        nodo = abuelo;
                        registrar("Después de recolorear", "El problema sube al abuelo " + nodo.dato + ".");
                    } else {
                        if (nodo == padre.derecho) {
                            registrar("Caso 2: izquierda-derecha", "El nodo está como hijo derecho de un padre izquierdo. Rotación izquierda sobre " + padre.dato + ".");
                            nodo = padre;
                            rotarIzquierda(nodo);
                            registrar("Después de rotación izquierda", "Se transformó a caso izquierda-izquierda.");
                        }
                        padre = padre(nodo);
                        abuelo = padre(padre);
                        registrar("Caso 3: izquierda-izquierda", "Padre " + padre.dato + " se pinta NEGRO, abuelo " + abuelo.dato + " se pinta ROJO y se rota derecha sobre el abuelo.");
                        padre.rojo = false;
                        abuelo.rojo = true;
                        rotarDerecha(abuelo);
                        registrar("Después de rotación derecha", "Se corrigió el doble rojo de ese subárbol.");
                    }
                } else {
                    NodoRN tio = abuelo.izquierdo;
                    if (esRojo(tio)) {
                        registrar("Caso 1 espejo: tío rojo", "Padre " + padre.dato + " y tío " + tio.dato + " se pintan NEGRO; abuelo " + abuelo.dato + " se pinta ROJO.");
                        padre.rojo = false;
                        tio.rojo = false;
                        abuelo.rojo = true;
                        nodo = abuelo;
                        registrar("Después de recolorear", "El problema sube al abuelo " + nodo.dato + ".");
                    } else {
                        if (nodo == padre.izquierdo) {
                            registrar("Caso 2 espejo: derecha-izquierda", "El nodo está como hijo izquierdo de un padre derecho. Rotación derecha sobre " + padre.dato + ".");
                            nodo = padre;
                            rotarDerecha(nodo);
                            registrar("Después de rotación derecha", "Se transformó a caso derecha-derecha.");
                        }
                        padre = padre(nodo);
                        abuelo = padre(padre);
                        registrar("Caso 3 espejo: derecha-derecha", "Padre " + padre.dato + " se pinta NEGRO, abuelo " + abuelo.dato + " se pinta ROJO y se rota izquierda sobre el abuelo.");
                        padre.rojo = false;
                        abuelo.rojo = true;
                        rotarIzquierda(abuelo);
                        registrar("Después de rotación izquierda", "Se corrigió el doble rojo de ese subárbol.");
                    }
                }
            }

            if (raiz != null && raiz.rojo) {
                raiz.rojo = false;
                registrar("Raíz negra", "La raíz se repinta NEGRA, como exige la regla Rojo-Negro.");
            } else {
                registrar("Raíz verificada", "La raíz ya es NEGRA.");
            }
        }

        private boolean esRojo(NodoRN nodo) {
            return nodo != null && nodo.rojo;
        }

        private NodoRN padre(NodoRN nodo) {
            return nodo == null ? null : nodo.padre;
        }

        private void rotarIzquierda(NodoRN x) {
            NodoRN y = x.derecho;
            x.derecho = y.izquierdo;
            if (y.izquierdo != null) {
                y.izquierdo.padre = x;
            }
            y.padre = x.padre;
            if (x.padre == null) {
                raiz = y;
            } else if (x == x.padre.izquierdo) {
                x.padre.izquierdo = y;
            } else {
                x.padre.derecho = y;
            }
            y.izquierdo = x;
            x.padre = y;
        }

        private void rotarDerecha(NodoRN y) {
            NodoRN x = y.izquierdo;
            y.izquierdo = x.derecho;
            if (x.derecho != null) {
                x.derecho.padre = y;
            }
            x.padre = y.padre;
            if (y.padre == null) {
                raiz = x;
            } else if (y == y.padre.derecho) {
                y.padre.derecho = x;
            } else {
                y.padre.izquierdo = x;
            }
            x.derecho = y;
            y.padre = x;
        }

        @Override
        public boolean eliminar(int dato) {
            NodoRN z = buscar(raiz, dato);
            if (z == null) {
                registrar("Eliminación Rojo-Negro", dato + " no existe en el árbol.");
                return false;
            }

            registrar("Inicio de eliminación Rojo-Negro", "Se eliminará " + dato + ". Si se elimina un nodo negro, puede aparecer el problema de doble negro.");

            NodoRN y = z;
            boolean yOriginalRojo = y.rojo;
            NodoRN x;
            NodoRN padreDeX;

            if (z.izquierdo == null) {
                x = z.derecho;
                padreDeX = z.padre;
                registrar("Caso eliminación RN", z.dato + " tiene 0 o 1 hijo derecho. Se reemplaza por su hijo derecho.");
                trasplantar(z, z.derecho);
            } else if (z.derecho == null) {
                x = z.izquierdo;
                padreDeX = z.padre;
                registrar("Caso eliminación RN", z.dato + " tiene solo hijo izquierdo. Se reemplaza por su hijo izquierdo.");
                trasplantar(z, z.izquierdo);
            } else {
                y = minimo(z.derecho);
                yOriginalRojo = y.rojo;
                x = y.derecho;
                registrar("Nodo con dos hijos", "Se usa el sucesor inorden " + y.dato + " para reemplazar a " + z.dato + ".");

                if (y.padre == z) {
                    padreDeX = y;
                    if (x != null) {
                        x.padre = y;
                    }
                } else {
                    padreDeX = y.padre;
                    trasplantar(y, y.derecho);
                    y.derecho = z.derecho;
                    y.derecho.padre = y;
                }

                trasplantar(z, y);
                y.izquierdo = z.izquierdo;
                y.izquierdo.padre = y;
                y.rojo = z.rojo;
                registrar("Sucesor ubicado", "El sucesor " + y.dato + " ocupa el lugar del nodo eliminado y conserva el color del eliminado.");
            }

            if (!yOriginalRojo) {
                registrar("Doble negro posible", "El nodo que salió era NEGRO; se inicia corrección de eliminación Rojo-Negro.");
                corregirEliminacion(x, padreDeX);
            } else {
                registrar("No hay doble negro", "El nodo físico eliminado era ROJO; no se rompe la altura negra del árbol.");
            }

            if (raiz != null) {
                raiz.rojo = false;
            }
            registrar("Eliminación Rojo-Negro finalizada", "La raíz queda NEGRA y se restauran las reglas principales del árbol Rojo-Negro.");
            return true;
        }

        private void corregirEliminacion(NodoRN x, NodoRN padre) {
            while (x != raiz && esNegro(x)) {
                if (padre == null) {
                    registrar("Corrección detenida", "No hay padre para seguir subiendo el doble negro.");
                    break;
                }

                if (x == padre.izquierdo) {
                    NodoRN hermano = padre.derecho;

                    if (hermano == null) {
                        registrar("Caso D0", "El hermano es NIL/negro. El doble negro sube al padre " + padre.dato + ".");
                        x = padre;
                        padre = x.padre;
                        continue;
                    }

                    if (esRojo(hermano)) {
                        registrar("Caso D1: hermano rojo", "Hermano " + hermano.dato + " es ROJO. Se pinta NEGRO, el padre " + padre.dato + " se pinta ROJO y se rota izquierda sobre el padre.");
                        hermano.rojo = false;
                        padre.rojo = true;
                        rotarIzquierda(padre);
                        hermano = padre.derecho;
                        registrar("Después de D1", "El hermano ahora es negro y se continúa con los otros casos.");
                    }

                    if (hermano == null) {
                        x = padre;
                        padre = x.padre;
                    } else if (esNegro(hermano.izquierdo) && esNegro(hermano.derecho)) {
                        registrar("Caso D2: hermano negro con hijos negros", "Hermano " + hermano.dato + " se pinta ROJO y el doble negro sube al padre " + padre.dato + ".");
                        hermano.rojo = true;
                        x = padre;
                        padre = x.padre;
                    } else {
                        if (esNegro(hermano.derecho)) {
                            registrar("Caso D3: sobrino lejano negro", "Se rota derecha sobre el hermano " + hermano.dato + " para transformar al caso D4.");
                            if (hermano.izquierdo != null) {
                                hermano.izquierdo.rojo = false;
                            }
                            hermano.rojo = true;
                            rotarDerecha(hermano);
                            hermano = padre.derecho;
                            registrar("Después de D3", "El sobrino lejano queda preparado para D4.");
                        }

                        registrar("Caso D4: sobrino lejano rojo", "El hermano toma el color del padre, el padre se pinta NEGRO, el sobrino lejano se pinta NEGRO y se rota izquierda.");
                        hermano.rojo = padre.rojo;
                        padre.rojo = false;
                        if (hermano.derecho != null) {
                            hermano.derecho.rojo = false;
                        }
                        rotarIzquierda(padre);
                        x = raiz;
                        padre = null;
                    }
                } else {
                    NodoRN hermano = padre.izquierdo;

                    if (hermano == null) {
                        registrar("Caso D0 espejo", "El hermano es NIL/negro. El doble negro sube al padre " + padre.dato + ".");
                        x = padre;
                        padre = x.padre;
                        continue;
                    }

                    if (esRojo(hermano)) {
                        registrar("Caso D1 espejo: hermano rojo", "Hermano " + hermano.dato + " es ROJO. Se pinta NEGRO, el padre " + padre.dato + " se pinta ROJO y se rota derecha sobre el padre.");
                        hermano.rojo = false;
                        padre.rojo = true;
                        rotarDerecha(padre);
                        hermano = padre.izquierdo;
                        registrar("Después de D1 espejo", "El hermano ahora es negro y se continúa con los otros casos.");
                    }

                    if (hermano == null) {
                        x = padre;
                        padre = x.padre;
                    } else if (esNegro(hermano.izquierdo) && esNegro(hermano.derecho)) {
                        registrar("Caso D2 espejo: hermano negro con hijos negros", "Hermano " + hermano.dato + " se pinta ROJO y el doble negro sube al padre " + padre.dato + ".");
                        hermano.rojo = true;
                        x = padre;
                        padre = x.padre;
                    } else {
                        if (esNegro(hermano.izquierdo)) {
                            registrar("Caso D3 espejo: sobrino lejano negro", "Se rota izquierda sobre el hermano " + hermano.dato + " para transformar al caso D4 espejo.");
                            if (hermano.derecho != null) {
                                hermano.derecho.rojo = false;
                            }
                            hermano.rojo = true;
                            rotarIzquierda(hermano);
                            hermano = padre.izquierdo;
                            registrar("Después de D3 espejo", "El sobrino lejano queda preparado para D4 espejo.");
                        }

                        registrar("Caso D4 espejo: sobrino lejano rojo", "El hermano toma el color del padre, el padre se pinta NEGRO, el sobrino lejano se pinta NEGRO y se rota derecha.");
                        hermano.rojo = padre.rojo;
                        padre.rojo = false;
                        if (hermano.izquierdo != null) {
                            hermano.izquierdo.rojo = false;
                        }
                        rotarDerecha(padre);
                        x = raiz;
                        padre = null;
                    }
                }
            }

            if (x != null) {
                x.rojo = false;
                registrar("Corrección final", "El nodo actual se pinta NEGRO para eliminar el doble negro.");
            } else {
                registrar("Corrección final", "El doble negro terminó en una hoja NIL.");
            }
        }

        private boolean esNegro(NodoRN nodo) {
            return nodo == null || !nodo.rojo;
        }

        private NodoRN minimo(NodoRN nodo) {
            NodoRN actual = nodo;
            while (actual.izquierdo != null) {
                actual = actual.izquierdo;
            }
            return actual;
        }

        private void trasplantar(NodoRN viejo, NodoRN nuevo) {
            if (viejo.padre == null) {
                raiz = nuevo;
            } else if (viejo == viejo.padre.izquierdo) {
                viejo.padre.izquierdo = nuevo;
            } else {
                viejo.padre.derecho = nuevo;
            }

            if (nuevo != null) {
                nuevo.padre = viejo.padre;
            }
        }

        @Override
        public boolean existe(int dato) {
            return buscar(raiz, dato) != null;
        }

        private NodoRN buscar(NodoRN actual, int dato) {
            if (actual == null || actual.dato == dato) {
                return actual;
            }
            return dato < actual.dato ? buscar(actual.izquierdo, dato) : buscar(actual.derecho, dato);
        }

        @Override
        public void borrarArbol() {
            raiz = null;
            pasos.clear();
        }

        @Override
        public NodoVista obtenerRaizVista() {
            return copiar(raiz);
        }

        private NodoVista copiar(NodoRN nodo) {
            if (nodo == null) {
                return null;
            }
            NodoVista vista = new NodoVista(nodo.dato, nodo.rojo, nodo.rojo ? "ROJO" : "NEGRO");
            vista.izquierdo = copiar(nodo.izquierdo);
            vista.derecho = copiar(nodo.derecho);
            return vista;
        }

        @Override
        public ArbolEstudio copiarArbol() {
            ArbolRojoNegro copia = new ArbolRojoNegro();
            copia.raiz = copiarNodo(raiz, null);
            for (Paso paso : pasos) {
                copia.pasos.add(new Paso(paso.titulo, paso.detalle, clonarNodoVista(paso.estadoArbol)));
            }
            return copia;
        }

        private NodoRN copiarNodo(NodoRN nodo, NodoRN padre) {
            if (nodo == null) {
                return null;
            }

            NodoRN copia = new NodoRN(nodo.dato);
            copia.rojo = nodo.rojo;
            copia.padre = padre;
            copia.izquierdo = copiarNodo(nodo.izquierdo, copia);
            copia.derecho = copiarNodo(nodo.derecho, copia);
            return copia;
        }

        static class NodoRN {
            int dato;
            boolean rojo = true;
            NodoRN izquierdo;
            NodoRN derecho;
            NodoRN padre;

            NodoRN(int dato) {
                this.dato = dato;
            }
        }
    }

    static class PasoVisualCard extends VBox {
        PasoVisualCard(int numeroPaso, Paso paso) {
            setSpacing(8);
            setFillWidth(true);
            setPadding(new Insets(10));
            setStyle(estiloSegunPaso(paso));

            Label titulo = new Label("Paso " + numeroPaso + ": " + paso.titulo);
            titulo.setWrapText(true);
            titulo.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #1e293b;");

            Label detalle = new Label(paso.detalle);
            detalle.setWrapText(true);
            detalle.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");

            int niveles = alturaVisual(paso.estadoArbol);
            double altoMiniArbol = Math.max(220, niveles * 72 + 80);

            MiniArbolPane miniArbol = new MiniArbolPane();
            miniArbol.setPrefHeight(altoMiniArbol);
            miniArbol.setMinHeight(altoMiniArbol);
            miniArbol.setMaxHeight(altoMiniArbol);
            miniArbol.setMinWidth(0);
            miniArbol.setMaxWidth(Double.MAX_VALUE);
            miniArbol.mostrarArbol(clonarNodoVista(paso.estadoArbol));

            getChildren().addAll(titulo, detalle, miniArbol);
        }

        private int alturaVisual(NodoVista nodo) {
            if (nodo == null) {
                return 0;
            }
            return 1 + Math.max(alturaVisual(nodo.izquierdo), alturaVisual(nodo.derecho));
        }

        private int contarNodosVisual(NodoVista nodo) {
            if (nodo == null) {
                return 0;
            }
            return 1 + contarNodosVisual(nodo.izquierdo) + contarNodosVisual(nodo.derecho);
        }

        private String estiloSegunPaso(Paso paso) {
            String titulo = paso.titulo.toLowerCase();

            if (titulo.contains("desnivel")
                    || titulo.contains("dos rojos")
                    || titulo.contains("doble negro")
                    || titulo.contains("violación")) {
                return """
                        -fx-background-color: #fff1f2;
                        -fx-border-color: #ef4444;
                        -fx-border-width: 2;
                        -fx-border-radius: 12;
                        -fx-background-radius: 12;
                        """;
            }

            if (titulo.contains("rotación")
                    || titulo.contains("recolorear")
                    || titulo.contains("corrección")
                    || titulo.contains("finalizada")
                    || titulo.contains("terminado")) {
                return """
                        -fx-background-color: #f0fdf4;
                        -fx-border-color: #22c55e;
                        -fx-border-width: 2;
                        -fx-border-radius: 12;
                        -fx-background-radius: 12;
                        """;
            }

            if (titulo.contains("inserción")
                    || titulo.contains("insertado")
                    || titulo.contains("nodo raíz")
                    || titulo.contains("hoja")) {
                return """
                        -fx-background-color: #eff6ff;
                        -fx-border-color: #3b82f6;
                        -fx-border-width: 2;
                        -fx-border-radius: 12;
                        -fx-background-radius: 12;
                        """;
            }

            return """
                    -fx-background-color: white;
                    -fx-border-color: #cbd5e1;
                    -fx-border-width: 1.5;
                    -fx-border-radius: 12;
                    -fx-background-radius: 12;
                    """;
        }
    }

    static class MiniArbolPane extends Pane {
        private NodoVista raiz;

        MiniArbolPane() {
            setStyle("""
                    -fx-background-color: linear-gradient(to bottom, #ffffff, #e2e8f0);
                    -fx-border-color: #94a3b8;
                    -fx-border-width: 2;
                    -fx-border-radius: 16;
                    -fx-background-radius: 16;
                    """);
            widthProperty().addListener((obs, oldVal, newVal) -> dibujar());
            heightProperty().addListener((obs, oldVal, newVal) -> dibujar());
        }

        public void mostrarArbol(NodoVista raiz) {
            this.raiz = raiz;
            dibujar();
        }

        private void dibujar() {
            getChildren().clear();

            if (raiz == null) {
                Label vacio = new Label("Árbol vacío");
                vacio.setStyle("-fx-font-size: 15px; -fx-text-fill: #64748b; -fx-font-weight: bold;");
                vacio.layoutXProperty().bind(widthProperty().subtract(vacio.widthProperty()).divide(2));
                vacio.layoutYProperty().bind(heightProperty().subtract(vacio.heightProperty()).divide(2));
                getChildren().add(vacio);
                return;
            }

            List<NodoDibujado> nodos = new ArrayList<>();
            int[] indice = {0};
            construirPosiciones(raiz, 0, indice, nodos);

            double minX = nodos.stream().mapToDouble(n -> n.x).min().orElse(0);
            double maxX = nodos.stream().mapToDouble(n -> n.x).max().orElse(0);
            double anchoArbol = maxX - minX;

            double anchoPanel = getWidth() <= 0 ? getPrefWidth() : getWidth();
            if (anchoPanel <= 0) {
                anchoPanel = 700;
            }

            double margenMinimo = 35;
            double anchoDisponible = Math.max(1, anchoPanel - margenMinimo * 2);
            double escala = anchoArbol > anchoDisponible ? anchoDisponible / anchoArbol : 1.0;
            escala = Math.max(0.72, Math.min(1.0, escala));

            double desplazamientoX = (anchoPanel - (anchoArbol * escala)) / 2.0 - (minX * escala);
            dibujarDesdePosiciones(raiz, desplazamientoX, 42, escala, true);
        }

        private void construirPosiciones(NodoVista nodo, int nivel, int[] indice, List<NodoDibujado> nodos) {
            if (nodo == null) {
                return;
            }

            construirPosiciones(nodo.izquierdo, nivel + 1, indice, nodos);

            double espacioX = 44;
            double espacioY = 66;
            nodo.posXTemporal = indice[0] * espacioX;
            nodo.posYTemporal = nivel * espacioY;
            nodos.add(new NodoDibujado(nodo.posXTemporal, nodo.posYTemporal));
            indice[0]++;

            construirPosiciones(nodo.derecho, nivel + 1, indice, nodos);
        }

        private void dibujarDesdePosiciones(NodoVista nodo, double desplazamientoX, double desplazamientoY, double escala, boolean esRaiz) {
            if (nodo == null) {
                return;
            }

            double radio = 16 * escala;
            double x = nodo.posXTemporal * escala + desplazamientoX;
            double y = nodo.posYTemporal * escala + desplazamientoY;

            if (nodo.izquierdo != null) {
                double hijoX = nodo.izquierdo.posXTemporal * escala + desplazamientoX;
                double hijoY = nodo.izquierdo.posYTemporal * escala + desplazamientoY;
                dibujarLinea(x, y, hijoX, hijoY, radio);
                dibujarDesdePosiciones(nodo.izquierdo, desplazamientoX, desplazamientoY, escala, false);
            }

            if (nodo.derecho != null) {
                double hijoX = nodo.derecho.posXTemporal * escala + desplazamientoX;
                double hijoY = nodo.derecho.posYTemporal * escala + desplazamientoY;
                dibujarLinea(x, y, hijoX, hijoY, radio);
                dibujarDesdePosiciones(nodo.derecho, desplazamientoX, desplazamientoY, escala, false);
            }

            dibujarNodoGrafico(nodo, x, y, radio, esRaiz);
        }

        private void dibujarNodoGrafico(NodoVista nodo, double x, double y, double radio, boolean esRaiz) {
            Circle sombra = new Circle(x + 2.5, y + 3, radio);
            sombra.setFill(Color.rgb(15, 23, 42, 0.20));

            Circle circulo = new Circle(x, y, radio);
            if (nodo.rojo) {
                circulo.setStyle("""
                        -fx-fill: linear-gradient(to bottom, #f87171, #dc2626);
                        -fx-stroke: #7f1d1d;
                        -fx-stroke-width: 2;
                        """);
            } else if ("NEGRO".equals(nodo.extra)) {
                circulo.setStyle("""
                        -fx-fill: linear-gradient(to bottom, #334155, #020617);
                        -fx-stroke: #020617;
                        -fx-stroke-width: 2;
                        """);
            } else {
                circulo.setStyle("""
                        -fx-fill: linear-gradient(to bottom, #60a5fa, #2563eb);
                        -fx-stroke: #1e3a8a;
                        -fx-stroke-width: 2;
                        """);
            }

            Text texto = new Text(String.valueOf(nodo.dato));
            texto.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-fill: white;");
            texto.applyCss();
            texto.setX(x - texto.getLayoutBounds().getWidth() / 2);
            texto.setY(y + 4);

            getChildren().addAll(sombra, circulo, texto);

            if (nodo.extra != null && !nodo.extra.isBlank()) {
                Text extra = new Text(nodo.extra);
                extra.setStyle("-fx-font-size: 8px; -fx-fill: #0f172a; -fx-font-weight: bold;");
                extra.applyCss();
                extra.setX(x - extra.getLayoutBounds().getWidth() / 2);
                extra.setY(y + radio + 13);
                getChildren().add(extra);
            }

            if (esRaiz) {
                Text etiquetaRaiz = new Text("RAÍZ");
                etiquetaRaiz.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-fill: #dc2626;");
                etiquetaRaiz.applyCss();
                etiquetaRaiz.setX(x - etiquetaRaiz.getLayoutBounds().getWidth() / 2);
                etiquetaRaiz.setY(y - radio - 8);
                getChildren().add(etiquetaRaiz);
            }
        }

        private void dibujarLinea(double x1, double y1, double x2, double y2, double radio) {
            double angulo = Math.atan2(y2 - y1, x2 - x1);
            double inicioX = x1 + Math.cos(angulo) * radio;
            double inicioY = y1 + Math.sin(angulo) * radio;
            double finX = x2 - Math.cos(angulo) * radio;
            double finY = y2 - Math.sin(angulo) * radio;

            Line linea = new Line(inicioX, inicioY, finX, finY);
            linea.setStrokeWidth(1.8);
            linea.setStroke(Color.rgb(100, 116, 139));
            getChildren().add(linea);
        }

        private static class NodoDibujado {
            final double x;
            final double y;

            NodoDibujado(double x, double y) {
                this.x = x;
                this.y = y;
            }
        }
    }

    static class UtilArbol {
        static String snapshot(NodoVista raiz) {
            if (raiz == null) {
                return "   (árbol vacío)\n";
            }
            StringBuilder sb = new StringBuilder();
            sb.append("   Estado del árbol:\n");
            construirSnapshot(raiz, sb, 0, "RAÍZ");
            return sb.toString();
        }

        private static void construirSnapshot(NodoVista nodo, StringBuilder sb, int nivel, String rama) {
            if (nodo == null) {
                return;
            }
            construirSnapshot(nodo.derecho, sb, nivel + 1, "D");
            sb.append("   ").append("    ".repeat(nivel));
            sb.append(rama).append(" -> ").append(nodo.dato);
            if (nodo.extra != null && !nodo.extra.isBlank()) {
                sb.append(" [").append(nodo.extra).append("]");
            }
            sb.append("\n");
            construirSnapshot(nodo.izquierdo, sb, nivel + 1, "I");
        }
    }

    static class ArbolPane extends Pane {
        private NodoVista raiz;
        private boolean layoutInorden = false;

        public ArbolPane() {
            setStyle("""
                    -fx-background-color: linear-gradient(to bottom, #ffffff, #e2e8f0);
                    -fx-border-color: #94a3b8;
                    -fx-border-width: 2;
                    -fx-border-radius: 16;
                    -fx-background-radius: 16;
                    """);
            widthProperty().addListener((obs, oldVal, newVal) -> dibujar());
            heightProperty().addListener((obs, oldVal, newVal) -> dibujar());
        }

        public void mostrarArbol(NodoVista raiz) {
            this.raiz = raiz;
            dibujar();
        }

        public void setLayoutInorden(boolean layoutInorden) {
            this.layoutInorden = layoutInorden;
            dibujar();
        }

        private void dibujar() {
            getChildren().clear();

            if (raiz == null) {
                Label vacio = new Label("Árbol vacío");
                vacio.setStyle("-fx-font-size: 20px; -fx-text-fill: #64748b; -fx-font-weight: bold;");
                vacio.layoutXProperty().bind(widthProperty().subtract(vacio.widthProperty()).divide(2));
                vacio.layoutYProperty().bind(heightProperty().subtract(vacio.heightProperty()).divide(2));
                getChildren().add(vacio);
                return;
            }

            double ancho = getWidth() <= 0 ? getPrefWidth() : getWidth();
            if (ancho <= 0) {
                ancho = 700;
            }

            double alto = getHeight() <= 0 ? getPrefHeight() : getHeight();
            if (alto <= 0) {
                alto = 560;
            }

            if (layoutInorden) {
                int niveles = Math.max(1, contarNiveles(raiz));
                int nodos = Math.max(1, contarNodos(raiz));
                double margenX = 70;
                double margenY = 55;
                double espacioHorizontal = Math.max(72, (ancho - margenX * 2) / Math.max(1, nodos - 1));
                double espacioVertical = niveles <= 1 ? 0 : Math.max(82, Math.min(115, (alto - 130) / (niveles - 1)));

                int[] indiceInorden = {0};
                dibujarNodoPorInorden(raiz, 0, indiceInorden, margenX, margenY, espacioHorizontal, espacioVertical, true);
            } else {
                double xInicial = ancho / 2;
                double yInicial = 65;
                double separacionInicial = Math.max(ancho / 4, 100);
                dibujarNodoNormal(raiz, xInicial, yInicial, separacionInicial, true);
            }
        }

        private void dibujarNodoNormal(NodoVista nodo, double x, double y, double separacion, boolean esRaiz) {
            if (nodo == null) {
                return;
            }

            double radio = 27;
            double siguienteY = y + 96;
            double nuevaSeparacion = Math.max(separacion / 1.85, 42);

            if (nodo.izquierdo != null) {
                double hijoX = x - separacion;
                double hijoY = siguienteY;
                dibujarLinea(x, y, hijoX, hijoY, radio);
                dibujarNodoNormal(nodo.izquierdo, hijoX, hijoY, nuevaSeparacion, false);
            }

            if (nodo.derecho != null) {
                double hijoX = x + separacion;
                double hijoY = siguienteY;
                dibujarLinea(x, y, hijoX, hijoY, radio);
                dibujarNodoNormal(nodo.derecho, hijoX, hijoY, nuevaSeparacion, false);
            }

            dibujarNodoGrafico(nodo, x, y, radio, esRaiz);
        }

        private int contarNiveles(NodoVista nodo) {
            if (nodo == null) {
                return 0;
            }
            return 1 + Math.max(contarNiveles(nodo.izquierdo), contarNiveles(nodo.derecho));
        }

        private int contarNodos(NodoVista nodo) {
            if (nodo == null) {
                return 0;
            }
            return 1 + contarNodos(nodo.izquierdo) + contarNodos(nodo.derecho);
        }

        private PosicionNodo dibujarNodoPorInorden(
                NodoVista nodo,
                int nivel,
                int[] indiceInorden,
                double margenX,
                double margenY,
                double espacioHorizontal,
                double espacioVertical,
                boolean esRaiz
        ) {
            if (nodo == null) {
                return null;
            }

            double radio = 24;

            PosicionNodo posIzq = dibujarNodoPorInorden(
                    nodo.izquierdo,
                    nivel + 1,
                    indiceInorden,
                    margenX,
                    margenY,
                    espacioHorizontal,
                    espacioVertical,
                    false
            );

            double x = margenX + indiceInorden[0] * espacioHorizontal;
            double y = margenY + nivel * espacioVertical;
            indiceInorden[0]++;

            PosicionNodo posDer = dibujarNodoPorInorden(
                    nodo.derecho,
                    nivel + 1,
                    indiceInorden,
                    margenX,
                    margenY,
                    espacioHorizontal,
                    espacioVertical,
                    false
            );

            if (posIzq != null) {
                dibujarLinea(x, y, posIzq.x, posIzq.y, radio);
            }

            if (posDer != null) {
                dibujarLinea(x, y, posDer.x, posDer.y, radio);
            }

            dibujarNodoGrafico(nodo, x, y, radio, esRaiz);

            return new PosicionNodo(x, y);
        }

        private void dibujarNodoGrafico(NodoVista nodo, double x, double y, double radio, boolean esRaiz) {
            Circle sombra = new Circle(x + 3, y + 4, radio);
            sombra.setFill(Color.rgb(15, 23, 42, 0.22));

            Circle circulo = new Circle(x, y, radio);
            if (nodo.rojo) {
                circulo.setStyle("""
                        -fx-fill: linear-gradient(to bottom, #f87171, #dc2626);
                        -fx-stroke: #7f1d1d;
                        -fx-stroke-width: 2;
                        """);
            } else if ("NEGRO".equals(nodo.extra)) {
                circulo.setStyle("""
                        -fx-fill: linear-gradient(to bottom, #334155, #020617);
                        -fx-stroke: #020617;
                        -fx-stroke-width: 2;
                        """);
            } else {
                circulo.setStyle("""
                        -fx-fill: linear-gradient(to bottom, #60a5fa, #2563eb);
                        -fx-stroke: #1e3a8a;
                        -fx-stroke-width: 2;
                        """);
            }

            Text texto = new Text(String.valueOf(nodo.dato));
            texto.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-fill: white;");
            texto.applyCss();
            texto.setX(x - texto.getLayoutBounds().getWidth() / 2);
            texto.setY(y + 5);

            getChildren().addAll(sombra, circulo, texto);

            if (nodo.extra != null && !nodo.extra.isBlank()) {
                Text extra = new Text(nodo.extra);
                extra.setStyle("-fx-font-size: 10px; -fx-fill: #0f172a; -fx-font-weight: bold;");
                extra.applyCss();
                extra.setX(x - extra.getLayoutBounds().getWidth() / 2);
                extra.setY(y + radio + 16);
                getChildren().add(extra);
            }

            if (esRaiz) {
                Text etiquetaRaiz = new Text("RAÍZ");
                etiquetaRaiz.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-fill: #dc2626;");
                etiquetaRaiz.applyCss();
                etiquetaRaiz.setX(x - etiquetaRaiz.getLayoutBounds().getWidth() / 2);
                etiquetaRaiz.setY(y - radio - 10);
                getChildren().add(etiquetaRaiz);
            }
        }

        private static class PosicionNodo {
            final double x;
            final double y;

            PosicionNodo(double x, double y) {
                this.x = x;
                this.y = y;
            }
        }

        private void dibujarLinea(double x1, double y1, double x2, double y2, double radio) {
            double angulo = Math.atan2(y2 - y1, x2 - x1);
            double inicioX = x1 + Math.cos(angulo) * radio;
            double inicioY = y1 + Math.sin(angulo) * radio;
            double finX = x2 - Math.cos(angulo) * radio;
            double finY = y2 - Math.sin(angulo) * radio;

            Line linea = new Line(inicioX, inicioY, finX, finY);
            linea.setStrokeWidth(2.2);
            linea.setStroke(Color.rgb(100, 116, 139));
            getChildren().add(linea);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
