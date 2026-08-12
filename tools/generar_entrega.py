from pathlib import Path
import shutil
import zipfile

from reportlab.lib import colors
from reportlab.lib.pagesizes import letter
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import inch
from reportlab.pdfgen import canvas
from reportlab.platypus import (
    Flowable,
    Image,
    PageBreak,
    Paragraph,
    SimpleDocTemplate,
    Spacer,
    Table,
    TableStyle,
)


ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "output" / "pdf"
OUT.mkdir(parents=True, exist_ok=True)

PROJECT = "Sistema de Gestion para Tienda - Tiendas 4 Babys"
STUDENT = "Mardi"
GROUP = "3IRD-G1"
INITIALS = "MRD"
DATE = "Julio 2026"
LOGO = ROOT / "src" / "resources" / "logo-tiendas-4-babys.png"

styles = getSampleStyleSheet()
styles.add(ParagraphStyle(name="CoverTitle", parent=styles["Title"], fontName="Helvetica-Bold", fontSize=24, leading=30, textColor=colors.HexColor("#111827"), alignment=1))
styles.add(ParagraphStyle(name="H1x", parent=styles["Heading1"], fontName="Helvetica-Bold", fontSize=17, textColor=colors.HexColor("#ed1c24"), spaceAfter=10))
styles.add(ParagraphStyle(name="H2x", parent=styles["Heading2"], fontName="Helvetica-Bold", fontSize=13, textColor=colors.HexColor("#111827"), spaceBefore=8, spaceAfter=6))
styles.add(ParagraphStyle(name="Bodyx", parent=styles["BodyText"], fontSize=10, leading=14, textColor=colors.HexColor("#1f2937"), spaceAfter=7))
styles.add(ParagraphStyle(name="Smallx", parent=styles["BodyText"], fontSize=8.5, leading=11, textColor=colors.HexColor("#4b5563")))
styles.add(ParagraphStyle(name="Stepx", parent=styles["BodyText"], fontSize=9.5, leading=13, leftIndent=10, bulletIndent=0, spaceAfter=5))
styles.add(ParagraphStyle(name="TableHead", parent=styles["BodyText"], fontName="Helvetica-Bold", fontSize=8, leading=10, textColor=colors.white))
styles.add(ParagraphStyle(name="TableCell", parent=styles["BodyText"], fontName="Helvetica", fontSize=8, leading=10, textColor=colors.black))


class ScreenMock(Flowable):
    def __init__(self, title, sidebar_active, cards):
        super().__init__()
        self.title = title
        self.sidebar_active = sidebar_active
        self.cards = cards
        self.width = 6.8 * inch
        self.height = 3.55 * inch

    def draw(self):
        c = self.canv
        c.setStrokeColor(colors.HexColor("#d1d5db"))
        c.setFillColor(colors.white)
        c.roundRect(0, 0, self.width, self.height, 8, fill=1, stroke=1)
        c.setFillColor(colors.HexColor("#f8fafc"))
        c.rect(1.35 * inch, 0.02 * inch, self.width - 1.37 * inch, self.height - 0.04 * inch, fill=1, stroke=0)
        c.setFillColor(colors.white)
        c.roundRect(0.15 * inch, 0.18 * inch, 1.05 * inch, self.height - 0.36 * inch, 6, fill=1, stroke=0)
        menu = ["Inicio", "Ventas", "Inventario", "Clientes", "Proveedores", "Empleados"]
        y = self.height - 0.72 * inch
        for item in menu:
            active = item == self.sidebar_active
            c.setFillColor(colors.HexColor("#ed1c24") if active else colors.white)
            c.roundRect(0.27 * inch, y, 0.82 * inch, 0.27 * inch, 4, fill=1, stroke=0)
            c.setFillColor(colors.white if active else colors.HexColor("#111827"))
            c.setFont("Helvetica-Bold", 6.2)
            c.drawString(0.34 * inch, y + 0.09 * inch, item[:13])
            y -= 0.36 * inch
        c.setFillColor(colors.HexColor("#111827"))
        c.setFont("Helvetica-Bold", 14)
        c.drawString(1.58 * inch, self.height - 0.45 * inch, self.title)
        x = 1.58 * inch
        y = self.height - 1.0 * inch
        for i, (heading, lines, color) in enumerate(self.cards):
            card_w = 1.55 * inch
            card_h = 0.8 * inch
            if i and i % 3 == 0:
                x = 1.58 * inch
                y -= 1.0 * inch
            c.setFillColor(colors.white)
            c.roundRect(x, y, card_w, card_h, 6, fill=1, stroke=0)
            c.setFillColor(colors.HexColor(color))
            c.roundRect(x + 0.12 * inch, y + 0.48 * inch, 0.26 * inch, 0.18 * inch, 4, fill=1, stroke=0)
            c.setFillColor(colors.HexColor("#111827"))
            c.setFont("Helvetica-Bold", 7.5)
            c.drawString(x + 0.12 * inch, y + 0.32 * inch, heading)
            c.setFillColor(colors.HexColor("#4b5563"))
            c.setFont("Helvetica", 6.2)
            for j, line in enumerate(lines):
                c.drawString(x + 0.12 * inch, y + (0.18 - j * 0.11) * inch, line)
            x += 1.72 * inch


