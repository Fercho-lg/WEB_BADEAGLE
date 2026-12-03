/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author USUARIO
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Clase encargada de gestionar la conexión con la base de datos
 * del sistema SIGIBE - Bad Eagle Confecciones.
 *
 * @author Fernando Ledezma
 * @version 1.0
 */
public class conexion {

    // =====================================================
    // PARÁMETROS DE CONEXIÓN
    // =====================================================

   // =====================================================
    // MÉTODO DE CONEXIÓN
    // =====================================================

    /**
     * Establece la conexión con la base de datos MySQL.
     *
     * @return objeto Connection si la conexión es exitosa,
     *         null en caso contrario.
     */
       public static Connection conectar() {
        Connection con = null;

        try {
            // 1. Intentamos leer las variables de entorno (Nube - Render)
            String host = System.getenv("DB_HOST");
            String port = System.getenv("DB_PORT");
            String db   = System.getenv("DB_NAME");
            String user = System.getenv("DB_USER");
            String pass = System.getenv("DB_PASS");

            // 2. Si las variables son nulas o vacías, significa que estamos en Local (NetBeans)
            if (host == null || host.isBlank()) {
                host = "localhost";
                port = "3306";
                db   = "badeagle";
                user = "root";
                pass = ""; // Define la contraseña local fuera del repositorio (no hardcodear)
            }

            // 3. Construimos la URL (agregando el SSL que exige Aiven)
            String url = "jdbc:mysql://" + host + ":" + port + "/" + db
                    + "?sslMode=REQUIRED&allowPublicKeyRetrieval=true&serverTimezone=UTC";

            // Cargar el driver de MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establecer la conexión
            con = DriverManager.getConnection(url, user, pass);

            System.out.println("Conexión exitosa a la base de datos " + db);

        } catch (ClassNotFoundException e) {
            Logger.getLogger(conexion.class.getName()).log(Level.SEVERE, "Driver MySQL no encontrado", e);
        } catch (SQLException e) {
            Logger.getLogger(conexion.class.getName()).log(Level.SEVERE, "Conexión fallida a la base de datos", e);
        }

        return con;
    }

    // =====================================================
    // MÉTODO ALIAS (para compatibilidad con código previo)
    // =====================================================

    /**
     * Método alias para mantener compatibilidad con código existente
     * que llama a con.getConnection().
     *
     * @return objeto Connection
     */
    public Connection getConnection() {
        return conectar();
    }

    /**
     * Método alias para mantener compatibilidad con código existente
     * que llama a con.getConection() (versión con error ortográfico).
     *
     * @return objeto Connection
     */
    public Connection getConection() {
        return conectar();
    }
}
