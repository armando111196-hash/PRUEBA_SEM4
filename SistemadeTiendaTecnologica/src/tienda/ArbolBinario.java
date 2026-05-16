package tienda;

import java.util.ArrayList;

public class ArbolBinario {
    
    private static class Nodo {
        Producto producto;
        Nodo izquierdo, derecho;

        Nodo(Producto producto) {
            this.producto = producto;
            this.izquierdo = null;
            this.derecho = null;
        }
    }

    private Nodo raiz;

    public ArbolBinario() {
        this.raiz = null;
    }

    public boolean insertar(Producto producto) {
        if (buscar(producto.getCodigo()) != null) {
            return false; 
        }
        raiz = insertarRec(raiz, producto);
        return true;
    }

    private Nodo insertarRec(Nodo raiz, Producto producto) {
        if (raiz == null) {
            return new Nodo(producto);
        }
        
        if (producto.getCodigo().compareTo(raiz.producto.getCodigo()) < 0) {
            raiz.izquierdo = insertarRec(raiz.izquierdo, producto);
        } else if (producto.getCodigo().compareTo(raiz.producto.getCodigo()) > 0) {
            raiz.derecho = insertarRec(raiz.derecho, producto);
        }
        return raiz;
    }

    public Producto buscar(String codigo) {
        return buscarRec(raiz, codigo);
    }

    private Producto buscarRec(Nodo raiz, String codigo) {
        if (raiz == null || raiz.producto.getCodigo().equals(codigo)) {
            return (raiz != null) ? raiz.producto : null;
        }
        if (codigo.compareTo(raiz.producto.getCodigo()) < 0) {
            return buscarRec(raiz.izquierdo, codigo);
        }
        return buscarRec(raiz.derecho, codigo);
    }

    public ArrayList<Producto> obtenerOrdenadoPorCodigo() {
        ArrayList<Producto> lista = new ArrayList<>();
        inordenRec(raiz, lista);
        return lista;
    }

    private void inordenRec(Nodo raiz, ArrayList<Producto> lista) {
        if (raiz != null) {
            inordenRec(raiz.izquierdo, lista);
            lista.add(raiz.producto);
            inordenRec(raiz.derecho, lista);
        }
    }

    public void limpiar() {
        this.raiz = null;
    }
}