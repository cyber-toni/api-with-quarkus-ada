package tech.ada;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class JogoResourceTest {

    @Test
    @Order(1)
    void deveCriarListarEPaginarJogos() {
        criarJogo("Teste List 1", "Ação", 10.0);
        criarJogo("Teste List 2", "RPG", 20.0);
        criarJogo("Teste List 3", "Esporte", 30.0);

        given()
                .queryParam("page", 0)
                .queryParam("size", 2)
                .when().get("/jogos")
                .then()
                .statusCode(200)
                .body("totalPaginas", is(2))
                .body("quantidadeItensPorPagina", is(2))
                .body("pagina", is(0))
                .body("totalElementos", greaterThanOrEqualTo(3))
                .body("produtos", hasSize(2));
    }

    @Test
    @Order(2)
    void deveBuscarAtualizarERemoverPorId() {
        Response response = given()
                .contentType("application/json")
                .body("""
                        {
                          "titulo": "Teste CRUD",
                          "genero": "Aventura",
                          "preco": 49.9
                        }
                        """)
                .when().post("/jogos")
                .then()
                .statusCode(201)
                .extract().response();

        JsonPath json = response.jsonPath();
        Long id = json.getLong("id");

        given()
                .when().get("/jogos/" + id)
                .then()
                .statusCode(200)
                .body("titulo", is("Teste CRUD"));

        given()
                .contentType("application/json")
                .body("""
                        {
                          "titulo": "Teste CRUD Atualizado",
                          "genero": "Aventura",
                          "preco": 59.9
                        }
                        """)
                .when().put("/jogos/" + id)
                .then()
                .statusCode(200)
                .body("titulo", is("Teste CRUD Atualizado"));

        given()
                .when().delete("/jogos/" + id)
                .then()
                .statusCode(204);

        given()
                .when().get("/jogos/" + id)
                .then()
                .statusCode(404)
                .body("erro", is("Jogo não encontrado"));
    }

    @Test
    @Order(3)
    void deveValidarPayloadEParametroObrigatorio() {
        given()
                .contentType("application/json")
                .body("""
                        {
                          "titulo": "",
                          "genero": "",
                          "preco": null
                        }
                        """)
                .when().post("/jogos")
                .then()
                .statusCode(400)
                .body("erros", not(empty()));

        given()
                .when().get("/jogos/titulo")
                .then()
                .statusCode(400);
    }

    private static void criarJogo(String titulo, String genero, Double preco) {
        given()
                .contentType("application/json")
                .body("""
                        {
                          "titulo": "%s",
                          "genero": "%s",
                          "preco": %s
                        }
                        """.formatted(titulo, genero, preco))
                .when().post("/jogos")
                .then()
                .statusCode(jakarta.ws.rs.core.Response.Status.CREATED.getStatusCode());
    }
}