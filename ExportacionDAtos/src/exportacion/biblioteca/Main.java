package exportacion.biblioteca;

import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        ArrayList<Libro> libros = new ArrayList<>();
        libros.add(new Libro("978-84-123", "El Quijote", "Miguel de Cervantes", "Ficción", 1605, 863, true, 150));
        libros.add(new Libro("978-84-456", "Cien años de soledad", "Gabriel García Márquez", "Ficción", 1967, 471, false, 98));
        libros.add(new Libro("978-84-789", "Breve historia del tiempo", "Stephen Hawking", "Ciencia", 1988, 256, true, 120));
        libros.add(new Libro("978-84-987", "Sapiens", "Yuval Noah Harari", "Ciencia", 2011, 498, true, 95));

        ExportadorCSV.exportar(libros, "biblioteca.csv");
        ExportadorXML.exportar(libros, "biblioteca.xml");
        ExportadorJSON.exportar(libros, "biblioteca.json");
    }
}
