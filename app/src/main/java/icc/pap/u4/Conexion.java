package icc.pap.u4;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Conexion {
    private Conexion() {}

    public static Connection abrir() throws SQLException {
        Configuracion config = Configuracion.cargar();
        return DriverManager.getConnection(config.url(), config.usuario(), config.clave());
    }
}