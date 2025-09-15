import java.util.*;
import java.text.SimpleDateFormat;
import java.io.FileOutputStream;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

public class Main {
    private static final int MAX_PRODUCTOS = 100;
    private static final int MAX_VENTAS = 500;
    private static final int MAX_LOGS = 500;

    private ProductoItem[] catalogoProductos = new ProductoItem[MAX_PRODUCTOS];
    private RegistroVenta[] libroVentas = new RegistroVenta[MAX_VENTAS];
    private EntradaLog[] registroActividad = new EntradaLog[MAX_LOGS];

    private int contadorProductos = 0;
    private int contadorVentas = 0;
    private int contadorLogs = 0;

    private Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        new Main().iniciar();
    }

    public void iniciar() {
        registrarLog("Iniciado", "Aplicacion Funcionando", "Estudiante");
        int opcion;
        do {
            mostrarMenu();
            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                opcion = -1;
            }
            switch(opcion) {
                case 1: anadirProducto(); break;
                case 2: buscarProducto(); break;
                case 3: eliminarProducto(); break;
                case 4: registrarVenta(); break;
                case 5: generarInformes(); break;
                case 6: mostrarInformacionUsuario(); break;
                case 7: verRegistroActividad(); break;
                case 8: salirAplicacion(); break;
                default: System.out.println("Opción no válida.");
            }
        } while(opcion != 8);
    }

    private void mostrarMenu() {
        System.out.println("\n***** MENÚ *****");
        System.out.println("1. Añadir Producto");
        System.out.println("2. Buscar Producto");
        System.out.println("3. Eliminar Producto");
        System.out.println("4. Registrar Venta");
        System.out.println("5. Generar Informes");
        System.out.println("6. Informacion del Usuario");
        System.out.println("7. Registro Actividad");
        System.out.println("8. Salir");
        System.out.print("Opción: ");
    }

    private void anadirProducto() {
        if (contadorProductos >= MAX_PRODUCTOS) {
            System.out.println("Inventario lleno");
            return;
        }
        try {
            System.out.print("Nombre del Producto: "); String nombre = scanner.nextLine();
            System.out.print("Categoría: "); String categoria = scanner.nextLine();
            System.out.print("Precio: "); double precio = Double.parseDouble(scanner.nextLine());
            System.out.print("Stock: "); int stock = Integer.parseInt(scanner.nextLine());
            System.out.print("Codigo: "); int codigo = Integer.parseInt(scanner.nextLine());

            for (int i = 0; i < contadorProductos; i++) {
                if (catalogoProductos[i].getCodigoProducto() == codigo) {
                    System.out.println("El código ya existe");
                    return;
                }
            }

            catalogoProductos[contadorProductos++] = new ProductoItem(nombre, categoria, precio, stock, codigo);
            System.out.println("Producto añadido");
        } catch (Exception e) {
            System.out.println("Error en los datos ingresados");
        }
    }

    private void buscarProducto() {
        System.out.println("Buscar por: 1.Nombre | 2.Categoría | 3.Código");
        int op = Integer.parseInt(scanner.nextLine());
        System.out.print("Ingrese una opcion: ");
        String consulta = scanner.nextLine();
        int encontrados = 0;

        for (int i = 0; i < contadorProductos; i++) {
            ProductoItem p = catalogoProductos[i];
            boolean match = false;
            if (op == 1 && p.getNombreProducto().equalsIgnoreCase(consulta)) match = true;
            if (op == 2 && p.getCategoriaProducto().equalsIgnoreCase(consulta)) match = true;
            if (op == 3) {
                try {
                    int cod = Integer.parseInt(consulta);
                    if (p.getCodigoProducto() == cod) match = true;
                } catch (Exception e) { }
            }
            if (match) {
                System.out.println(p);
                encontrados++;
            }
        }
        if (encontrados == 0) System.out.println("No se encontraron productos");
    }

    private void eliminarProducto() {
        System.out.print("Codigo del producto a eliminar: ");
        int codigo = Integer.parseInt(scanner.nextLine());
        boolean eliminado = false;
        for (int i = 0; i < contadorProductos; i++) {
            if (catalogoProductos[i].getCodigoProducto() == codigo) {
                catalogoProductos[i] = catalogoProductos[contadorProductos-1];
                catalogoProductos[contadorProductos-1] = null;
                contadorProductos--;
                eliminado = true;
                break;
            }
        }
        if (eliminado) System.out.println("Producto eliminado");
        else System.out.println("No se encontro el producto");
    }

    private void registrarVenta() {
        if (contadorVentas >= MAX_VENTAS) {
            System.out.println("Limite de ventas alcanzado");
            return;
        }
        try {
            System.out.print("Codigo del producto: ");
            int codigo = Integer.parseInt(scanner.nextLine());
            System.out.print("Cantidad vendida: ");
            int cantidad = Integer.parseInt(scanner.nextLine());

            ProductoItem producto = null;
            for (int i = 0; i < contadorProductos; i++) {
                if (catalogoProductos[i].getCodigoProducto() == codigo) {
                    producto = catalogoProductos[i];
                    break;
                }
            }
            if (producto == null) {
                System.out.println("Producto no encontrado");
                return;
            }
            if (producto.getStockActual() < cantidad) {
                System.out.println("Stock insuficiente");
                return;
            }

            producto.disminuirStock(cantidad);
            double total = producto.getPrecioUnitario() * cantidad;
            libroVentas[contadorVentas++] = new RegistroVenta(codigo, cantidad, total);
            System.out.println("Venta registrada, Total: Q" + total);
        } catch (Exception e) {
            System.out.println("Datos no validos");
        }
    }

    private void generarInformes() {
        System.out.println("1. Informe de Stock | 2. Informe de Ventas");
        int op = Integer.parseInt(scanner.nextLine());
        if (op == 1) generarInformeStock();
        else if (op == 2) generarInformeVentas();
    }

    private void generarInformeStock() {
        try {
            String carpetaInformes = "Informes/";
            new java.io.File(carpetaInformes).mkdirs();
            String nombreArchivo = "informe_stock_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".pdf";
            String rutaArchivo = carpetaInformes + nombreArchivo;

            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream(rutaArchivo));
            doc.open();
            doc.add(new Paragraph("Informe de Stock"));
            PdfPTable tabla = new PdfPTable(5);
            tabla.addCell("Codigo");
            tabla.addCell("Nombre");
            tabla.addCell("Categoría");
            tabla.addCell("Precio");
            tabla.addCell("Stock");
            if (contadorProductos == 0) {
                PdfPCell celda = new PdfPCell(new Phrase("Sin productos"));
                celda.setColspan(5);
                tabla.addCell(celda);
            } else {
                for (int i = 0; i < contadorProductos; i++) {
                    ProductoItem p = catalogoProductos[i];
                    tabla.addCell(String.valueOf(p.getCodigoProducto()));
                    tabla.addCell(p.getNombreProducto());
                    tabla.addCell(p.getCategoriaProducto());
                    tabla.addCell("$" + p.getPrecioUnitario());
                    tabla.addCell(String.valueOf(p.getStockActual()));
                }
            }
            doc.add(tabla);
            doc.close();
            System.out.println("Informe generado: " + rutaArchivo);
        } catch (Exception e) {
            System.out.println("Error al generar el PDF");
        }
    }

    private void generarInformeVentas() {
        try {
            String carpetaInformes = "Informes/";
            new java.io.File(carpetaInformes).mkdirs();
            String nombreArchivo = "informe_ventas_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".pdf";
            String rutaArchivo = carpetaInformes + nombreArchivo;

            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream(rutaArchivo));
            doc.open();
            doc.add(new Paragraph("Informe de Ventas"));
            PdfPTable tabla = new PdfPTable(5);
            tabla.addCell("ID");
            tabla.addCell("Codigo");
            tabla.addCell("Cantidad");
            tabla.addCell("Total");
            tabla.addCell("Fecha");
            if (contadorVentas == 0) {
                PdfPCell celda = new PdfPCell(new Phrase("Sin ventas"));
                celda.setColspan(5);
                tabla.addCell(celda);
            } else {
                for (int i = 0; i < contadorVentas; i++) {
                    RegistroVenta v = libroVentas[i];
                    tabla.addCell(String.valueOf(i+1));
                    tabla.addCell(String.valueOf(v.getCodigoProducto()));
                    tabla.addCell(String.valueOf(v.getCantidadVendida()));
                    tabla.addCell("Q" + v.getValorTotalVenta());
                    tabla.addCell(v.getMarcaTiempoVenta().toString());
                }
            }
            doc.add(tabla);
            doc.close();
            System.out.println("Informe generado: " + rutaArchivo);
        } catch (Exception e) {
            System.out.println("Error al generar el PDF");
        }
    }

    private void mostrarInformacionUsuario() {
        System.out.println("Creador: Josue Villeda");
        System.out.println("Carnet: 202300844");
        System.out.println("Tipo: Proyecto 1");
    }

    private void verRegistroActividad() {
        System.out.println("**** Registro Actividad ****");
        for (int i = 0; i < contadorLogs; i++) {
            EntradaLog e = registroActividad[i];
            System.out.println(e.getMarcaTiempo() + " | " + e.getActor() + " | " + e.getAccion() + " | " + e.getDetalles());
        }
    }

    private void registrarLog(String accion, String detalles, String actor) {
        if (contadorLogs >= MAX_LOGS) {
            for (int i = 1; i < MAX_LOGS; i++) registroActividad[i-1] = registroActividad[i];
            contadorLogs = MAX_LOGS-1;
        }
        registroActividad[contadorLogs++] = new EntradaLog(accion, detalles, actor);
    }

    private void salirAplicacion() {
        registrarLog("Finalizado", "Aplicación Terminada", "Estudiante");
        System.out.println("Saliendo...");
        System.exit(0);
    }
}

