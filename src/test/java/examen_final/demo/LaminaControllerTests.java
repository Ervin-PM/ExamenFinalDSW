package examen_final.demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "server.servlet.context-path=/api"
})
public class LaminaControllerTests {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private long albumId;

    @BeforeEach
    void setupAlbum() throws Exception {
        String nuevoAlbumJson = "{" +
                "\"nombre\":\"Album Lamina\"," +
                "\"tipoLaminas\":\"Figuritas\"," +
                "\"totalLaminas\":10" +
                "}";
        String response = mockMvc.perform(post("/albums")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevoAlbumJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode node = objectMapper.readTree(response);
        albumId = node.get("id").asLong();
    }

    @Test
    void testCrearLaminaYObtenerPorId() throws Exception {
        String nuevaLamina = "{" +
                "\"numero\":1," +
                "\"nombre\":\"Jugador 1\"," +
                "\"cantidadObtenida\":2" +
                "}";
        String resp = mockMvc.perform(post("/albums/" + albumId + "/laminas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevaLamina))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.cantidadObtenida").value(2))
                .andReturn().getResponse().getContentAsString();
        long laminaId = objectMapper.readTree(resp).get("id").asLong();

        mockMvc.perform(get("/albums/" + albumId + "/laminas/" + laminaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numero").value(1));
    }

    @Test
    void testObtenerLaminasPorAlbum() throws Exception {
        String lamina1 = "{" +
                "\"numero\":2," +
                "\"nombre\":\"Jugador 2\"" +
                "}";
        mockMvc.perform(post("/albums/" + albumId + "/laminas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lamina1))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/albums/" + albumId + "/laminas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists());
    }

    @Test
    void testIncrementarCantidad() throws Exception {
        String lamina = "{" +
                "\"numero\":3," +
                "\"nombre\":\"Jugador 3\"," +
                "\"cantidadObtenida\":1" +
                "}";
        String resp = mockMvc.perform(post("/albums/" + albumId + "/laminas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lamina))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long laminaId = objectMapper.readTree(resp).get("id").asLong();

        mockMvc.perform(post("/albums/" + albumId + "/laminas/" + laminaId + "/incrementar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidadObtenida").value(2));
    }

    @Test
    void testActualizarLamina() throws Exception {
        String lamina = "{" +
                "\"numero\":4," +
                "\"nombre\":\"Jugador 4\"," +
                "\"cantidadObtenida\":1" +
                "}";
        String resp = mockMvc.perform(post("/albums/" + albumId + "/laminas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lamina))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long laminaId = objectMapper.readTree(resp).get("id").asLong();

        String update = "{" +
                "\"nombre\":\"Jugador 4 Actualizado\"," +
                "\"cantidadObtenida\":3" +
                "}";
        mockMvc.perform(put("/albums/" + albumId + "/laminas/" + laminaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(update))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Jugador 4 Actualizado"))
                .andExpect(jsonPath("$.cantidadObtenida").value(3));
    }

    @Test
    void testFaltantesYRepetidasEndpoints() throws Exception {
        // Crear una lámina con cantidad 0 -> faltante
        String faltante = "{" +
                "\"numero\":5," +
                "\"nombre\":\"Jugador 5\"," +
                "\"cantidadObtenida\":0" +
                "}";
        mockMvc.perform(post("/albums/" + albumId + "/laminas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(faltante))
                .andExpect(status().isCreated());

        // Crear repetida: cantidad 3 -> repetidas = 2
        String repetida = "{" +
                "\"numero\":6," +
                "\"nombre\":\"Jugador 6\"," +
                "\"cantidadObtenida\":3" +
                "}";
        mockMvc.perform(post("/albums/" + albumId + "/laminas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(repetida))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/albums/" + albumId + "/laminas/faltantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numero").value(5));

        mockMvc.perform(get("/albums/" + albumId + "/laminas/repetidas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numero").value(6))
                .andExpect(jsonPath("$[0].cantidadRepetida").value(2));
    }

    @Test
    void testCargaMasiva() throws Exception {
        String body = "{" +
                "\"numeros\":[1,1,2,3,3,3,4]" +
                "}";
        mockMvc.perform(post("/albums/" + albumId + "/laminas/cargar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().string("Láminas cargadas exitosamente"));

        mockMvc.perform(get("/albums/" + albumId + "/laminas/repetidas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numero").value(1))
                .andExpect(jsonPath("$[0].cantidadRepetida").value(1));
    }
}
