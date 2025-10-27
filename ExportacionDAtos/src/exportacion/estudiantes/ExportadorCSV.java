package exportacion.estudiantes;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class ExportadorCSV {

    // Método para exportar lista de estudiantes a CSV
    public static boolean exportar(ArrayList<Estudiante> lista, String archivo) {
        BufferedWriter writer = null;

        try {
            writer = new BufferedWriter(new FileWriter(archivo));
            writer.write("ID;Nombre;Apellidos;Edad;Nota");
            writer.newLine();

            double sumaNotas = 0;
            for (Estudiante e : lista) {
                writer.write(e.getId() + ";" +
                        escaparCSV(e.getNombre()) + ";" +
                        escaparCSV(e.getApellidos()) + ";" +
                        e.getEdad() + ";" +
                        e.getNota());
                writer.newLine();
                sumaNotas += e.getNota();
            }

            double media = sumaNotas / lista.size();
            writer.write("# Nota media; " + String.format("%.2f", media));

            System.out.println("✅ Archivo CSV creado correctamente: " + archivo);
            return true;

        } catch (IOException e) {
            System.out.println("❌ Error al exportar CSV: " + e.getMessage());
            return false;

        } finally {
            try {
                if (writer != null) writer.close();
            } catch (IOException e) {
                System.out.println("⚠️ Error al cerrar el archivo: " + e.getMessage());
            }
        }
    }

    // Método para escapar caracteres en CSV
    private static String escaparCSV(String texto) {
        if (texto.contains(";") || texto.contains("\"")) {
            return "\"" + texto.replace("\"", "\"\"") + "\"";
        }
        return texto;
    }
}