def footer(c, doc):
    c.saveState()
    c.setFont("Helvetica", 8)
    c.setFillColor(colors.HexColor("#6b7280"))
    c.drawString(0.75 * inch, 0.45 * inch, PROJECT)
    c.drawRightString(7.75 * inch, 0.45 * inch, f"Pagina {doc.page}")
    c.restoreState()


def cover(title, subtitle):
    story = []
    story.append(Spacer(1, 0.55 * inch))
    if LOGO.exists():
        img = Image(str(LOGO), width=1.25 * inch, height=1.25 * inch)
        img.hAlign = "CENTER"
        story.append(img)
        story.append(Spacer(1, 0.25 * inch))
    story.append(Paragraph(title, styles["CoverTitle"]))
    story.append(Paragraph(subtitle, styles["Bodyx"]))
    data = [
        ["Alumno", STUDENT],
        ["Grupo", GROUP],
        ["Iniciales de entrega", INITIALS],
        ["Giro comercial", "Tienda de productos para bebe"],
        ["Tecnologias", "Java Swing, JDBC, MySQL, patron DAO"],
        ["Fecha", DATE],
    ]
    t = Table(data, colWidths=[2.0 * inch, 4.2 * inch])
    t.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (0, -1), colors.HexColor("#fff1f2")),
        ("TEXTCOLOR", (0, 0), (0, -1), colors.HexColor("#991b1b")),
        ("FONTNAME", (0, 0), (-1, -1), "Helvetica"),
        ("FONTNAME", (0, 0), (0, -1), "Helvetica-Bold"),
        ("GRID", (0, 0), (-1, -1), 0.35, colors.HexColor("#e5e7eb")),
        ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
        ("PADDING", (0, 0), (-1, -1), 8),
    ]))
    story.append(Spacer(1, 0.35 * inch))
    story.append(t)
    story.append(PageBreak())
    return story


def p(text):
    return Paragraph(text, styles["Bodyx"])


def h1(text):
    return Paragraph(text, styles["H1x"])


def h2(text):
    return Paragraph(text, styles["H2x"])


def table(data, widths=None):
    contenido = [
        [Paragraph(str(valor).replace("\n", "<br/>"), styles["TableHead" if fila == 0 else "TableCell"])
         for valor in valores]
        for fila, valores in enumerate(data)
    ]
    t = Table(contenido, colWidths=widths, repeatRows=1)
    t.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#ed1c24")),
        ("TEXTCOLOR", (0, 0), (-1, 0), colors.white),
        ("FONTNAME", (0, 0), (-1, 0), "Helvetica-Bold"),
        ("FONTNAME", (0, 1), (-1, -1), "Helvetica"),
        ("FONTSIZE", (0, 0), (-1, -1), 8.5),
        ("GRID", (0, 0), (-1, -1), 0.3, colors.HexColor("#d1d5db")),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("PADDING", (0, 0), (-1, -1), 6),
    ]))
    return t


