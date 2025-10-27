package exportacion.hotel;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class ExportadorCSV {

    public static boolean exportar(ArrayList<Reserva> reservas, String archivo) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(archivo));
            writer.write("ID;ClienteNombre;ClienteEmail;HabitacionNum;TipoHabitacion;" +
                    "FechaEntrada;FechaSalida;Noches;PrecioTotal;Estado\n");

            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            for (Reserva r : reservas) {
                writer.write(r.getId() + ";" +
                        escaparCSV(r.getCliente().getNombre()) + ";" +
                        escaparCSV(r.getCliente().getEmail()) + ";" +
                        r.getHabitacion().getNumero() + ";" +
                        escaparCSV(r.getHabitacion().getTipo()) + ";" +
                        r.getFechaEntrada().format(formato) + ";" +
                        r.getFechaSalida().format(formato) + ";" +
                        r.getNoches() + ";" +
                        String.format("%.2f", r.getPrecioTotal()) + ";" +
                        r.getEstado() + "\n");
            }

            System.out.println("✅ Archivo CSV de reservas creado correctamente: " + archivo);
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
