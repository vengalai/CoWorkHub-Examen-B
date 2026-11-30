package com.coworkhub.aceptacion;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:examenb;MODE=MySQL;DB_CLOSE_DELAY=-1")
class IncidenciasTest {
    private static final String REPORTE = """
            {"tipo":"EQUIPMENT","descripcion":"El proyector no enciende"}
            """;
    private final HttpClient cliente = HttpClient.newHttpClient();
    private final JsonMapper json = JsonMapper.builder().build();

    @Value("${local.server.port}")
    private int puerto;

    @Test
    void registraUnaSolaIncidenciaAunqueLleguenDosReportesSimultaneos() throws Exception {
        String ana = login("ana");
        var peticion = post(8, REPORTE, ana);
        var uno = cliente.sendAsync(peticion, HttpResponse.BodyHandlers.ofString());
        var dos = cliente.sendAsync(peticion, HttpResponse.BodyHandlers.ofString());
        var primera = uno.join();
        var segunda = dos.join();
        var creada = primera.statusCode() == 201 ? primera : segunda;
        var duplicada = primera.statusCode() == 409 ? primera : segunda;
        JsonNode incidencia = verificar(creada, 201);
        assertEquals(8, incidencia.get("reservaId").asInt());
        assertTrue(incidencia.get("id").asLong() > 0);
        assertEquals("EQUIPMENT", incidencia.get("tipo").asString());
        assertEquals("El proyector no enciende", incidencia.get("descripcion").asString());
        assertDoesNotThrow(() -> java.time.LocalDateTime.parse(incidencia.get("fecha").asString()));
        assertEquals("EX-02", verificar(duplicada, 409).get("codigo").asString());
    }

    @Test
    void rechazaReservasCanceladasYPendientes() throws Exception {
        String bruno = login("bruno");
        assertEquals("EX-01", enviar(post(10, REPORTE, bruno), 409).get("codigo").asString());
        assertEquals("EX-01", enviar(post(1, REPORTE, login("ana")), 409).get("codigo").asString());
    }

    @Test
    void validaTipoYDescripcion() throws Exception {
        String ana = login("ana");
        for (String cuerpo : new String[]{
                "{\"descripcion\":\"Ruido\"}", "{\"tipo\":\"NOISE\",\"descripcion\":\"   \"}",
                "{\"tipo\":\"UNKNOWN\",\"descripcion\":\"Ruido\"}",
                "{\"tipo\":1,\"descripcion\":\"Ruido\"}",
                "{\"tipo\":\"OTHER\",\"descripcion\":\"" + "x".repeat(501) + "\"}"}) {
            enviar(post(13, cuerpo, ana), 400);
        }
    }

    @Test
    void soloElMiembroPropietarioPuedeReportar() throws Exception {
        enviar(post(2, REPORTE, login("ana")), 403);
        enviar(post(2, REPORTE, login("admin")), 403);
        enviar(post(2, REPORTE, login("recepcion")), 403);
        enviar(post(2, REPORTE, null), 401);
    }

    @Test
    void listaYAgrupaSoloLasIncidenciasDeLaSala() throws Exception {
        for (String usuario : new String[]{"admin", "recepcion"}) {
            String token = login(usuario);
            JsonNode lista = get("/api/salas/1/incidencias", token, 200);
            assertEquals(2, lista.size());
            JsonNode resumen = get("/api/salas/1/incidencias/resumen", token, 200);
            assertEquals(1, resumen.get("salaId").asInt());
            assertEquals(2, resumen.get("total").asInt());
            assertEquals(json.readTree("{\"EQUIPMENT\":1,\"CLEANING\":1}"), resumen.get("porTipo"));
            JsonNode vacio = get("/api/salas/3/incidencias/resumen", token, 200);
            assertEquals(0, vacio.get("total").asInt());
            assertTrue(vacio.get("porTipo").isEmpty());
            assertTrue(get("/api/salas/3/incidencias", token, 200).isEmpty());
            get("/api/salas/99999/incidencias", token, 404);
            get("/api/salas/99999/incidencias/resumen", token, 404);
        }
        get("/api/salas/1/incidencias", login("ana"), 403);
        get("/api/salas/1/incidencias/resumen", login("ana"), 403);
    }

    @Test
    void permiteReportarSobreUnaReservaConfirmada() throws Exception {
        enviar(post(2, REPORTE, login("bruno")), 201);
    }

    private String login(String usuario) throws Exception {
        var solicitud = peticion("/auth/login", null)
                .POST(HttpRequest.BodyPublishers.ofString("{\"nombreUsuario\":\"" + usuario
                        + "\",\"contrasena\":\"coworkhub123\"}")).build();
        return enviar(solicitud, 200).get("token").asString();
    }

    private HttpRequest post(int reserva, String cuerpo, String token) {
        return peticion("/api/reservas/" + reserva + "/incidencia", token)
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo)).build();
    }

    private JsonNode get(String ruta, String token, int estado) throws Exception {
        return enviar(peticion(ruta, token).GET().build(), estado);
    }

    private HttpRequest.Builder peticion(String ruta, String token) {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + ruta))
                .header("Content-Type", "application/json");
        if (token != null) builder.header("Authorization", "Bearer " + token);
        return builder;
    }

    private JsonNode enviar(HttpRequest peticion, int estado) throws Exception {
        return verificar(cliente.send(peticion, HttpResponse.BodyHandlers.ofString()), estado);
    }

    private JsonNode verificar(HttpResponse<String> respuesta, int estado) {
        assertEquals(estado, respuesta.statusCode(), respuesta.body());
        JsonNode datos = json.readTree(respuesta.body());
        if (estado >= 400) {
            assertTrue(datos.has("error") && datos.has("codigo") && datos.has("timestamp"));
        }
        return datos;
    }
}
