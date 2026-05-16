package tienda;

import java.io.Serializable;

public class Producto implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String codigo;
    private String nombre;
    private String categoria;
    private double precio;
    private int stock;

    public Producto(String codigo, String nombre, String categoria, double precio, int stock) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public double getPrecio() { return precio; }
    public int getStock() { return stock; }

    public void setStock(int stock) { this.stock = stock; }

    @Override
    public String toString() {
        return String.format("Cód: %-8s | Nombre: %-18s | Cat: %-12s | Precio: $%6.2f | Stock: %-4d", 
                codigo, nombre, categoria, precio, stock);
    }

    public String toArchivoString() {
        return codigo + "," + nombre + "," + categoria + "," + precio + "," + stock;
    }
}