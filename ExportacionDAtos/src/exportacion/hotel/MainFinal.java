package exportacion.hotel;

import java.time.LocalDate;
import java.util.ArrayList;

public class MainFinal {
    public static void main(String[] args) {
        // Crear clientes y habitaciones de ejemplo
        Cliente c1 = new Cliente(1, "Juan García", "juan@email.com", "666111222");
        Cliente c2 = new Cliente(2, "María López", "maria@email.com", "666333444");

        Habitacion h101 = new Habitacion(101, "Doble", 90.0, false);
        Habitacion h205 = new Habitacion(205, "Suite", 200.0, true);

        // Crear reservas de ejemplo
        ArrayList<Reserva> reservas = new ArrayList<>();
        reservas.add(new Reserva(1, c1, h101, LocalDate.parse("2025-10-20"), LocalDate.parse("2025-10-23"), "Confirmada"));
        reservas.add(new Reserva(2, c2, h205, LocalDate.parse("2025-10-21"), LocalDate.parse("2025-10-25"), "Confirmada"));

        // ✅ Aplicar filtros avanzados
        ArrayList<Reserva> filtradas = Utils.filtrarReservas(reservas, null, null, null); // sin filtro
        Utils.ordenarReservas(filtradas, "fechaentrada");
        ArrayList<Reserva> clienteReservas = Utils.reservasPorCliente(filtradas, 1); // solo reservas de Juan

        // ✅ Exportar a CSV, XML y JSON con timestamp único
        String archivoCSV = Utils.nombreArchivo("reservas", "csv");
        String archivoXML = Utils.nombreArchivo("reservas", "xml");
        String archivoJSON = Utils.nombreArchivo("reservas", "json");

        ExportadorCSV.exportar(clienteReservas, archivoCSV);
        ExportadorXML.exportar(clienteReservas, archivoXML);
        ExportadorJSON.exportar(clienteReservas, archivoJSON);

        // ✅ Comprimir los archivos generados en un ZIP
        String[] archivos = {archivoCSV, archivoXML, archivoJSON};
        String zipNombre = Utils.nombreArchivo("exportaciones", "zip");
        Utils.comprimirArchivos(zipNombre, archivos);
    }
}
