package exportacion.estudiantes;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class ExportadorXML {

    public static boolean exportar(ArrayList<Estudiante> lista, String archivo) {
        try {
            // Crear documento XML
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.newDocument();

            // Elemento raíz <clase>
            Element root = doc.createElement("clase");
            doc.appendChild(root);

            // Metadata
            Element metadata = doc.createElement("metadata");
            root.appendChild(metadata);

            // Fecha actual
            String fecha = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
            Element fechaElem = doc.createElement("fecha");
            fechaElem.appendChild(doc.createTextNode(fecha));
            metadata.appendChild(fechaElem);

            // Total de estudiantes
            Element totalElem = doc.createElement("totalEstudiantes");
            totalElem.appendChild(doc.createTextNode(String.valueOf(lista.size())));
            metadata.appendChild(totalElem);

            // Lista de estudiantes
            Element estudiantesElem = doc.createElement("estudiantes");
            root.appendChild(estudiantesElem);

            double suma = 0;
            double max = Double.MIN_VALUE;
            double min = Double.MAX_VALUE;

            for (Estudiante e : lista) {
                Element estudianteElem = doc.createElement("estudiante");
                estudianteElem.setAttribute("id", String.valueOf(e.getId()));
                estudiantesElem.appendChild(estudianteElem);

                Element nombre = doc.createElement("nombre");
                nombre.appendChild(doc.createTextNode(escaparXML(e.getNombre())));
                estudianteElem.appendChild(nombre);

                Element apellidos = doc.createElement("apellidos");
                apellidos.appendChild(doc.createTextNode(escaparXML(e.getApellidos())));
                estudianteElem.appendChild(apellidos);

                Element edad = doc.createElement("edad");
                edad.appendChild(doc.createTextNode(String.valueOf(e.getEdad())));
                estudianteElem.appendChild(edad);

                Element nota = doc.createElement("nota");
                nota.appendChild(doc.createTextNode(String.valueOf(e.getNota())));
                estudianteElem.appendChild(nota);

                suma += e.getNota();
                if (e.getNota() > max) max = e.getNota();
                if (e.getNota() < min) min = e.getNota();
            }

            double media = suma / lista.size();

            // Resumen
            Element resumen = doc.createElement("resumen");
            root.appendChild(resumen);

            Element notaMedia = doc.createElement("notaMedia");
            notaMedia.appendChild(doc.createTextNode(String.format("%.2f", media)));
            resumen.appendChild(notaMedia);

            Element notaMaxima = doc.createElement("notaMaxima");
            notaMaxima.appendChild(doc.createTextNode(String.valueOf(max)));
            resumen.appendChild(notaMaxima);

            Element notaMinima = doc.createElement("notaMinima");
            notaMinima.appendChild(doc.createTextNode(String.valueOf(min)));
            resumen.appendChild(notaMinima);

            // Guardar el XML en archivo
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(new File(archivo));

            transformer.transform(source, result);

            System.out.println("✅ Archivo XML creado correctamente: " + archivo);
            return true;

        } catch (Exception e) {
            System.out.println("❌ Error al exportar XML: " + e.getMessage());
            return false;
        }
    }

    // Método auxiliar para escapar caracteres especiales en XML
    private static String escaparXML(String texto) {
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
