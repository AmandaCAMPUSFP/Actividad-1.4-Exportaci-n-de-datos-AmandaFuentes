package exportacion.hotel;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

public class ExportadorJSON {

    public static boolean exportar(ArrayList<Reserva> reservas, String archivo) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(archivo));
            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            writer.write("{\n  \"hotel\": {\n");

            // Información general
            writer.write("    \"informacion\": {\n");
            writer.write("      \"nombre\": \"Hotel Paradise\",\n");
            writer.write("      \"fecha\": \"" + LocalDate.now().format(formato) + "\",\n");
            writer.write("      \"totalReservas\": " + reservas.size() + "\n");
            writer.write("    },\n");

            // Clientes
            writer.write("    \"clientes\": {\n");
            HashMap<Integer, Cliente> clientesMap = new HashMap<>();
            for (Reserva r : reservas) clientesMap.put(r.getCliente().getId(), r.getCliente());

            int c = 0;
            for (int id : clientesMap.keySet()) {
                Cliente cl = clientesMap.get(id);
                writer.write("      \"" + id + "\": {\n");
                writer.write("        \"nombre\": \"" + escaparJSON(cl.getNombre()) + "\",\n");
                writer.write("        \"email\": \"" + escaparJSON(cl.getEmail()) + "\",\n");
                writer.write("        \"telefono\": \"" + escaparJSON(cl.getTelefono()) + "\"\n");
                writer.write("      }" + (++c < clientesMap.size() ? "," : "") + "\n");
            }
            writer.write("    },\n");

            // Habitaciones
            writer.write("    \"habitaciones\": {\n");
            HashMap<Integer, Habitacion> habitacionesMap = new HashMap<>();
            for (Reserva r : reservas) habitacionesMap.put(r.getHabitacion().getNumero(), r.getHabitacion());

            c = 0;
            for (int num : habitacionesMap.keySet()) {
                Habitacion h = habitacionesMap.get(num);
                writer.write("      \"" + num + "\": {\n");
                writer.write("        \"tipo\": \"" + escaparJSON(h.getTipo()) + "\",\n");
                writer.write("        \"precioPorNoche\": " + h.getPrecioPorNoche() + ",\n");
                writer.write("        \"disponible\": " + h.isDisponible() + "\n");
                writer.write("      }" + (++c < habitacionesMap.size() ? "," : "") + "\n");
            }
            writer.write("    },\n");

            // Reservas
            writer.write("    \"reservas\": [\n");
            for (int i = 0; i < reservas.size(); i++) {
                Reserva r = reservas.get(i);
                writer.write("      {\n");
                writer.write("        \"id\": " + r.getId() + ",\n");
                writer.write("        \"clienteId\": " + r.getCliente().getId() + ",\n");
                writer.write("        \"habitacionNumero\": " + r.getHabitacion().getNumero() + ",\n");
                writer.write("        \"fechaEntrada\": \"" + r.getFechaEntrada().format(formato) + "\",\n");
                writer.write("        \"fechaSalida\": \"" + r.getFechaSalida().format(formato) + "\",\n");
                writer.write("        \"noches\": " + r.getNoches() + ",\n");
                writer.write("        \"precioTotal\": " + String.format("%.2f", r.getPrecioTotal()) + ",\n");
                writer.write("        \"estado\": \"" + r.getEstado() + "\"\n");
                writer.write("      }" + (i < reservas.size() - 1 ? "," : "") + "\n");
            }
            writer.write("    ],\n");

            // Estadísticas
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

            writer.write("    \"estadisticas\": {\n");

            // Por tipo de habitación
            writer.write("      \"porTipoHabitacion\": {\n");
            c = 0;
            for (String tipo : porTipo.keySet()) {
                writer.write("        \"" + tipo + "\": {\n");
                writer.write("          \"totalReservas\": " + porTipo.get(tipo) + ",\n");
                writer.write("          \"ingresos\": " + String.format("%.2f", ingresosTipo.get(tipo)) + ",\n");
                writer.write("          \"porcentaje\": " + String.format("%.1f", porTipo.get(tipo) * 100.0 / reservas.size()) + "\n");
                writer.write("        }" + (++c < porTipo.size() ? "," : "") + "\n");
            }
            writer.write("      },\n");

            // Por estado
            writer.write("      \"porEstado\": {\n");
            c = 0;
            for (String estado : porEstado.keySet()) {
                writer.write("        \"" + estado + "\":" + porEstado.get(estado) + (++c < porEstado.size() ? "," : "") + "\n");
            }
            writer.write("      },\n");

            // Resumen global
            writer.write("      \"resumen\": {\n");
            writer.write("        \"totalReservas\": " + reservas.size() + ",\n");
            writer.write("        \"ingresosTotal\": " + String.format("%.2f", ingresosTotal) + ",\n");
            writer.write("        \"nochesReservadas\": " + totalNoches + ",\n");
            writer.write("        \"ocupacionMedia\": " + String.format("%.1f", totalNoches * 100.0 / (reservas.size() * 1)) + "\n"); // simplificado
            writer.write("      }\n");

            writer.write("    }\n"); // estadisticas
            writer.write("  }\n"); // hotel
            writer.write("}\n"); // cierre JSON

            System.out.println("✅ Archivo JSON de reservas creado correctamente: " + archivo);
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
