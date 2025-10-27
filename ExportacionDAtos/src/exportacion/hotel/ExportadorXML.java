package exportacion.hotel;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class ExportadorXML {

    public static boolean exportar(ArrayList<Reserva> reservas, String archivo) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(archivo));
            String fecha = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<hotel>\n");
            writer.write("  <informacion>\n");
            writer.write("    <nombre>Hotel Paradise</nombre>\n");
            writer.write("    <fecha>" + fecha + "</fecha>\n");
            writer.write("    <totalReservas>" + reservas.size() + "</totalReservas>\n");
            writer.write("  </informacion>\n");

            // Estadísticas por tipo de habitación y estado
            HashMap<String, Integer> porTipo = new HashMap<>();
            HashMap<String, Double> ingresosTipo = new HashMap<>();
            HashMap<String, Integer> porEstado = new HashMap<>();
            int totalNoches = 0;
            double ingresosTotal = 0;

            for (Reserva r : reservas) {
                String tipo = r.getHabitacion().getTipo();
                porTipo.put(tipo, porTipo.getOrDefault(tipo, 0) + 1);
                ingresosTipo.put(tipo, ingresosTipo.getOrDefault(tipo, 0.0) + r.getPrecioTotal());

                String estado = r.getEstado();
                porEstado.put(estado, porEstado.getOrDefault(estado, 0) + 1);

                totalNoches += r.getNoches();
                ingresosTotal += r.getPrecioTotal();
            }

            // Reservas
            writer.write("  <reservas totalReservas=\"" + reservas.size() + "\">\n");
            for (Reserva r : reservas) {
                writer.write("    <reserva id=\"" + r.getId() + "\" estado=\"" + r.getEstado() + "\">\n");

                writer.write("      <cliente>\n");
                writer.write("        <id>" + r.getCliente().getId() + "</id>\n");
                writer.write("        <nombre>" + escaparXML(r.getCliente().getNombre()) + "</nombre>\n");
                writer.write("        <email>" + escaparXML(r.getCliente().getEmail()) + "</email>\n");
                writer.write("        <telefono>" + escaparXML(r.getCliente().getTelefono()) + "</telefono>\n");
                writer.write("      </cliente>\n");

                writer.write("      <habitacion numero=\"" + r.getHabitacion().getNumero() +
                        "\" tipo=\"" + r.getHabitacion().getTipo() + "\">\n");
                writer.write("        <precioPorNoche>" + r.getHabitacion().getPrecioPorNoche() + "</precioPorNoche>\n");
                writer.write("        <disponible>" + r.getHabitacion().isDisponible() + "</disponible>\n");
                writer.write("      </habitacion>\n");

                writer.write("      <fechas>\n");
                writer.write("        <entrada>" + r.getFechaEntrada().format(formato) + "</entrada>\n");
                writer.write("        <salida>" + r.getFechaSalida().format(formato) + "</salida>\n");
                writer.write("        <noches>" + r.getNoches() + "</noches>\n");
                writer.write("      </fechas>\n");

                writer.write("      <precio>\n");
                writer.write("        <total>" + String.format("%.2f", r.getPrecioTotal()) + "</total>\n");
                writer.write("        <porNoche>" + r.getHabitacion().getPrecioPorNoche() + "</porNoche>\n");
                writer.write("      </precio>\n");

                writer.write("    </reserva>\n");
            }
            writer.write("  </reservas>\n");

            // Estadísticas globales
            writer.write("  <estadisticas>\n");

            writer.write("    <porTipoHabitacion>\n");
            for (String tipo : porTipo.keySet()) {
                writer.write("      <" + tipo + ">\n");
                writer.write("        <totalReservas>" + porTipo.get(tipo) + "</totalReservas>\n");
                writer.write("        <ingresos>" + String.format("%.2f", ingresosTipo.get(tipo)) + "</ingresos>\n");
                writer.write("      </" + tipo + ">\n");
            }
            writer.write("    </porTipoHabitacion>\n");

            writer.write("    <porEstado>\n");
            for (String estado : porEstado.keySet()) {
                writer.write("      <" + estado + ">" + porEstado.get(estado) + "</" + estado + ">\n");
            }
            writer.write("    </porEstado>\n");

            writer.write("    <resumen>\n");
            writer.write("      <totalReservas>" + reservas.size() + "</totalReservas>\n");
            writer.write("      <ingresosTotal>" + String.format("%.2f", ingresosTotal) + "</ingresosTotal>\n");
            writer.write("      <nochesReservadas>" + totalNoches + "</nochesReservadas>\n");
            writer.write("    </resumen>\n");

            writer.write("  </estadisticas>\n");
            writer.write("</hotel>\n");

            System.out.println("✅ Archivo XML de reservas creado correctamente: " + archivo);
            return true;

        } catch (IOException e) {
            System.out.println("❌ Error al exportar XML: " + e.getMessage());
            return false;
        } finally {
            try { if (writer != null) writer.close(); }
            catch (IOException e) { System.out.println("⚠️ Error al cerrar archivo XML: " + e.getMessage()); }
        }
    }

    private static String escaparXML(String texto) {
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}

