package exportacion.biblioteca;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

public class ExportadorCSV {

    public static boolean exportar(ArrayList<Libro> libros, String archivo) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(archivo));
            writer.write("# BIBLIOTECA MUNICIPAL - CATÁLOGO DE LIBROS\n");

            // Agrupar libros por categoría
            HashMap<String, ArrayList<Libro>> categorias = new HashMap<>();
            for (Libro l : libros) {
                categorias.computeIfAbsent(l.getCategoria(), k -> new ArrayList<>()).add(l);
            }

            // Recorrer categorías
            for (String categoria : categorias.keySet()) {
                ArrayList<Libro> lista = categorias.get(categoria);
                writer.write("# CATEGORÍA: " + categoria + "\n");
                writer.write("ISBN;Título;Autor;Año;Páginas;Disponible;Préstamos\n");

                int totalPrestamos = 0;
                for (Libro l : lista) {
                    writer.write(escaparCSV(l.getIsbn()) + ";" +
                            escaparCSV(l.getTitulo()) + ";" +
                            escaparCSV(l.getAutor()) + ";" +
                            l.getAñoPublicacion() + ";" +
                            l.getNumPaginas() + ";" +
                            l.isDisponible() + ";" +
                            l.getPrestamos() + "\n");
                    totalPrestamos += l.getPrestamos();
                }

                writer.write("# Subtotal " + categoria + ": " + lista.size() + " libros, " +
                        totalPrestamos + " préstamos\n");
            }

            System.out.println("✅ Archivo CSV biblioteca creado correctamente: " + archivo);
            return true;

        } catch (IOException e) {
            System.out.println("❌ Error al exportar CSV: " + e.getMessage());
            return false;
        } finally {
            try {
                if (writer != null) writer.close();
            } catch (IOException e) {
                System.out.println("⚠️ Error al cerrar archivo CSV: " + e.getMessage());
            }
        }
    }

    private static String escaparCSV(String texto) {
        if (texto.contains(";") || texto.contains("\"")) {
            return "\"" + texto.replace("\"", "\"\"") + "\"";
        }
        return texto;
    }
}
