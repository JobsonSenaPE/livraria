package br.com.fuctura.biblioteca.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class LivrariaApiIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void leituraPublicaEEscritaAutenticada() throws Exception {
        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Romance","descricao":"Livros de ficção e romance"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void fluxoCompletoCategoriaELivro() throws Exception {
        MvcResult categoriaResult = mockMvc.perform(post("/api/categorias")
                        .with(httpBasic("admin", "test-admin-password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Romance","descricao":"Livros de ficção e romance"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.nome").value("Romance"))
                .andReturn();
        int categoriaId = readId(categoriaResult);

        mockMvc.perform(post("/api/categorias")
                        .with(httpBasic("admin", "test-admin-password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"romance","descricao":"Outra descrição válida"}
                                """))
                .andExpect(status().isConflict());

        MvcResult livroResult = mockMvc.perform(post("/api/livros")
                        .with(httpBasic("admin", "test-admin-password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo":"Dom Casmurro",
                                  "autor":"Machado de Assis",
                                  "descricao":"Clássico da literatura brasileira",
                                  "edicao":"PRIMEIRA",
                                  "categoriaId":%d
                                }
                                """.formatted(categoriaId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoriaNome").value("Romance"))
                .andReturn();
        int livroId = readId(livroResult);

        mockMvc.perform(get("/api/livros").param("categoria", String.valueOf(categoriaId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].titulo").value("Dom Casmurro"));

        mockMvc.perform(delete("/api/categorias/{id}", categoriaId)
                        .with(httpBasic("admin", "test-admin-password")))
                .andExpect(status().isConflict());

        mockMvc.perform(put("/api/livros/{id}", livroId)
                        .with(httpBasic("admin", "test-admin-password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo":"Dom Casmurro",
                                  "autor":"Machado de Assis",
                                  "descricao":"Edição revisada para estudo",
                                  "edicao":"SEGUNDA",
                                  "categoriaId":%d
                                }
                                """.formatted(categoriaId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.edicao").value("SEGUNDA"));

        mockMvc.perform(post("/api/livros")
                        .with(httpBasic("admin", "test-admin-password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"","autor":"","edicao":"PRIMEIRA","categoriaId":%d}
                                """.formatted(categoriaId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.titulo").exists());
    }

    private int readId(MvcResult result) throws Exception {
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("id").asInt();
    }
}
