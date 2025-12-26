package examen_final.demo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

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
public class AlbumControllerTests {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testCrearAlbumYObtenerPorId() throws Exception {
        String nuevoAlbumJson = "{" +
                "\"nombre\":\"Panini World Cup\"," +
                "\"descripcion\":\"Album de prueba\"," +
                "\"tipoLaminas\":\"Figuritas\"," +
                "\"totalLaminas\":670" +
                "}";

        String response = mockMvc.perform(post("/albums")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevoAlbumJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre").value("Panini World Cup"))
                .andReturn().getResponse().getContentAsString();

        JsonNode node = objectMapper.readTree(response);
        long id = node.get("id").asLong();

        mockMvc.perform(get("/albums/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.tipoLaminas").value("Figuritas"));
    }

    @Test
    void testObtenerTodosLosAlbumes() throws Exception {
        // Crear un álbum
        String body = "{" +
                "\"nombre\":\"Test Album\"," +
                "\"tipoLaminas\":\"Figuritas\"," +
                "\"totalLaminas\":100" +
                "}";
        mockMvc.perform(post("/albums").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/albums"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists());
    }

    @Test
    void testActualizarYEliminarAlbum() throws Exception {
        String body = "{" +
                "\"nombre\":\"Album Inicial\"," +
                "\"tipoLaminas\":\"Cards\"," +
                "\"totalLaminas\":50" +
                "}";
        String resp = mockMvc.perform(post("/albums").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(resp).get("id").asLong();

        String update = "{" +
                "\"nombre\":\"Album Actualizado\"," +
                "\"totalLaminas\":60" +
                "}";
        mockMvc.perform(put("/albums/" + id).contentType(MediaType.APPLICATION_JSON).content(update))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Album Actualizado"))
                .andExpect(jsonPath("$.totalLaminas").value(60));

        mockMvc.perform(delete("/albums/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/albums/" + id))
                .andExpect(status().isNotFound());
    }
}
