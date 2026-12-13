package cl.elprofecarreno.app.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String RUTA_WALLET = "C:/Users/nyko/Desktop/Objeto/Wallet_unidad3";
    
    private static final String URL = "jdbc:oracle:thin:@unidad3_high?TNS_ADMIN=" + RUTA_WALLET;
    
    private static final String USUARIO = "admin"; 
    private static final String CLAVE = "18466Ni.18466Ni.";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}