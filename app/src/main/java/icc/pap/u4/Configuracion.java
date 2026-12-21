
package icc.pap.u4;

import io.github.cdimascio.dotenv.Dotenv;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public record Configuracion(
        String url,
        String usuario,
        String clave
) {

    private static final Dotenv dotenv = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    public static Configuracion cargar() {

        LoaderOptions opciones = new LoaderOptions();
        opciones.setMaxAliasesForCollections(10);
        opciones.setCodePointLimit(100_000);

        Yaml yaml = new Yaml(new SafeConstructor(opciones));

        try (InputStream entrada = Configuracion.class
                .getResourceAsStream("/application.yml")) {

            if (entrada == null) {
                throw new IllegalStateException(
                        "No se encontró application.yml"
                );
            }

            Map<String, Object> configuracion = yaml.load(entrada);

            if (configuracion == null ||
                    !(configuracion.get("database") instanceof Map<?, ?> database)) {
                throw new IllegalStateException(
                        "Falta la sección database"
                );
            }

            String url = resolver(database.get("url"));
            String usuario = resolver(database.get("user"));
            String clave = resolver(database.get("password"));

            if (!url.startsWith("jdbc:postgresql:")) {
                throw new IllegalStateException(
                        "La URL debe usar JDBC PostgreSQL"
                );
            }

            return new Configuracion(url, usuario, clave);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Error al leer application.yml", e
            );
        }
    }

    private static String resolver(Object valor) {

        if (!(valor instanceof String texto) || texto.isBlank()) {
            throw new IllegalStateException(
                    "Valor de configuración inválido"
            );
        }

        if (texto.matches("\\$\\{[A-Za-z_][A-Za-z0-9_]*\\}")) {

            String variable = texto.substring(2, texto.length() - 1);

            // Primero busca en las variables del sistema.
            String resultado = System.getenv(variable);

            // Si no existe, busca en el archivo .env.
            if (resultado == null || resultado.isBlank()) {
                resultado = dotenv.get(variable);
            }

            if (resultado == null || resultado.isBlank()) {
                throw new IllegalStateException(
                        "Variable no configurada: " + variable
                );
            }

            return resultado;
        }

        return texto;
    }

    @Override
    public String toString() {
        return "Configuracion[credenciales ocultas]";
    }
}