def build_pdf(filename, story):
    doc = SimpleDocTemplate(str(OUT / filename), pagesize=letter, rightMargin=0.75 * inch, leftMargin=0.75 * inch, topMargin=0.7 * inch, bottomMargin=0.7 * inch)
    doc.build(story, onFirstPage=footer, onLaterPages=footer)


def informe_sql():
    story = cover("Informe de Desarrollo", "Justificacion teorica y tecnica del uso de SQL para la persistencia del sistema.")
    story += [
        h1("Justificacion De Persistencia SQL"),
        p("El sistema utiliza MySQL como base de datos relacional porque permite conservar la informacion del negocio aun despues de cerrar la aplicacion, aplicar integridad referencial y ejecutar consultas estructuradas mediante SQL. Para una tienda, las ventas, productos, clientes, proveedores y empleados requieren datos consistentes, historicos y consultables."),
        p("SQL aporta instrucciones declarativas para crear tablas, insertar registros, actualizar stock y consultar informacion con filtros. En el proyecto se conecta Java con MySQL mediante JDBC, y las sentencias SQL se centralizan en clases DAO para separar la interfaz grafica de la persistencia."),
        h1("Uso De Consultas En El Codigo"),
        table([
            ["Operacion", "DAO", "Consulta SQL aplicada", "Proposito"],
            ["Alta", "ProductoDAO, ClienteDAO, ProveedorDAO, EmpleadoDAO", "INSERT INTO ... VALUES (?, ?, ...)", "Registrar nuevos datos desde formularios Swing usando PreparedStatement."],
            ["Consulta", "Todos los DAO", "SELECT ... FROM ... ORDER BY ...", "Llenar tablas visuales y mostrar informacion actualizada."],
            ["Busqueda", "DAO de catalogos", "WHERE campo LIKE ?", "Filtrar productos, clientes, proveedores y empleados sin modificar datos."],
            ["Edicion", "DAO de catalogos", "UPDATE ... SET ... WHERE ...", "Actualizar datos existentes manteniendo su identificador o clave de busqueda."],
            ["Baja", "DAO de catalogos", "DELETE FROM ... WHERE ...", "Eliminar registros seleccionados por el usuario."],
            ["Venta", "VentaDAO", "INSERT ventas, INSERT venta_detalles, UPDATE productos", "Guardar encabezado, detalle del ticket y descontar stock en una transaccion."],
        ], [0.9 * inch, 1.2 * inch, 2.0 * inch, 2.2 * inch]),
        h1("Analisis De Transacciones"),
        p("El registro de ventas se maneja como una unidad atomica: primero se inserta el encabezado de venta, despues cada producto del ticket en venta_detalles y finalmente se descuenta el stock. Si algun producto no tiene existencias suficientes, la transaccion se revierte con rollback. Esto evita ventas incompletas o inventarios negativos."),
        h1("Estructura Relacional"),
        table([
            ["Tabla", "Clave", "Campos principales", "Relacion"],
            ["productos", "id", "nombre, categoria, precio, stock, color", "Un producto puede aparecer en muchos detalles de venta."],
            ["ventas", "id", "folio, cliente, subtotal, descuento, total, estado, fecha", "Una venta tiene muchos registros detalle."],
            ["venta_detalles", "id", "venta_id, producto_id, cantidad, precio_unitario, importe", "Relaciona ventas con productos mediante llaves foraneas."],
            ["clientes", "id", "nombre, telefono, direccion, rfc, ultima_compra", "Catalogo para datos generales del cliente."],
            ["proveedores", "id", "nombre, direccion, rfc, producto_principal", "Catalogo de abastecimiento."],
            ["empleados", "id", "nombre, funcion, acceso, turno", "Catalogo de personal y niveles de acceso."],
        ], [1.1 * inch, 0.7 * inch, 3.2 * inch, 1.8 * inch]),
    ]
    build_pdf(f"{INITIALS}_{GROUP}_Informe_Desarrollo_SQL.pdf", story)


