package tech.ada;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@QuarkusTest
class JogoResourceSecurityTest {

    @Test
    void shouldDenyCreateGameWithoutAuthentication() {
        given()
                .contentType("application/json")
                .body("""
                        {
                          "titulo": "Novo Jogo",
                          "genero": "Aventura",
                          "preco": 99.9
                        }
                        """)
                .when()
                .post("/jogos")
                .then()
                .statusCode(401);
    }

    @Test
    void shouldDenyCreateGameForNonAdminUser() {
        given()
                .auth().preemptive().basic("jogador", "123456")
                .contentType("application/json")
                .body("""
                        {
                          "titulo": "Novo Jogo",
                          "genero": "Aventura",
                          "preco": 99.9
                        }
                        """)
                .when()
                .post("/jogos")
                .then()
                .statusCode(403);
    }

    @Test
    void shouldAllowCreateGameForAdminUser() {
        given()
                .auth().preemptive().basic("admin", "admin123")
                .contentType("application/json")
                .body("""
                        {
                          "titulo": "Novo Jogo Admin",
                          "genero": "RPG",
                          "preco": 129.9
                        }
                        """)
                .when()
                .post("/jogos")
                .then()
                .statusCode(201);
    }
}