class ProductoItem {
    private String nombreProducto;
    private String categoriaProducto;
    private double precioUnitario;
    private int stockActual;
    private int codigoProducto;

    public ProductoItem(String n, String c, double p, int s, int cod) {
        this.nombreProducto = n;
        this.categoriaProducto = c;
        this.precioUnitario = p;
        this.stockActual = s;
        this.codigoProducto = cod;
    }

    public String getNombreProducto() { return nombreProducto; }
    public String getCategoriaProducto() { return categoriaProducto; }
    public double getPrecioUnitario() { return precioUnitario; }
    public int getStockActual() { return stockActual; }
    public int getCodigoProducto() { return codigoProducto; }
    public void disminuirStock(int cantidad) { stockActual -= cantidad; }

    @Override
    public String toString() {
        return "Nombre Producto: " + nombreProducto + " | Categoria: " + categoriaProducto +
               " | Precio: Q" + precioUnitario + " | Stock: " + stockActual +
               " | Codigo: " + codigoProducto;
    }
}

class RegistroVenta {
    private int codigoProducto;
    private int cantidadVendida;
    private double valorTotalVenta;
    private Date marcaTiempoVenta;

    public RegistroVenta(int c, int cant, double val) {
        this.codigoProducto = c;
        this.cantidadVendida = cant;
        this.valorTotalVenta = val;
        this.marcaTiempoVenta = new Date();
    }

    public int getCodigoProducto() { return codigoProducto; }
    public int getCantidadVendida() { return cantidadVendida; }
    public double getValorTotalVenta() { return valorTotalVenta; }
    public Date getMarcaTiempoVenta() { return marcaTiempoVenta; }
}

class EntradaLog {
    private Date marcaTiempo;
    private String accion;
    private String detalles;
    private String actor;

    public EntradaLog(String accion, String detalles, String actor) {
        this.marcaTiempo = new Date();
        this.accion = accion;
        this.detalles = detalles;
        this.actor = actor;
    }

    public Date getMarcaTiempo() { return marcaTiempo; }
    public String getAccion() { return accion; }
    public String getDetalles() { return detalles; }
    public String getActor() { return actor; }
}
