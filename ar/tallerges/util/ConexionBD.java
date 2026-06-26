package ar.tallerges.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utilitario transversal que centraliza la obtención de conexiones JDBC con la base de datos
 * MySQL del sistema. Las credenciales NO se escriben en el código fuente: se leen de un archivo
 * externo {@code config.properties} mediante las clases de E/S del paquete java.io
 * ({@link FileInputStream}) y la clase {@link Properties} del paquete java.util.
 *
 * Esto cumple dos objetivos del módulo 4: por un lado, ejercita la manipulación de archivos de
 * datos en Java; por el otro, mantiene las credenciales fuera del repositorio de código,
 * respetando la consideración de seguridad definida en las definiciones de comunicación.
 */
public class ConexionBD {

    // Nombre del archivo de configuración externo, buscado en el directorio de ejecución.
    private static final String ARCHIVO_CONFIG = "config.properties";

    private static String url;
    private static String usuario;
    private static String password;
    private static String driver;
    private static boolean configuracionCargada = false;

    // Constructor privado: la clase ofrece sólo métodos estáticos (no se instancia).
    private ConexionBD() {
    }

    /**
     * Lee por única vez las credenciales de conexión desde el archivo config.properties.
     * El bloque try-with-resources garantiza el cierre del flujo de entrada incluso ante error.
     */
    private static void cargarConfiguracion() throws SQLException {
        try (InputStream entrada = new FileInputStream(ARCHIVO_CONFIG)) {
            Properties propiedades = new Properties();
            propiedades.load(entrada);
            url = propiedades.getProperty("db.url");
            usuario = propiedades.getProperty("db.user");
            password = propiedades.getProperty("db.password");
            driver = propiedades.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
            configuracionCargada = true;
        } catch (IOException e) {
            // Se traduce el error de lectura de archivo a SQLException para unificar el
            // tipo de error que ven los DAO al pedir una conexión.
            throw new SQLException("No se pudo leer el archivo de configuración '"
                    + ARCHIVO_CONFIG + "'. Verificá que exista en el directorio de ejecución.", e);
        }
    }

    /**
     * Establece y devuelve una conexión activa con la base de datos.
     * Carga el driver JDBC con Class.forName y delega en DriverManager la apertura del vínculo.
     */
    public static Connection obtenerConexion() throws SQLException {
        if (!configuracionCargada) {
            cargarConfiguracion();
        }
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver JDBC '" + driver
                    + "'. Verificá que el conector MySQL esté en el classpath.", e);
        }
        return DriverManager.getConnection(url, usuario, password);
    }

    /**
     * Cierra una conexión liberando los recursos asociados. Tolera valores nulos
     * para poder invocarse con seguridad desde los bloques finally de los DAO.
     */
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("Advertencia: no se pudo cerrar la conexión. " + e.getMessage());
            }
        }
    }
}