def manual_tecnico():
    story = cover("Manual Tecnico", "Arquitectura del software, base de datos, entorno, tecnologias e instalacion.")
    story += [
        h1("Arquitectura Del Software"),
        p("El proyecto esta organizado en capas. La capa vista contiene la interfaz Swing; la capa modelo define entidades como Producto, Venta y VentaDetalle; la capa dao concentra operaciones CRUD y transacciones; la capa conexion encapsula la conexion JDBC y la inicializacion de tablas."),
        table([
            ["Capa", "Paquete", "Responsabilidad"],
            ["Vista", "vista", "Construir ventanas, formularios, tablas, ticket visual y navegacion de modulos."],
            ["Modelo", "modelo", "Representar datos de negocio sin depender de Swing ni de JDBC."],
            ["DAO", "dao", "Ejecutar SQL con PreparedStatement y devolver objetos del modelo."],
            ["Conexion", "conexion", "Centralizar URL, credenciales externas e inicializacion de MySQL."],
            ["Excepciones", "excepcion", "Representar fallos de persistencia y configuracion conservando su causa."],
        ], [1.1 * inch, 1.1 * inch, 4.1 * inch]),
        h1("Diagrama De Base De Datos"),
        table([
            ["productos", "ventas", "venta_detalles"],
            ["id PK\nnombre\ncategoria\nprecio\nstock\ncolor", "id PK\nfolio\ncliente\nsubtotal\ndescuento\ntotal\nestado\nfecha", "id PK\nventa_id FK\nproducto_id FK\nproducto_nombre\ncantidad\nprecio_unitario\nimporte"],
        ], [2.1 * inch, 2.1 * inch, 2.1 * inch]),
        p("Relaciones: ventas.id se relaciona con venta_detalles.venta_id; productos.id se relaciona con venta_detalles.producto_id. La relacion permite reconstruir tickets completos y consultar que productos se vendieron en cada transaccion."),
        h1("Requisitos Del Entorno"),
        table([
            ["Elemento", "Version/Configuracion"],
            ["JDK", "Java 17 o superior recomendado por el uso de text blocks."],
            ["Base de datos", "MySQL Server local en localhost:3306."],
            ["Driver JDBC", "lib/mysql-connector-j-9.6.0.jar incluido en el proyecto."],
            ["IDE", "IntelliJ IDEA o cualquier IDE compatible con Java Swing."],
            ["Credenciales", "Variables TIENDAS_DB_USUARIO y TIENDAS_DB_PASSWORD (root y vacia por defecto)."],
        ], [2.0 * inch, 4.2 * inch]),
        h1("Instalacion Y Ejecucion"),
        p("1. Abrir MySQL Server y validar que el usuario configurado tenga permisos de crear base de datos y tablas."),
        p("2. Importar el proyecto en IntelliJ IDEA como proyecto Java existente."),
        p("3. Agregar el archivo lib/mysql-connector-j-9.6.0.jar al classpath del proyecto si el IDE no lo detecta automaticamente."),
        p("4. Definir TIENDAS_DB_USUARIO y TIENDAS_DB_PASSWORD en el entorno; no se almacenan contrasenas en el codigo."),
        p("5. Ejecutar Main.java. La clase InicializadorBD crea la base tiendas_4_babys y sus tablas si no existen."),
        p("6. De forma alternativa, ejecutar database_tiendas_4_babys.sql desde MySQL Workbench para crear estructura y datos de prueba."),
    ]
    build_pdf(f"{INITIALS}_{GROUP}_Manual_Tecnico.pdf", story)


