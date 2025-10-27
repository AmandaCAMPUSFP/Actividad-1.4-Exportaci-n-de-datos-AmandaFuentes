package exportacion.biblioteca;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class ExportadorJSON {

    public static boolean exportar(ArrayList<Libro> libros, String archivo) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(archivo));

            String fecha = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
            int totalLibros = libros.size();
            int librosDisponibles = 0;
            int librosPrestados = 0;

            // Agrupar por categoría
            HashMap<String, ArrayList<Libro>> categorias = new HashMap<>();
            for (Libro l : libros) {
                if (l.isDisponible()) librosDisponibles++;
                else librosPrestados++;
                categorias.computeIfAbsent(l.getCategoria(), k -> new ArrayList<>()).add(l);
            }

            writer.write("{\n  \"biblioteca\": {\n");
            writer.write("    \"informacion\": {\n");
            writer.write("      \"nombre\": \"Biblioteca Municipal\",\n");
            writer.write("      \"fecha\": \"" + fecha + "\",\n");
            writer.write("      \"totalLibros\": " + totalLibros + "\n");
            writer.write("    },\n");

            writer.write("    \"categorias\": {\n");
            int catCount = 0;
            for (String cat : categorias.keySet()) {
                ArrayList<Libro> lista = categorias.get(cat);
                int totalPrestamosCat = 0;
                String libroMasPrestado = "";
                int maxPrestamos = 0;

                for (Libro l : lista) {
                    totalPrestamosCat += l.getPrestamos();
                    if (l.getPrestamos() > maxPrestamos) {
                        maxPrestamos = l.getPrestamos();
                        libroMasPrestado = l.getTitulo();
                    }
                }

                writer.write("      \"" + cat + "\": {\n");
                writer.write("        \"totalLibros\": " + lista.size() + ",\n");
                writer.write("        \"libros\": [\n");
                for (int i = 0; i < lista.size(); i++) {
                    Libro l = lista.get(i);
                    writer.write("          {\n");
                    writer.write("            \"isbn\": \"" + escaparJSON(l.getIsbn()) + "\",\n");
                    writer.write("            \"titulo\": \"" + escaparJSON(l.getTitulo()) + "\",\n");
                    writer.write("            \"autor\": \"" + escaparJSON(l.getAutor()) + "\",\n");
                    writer.write("            \"año\": " + l.getAñoPublicacion() + ",\n");
                    writer.write("            \"paginas\": " + l.getNumPaginas() + ",\n");
                    writer.write("            \"disponible\": " + l.isDisponible() + ",\n");
                    writer.write("            \"prestamos\": " + l.getPrestamos() + "\n");
                    writer.write("          }" + (i < lista.size() - 1 ? "," : "") + "\n");
                }
                writer.write("        ],\n");
                writer.write("        \"estadisticas\": {\n");
                writer.write("          \"totalPrestamos\": " + totalPrestamosCat + ",\n");
                writer.write("          \"prestamosMedio\": " + (totalPrestamosCat / (double) lista.size()) + ",\n");
                writer.write("          \"libroMasPrestado\": \"" + escaparJSON(libroMasPrestado) + "\"\n");
                writer.write("        }\n");
                writer.write("      }" + (++catCount < categorias.size() ? "," : "") + "\n");
            }
            writer.write("    },\n");

            writer.write("    \"resumenGlobal\": {\n");
            writer.write("      \"totalCategorias\": " + categorias.size() + ",\n");
            writer.write("      \"totalLibros\": " + totalLibros + ",\n");
            writer.write("      \"librosDisponibles\": " + librosDisponibles + ",\n");
            writer.write("      \"librosPrestados\": " + librosPrestados + "\n");
            writer.write("    }\n");

            writer.write("  }\n");
            writer.write("}\n");

            System.out.println("✅ Archivo JSON biblioteca creado correctamente: " + archivo);
            return true;

        } catch (IOException e) {
            System.out.println("❌ Error al exportar JSON: " + e.getMessage());
            return false;
        } finally {
            try { if (writer != null) writer.close(); }
            catch (IOException e) { System.out.println("⚠️ Error al cerrar archivo JSON: " + e.getMessage()); }
        }
    }

    private static String escaparJSON(String texto) {
        return texto.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}
