package exportacion.hotel;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;

public class Utils {

    public static ArrayList<Reserva> filtrarReservas(ArrayList<Reserva> reservas, String estado, LocalDate desde, LocalDate hasta) {
        ArrayList<Reserva> filtradas = new ArrayList<>();
        for (Reserva r : reservas) {
            boolean ok = true;
            if (estado != null && !r.getEstado().equalsIgnoreCase(estado)) ok = false;
            if (desde != null && r.getFechaEntrada().isBefore(desde)) ok = false;
            if (hasta != null && r.getFechaSalida().isAfter(hasta)) ok = false;
            if (ok) filtradas.add(r);
        }
        return filtradas;
    }

    public static void ordenarReservas(ArrayList<Reserva> reservas, String criterio) {
        switch(criterio.toLowerCase()) {
            case "fechaentrada":
                reservas.sort(Comparator.comparing(Reserva::getFechaEntrada));
                break;
            case "precio":
                reservas.sort(Comparator.comparing(Reserva::getPrecioTotal).reversed());
                break;
            case "cliente":
                reservas.sort(Comparator.comparing(r -> r.getCliente().getNombre()));
                break;
        }
    }

    public static ArrayList<Reserva> reservasPorCliente(ArrayList<Reserva> reservas, int idCliente) {
        ArrayList<Reserva> resultado = new ArrayList<>();
        for (Reserva r : reservas) {
            if (r.getCliente().getId() == idCliente) resultado.add(r);
        }
        return resultado;
    }

    public static String nombreArchivo(String base, String extension) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return base + "_" + timestamp + "." + extension;
    }

    public static void comprimirArchivos(String zipNombre, String[] archivos) {
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipNombre))) {
            for (String archivo : archivos) {
                FileInputStream fis = new FileInputStream(archivo);
                zos.putNextEntry(new ZipEntry(archivo));

                byte[] buffer = new byte[1024];
                int length;
                while ((length = fis.read(buffer)) >= 0) {
                    zos.write(buffer, 0, length);
                }

                zos.closeEntry();
                fis.close();
            }
            System.out.println("✅ Archivos comprimidos correctamente en: " + zipNombre);
        } catch (Exception e) {
            System.out.println("❌ Error al comprimir archivos: " + e.getMessage());
        }
    }
}
