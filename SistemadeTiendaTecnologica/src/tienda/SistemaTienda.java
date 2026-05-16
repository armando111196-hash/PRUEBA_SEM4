package tienda;

import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class SistemaTienda {
    private static ArrayList<Producto> listaProductos = new ArrayList<>();
    private static ArbolBinario arbolProductos = new ArbolBinario();
    
    private static final String ARCHIVO_DATOS = "productos.txt";
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        cargarDatosDesdeArchivo(); 
        int opcion;

        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opción del menú: ");
            switch (opcion) {
                case 1:
                    registrarProducto();
                    break;
                case 2:
                    buscarProducto();
                    break;
                case 3:
                    registrarVenta();
                    break;
                case 4:
                    mostrarMenuReportes();
                    break;
                case 5:
                    calcularTotalStockRecursivo();
                    break;
                case 6:
                    guardarDatosEnArchivo(); 
                    System.out.println("Sistema guardado correctamente. Saliendo...");
                    break;
                default:
                    System.out.println("Opción incorrecta. Ingrese un número válido del menú.");
            }
            System.out.println();
        } while (opcion != 6);
    }

    private static void mostrarMenu() {
        System.out.println("==== SISTEMA CONTROL DE INVENTARIO TECNOLÓGICO ====");
        System.out.println("1. Registrar Producto");
        System.out.println("2. Buscar Producto por Código");
        System.out.println("3. Registrar Venta (Reducir Stock)");
        System.out.println("4. Reportes y Ordenamientos");
        System.out.println("5. Calcular Stock Total General (Recursivo)");
        System.out.println("6. Guardar y Salir");
        System.out.println("====================================================");
    }

    private static void registrarProducto() {
        System.out.println("\n--- REGISTRO DE PRODUCTO ---");
        String codigo;
        
        while (true) {
            System.out.print("Ingrese código único: ");
            codigo = scanner.nextLine().trim();
            if (codigo.isEmpty()) {
                System.out.println("El código no puede estar en blanco.");
            } else if (arbolProductos.buscar(codigo) != null) {
                System.out.println("Regla de negocio: El código ingresado ya existe.");
            } else {
                break;
            }
        }

        String nombre;
        while (true) {
            System.out.print("Ingrese nombre: ");
            nombre = scanner.nextLine().trim();
            if (!nombre.isEmpty()) break;
            System.out.println("Regla de negocio: El nombre no puede estar vacío.");
        }

        System.out.print("Ingrese categoría: ");
        String categoria = scanner.nextLine().trim();

        double precio;
        while (true) {
            precio = leerDouble("Ingrese precio: ");
            if (precio > 0) break;
            System.out.println("Regla de negocio: El precio debe ser un valor mayor a 0.");
        }

        int stock;
        while (true) {
            stock = leerEntero("Ingrese stock inicial: ");
            if (stock >= 0) break;
            System.out.println("Regla de negocio: El stock no puede ser un número negativo.");
        }

        Producto nuevoProducto = new Producto(codigo, nombre, categoria, precio, stock);
        listaProductos.add(nuevoProducto);
        arbolProductos.insertar(nuevoProducto);
        
        System.out.println("¡Producto guardado e indexado en el sistema con éxito!");
    }

    private static void buscarProducto() {
        System.out.println("\n--- BÚSQUEDA POR ÁRBOL BINARIO ---");
        System.out.print("Ingrese el código del producto: ");
        String codigo = scanner.nextLine().trim();

        Producto producto = arbolProductos.buscar(codigo);

        if (producto != null) {
            System.out.println("\nResultado de la búsqueda:");
            System.out.println(producto);
        } else {
            System.out.println("El código '" + codigo + "' no coincide con ningún registro.");
        }
    }

    private static void registrarVenta() {
        System.out.println("\n--- REGISTRO DE PROCESO DE VENTA ---");
        System.out.print("Ingrese el código del producto a vender: ");
        String codigo = scanner.nextLine().trim();

        Producto producto = arbolProductos.buscar(codigo);

        if (producto == null) {
            System.out.println("El producto solicitado no existe.");
            return;
        }

        System.out.println("Seleccionado: " + producto.getNombre() + " | Disponibles: " + producto.getStock());
        int cantidad = leerEntero("Cantidad a descontar: ");

        if (cantidad <= 0) {
            System.out.println("La cantidad de venta debe ser superior a cero.");
            return;
        }

       if (producto.getStock() < cantidad) {
            System.out.println("Error: No se puede vender el producto. Stock insuficiente.");
        } else {
            producto.setStock(producto.getStock() - cantidad);
            System.out.println("Venta procesada. Stock actualizado de " + producto.getNombre() + ": " + producto.getStock());
        }
    }

    private static void mostrarMenuReportes() {
        if (listaProductos.isEmpty()) {
            System.out.println("\nNo existen registros en el inventario para procesar reportes.");
            return;
        }

        System.out.println("\n--- CRITERIOS DE REPORTE Y ORDENAMIENTO ---");
        System.out.println("1. Ordenado por Código (Automático por Árbol ABB)");
        System.out.println("2. Ordenado por Nombre (A-Z)");
        System.out.println("3. Ordenado por Precio (Menor a Mayor)");
        System.out.println("4. Ordenado por Stock (Menor a Mayor)");
        int criterio = leerEntero("Seleccione una opción de orden: ");

        ArrayList<Producto> listaAuxiliar = new ArrayList<>(listaProductos);

        switch (criterio) {
            case 1:
                listaAuxiliar = arbolProductos.obtenerOrdenadoPorCodigo();
                System.out.println("\n--- INFORME ALFABÉTICO POR CÓDIGO (ABB) ---");
                break;
            case 2:
                ordenarPorNombreBurbuja(listaAuxiliar);
                System.out.println("\n--- INFORME ALFABÉTICO POR NOMBRE ---");
                break;
            case 3:
                ordenarPorPrecioBurbuja(listaAuxiliar);
                System.out.println("\n--- INFORME ASCENDENTE POR PRECIO ---");
                break;
            case 4:
                ordenarPorStockBurbuja(listaAuxiliar);
                System.out.println("\n--- INFORME ASCENDENTE POR STOCK ---");
                break;
            default:
                System.out.println("Criterio no reconocido.");
                return;
        }

        imprimirListaConsola(listaAuxiliar);

        System.out.print("\n¿Desea exportar el reporte actual a un archivo externo .txt? (S/N): ");
        String respuesta = scanner.nextLine().trim().toUpperCase();
        if (respuesta.equals("S")) {
            guardarReporteTextoPlano(listaAuxiliar, "reporte_inventario.txt");
        }
    }

    private static void calcularTotalStockRecursivo() {
        int total = sumarStockRecursivo(listaProductos, listaProductos.size() - 1);
        System.out.println("\n>>> [Cálculo Recursivo] El stock total en la tienda es: " + total + " unidades.");
    }

    private static int sumarStockRecursivo(ArrayList<Producto> lista, int indice) {
        if (indice < 0) {
            return 0;
        }
        return lista.get(indice).getStock() + sumarStockRecursivo(lista, indice - 1);
    }

    private static void ordenarPorNombreBurbuja(ArrayList<Producto> lista) {
        int n = lista.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (lista.get(j).getNombre().compareToIgnoreCase(lista.get(j + 1).getNombre()) > 0) {
                    Producto temp = lista.get(j);
                    lista.set(j, lista.get(j + 1));
                    lista.set(j + 1, temp);
                }
            }
        }
    }

    private static void ordenarPorPrecioBurbuja(ArrayList<Producto> lista) {
        int n = lista.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (lista.get(j).getPrecio() > lista.get(j + 1).getPrecio()) {
                    Producto temp = lista.get(j);
                    lista.set(j, lista.get(j + 1));
                    lista.set(j + 1, temp);
                }
            }
        }
    }

    private static void ordenarPorStockBurbuja(ArrayList<Producto> lista) {
        int n = lista.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (lista.get(j).getStock() > lista.get(j + 1).getStock()) {
                    Producto temp = lista.get(j);
                    lista.set(j, lista.get(j + 1));
                    lista.set(j + 1, temp);
                }
            }
        }
    }

    private static void guardarDatosEnArchivo() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARCHIVO_DATOS))) {
            for (Producto p : listaProductos) {
                bw.write(p.toArchivoString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error al escribir en el archivo maestro de persistencia: " + e.getMessage());
        }
    }

    private static void cargarDatosDesdeArchivo() {
        File file = new File(ARCHIVO_DATOS);
        if (!file.exists()) return;

        listaProductos.clear();
        arbolProductos.limpiar();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] campos = linea.split(",");
                if (campos.length == 5) {
                    String codigo = campos[0];
                    String nombre = campos[1];
                    String categoria = campos[2];
                    double precio = Double.parseDouble(campos[3]);
                    int stock = Integer.parseInt(campos[4]);

                    Producto p = new Producto(codigo, nombre, categoria, precio, stock);
                    listaProductos.add(p);
                    arbolProductos.insertar(p);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Nota: No se pudieron sincronizar los datos previos.");
        }
    }

    private static void guardarReporteTextoPlano(ArrayList<Producto> lista, String nombreArchivo) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(nombreArchivo))) {
            pw.println("==========================================================================");
            pw.println("                 REPORTE GENERAL DE PRODUCTOS EN TIENDA                   ");
            pw.println("==========================================================================");
            for (Producto p : lista) {
                pw.println(p.toString());
            }
            pw.println("==========================================================================");
            System.out.println("¡Reporte de texto exportado correctamente como '" + nombreArchivo + "'!");
        } catch (IOException e) {
            System.out.println("Error al exportar el reporte solicitado: " + e.getMessage());
        }
    }

    private static int leerEntero(String mensaje) {
        int numero;
        while (true) {
            try {
                System.out.print(mensaje);
                numero = Integer.parseInt(scanner.nextLine());
                return numero;
            } catch (NumberFormatException e) {
                System.out.println("Formato inválido. Ingrese un número entero.");
            }
        }
    }

    private static double leerDouble(String mensaje) {
        double numero;
        while (true) {
            try {
                System.out.print(mensaje);
                numero = Double.parseDouble(scanner.nextLine());
                return numero;
            } catch (NumberFormatException e) {
                System.out.println("Formato inválido. Ingrese un número decimal.");
            }
        }
    }

    private static void imprimirListaConsola(ArrayList<Producto> lista) {
        for (Producto p : lista) {
            System.out.println(p);
        }
    }
}

