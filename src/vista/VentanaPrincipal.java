package vista;

import conexion.ConexionBD;
import dao.ClienteDAO;
import dao.EmpleadoDAO;
import dao.ProductoDAO;
import dao.ProveedorDAO;
import dao.VentaDAO;
import modelo.Cliente;
import modelo.Empleado;
import modelo.Producto;
import modelo.Proveedor;
import modelo.Venta;
import modelo.VentaDetalle;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VentanaPrincipal extends JFrame {
    private static final String CONTRASENA_ADMIN = "3IRDG1";
    private static final Color ROJO = new Color(237, 28, 36);
    private static final Color ROJO_OSCURO = new Color(172, 0, 14);
    private static final Color NARANJA = new Color(247, 101, 18);
    private static final Color AZUL = new Color(55, 98, 238);
    private static final Color MORADO = new Color(132, 54, 214);
    private static final Color VERDE_ICONO = new Color(55, 150, 42);
    private static final Color TURQUESA = new Color(14, 111, 135);
    private static final Color VERDE = new Color(58, 178, 47);
    private static final Color VERDE_OSCURO = new Color(28, 112, 35);
    private static final Color VERDE_CLARO = new Color(225, 245, 220);
    private static final Color FONDO = new Color(248, 249, 251);
    private static final Color TEXTO = new Color(17, 24, 39);
    private static final Color TEXTO_SUAVE = new Color(83, 95, 113);
    private static final Color BORDE = new Color(226, 232, 240);
    private static final NumberFormat MONEDA = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-MX"));

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final VentaDAO ventaDAO = new VentaDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ProveedorDAO proveedorDAO = new ProveedorDAO();
    private final EmpleadoDAO empleadoDAO = new EmpleadoDAO();
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);

    private final DefaultTableModel modeloInventario = modelo("ID", "Producto", "Categoria", "Precio", "Stock");
    private final DefaultTableModel modeloCarrito = modelo("ID", "Producto", "Precio", "Cantidad", "Subtotal");
    private final DefaultTableModel modeloVentas = modelo("Folio", "Cliente", "Total", "Estado");
    private final DefaultTableModel modeloClientes = modelo("Nombre", "Telefono", "Direccion", "RFC", "Ultima compra");
    private final DefaultTableModel modeloProveedores = modelo("Nombre", "Direccion", "RFC", "Producto");
    private final DefaultTableModel modeloEmpleados = modelo("Nombre", "Funcion", "Acceso", "Turno");
    private final JLabel totalCarrito = new JLabel(MONEDA.format(0));
    private final JLabel reloj = new JLabel();
    private final JPanel listaProductosVenta = new JPanel(new GridLayout(0, 1, 10, 10));
    private final List<JButton> botonesMenu = new ArrayList<>();
    private JTable tablaCarrito;
    private JTable tablaInventario;
    private JTable tablaClientes;
    private JTable tablaProveedores;
    private JTable tablaEmpleados;

    private double subtotalActual;
    private double totalActual;
    private boolean descuentoAplicado;

    public VentanaPrincipal() {
        setTitle("Sistema Tiendas 4 Babys");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1260, 760));
        setSize(new Dimension(1260, 760));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(crearMenuLateral(), BorderLayout.WEST);
        add(crearContenido(), BorderLayout.CENTER);
        cargarInventario(productoDAO.obtenerTodos());
        cargarVentas();
        iniciarReloj();
        tarjetas.show(contenido, "inicio");
    }

    private JPanel crearMenuLateral() {
        JPanel menu = new JPanel();
        menu.setBackground(Color.WHITE);
        menu.setPreferredSize(new Dimension(220, 740));
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, BORDE),
                new EmptyBorder(18, 10, 18, 18)));

        JLabel logo = new JLabel(new BrandIcon(92));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel nombre = new JLabel("<html><center><span style='color:#000000;'>Tiendas</span> <span style='color:#ed1c24;'>4 Babys</span></center></html>");
        nombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        nombre.setForeground(Color.BLACK);
        nombre.setFont(new Font("Segoe UI", Font.BOLD, 18));

        menu.add(logo);
        menu.add(Box.createVerticalStrut(10));
        menu.add(nombre);
        JSeparator marca = new JSeparator();
        marca.setMaximumSize(new Dimension(52, 2));
        marca.setForeground(ROJO);
        marca.setBackground(ROJO);
        menu.add(Box.createVerticalStrut(10));
        menu.add(marca);
        menu.add(Box.createVerticalStrut(28));
        menu.add(crearBotonMenu("Inicio", "inicio", "home"));
        menu.add(Box.createVerticalStrut(10));
        menu.add(crearBotonMenu("Ventas", "ventas", "cart"));
        menu.add(Box.createVerticalStrut(10));
        menu.add(crearBotonMenu("Inventario", "inventario", "box"));
        menu.add(Box.createVerticalStrut(10));
        menu.add(crearBotonMenu("Clientes", "clientes", "user"));
        menu.add(Box.createVerticalStrut(10));
        menu.add(crearBotonMenu("Proveedores", "proveedores", "truck"));
        menu.add(Box.createVerticalStrut(10));
        menu.add(crearBotonMenu("Empleados", "empleados", "users"));
        menu.add(Box.createVerticalStrut(10));
        menu.add(crearBotonMenu("Base de datos", "inventario", "db"));
        menu.add(Box.createVerticalGlue());
        menu.add(new JSeparator());
        menu.add(Box.createVerticalStrut(16));
        JButton cerrar = crearBotonMenu("Cerrar sesion", "inicio", "logout");
        cerrar.putClientProperty("vista", "salir");
        for (java.awt.event.ActionListener listener : cerrar.getActionListeners()) {
            cerrar.removeActionListener(listener);
        }
        cerrar.addActionListener(event -> dispose());
        cerrar.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        menu.add(cerrar);
        actualizarMenu("inicio");
        return menu;
    }

    private JButton crearBotonMenu(String texto, String vista, String icono) {
        JButton boton = new RoundButton(texto, 8);
        boton.setAlignmentX(Component.CENTER_ALIGNMENT);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        boton.setContentAreaFilled(false);
        boton.setOpaque(false);
        boton.setIcon(new LineIcon(icono, 22, TEXTO));
        boton.setIconTextGap(12);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.setForeground(TEXTO);
        boton.setBackground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDE, 1, 8),
                new EmptyBorder(10, 12, 10, 12)));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.putClientProperty("vista", vista);
        boton.putClientProperty("icono", icono);
        boton.addActionListener(event -> {
            tarjetas.show(contenido, vista);
            actualizarMenu(vista);
        });
        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent event) {
                if (!vista.equals(boton.getClientProperty("activo"))) {
                    boton.setBackground(new Color(255, 244, 245));
                }
            }

            public void mouseExited(java.awt.event.MouseEvent event) {
                if (!vista.equals(boton.getClientProperty("activo"))) {
                    boton.setBackground(Color.WHITE);
                }
            }
        });
        botonesMenu.add(boton);
        return boton;
    }

    private void actualizarMenu(String vistaActiva) {
        for (JButton boton : botonesMenu) {
            String vista = (String) boton.getClientProperty("vista");
            String icono = (String) boton.getClientProperty("icono");
            boolean activo = vista.equals(vistaActiva);
            boton.putClientProperty("activo", activo ? vista : "");
            boton.setBackground(activo ? ROJO : Color.WHITE);
            boton.setForeground(activo ? Color.WHITE : TEXTO);
            boton.setContentAreaFilled(false);
            boton.setOpaque(false);
            boton.setIcon(new LineIcon(icono, 22, activo ? Color.WHITE : TEXTO));
            boton.setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(activo ? ROJO : BORDE, 1, 8),
                    new EmptyBorder(10, 12, 10, 12)));
        }
    }

    private JPanel crearContenido() {
        contenido.setBackground(FONDO);
        contenido.add(crearInicio(), "inicio");
        contenido.add(crearVentas(), "ventas");
        contenido.add(crearInventario(), "inventario");
        contenido.add(crearClientes(), "clientes");
        contenido.add(crearProveedores(), "proveedores");
        contenido.add(crearEmpleados(), "empleados");
        return contenido;
    }

    private JPanel crearInicio() {
        JPanel panel = new JPanel(new BorderLayout(0, 22));
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(38, 30, 18, 30));

        panel.add(crearEncabezadoInicio(), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 22));
        cuerpo.setOpaque(false);
        cuerpo.add(crearIndicadores(), BorderLayout.NORTH);

        JPanel modulos = new JPanel(new GridLayout(2, 3, 18, 18));
        modulos.setOpaque(false);
        modulos.add(tarjetaAccion("Ventas", "Descuento, comprar varios,<br>ticket y registro.", "ventas", "receipt", ROJO, new Color(255, 226, 228)));
        modulos.add(tarjetaAccion("Inventario", "ID, categorias, stock<br>y precios.", "inventario", "box", NARANJA, new Color(255, 237, 222)));
        modulos.add(tarjetaAccion("Clientes", "Datos, nombre, direccion<br>y RFC.", "clientes", "user", AZUL, new Color(229, 235, 255)));
        modulos.add(tarjetaAccion("Proveedores", "Datos fiscales y producto<br>principal.", "proveedores", "truck", VERDE_ICONO, new Color(232, 245, 224)));
        modulos.add(tarjetaAccion("Empleados", "Datos, funciones, acceso<br>y turno.", "empleados", "users", MORADO, new Color(240, 229, 255)));
        modulos.add(tarjetaAccion("Base de datos", "MySQL Workbench<br>conectado", "inventario", "db", TURQUESA, new Color(224, 246, 250)));
        cuerpo.add(modulos, BorderLayout.CENTER);

        JLabel pie = new JLabel("(c) 2024 Tiendas 4 Babys. Todos los derechos reservados.", SwingConstants.CENTER);
        pie.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        pie.setForeground(new Color(94, 105, 120));
        panel.add(cuerpo, BorderLayout.CENTER);
        panel.add(pie, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearEncabezadoInicio() {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);

        JPanel titulo = new JPanel();
        titulo.setOpaque(false);
        titulo.setLayout(new BoxLayout(titulo, BoxLayout.Y_AXIS));
        JLabel bienvenida = new JLabel("Bienvenido a");
        bienvenida.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        bienvenida.setForeground(TEXTO_SUAVE);
        JLabel nombre = new JLabel("<html><span style='color:#111827;'>Tiendas</span> <span style='color:#ed1c24;'>4 Babys</span></html>");
        nombre.setFont(new Font("Segoe UI", Font.BOLD, 34));
        titulo.add(bienvenida);
        titulo.add(nombre);

        JPanel usuario = new JPanel(new BorderLayout(10, 0));
        usuario.setOpaque(false);
        usuario.add(new JLabel(new LineIcon("user", 32, TEXTO)), BorderLayout.WEST);
        JPanel datos = new JPanel();
        datos.setOpaque(false);
        datos.setLayout(new BoxLayout(datos, BoxLayout.Y_AXIS));
        JLabel rol = new JLabel("Administrador");
        rol.setFont(new Font("Segoe UI", Font.BOLD, 12));
        rol.setForeground(TEXTO);
        JLabel nombreUsuario = new JLabel("admin");
        nombreUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        nombreUsuario.setForeground(TEXTO_SUAVE);
        datos.add(rol);
        datos.add(nombreUsuario);
        usuario.add(datos, BorderLayout.CENTER);
        usuario.add(new JLabel(new LineIcon("down", 16, TEXTO_SUAVE)), BorderLayout.EAST);

        encabezado.add(titulo, BorderLayout.WEST);
        encabezado.add(usuario, BorderLayout.EAST);
        return encabezado;
    }

    private JPanel crearIndicadores() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 18, 0));
        panel.setOpaque(false);
        panel.add(dato("Ventas del dia", MONEDA.format(totalVentasRecientes()), "+15% vs ayer", "chart", ROJO, new Color(255, 226, 228)));
        panel.add(dato("Productos bajos", String.valueOf(productosBajos()), "Requieren atencion", "box", NARANJA, new Color(255, 237, 222)));
        panel.add(dato("Clientes registrados", String.valueOf(clienteDAO.obtenerClientesFrecuentes().size()), "Total de clientes", "user", AZUL, new Color(229, 235, 255)));
        return panel;
    }

    private JPanel crearVentas() {
        JPanel panel = panelBase("Ventas");
        JPanel cuerpo = new JPanel(new GridLayout(1, 2, 18, 0));
        cuerpo.setOpaque(false);

        JPanel productos = tarjeta("Buscar y agregar productos");
        JTextField buscador = campo("Buscar producto para vender");
        JButton buscar = botonPrimario("Buscar");
        buscar.addActionListener(event -> cargarProductosVenta(productoDAO.buscar(buscador.getText())));
        JPanel barra = new JPanel(new BorderLayout(10, 0));
        barra.setOpaque(false);
        barra.add(buscador, BorderLayout.CENTER);
        barra.add(buscar, BorderLayout.EAST);
        listaProductosVenta.setOpaque(false);
        cargarProductosVenta(productoDAO.obtenerTodos());
        productos.add(barra, BorderLayout.NORTH);
        productos.add(new JScrollPane(listaProductosVenta), BorderLayout.CENTER);

        JPanel carrito = tarjeta("Ticket de venta");
        tablaCarrito = tabla(modeloCarrito);
        carrito.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);
        carrito.add(crearPieVenta(), BorderLayout.SOUTH);

        cuerpo.add(productos);
        cuerpo.add(carrito);
        panel.add(cuerpo, BorderLayout.CENTER);
        panel.add(crearVentasRecientes(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPieVenta() {
        JPanel pie = new JPanel(new BorderLayout(0, 10));
        pie.setOpaque(false);
        JPanel total = new JPanel(new BorderLayout());
        total.setOpaque(false);
        JLabel textoTotal = new JLabel("Total");
        textoTotal.setFont(new Font("Segoe UI", Font.BOLD, 20));
        totalCarrito.setFont(new Font("Segoe UI", Font.BOLD, 28));
        totalCarrito.setForeground(ROJO);
        total.add(textoTotal, BorderLayout.WEST);
        total.add(totalCarrito, BorderLayout.EAST);

        JPanel botones = new JPanel(new GridLayout(1, 4, 10, 0));
        botones.setOpaque(false);
        JButton descuento = botonSecundario("Descuento");
        descuento.addActionListener(event -> aplicarDescuento());
        JButton ticket = botonSecundario("Ver ticket");
        ticket.addActionListener(event -> mostrarTicket());
        JButton quitar = botonSecundario("Quitar");
        quitar.addActionListener(event -> quitarDelCarrito());
        JButton finalizar = botonPrimario("Guardar BD");
        finalizar.addActionListener(event -> finalizarVenta());
        botones.add(descuento);
        botones.add(ticket);
        botones.add(quitar);
        botones.add(finalizar);

        pie.add(total, BorderLayout.NORTH);
        pie.add(botones, BorderLayout.SOUTH);
        return pie;
    }

    private JPanel crearInventario() {
        JPanel panel = panelBase("Inventario");
        JPanel barra = new JPanel(new BorderLayout(12, 0));
        barra.setOpaque(false);
        JTextField buscador = campo("Buscar por producto o categoria");
        JButton buscar = botonPrimario("Buscar");
        buscar.addActionListener(event -> cargarInventario(productoDAO.buscar(buscador.getText())));
        JButton agregar = botonSecundario("Agregar producto");
        agregar.addActionListener(event -> agregarProducto());
        JButton editar = botonSecundario("Editar producto");
        editar.addActionListener(event -> editarProducto());
        JButton borrar = botonSecundario("Borrar producto");
        borrar.addActionListener(event -> borrarProducto());
        barra.add(buscador, BorderLayout.CENTER);
        JPanel acciones = new JPanel(new GridLayout(1, 4, 8, 0));
        acciones.setOpaque(false);
        acciones.add(buscar);
        acciones.add(agregar);
        acciones.add(editar);
        acciones.add(borrar);
        barra.add(acciones, BorderLayout.EAST);
        tablaInventario = tabla(modeloInventario);
        JPanel cuerpo = new JPanel(new BorderLayout(0, 12));
        cuerpo.setOpaque(false);
        cuerpo.add(barra, BorderLayout.NORTH);
        cuerpo.add(new JScrollPane(tablaInventario), BorderLayout.CENTER);
        panel.add(cuerpo, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearClientes() {
        cargarClientes(clienteDAO.obtenerClientesFrecuentes());
        return panelTabla("Clientes", "Buscar cliente por nombre, telefono o RFC", modeloClientes,
                () -> cargarClientes(clienteDAO.buscar("")),
                () -> agregarCliente(),
                () -> editarCliente(),
                () -> borrarCliente(),
                texto -> cargarClientes(clienteDAO.buscar(texto)));
    }

    private JPanel crearProveedores() {
        cargarProveedores(proveedorDAO.obtenerTodos());
        return panelTabla("Proveedores", "Buscar proveedor por nombre, RFC o producto", modeloProveedores,
                () -> cargarProveedores(proveedorDAO.obtenerTodos()),
                () -> agregarProveedor(),
                () -> editarProveedor(),
                () -> borrarProveedor(),
                texto -> cargarProveedores(proveedorDAO.buscar(texto)));
    }

    private JPanel crearEmpleados() {
        cargarEmpleados(empleadoDAO.obtenerTodos());
        return panelTabla("Empleados", "Buscar empleado por nombre, funcion o acceso", modeloEmpleados,
                () -> cargarEmpleados(empleadoDAO.obtenerTodos()),
                () -> agregarEmpleado(),
                () -> editarEmpleado(),
                () -> borrarEmpleado(),
                texto -> cargarEmpleados(empleadoDAO.buscar(texto)));
    }

    private JPanel panelTabla(String titulo, String placeholder, DefaultTableModel modelo, Runnable recargar,
                              Runnable agregar, Runnable editar, Runnable borrar, java.util.function.Consumer<String> buscarAccion) {
        JPanel panel = panelBase(titulo);
        JPanel barra = new JPanel(new BorderLayout(10, 0));
        barra.setOpaque(false);
        JTextField buscador = campo(placeholder);
        JButton buscar = botonPrimario("Buscar");
        buscar.addActionListener(event -> buscarAccion.accept(buscador.getText()));
        JButton nuevo = botonSecundario("Agregar");
        nuevo.addActionListener(event -> agregar.run());
        JButton editarBoton = botonSecundario("Editar");
        editarBoton.addActionListener(event -> editar.run());
        JButton borrarBoton = botonSecundario("Borrar");
        borrarBoton.addActionListener(event -> borrar.run());
        JButton actualizar = botonSecundario("Actualizar");
        actualizar.addActionListener(event -> recargar.run());
        JPanel acciones = new JPanel(new GridLayout(1, 5, 8, 0));
        acciones.setOpaque(false);
        acciones.add(buscar);
        acciones.add(nuevo);
        acciones.add(editarBoton);
        acciones.add(borrarBoton);
        acciones.add(actualizar);
        barra.add(buscador, BorderLayout.CENTER);
        barra.add(acciones, BorderLayout.EAST);
        JTable tablaDatos = tabla(modelo);
        if ("Clientes".equals(titulo)) {
            tablaClientes = tablaDatos;
        } else if ("Proveedores".equals(titulo)) {
            tablaProveedores = tablaDatos;
        } else if ("Empleados".equals(titulo)) {
            tablaEmpleados = tablaDatos;
        }
        JPanel cuerpo = new JPanel(new BorderLayout(0, 12));
        cuerpo.setOpaque(false);
        cuerpo.add(barra, BorderLayout.NORTH);
        cuerpo.add(new JScrollPane(tablaDatos), BorderLayout.CENTER);
        panel.add(cuerpo, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearVentasRecientes() {
        JPanel panel = tarjeta("Ventas registradas en BD");
        panel.setPreferredSize(new Dimension(1, 175));
        panel.add(new JScrollPane(tabla(modeloVentas)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelBase(String titulo) {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        JLabel label = new JLabel(titulo);
        label.setFont(new Font("Segoe UI", Font.BOLD, 30));
        label.setForeground(TEXTO);
        reloj.setFont(new Font("Segoe UI", Font.BOLD, 14));
        reloj.setForeground(TEXTO_SUAVE);
        encabezado.add(label, BorderLayout.WEST);
        encabezado.add(reloj, BorderLayout.EAST);
        panel.add(encabezado, BorderLayout.PAGE_START);
        return panel;
    }

    private JPanel tarjeta(String titulo) {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDE, 1, 8),
                new EmptyBorder(18, 18, 18, 18)));
        JLabel label = new JLabel(titulo);
        label.setFont(new Font("Segoe UI", Font.BOLD, 20));
        label.setForeground(TEXTO);
        panel.add(label, BorderLayout.NORTH);
        return panel;
    }

    private JPanel tarjetaAccion(String titulo, String texto, String vista, String icono, Color color, Color fondoIcono) {
        JPanel tarjeta = new JPanel(new BorderLayout(14, 0));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDE, 1, 8),
                new EmptyBorder(22, 18, 18, 18)));

        JLabel iconoLabel = new JLabel(new CircleIcon(icono, 82, color, fondoIcono));
        tarjeta.add(iconoLabel, BorderLayout.WEST);

        JPanel contenidoTarjeta = new JPanel(new BorderLayout(0, 14));
        contenidoTarjeta.setOpaque(false);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel tituloLabel = new JLabel(titulo);
        tituloLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        tituloLabel.setForeground(TEXTO);
        JLabel parrafo = parrafo(texto);
        parrafo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        textos.add(Box.createVerticalStrut(8));
        textos.add(tituloLabel);
        textos.add(Box.createVerticalStrut(10));
        textos.add(parrafo);

        JButton boton = botonPrimario("Abrir");
        boton.setPreferredSize(new Dimension(1, 40));
        boton.addActionListener(event -> {
            tarjetas.show(contenido, vista);
            actualizarMenu(vista);
        });
        contenidoTarjeta.add(textos, BorderLayout.CENTER);
        contenidoTarjeta.add(boton, BorderLayout.SOUTH);
        tarjeta.add(contenidoTarjeta, BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel dato(String titulo, String valor, String detalle, String icono, Color color, Color fondoIcono) {
        JPanel panel = new JPanel(new BorderLayout(18, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDE, 1, 8),
                new EmptyBorder(20, 18, 18, 18)));
        panel.add(new JLabel(new CircleIcon(icono, 68, color, fondoIcono)), BorderLayout.WEST);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(titulo);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setForeground(TEXTO);
        JLabel v = new JLabel(valor);
        v.setFont(new Font("Segoe UI", Font.BOLD, 22));
        v.setForeground(color);
        JLabel d = new JLabel(detalle);
        d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        d.setForeground(TEXTO_SUAVE);
        textos.add(t);
        textos.add(Box.createVerticalStrut(6));
        textos.add(v);
        textos.add(Box.createVerticalStrut(4));
        textos.add(d);
        panel.add(textos, BorderLayout.CENTER);
        return panel;
    }

    private double totalVentasRecientes() {
        double total = 0;
        for (Venta venta : ventaDAO.obtenerRecientes()) {
            total += venta.getTotal();
        }
        return total;
    }

    private int productosBajos() {
        int bajos = 0;
        for (Producto producto : productoDAO.obtenerTodos()) {
            if (producto.getStock() <= 5) {
                bajos++;
            }
        }
        return bajos;
    }

    private JLabel parrafo(String texto) {
        JLabel label = new JLabel("<html>" + texto + "</html>");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        label.setForeground(new Color(65, 65, 65));
        return label;
    }

    private JTextField campo(String texto) {
        JTextField campo = new JTextField(texto);
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 220, 210)),
                new EmptyBorder(10, 12, 10, 12)));
        campo.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent event) {
                if (campo.getText().equals(texto)) {
                    campo.setText("");
                }
            }
        });
        return campo;
    }

    private JButton botonLista(String texto) {
        JButton boton = new JButton(texto);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        boton.setForeground(TEXTO);
        boton.setBackground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private JButton botonPrimario(String texto) {
        JButton boton = botonBase(texto);
        boton.setBackground(ROJO);
        boton.setForeground(Color.WHITE);
        boton.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(ROJO, 1, 7),
                new EmptyBorder(11, 16, 11, 16)));
        return boton;
    }

    private JButton botonSecundario(String texto) {
        JButton boton = botonBase(texto);
        boton.setBackground(Color.WHITE);
        boton.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDE, 1, 7),
                new EmptyBorder(11, 16, 11, 16)));
        return boton;
    }

    private JButton botonBase(String texto) {
        JButton boton = new RoundButton(texto, 7);
        boton.setForeground(Color.BLACK);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        boton.setFocusPainted(false);
        boton.setContentAreaFilled(false);
        boton.setOpaque(false);
        boton.setBorder(new EmptyBorder(11, 16, 11, 16));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private JTable tabla(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(34);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabla.getTableHeader().setBackground(new Color(255, 244, 245));
        tabla.getTableHeader().setForeground(TEXTO);
        tabla.setGridColor(BORDE);
        return tabla;
    }

    private DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void cargarInventario(List<Producto> productos) {
        modeloInventario.setRowCount(0);
        for (Producto producto : productos) {
            modeloInventario.addRow(new Object[]{
                    producto.getId(),
                    producto.getNombre(),
                    producto.getCategoria(),
                    MONEDA.format(producto.getPrecio()),
                    producto.getStock()
            });
        }
    }

    private void cargarProductosVenta(List<Producto> productos) {
        listaProductosVenta.removeAll();
        for (Producto producto : productos) {
            int enCarrito = cantidadEnCarrito(producto.getId());
            int disponible = producto.getStock() - enCarrito;
            JButton item = botonLista(producto.getNombre() + "  |  " + MONEDA.format(producto.getPrecio()) + "  |  stock: " + disponible);
            item.addActionListener(event -> agregarAlCarrito(producto));
            item.setEnabled(disponible > 0);
            listaProductosVenta.add(item);
        }
        listaProductosVenta.revalidate();
        listaProductosVenta.repaint();
    }

    private void cargarClientes(List<Cliente> clientes) {
        modeloClientes.setRowCount(0);
        for (Cliente cliente : clientes) {
            modeloClientes.addRow(new Object[]{cliente.getNombre(), cliente.getTelefono(), cliente.getDireccion(), cliente.getRfc(), cliente.getUltimaCompra()});
        }
    }

    private void cargarProveedores(List<Proveedor> proveedores) {
        modeloProveedores.setRowCount(0);
        for (Proveedor proveedor : proveedores) {
            modeloProveedores.addRow(new Object[]{proveedor.getNombre(), proveedor.getDireccion(), proveedor.getRfc(), proveedor.getProductoPrincipal()});
        }
    }

    private void cargarEmpleados(List<Empleado> empleados) {
        modeloEmpleados.setRowCount(0);
        for (Empleado empleado : empleados) {
            modeloEmpleados.addRow(new Object[]{empleado.getNombre(), empleado.getFuncion(), empleado.getAcceso(), empleado.getTurno()});
        }
    }

    private void cargarVentas() {
        modeloVentas.setRowCount(0);
        for (Venta venta : ventaDAO.obtenerRecientes()) {
            modeloVentas.addRow(new Object[]{venta.getFolio(), venta.getCliente(), MONEDA.format(venta.getTotal()), venta.getEstado()});
        }
    }

    private void agregarAlCarrito(Producto producto) {
        if (cantidadEnCarrito(producto.getId()) >= producto.getStock()) {
            JOptionPane.showMessageDialog(this, "Producto sin stock disponible.");
            return;
        }
        subtotalActual += producto.getPrecio();
        int filaExistente = buscarFilaCarrito(producto.getId());
        if (filaExistente >= 0) {
            int cantidad = (int) modeloCarrito.getValueAt(filaExistente, 3) + 1;
            modeloCarrito.setValueAt(cantidad, filaExistente, 3);
            modeloCarrito.setValueAt(MONEDA.format(producto.getPrecio() * cantidad), filaExistente, 4);
        } else {
            modeloCarrito.addRow(new Object[]{producto.getId(), producto.getNombre(), producto.getPrecio(), 1, MONEDA.format(producto.getPrecio())});
        }
        recalcularTotal();
        cargarProductosVenta(productoDAO.obtenerTodos());
    }

    private int cantidadEnCarrito(int idProducto) {
        int fila = buscarFilaCarrito(idProducto);
        return fila >= 0 ? (int) modeloCarrito.getValueAt(fila, 3) : 0;
    }

    private int buscarFilaCarrito(int idProducto) {
        for (int i = 0; i < modeloCarrito.getRowCount(); i++) {
            if ((int) modeloCarrito.getValueAt(i, 0) == idProducto) {
                return i;
            }
        }
        return -1;
    }

    private void quitarDelCarrito() {
        if (tablaCarrito == null || tablaCarrito.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto del ticket para quitarlo.");
            return;
        }
        if (!pedirContrasena()) {
            JOptionPane.showMessageDialog(this, "Contrasena incorrecta.");
            return;
        }

        int fila = tablaCarrito.convertRowIndexToModel(tablaCarrito.getSelectedRow());
        int idProducto = (int) modeloCarrito.getValueAt(fila, 0);
        Producto producto = buscarProductoPorId(idProducto);
        if (producto != null) {
            subtotalActual -= producto.getPrecio();
            if (subtotalActual < 0) {
                subtotalActual = 0;
            }
            int cantidad = (int) modeloCarrito.getValueAt(fila, 3);
            if (cantidad > 1) {
                int nuevaCantidad = cantidad - 1;
                modeloCarrito.setValueAt(nuevaCantidad, fila, 3);
                modeloCarrito.setValueAt(MONEDA.format(producto.getPrecio() * nuevaCantidad), fila, 4);
            } else {
                modeloCarrito.removeRow(fila);
            }
        } else {
            modeloCarrito.removeRow(fila);
        }
        recalcularTotal();
        cargarProductosVenta(productoDAO.obtenerTodos());
    }

    private Producto buscarProductoPorId(int id) {
        for (Producto producto : productoDAO.obtenerTodos()) {
            if (producto.getId() == id) {
                return producto;
            }
        }
        return null;
    }

    private boolean pedirContrasena() {
        JPasswordField campo = new JPasswordField();
        int opcion = JOptionPane.showConfirmDialog(this, campo, "Contrasena para modificar ticket", JOptionPane.OK_CANCEL_OPTION);
        return opcion == JOptionPane.OK_OPTION && CONTRASENA_ADMIN.equals(new String(campo.getPassword()));
    }

    private void agregarProducto() {
        JTextField nombre = campoVacio();
        JTextField categoria = campoVacio();
        JTextField precio = campoVacio();
        JTextField stock = campoVacio();
        JTextField color = campoVacio();
        JPanel formulario = formulario(
                "Nombre", nombre,
                "Categoria", categoria,
                "Precio", precio,
                "Stock", stock,
                "Color", color
        );
        if (JOptionPane.showConfirmDialog(this, formulario, "Agregar producto", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                if (!validarProducto(nombre, categoria, precio, stock, color)) {
                    return;
                }
                productoDAO.agregar(new Producto(0, texto(nombre), texto(categoria),
                        Double.parseDouble(texto(precio)), Integer.parseInt(texto(stock)), texto(color)));
                refrescarProductos();
            } catch (NumberFormatException exception) {
                JOptionPane.showMessageDialog(this, "Precio y stock deben ser numeros validos y no negativos.", "Datos invalidos", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void editarProducto() {
        int fila = filaSeleccionada(tablaInventario, "Selecciona un producto para editar.");
        if (fila < 0) {
            return;
        }
        int id = (int) modeloInventario.getValueAt(fila, 0);
        Producto producto = buscarProductoPorId(id);
        if (producto == null) {
            JOptionPane.showMessageDialog(this, "No se encontro el producto en la base de datos.");
            return;
        }
        JTextField nombre = campoVacio(producto.getNombre());
        JTextField categoria = campoVacio(producto.getCategoria());
        JTextField precio = campoVacio(String.valueOf(producto.getPrecio()));
        JTextField stock = campoVacio(String.valueOf(producto.getStock()));
        JTextField color = campoVacio(producto.getColor());
        JPanel formulario = formulario("Nombre", nombre, "Categoria", categoria, "Precio", precio, "Stock", stock, "Color", color);
        if (JOptionPane.showConfirmDialog(this, formulario, "Editar producto", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                if (!validarProducto(nombre, categoria, precio, stock, color)) {
                    return;
                }
                productoDAO.editar(new Producto(id, texto(nombre), texto(categoria),
                        Double.parseDouble(texto(precio)), Integer.parseInt(texto(stock)), texto(color)));
                refrescarProductos();
            } catch (NumberFormatException exception) {
                JOptionPane.showMessageDialog(this, "Precio y stock deben ser numeros validos y no negativos.", "Datos invalidos", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void borrarProducto() {
        int fila = filaSeleccionada(tablaInventario, "Selecciona un producto para borrar.");
        if (fila < 0) {
            return;
        }
        int id = (int) modeloInventario.getValueAt(fila, 0);
        if (JOptionPane.showConfirmDialog(this, "Borrar el producto seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            productoDAO.borrar(id);
            refrescarProductos();
        }
    }

    private void refrescarProductos() {
        cargarInventario(productoDAO.obtenerTodos());
        cargarProductosVenta(productoDAO.obtenerTodos());
    }

    private void agregarCliente() {
        JTextField nombre = campoVacio();
        JTextField telefono = campoVacio();
        JTextField direccion = campoVacio();
        JTextField rfc = campoVacio();
        JTextField ultimaCompra = campoVacio();
        JPanel formulario = formulario("Nombre", nombre, "Telefono", telefono, "Direccion", direccion, "RFC", rfc, "Ultima compra", ultimaCompra);
        if (JOptionPane.showConfirmDialog(this, formulario, "Agregar cliente", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            if (!validarCamposObligatorios("cliente", "Nombre", nombre, "Telefono", telefono, "Direccion", direccion, "RFC", rfc)) {
                return;
            }
            clienteDAO.agregar(new Cliente(texto(nombre), texto(telefono), texto(direccion), texto(rfc), texto(ultimaCompra)));
            cargarClientes(clienteDAO.obtenerClientesFrecuentes());
        }
    }

    private void editarCliente() {
        int fila = filaSeleccionada(tablaClientes, "Selecciona un cliente para editar.");
        if (fila < 0) {
            return;
        }
        String rfcOriginal = valor(modeloClientes, fila, 3);
        JTextField nombre = campoVacio(valor(modeloClientes, fila, 0));
        JTextField telefono = campoVacio(valor(modeloClientes, fila, 1));
        JTextField direccion = campoVacio(valor(modeloClientes, fila, 2));
        JTextField rfc = campoVacio(rfcOriginal);
        JTextField ultimaCompra = campoVacio(valor(modeloClientes, fila, 4));
        JPanel formulario = formulario("Nombre", nombre, "Telefono", telefono, "Direccion", direccion, "RFC", rfc, "Ultima compra", ultimaCompra);
        if (JOptionPane.showConfirmDialog(this, formulario, "Editar cliente", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            if (!validarCamposObligatorios("cliente", "Nombre", nombre, "Telefono", telefono, "Direccion", direccion, "RFC", rfc)) {
                return;
            }
            clienteDAO.editar(rfcOriginal, new Cliente(texto(nombre), texto(telefono), texto(direccion), texto(rfc), texto(ultimaCompra)));
            cargarClientes(clienteDAO.obtenerClientesFrecuentes());
        }
    }

    private void borrarCliente() {
        int fila = filaSeleccionada(tablaClientes, "Selecciona un cliente para borrar.");
        if (fila < 0) {
            return;
        }
        String rfc = valor(modeloClientes, fila, 3);
        if (JOptionPane.showConfirmDialog(this, "Borrar el cliente seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            clienteDAO.borrar(rfc);
            cargarClientes(clienteDAO.obtenerClientesFrecuentes());
        }
    }

    private void agregarProveedor() {
        JTextField nombre = campoVacio();
        JTextField direccion = campoVacio();
        JTextField rfc = campoVacio();
        JTextField producto = campoVacio();
        JPanel formulario = formulario("Nombre", nombre, "Direccion", direccion, "RFC", rfc, "Producto", producto);
        if (JOptionPane.showConfirmDialog(this, formulario, "Agregar proveedor", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            if (!validarCamposObligatorios("proveedor", "Nombre", nombre, "Direccion", direccion, "RFC", rfc, "Producto", producto)) {
                return;
            }
            proveedorDAO.agregar(new Proveedor(texto(nombre), texto(direccion), texto(rfc), texto(producto)));
            cargarProveedores(proveedorDAO.obtenerTodos());
        }
    }

    private void editarProveedor() {
        int fila = filaSeleccionada(tablaProveedores, "Selecciona un proveedor para editar.");
        if (fila < 0) {
            return;
        }
        String rfcOriginal = valor(modeloProveedores, fila, 2);
        JTextField nombre = campoVacio(valor(modeloProveedores, fila, 0));
        JTextField direccion = campoVacio(valor(modeloProveedores, fila, 1));
        JTextField rfc = campoVacio(rfcOriginal);
        JTextField producto = campoVacio(valor(modeloProveedores, fila, 3));
        JPanel formulario = formulario("Nombre", nombre, "Direccion", direccion, "RFC", rfc, "Producto", producto);
        if (JOptionPane.showConfirmDialog(this, formulario, "Editar proveedor", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            if (!validarCamposObligatorios("proveedor", "Nombre", nombre, "Direccion", direccion, "RFC", rfc, "Producto", producto)) {
                return;
            }
            proveedorDAO.editar(rfcOriginal, new Proveedor(texto(nombre), texto(direccion), texto(rfc), texto(producto)));
            cargarProveedores(proveedorDAO.obtenerTodos());
        }
    }

    private void borrarProveedor() {
        int fila = filaSeleccionada(tablaProveedores, "Selecciona un proveedor para borrar.");
        if (fila < 0) {
            return;
        }
        String rfc = valor(modeloProveedores, fila, 2);
        if (JOptionPane.showConfirmDialog(this, "Borrar el proveedor seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            proveedorDAO.borrar(rfc);
            cargarProveedores(proveedorDAO.obtenerTodos());
        }
    }

    private void agregarEmpleado() {
        JTextField nombre = campoVacio();
        JTextField funcion = campoVacio();
        JTextField acceso = campoVacio();
        JTextField turno = campoVacio();
        JPanel formulario = formulario("Nombre", nombre, "Funcion", funcion, "Acceso", acceso, "Turno", turno);
        if (JOptionPane.showConfirmDialog(this, formulario, "Agregar empleado", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            if (!validarCamposObligatorios("empleado", "Nombre", nombre, "Funcion", funcion, "Acceso", acceso, "Turno", turno)) {
                return;
            }
            empleadoDAO.agregar(new Empleado(texto(nombre), texto(funcion), texto(acceso), texto(turno)));
            cargarEmpleados(empleadoDAO.obtenerTodos());
        }
    }

    private void editarEmpleado() {
        int fila = filaSeleccionada(tablaEmpleados, "Selecciona un empleado para editar.");
        if (fila < 0) {
            return;
        }
        String nombreOriginal = valor(modeloEmpleados, fila, 0);
        JTextField nombre = campoVacio(nombreOriginal);
        JTextField funcion = campoVacio(valor(modeloEmpleados, fila, 1));
        JTextField acceso = campoVacio(valor(modeloEmpleados, fila, 2));
        JTextField turno = campoVacio(valor(modeloEmpleados, fila, 3));
        JPanel formulario = formulario("Nombre", nombre, "Funcion", funcion, "Acceso", acceso, "Turno", turno);
        if (JOptionPane.showConfirmDialog(this, formulario, "Editar empleado", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            if (!validarCamposObligatorios("empleado", "Nombre", nombre, "Funcion", funcion, "Acceso", acceso, "Turno", turno)) {
                return;
            }
            empleadoDAO.editar(nombreOriginal, new Empleado(texto(nombre), texto(funcion), texto(acceso), texto(turno)));
            cargarEmpleados(empleadoDAO.obtenerTodos());
        }
    }

    private void borrarEmpleado() {
        int fila = filaSeleccionada(tablaEmpleados, "Selecciona un empleado para borrar.");
        if (fila < 0) {
            return;
        }
        String nombre = valor(modeloEmpleados, fila, 0);
        if (JOptionPane.showConfirmDialog(this, "Borrar el empleado seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            empleadoDAO.borrar(nombre);
            cargarEmpleados(empleadoDAO.obtenerTodos());
        }
    }

    private JTextField campoVacio() {
        return campoVacio("");
    }

    private JTextField campoVacio(String texto) {
        JTextField campo = new JTextField(texto);
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return campo;
    }

    private boolean validarProducto(JTextField nombre, JTextField categoria, JTextField precio, JTextField stock, JTextField color) {
        if (!validarCamposObligatorios("producto", "Nombre", nombre, "Categoria", categoria, "Precio", precio, "Stock", stock, "Color", color)) {
            return false;
        }
        try {
            double precioCapturado = Double.parseDouble(texto(precio));
            int stockCapturado = Integer.parseInt(texto(stock));
            if (precioCapturado < 0 || stockCapturado < 0) {
                JOptionPane.showMessageDialog(this, "El precio y el stock no pueden ser negativos.", "Datos invalidos", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            return true;
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "Precio y stock deben ser numeros validos y no negativos.", "Datos invalidos", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }

    private boolean validarCamposObligatorios(String entidad, Object... campos) {
        for (int i = 0; i < campos.length; i += 2) {
            String etiqueta = campos[i].toString();
            JTextField campo = (JTextField) campos[i + 1];
            if (texto(campo).isEmpty()) {
                JOptionPane.showMessageDialog(this, "El campo " + etiqueta + " es obligatorio para guardar el " + entidad + ".", "Campo obligatorio", JOptionPane.WARNING_MESSAGE);
                campo.requestFocusInWindow();
                return false;
            }
        }
        return true;
    }

    private String texto(JTextField campo) {
        return campo.getText().trim();
    }

    private int filaSeleccionada(JTable tabla, String mensaje) {
        if (tabla == null || tabla.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, mensaje);
            return -1;
        }
        return tabla.convertRowIndexToModel(tabla.getSelectedRow());
    }

    private String valor(DefaultTableModel modelo, int fila, int columna) {
        Object valor = modelo.getValueAt(fila, columna);
        return valor == null ? "" : valor.toString();
    }

    private JPanel formulario(Object... elementos) {
        JPanel panel = new JPanel(new GridLayout(elementos.length / 2, 2, 10, 10));
        for (int i = 0; i < elementos.length; i += 2) {
            panel.add(new JLabel(elementos[i].toString()));
            panel.add((Component) elementos[i + 1]);
        }
        return panel;
    }

    private void aplicarDescuento() {
        if (modeloCarrito.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Agrega productos antes de descontar.");
            return;
        }
        if (descuentoAplicado) {
            JOptionPane.showMessageDialog(this, "El descuento ya fue aplicado.");
            return;
        }
        descuentoAplicado = true;
        recalcularTotal();
        JOptionPane.showMessageDialog(this, "Descuento del 10% aplicado.");
    }

    private void recalcularTotal() {
        totalActual = subtotalActual - calcularDescuento();
        totalCarrito.setText(MONEDA.format(totalActual));
    }

    private double calcularDescuento() {
        return descuentoAplicado ? subtotalActual * 0.10 : 0;
    }

    private void mostrarTicket() {
        if (modeloCarrito.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay productos en el ticket.");
            return;
        }
        StringBuilder ticket = new StringBuilder("TIENDAS 4 BABYS\nLos mejores precios cerca de ti\n\n");
        ticket.append("Fecha: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        ticket.append("Cliente: Mostrador\n\n");
        for (int i = 0; i < modeloCarrito.getRowCount(); i++) {
            ticket.append(modeloCarrito.getValueAt(i, 1))
                    .append(" x")
                    .append(modeloCarrito.getValueAt(i, 3))
                    .append("  ")
                    .append(modeloCarrito.getValueAt(i, 4))
                    .append("\n");
        }
        ticket.append("\nSubtotal: ").append(MONEDA.format(subtotalActual));
        ticket.append("\nDescuento: ").append(MONEDA.format(calcularDescuento()));
        ticket.append("\nTotal: ").append(MONEDA.format(totalActual));
        if (descuentoAplicado) {
            ticket.append("\nDescuento aplicado: 10%");
        }
        JOptionPane.showMessageDialog(this, ticket.toString(), "Ticket", JOptionPane.INFORMATION_MESSAGE);
    }

    private void finalizarVenta() {
        if (modeloCarrito.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Agrega productos antes de guardar en BD.");
            return;
        }
        String folio = "BB-" + DateTimeFormatter.ofPattern("HHmmss").format(LocalDateTime.now());
        try {
            ventaDAO.registrar(new Venta(folio, "Mostrador", subtotalActual, calcularDescuento(), totalActual, "Pagada"), obtenerDetallesVenta());
        } catch (IllegalStateException exception) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar la venta: " + exception.getCause().getMessage());
            refrescarProductos();
            return;
        }
        cargarVentas();
        modeloCarrito.setRowCount(0);
        subtotalActual = 0;
        totalActual = 0;
        descuentoAplicado = false;
        totalCarrito.setText(MONEDA.format(0));
        refrescarProductos();
        JOptionPane.showMessageDialog(this, "Venta " + folio + " guardada en la base de datos DAO.");
    }

    private List<VentaDetalle> obtenerDetallesVenta() {
        List<VentaDetalle> detalles = new ArrayList<>();
        for (int i = 0; i < modeloCarrito.getRowCount(); i++) {
            detalles.add(new VentaDetalle(
                    (int) modeloCarrito.getValueAt(i, 0),
                    modeloCarrito.getValueAt(i, 1).toString(),
                    (int) modeloCarrito.getValueAt(i, 3),
                    (double) modeloCarrito.getValueAt(i, 2)
            ));
        }
        return detalles;
    }

    private static class RoundedBorder extends javax.swing.border.AbstractBorder {
        private final Color color;
        private final int grosor;
        private final int radio;

        RoundedBorder(Color color, int grosor, int radio) {
            this.color = color;
            this.grosor = grosor;
            this.radio = radio;
        }

        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(grosor));
            g2.drawRoundRect(x, y, width - grosor, height - grosor, radio, radio);
            g2.dispose();
        }

        public Insets getBorderInsets(Component c) {
            return new Insets(grosor, grosor, grosor, grosor);
        }

        public Insets getBorderInsets(Component c, Insets insets) {
            insets.left = grosor;
            insets.right = grosor;
            insets.top = grosor;
            insets.bottom = grosor;
            return insets;
        }
    }

    private static class RoundButton extends JButton {
        private final int radio;

        RoundButton(String texto, int radio) {
            super(texto);
            this.radio = radio;
            setContentAreaFilled(false);
            setOpaque(false);
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radio, radio);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class BrandIcon implements javax.swing.Icon {
        private final int size;

        BrandIcon(int size) {
            this.size = size;
        }

        public int getIconWidth() {
            return size;
        }

        public int getIconHeight() {
            return size;
        }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(ROJO);
            g2.fillOval(x, y, size, size);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, size / 3));
            String arriba = "BB";
            String abajo = "BB";
            java.awt.FontMetrics fm = g2.getFontMetrics();
            int textoAncho = fm.stringWidth(arriba);
            g2.drawString(arriba, x + (size - textoAncho) / 2, y + size / 2 - 4);
            g2.drawString(abajo, x + (size - textoAncho) / 2, y + size - size / 5);
            g2.dispose();
        }
    }

    private static class CircleIcon implements javax.swing.Icon {
        private final String tipo;
        private final int size;
        private final Color color;
        private final Color fondo;

        CircleIcon(String tipo, int size, Color color, Color fondo) {
            this.tipo = tipo;
            this.size = size;
            this.color = color;
            this.fondo = fondo;
        }

        public int getIconWidth() {
            return size;
        }

        public int getIconHeight() {
            return size;
        }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fondo);
            g2.fillOval(x, y, size, size);
            new LineIcon(tipo, size / 2, color).paintIcon(c, g2, x + size / 4, y + size / 4);
            g2.dispose();
        }
    }

    private static class LineIcon implements javax.swing.Icon {
        private final String tipo;
        private final int size;
        private final Color color;

        LineIcon(String tipo, int size, Color color) {
            this.tipo = tipo;
            this.size = size;
            this.color = color;
        }

        public int getIconWidth() {
            return size;
        }

        public int getIconHeight() {
            return size;
        }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(Math.max(2, size / 12), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if ("home".equals(tipo)) {
                g2.drawLine(x + size / 2, y + 3, x + 3, y + size / 2);
                g2.drawLine(x + size / 2, y + 3, x + size - 3, y + size / 2);
                g2.drawRect(x + size / 4, y + size / 2, size / 2, size / 3);
            } else if ("cart".equals(tipo)) {
                g2.drawLine(x + 3, y + 5, x + 7, y + 5);
                g2.drawLine(x + 7, y + 5, x + 10, y + size - 8);
                g2.drawLine(x + 10, y + size - 8, x + size - 5, y + size - 8);
                g2.drawLine(x + 11, y + 9, x + size - 4, y + 9);
                g2.drawLine(x + size - 4, y + 9, x + size - 7, y + size - 11);
                g2.drawOval(x + 9, y + size - 6, 3, 3);
                g2.drawOval(x + size - 8, y + size - 6, 3, 3);
            } else if ("box".equals(tipo)) {
                int q = size / 4;
                g2.drawRect(x + q, y + q, size / 2, size / 2);
                g2.drawLine(x + q, y + q, x + size / 2, y + 3);
                g2.drawLine(x + size - q, y + q, x + size / 2, y + 3);
                g2.drawLine(x + size - q, y + size - q, x + size - 3, y + size / 2);
                g2.drawLine(x + size - q, y + q, x + size - 3, y + size / 2);
            } else if ("user".equals(tipo)) {
                g2.drawOval(x + size / 3, y + 3, size / 3, size / 3);
                g2.drawRoundRect(x + size / 5, y + size / 2, size * 3 / 5, size / 3, size / 3, size / 3);
            } else if ("users".equals(tipo)) {
                g2.drawOval(x + size / 3, y + 2, size / 3, size / 3);
                g2.drawRoundRect(x + size / 4, y + size / 2, size / 2, size / 3, size / 3, size / 3);
                g2.drawArc(x + 2, y + size / 3, size / 3, size / 2, 100, 160);
                g2.drawArc(x + size * 2 / 3, y + size / 3, size / 3, size / 2, -80, 160);
            } else if ("truck".equals(tipo)) {
                g2.drawRect(x + 3, y + size / 3, size / 2, size / 3);
                g2.drawRect(x + size / 2, y + size / 2, size / 3, size / 6);
                g2.drawOval(x + 6, y + size - 7, 5, 5);
                g2.drawOval(x + size - 10, y + size - 7, 5, 5);
            } else if ("db".equals(tipo)) {
                g2.drawOval(x + size / 5, y + 4, size * 3 / 5, size / 4);
                g2.drawLine(x + size / 5, y + size / 6, x + size / 5, y + size - 7);
                g2.drawLine(x + size * 4 / 5, y + size / 6, x + size * 4 / 5, y + size - 7);
                g2.drawOval(x + size / 5, y + size - size / 3, size * 3 / 5, size / 4);
                g2.drawArc(x + size / 5, y + size / 2, size * 3 / 5, size / 4, 0, -180);
            } else if ("receipt".equals(tipo)) {
                g2.drawRoundRect(x + size / 4, y + 3, size / 2, size - 6, 3, 3);
                g2.drawLine(x + size / 3, y + size / 4, x + size * 2 / 3, y + size / 4);
                g2.drawLine(x + size / 3, y + size / 2, x + size / 2, y + size / 2);
                g2.drawString("$", x + size / 2, y + size * 3 / 4);
            } else if ("chart".equals(tipo)) {
                g2.drawLine(x + 4, y + size - 5, x + size - 4, y + size - 5);
                g2.drawLine(x + 4, y + size - 5, x + 4, y + 5);
                g2.drawLine(x + 7, y + size - 10, x + size / 2, y + size / 2);
                g2.drawLine(x + size / 2, y + size / 2, x + size - 5, y + 6);
                g2.drawLine(x + size - 5, y + 6, x + size - 5, y + size / 4);
            } else if ("logout".equals(tipo)) {
                g2.drawLine(x + 4, y + 4, x + 4, y + size - 4);
                g2.drawLine(x + 4, y + 4, x + size / 2, y + 4);
                g2.drawLine(x + 4, y + size - 4, x + size / 2, y + size - 4);
                g2.drawLine(x + size / 2, y + size / 2, x + size - 4, y + size / 2);
                g2.drawLine(x + size - 8, y + size / 3, x + size - 4, y + size / 2);
                g2.drawLine(x + size - 8, y + size * 2 / 3, x + size - 4, y + size / 2);
            } else if ("down".equals(tipo)) {
                g2.drawLine(x + 3, y + size / 3, x + size / 2, y + size * 2 / 3);
                g2.drawLine(x + size - 3, y + size / 3, x + size / 2, y + size * 2 / 3);
            }
            g2.dispose();
        }
    }

    private ImageIcon cargarImagen(String ruta, int ancho, int alto) {
        java.net.URL recurso = getClass().getResource(ruta);
        ImageIcon icono = recurso == null
                ? new ImageIcon("src" + ruta.replace("/", java.io.File.separator))
                : new ImageIcon(recurso);
        Image imagen = icono.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
        return new ImageIcon(imagen);
    }

    private void iniciarReloj() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        Timer timer = new Timer(1000, event -> reloj.setText(LocalDateTime.now().format(formato)));
        timer.start();
    }
}
