package exportacion.estudiantes;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class ExportadorJSON {

    public static boolean exportar(ArrayList<Estudiante> lista, String archivo) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(archivo));

            String fecha = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
            double suma = 0;
            double max = Double.MIN_VALUE;
            double min = Double.MAX_VALUE;
            int aprobados = 0;
            int suspensos = 0;

            // Calcular estadísticas
            for (Estudiante e : lista) {
                suma += e.getNota();
                if (e.getNota() > max) max = e.getNota();
                if (e.getNota() < min) min = e.getNota();
                if (e.getNota() >= 5) aprobados++;
                else suspensos++;
            }
            double media = suma / lista.size();

            // Construir JSON manualmente
            writer.write("{\n");
            writer.write("  \"clase\": {\n");

            // Metadata
            writer.write("    \"metadata\": {\n");
            writer.write("      \"fecha\": \"" + fecha + "\",\n");
            writer.write("      \"totalEstudiantes\": " + lista.size() + "\n");
            writer.write("    },\n");

            // Estudiantes
            writer.write("    \"estudiantes\": [\n");
            for (int i = 0; i < lista.size(); i++) {
                Estudiante e = lista.get(i);
                writer.write("      {\n");
                writer.write("        \"id\": " + e.getId() + ",\n");
                writer.write("        \"nombre\": \"" + escaparJSON(e.getNombre()) + "\",\n");
                writer.write("        \"apellidos\": \"" + escaparJSON(e.getApellidos()) + "\",\n");
                writer.write("        \"edad\": " + e.getEdad() + ",\n");
                writer.write("        \"nota\": " + e.getNota() + "\n");
                writer.write("      }" + (i < lista.size() - 1 ? "," : "") + "\n");
            }
            writer.write("    ],\n");

            // Estadísticas
            writer.write("    \"estadisticas\": {\n");
            writer.write("      \"notaMedia\": " + String.format("%.2f", media) + ",\n");
            writer.write("      \"notaMaxima\": " + max + ",\n");
            writer.write("      \"notaMinima\": " + min + ",\n");
            writer.write("      \"aprobados\": " + aprobados + ",\n");
            writer.write("      \"suspensos\": " + suspensos + "\n");
            writer.write("    }\n");

            writer.write("  }\n");
            writer.write("}\n");

            System.out.println("✅ Archivo JSON creado correctamente: " + archivo);
            return true;

        } catch (IOException e) {
            System.out.println("❌ Error al exportar JSON: " + e.getMessage());
            return false;

        } finally {
            try {
                if (writer != null) writer.close();
            } catch (IOException e) {
                System.out.println("⚠️ Error al cerrar archivo JSON: " + e.getMessage());
            }
        }
    }

    // Escapar caracteres especiales en JSON
    private static String escaparJSON(String texto) {
        return texto.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n");
    }
}
