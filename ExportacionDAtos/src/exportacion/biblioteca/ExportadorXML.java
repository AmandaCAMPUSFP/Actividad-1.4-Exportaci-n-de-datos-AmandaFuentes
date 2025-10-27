package exportacion.biblioteca;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class ExportadorXML {

    public static boolean exportar(ArrayList<Libro> libros, String archivo) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(archivo));

            String fecha = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
            int totalLibros = libros.size();
            int librosDisponibles = 0;
            int librosPrestados = 0;

            for (Libro l : libros) {
                if (l.isDisponible()) librosDisponibles++;
                else librosPrestados++;
            }

            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<biblioteca>\n");
            writer.write("  <informacion>\n");
            writer.write("    <nombre>Biblioteca Municipal</nombre>\n");
            writer.write("    <fecha>" + fecha + "</fecha>\n");
            writer.write("    <totalLibros>" + totalLibros + "</totalLibros>\n");
            writer.write("  </informacion>\n");

            // Agrupar libros por categoría
            HashMap<String, ArrayList<Libro>> categorias = new HashMap<>();
            for (Libro l : libros) {
                categorias.computeIfAbsent(l.getCategoria(), k -> new ArrayList<>()).add(l);
            }

            writer.write("  <categorias>\n");
            for (String cat : categorias.keySet()) {
                ArrayList<Libro> lista = categorias.get(cat);
                int totalPrestamosCat = 0;
                for (Libro l : lista) totalPrestamosCat += l.getPrestamos();

                writer.write("    <categoria nombre=\"" + cat + "\" totalLibros=\"" + lista.size() + "\">\n");
                for (Libro l : lista) {
                    writer.write("      <libro isbn=\"" + l.getIsbn() + "\" disponible=\"" + l.isDisponible() + "\">\n");
                    writer.write("        <titulo>" + escaparXML(l.getTitulo()) + "</titulo>\n");
                    writer.write("        <autor>" + escaparXML(l.getAutor()) + "</autor>\n");
                    writer.write("        <año>" + l.getAñoPublicacion() + "</año>\n");
                    writer.write("        <paginas>" + l.getNumPaginas() + "</paginas>\n");
                    writer.write("        <prestamos>" + l.getPrestamos() + "</prestamos>\n");
                    writer.write("      </libro>\n");
                }
                writer.write("      <estadisticas>\n");
                writer.write("        <totalPrestamos>" + totalPrestamosCat + "</totalPrestamos>\n");
                writer.write("        <prestamosMedio>" + (totalPrestamosCat / (double) lista.size()) + "</prestamosMedio>\n");
                writer.write("      </estadisticas>\n");
                writer.write("    </categoria>\n");
            }
            writer.write("  </categorias>\n");

            // Resumen global
            writer.write("  <resumenGlobal>\n");
            writer.write("    <totalCategorias>" + categorias.size() + "</totalCategorias>\n");
            writer.write("    <totalLibros>" + totalLibros + "</totalLibros>\n");
            writer.write("    <librosDisponibles>" + librosDisponibles + "</librosDisponibles>\n");
            writer.write("    <librosPrestados>" + librosPrestados + "</librosPrestados>\n");
            writer.write("  </resumenGlobal>\n");

            writer.write("</biblioteca>\n");

            System.out.println("✅ Archivo XML biblioteca creado correctamente: " + archivo);
            return true;

        } catch (IOException e) {
            System.out.println("❌ Error al exportar XML: " + e.getMessage());
            return false;
        } finally {
            try {
                if (writer != null) writer.close();
            } catch (IOException e) {
                System.out.println("⚠️ Error al cerrar archivo XML: " + e.getMessage());
            }
        }
    }

    private static String escaparXML(String texto) {
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
