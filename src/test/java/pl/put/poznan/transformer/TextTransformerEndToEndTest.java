package pl.put.poznan.transformer;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import pl.put.poznan.transformer.app.TextTransformerApplication;

/**
 * End-to-end tests: the whole application with real transformations, called through REST.
 */
@SpringBootTest(classes = TextTransformerApplication.class)
@AutoConfigureMockMvc
class TextTransformerEndToEndTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void postRunsSequenceOfTransformations() throws Exception {
        mvc.perform(post("/api/transform")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"text": "prof. Nowak ma 21 lat i na przykład kota",
                                 "transforms": ["expand", "numbers", "abbreviate", "upper"]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("prof. Nowak ma 21 lat i na przykład kota"))
                .andExpect(jsonPath("$.result")
                        .value("PROFESOR NOWAK MA DWADZIEŚCIA JEDEN LAT I NP. KOTA"));
    }

    @Test
    void getRunsSequenceOfTransformations() throws Exception {
        mvc.perform(get("/api/transform").param("text", "MirEk").param("transforms", "inverse,lower"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("kerim"));
    }

    @Test
    void listsAllSprintOneTransformations() throws Exception {
        mvc.perform(get("/api/transforms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", containsInAnyOrder("upper", "lower", "capitalize",
                        "inverse", "numbers", "abbreviate", "expand")));
    }

    @Test
    void unknownTransformationGives400() throws Exception {
        mvc.perform(get("/api/transform").param("text", "abc").param("transforms", "upper,foo"))
                .andExpect(status().isBadRequest());
    }
}
