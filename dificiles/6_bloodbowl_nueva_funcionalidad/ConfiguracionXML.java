import java.io.File;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;

// Lee el fichero config.xml (con DOM, como en el tema 3) y guarda los datos de conexión
public class ConfiguracionXML {

    private static String driver;
    private static String url;
    private static String usuario;
    private static String password;

    // Bloque estático: se ejecuta una sola vez, la primera vez que se usa la clase
    static {
        try {
            // Ruta relativa: el fichero está en la carpeta desde la que se ejecuta el programa
            File file = new File("config.xml");

            // Cargamos el XML en memoria como un árbol DOM
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document documento = builder.parse(file);

            // Leemos el texto de cada etiqueta
            driver = leerEtiqueta(documento, "driver");
            url = leerEtiqueta(documento, "url");
            usuario = leerEtiqueta(documento, "user");
            password = leerEtiqueta(documento, "password");

        } catch (Exception e) {
            System.err.println("Error al leer el fichero config.xml");
            e.printStackTrace();
        }
    }

    // Devuelve el texto de la primera etiqueta con ese nombre
    private static String leerEtiqueta(Document documento, String etiqueta) {
        return documento.getElementsByTagName(etiqueta).item(0).getTextContent().trim();
    }

    public static String getDriver() {
        return driver;
    }

    public static String getUrl() {
        return url;
    }

    public static String getUsuario() {
        return usuario;
    }

    public static String getPassword() {
        return password;
    }
}
