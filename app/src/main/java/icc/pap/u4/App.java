package icc.pap.u4;

import java.sql.*;

public class App {
    public static void main(String[] args) throws Exception {
        String ejemplo = args.length == 0 ? "1" : args[0];
        switch (ejemplo) {
            case "1" -> runEjemplo1();
            case "2" -> runEjemplo2();
            case "3" -> runEjemplo3();
            default -> throw new IllegalArgumentException("Elige 1, 2 o 3");
        }
    }

    private static void runEjemplo1() throws SQLException {
        System.out.println("Ejemplo 1 - Conexión");
        try (Connection c = Conexion.abrir()) {
            DatabaseMetaData meta = c.getMetaData();
            System.out.println("Motor: " + meta.getDatabaseProductName());
            try (Statement s = c.createStatement();
                 ResultSet r = s.executeQuery("SELECT current_database(), current_user")) {
                if (r.next()) {
                    System.out.println("Base: " + r.getString(1));
                    System.out.println("Usuario: " + r.getString(2));
                }
            }
        }
    }

    private static void runEjemplo2() throws Exception {
        System.out.println("Ejemplo 2 - Esquema y datos iniciales");
        String[] recursos = {
            "/db/01-categoria.sql", "/db/02-producto.sql",
            "/db/03-categorias.sql", "/db/04-productos.sql"
        };
        try (Connection c = Conexion.abrir()) {
            c.setAutoCommit(false);
            try {
                for (String recurso : recursos) SqlScripts.ejecutar(c, recurso);
                c.commit();
                System.out.println("Esquema y datos disponibles");
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        }
    }

    private static void runEjemplo3() throws SQLException {
        System.out.println("Ejemplo 3 - Productos por categoría");
        String sql = "SELECT c.nombre, COUNT(p.id) AS cantidad "
                + "FROM categoria c LEFT JOIN producto p ON p.categoria_id = c.id "
                + "GROUP BY c.id, c.nombre ORDER BY c.nombre";
        try (Connection c = Conexion.abrir();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {
            while (r.next()) {
                System.out.println(r.getString("nombre") + ": " + r.getLong("cantidad"));
            }
        }
    }
}