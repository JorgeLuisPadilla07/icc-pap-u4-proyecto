package icc.pap.u4.proyecto1.confi;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class SqlScripts {
    private SqlScripts() {}

    public static void ejecutar(Connection conexion, String recurso)
            throws IOException, SQLException {
        try (InputStream entrada = SqlScripts.class.getResourceAsStream(recurso)) {
            if (entrada == null) throw new IOException("No existe " + recurso);
            String sql = new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
            try (Statement sentencia = conexion.createStatement()) {
                sentencia.execute(sql);
            }
        }
    }
}