def manual_usuario():
    story = cover("Manual De Usuario", "Guia visual paso a paso del funcionamiento del sistema.")
    story += [
        h1("Pantalla Principal"),
        ScreenMock("Inicio", "Inicio", [
            ("Ventas del dia", ["Indicador general", "de ingresos"], "#ed1c24"),
            ("Productos bajos", ["Alerta para", "reabastecer"], "#f76512"),
            ("Clientes", ["Total de clientes", "registrados"], "#3762ee"),
            ("Ventas", ["Acceso al", "ticket"], "#ed1c24"),
            ("Inventario", ["Productos y", "stock"], "#f76512"),
            ("Empleados", ["Personal y", "accesos"], "#8436d6"),
        ]),
        Spacer(1, 0.12 * inch),
        p("1. Al abrir el sistema aparece el tablero principal. Desde el menu lateral se entra a Ventas, Inventario, Clientes, Proveedores y Empleados."),
        h1("Registrar Una Venta"),
        ScreenMock("Ventas", "Ventas", [
            ("Buscar", ["Filtra productos", "por nombre"], "#3762ee"),
            ("Agregar", ["Click al producto", "para sumarlo"], "#16a34a"),
            ("Ticket", ["Cantidad e", "importe"], "#ed1c24"),
            ("Descuento", ["Aplica 10%", "si procede"], "#f76512"),
            ("Ver ticket", ["Muestra el", "comprobante"], "#8436d6"),
            ("Guardar BD", ["Registra venta", "y stock"], "#0f766e"),
        ]),
        p("2. En Ventas se busca el producto y se da click sobre el articulo deseado. El sistema suma cantidades si el producto ya esta en el ticket."),
        p("3. Si aplica la regla del negocio, presionar Descuento para aplicar 10%. El total se recalcula en pantalla."),
        p("4. Presionar Ver ticket para revisar el comprobante visual con fecha, productos, subtotal, descuento y total."),
        p("5. Presionar Guardar BD. La venta se guarda con sus detalles y se descuenta el stock de inventario."),
        h1("Administrar Inventario"),
        ScreenMock("Inventario", "Inventario", [
            ("Buscar", ["Producto o", "categoria"], "#3762ee"),
            ("Agregar", ["Nuevo ID", "automatico"], "#16a34a"),
            ("Editar", ["Precio, stock", "categoria"], "#f76512"),
            ("Borrar", ["Eliminar", "producto"], "#ed1c24"),
            ("Stock", ["Control de", "existencias"], "#0f766e"),
            ("Categorias", ["Clasificacion", "comercial"], "#8436d6"),
        ]),
        p("6. En Inventario se administran productos. Para editar o borrar, seleccionar una fila de la tabla y usar el boton correspondiente."),
        h1("Clientes, Proveedores Y Empleados"),
        ScreenMock("Catalogos", "Clientes", [
            ("Clientes", ["Nombre, telefono", "RFC"], "#3762ee"),
            ("Proveedores", ["Datos fiscales", "producto"], "#16a34a"),
            ("Empleados", ["Funcion, acceso", "turno"], "#8436d6"),
            ("Agregar", ["Formulario", "rapido"], "#0f766e"),
            ("Editar", ["Actualiza", "registro"], "#f76512"),
            ("Borrar", ["Requiere", "seleccion"], "#ed1c24"),
        ]),
        p("7. Los catalogos permiten buscar, agregar, editar y borrar registros. En Empleados se documenta el nivel de acceso o funcion asignada a cada persona."),
        p("8. Para modificar el ticket desde Ventas, el sistema pide contrasena administrativa antes de quitar productos."),
    ]
    build_pdf(f"{INITIALS}_{GROUP}_Manual_Usuario.pdf", story)


def generar_paquete():
    """Crea los archivos finales con la nomenclatura solicitada por el curso."""
    entrega = ROOT / "output" / "entrega"
    entrega.mkdir(parents=True, exist_ok=True)
    sql_entrega = entrega / f"{INITIALS}_{GROUP}.sql"
    shutil.copy2(ROOT / "database_tiendas_4_babys.sql", sql_entrega)

    zip_path = entrega / f"{INITIALS}_{GROUP}.zip"
    with zipfile.ZipFile(zip_path, "w", zipfile.ZIP_DEFLATED) as paquete:
        for carpeta in ("src", "lib"):
            for archivo in (ROOT / carpeta).rglob("*"):
                if archivo.is_file():
                    paquete.write(archivo, archivo.relative_to(ROOT))
        for archivo in (
            ROOT / "README.md",
            ROOT / "database_tiendas_4_babys.sql",
            ROOT / "tiendas 4 babys.iml",
        ):
            paquete.write(archivo, archivo.relative_to(ROOT))
        paquete.write(sql_entrega, sql_entrega.name)
        for pdf in OUT.glob(f"{INITIALS}_{GROUP}_*.pdf"):
            paquete.write(pdf, pdf.name)


if __name__ == "__main__":
    informe_sql()
    manual_tecnico()
    manual_usuario()
    generar_paquete()
    print(f"Entrega generada en: {ROOT / 'output' / 'entrega'}")
