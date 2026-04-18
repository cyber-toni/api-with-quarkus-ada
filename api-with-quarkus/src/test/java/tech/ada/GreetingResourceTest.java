package tech.ada;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@QuarkusTest
class GreetingResourceTest {
    @Test
    void shouldListJogosWithoutAuthentication() {
        given()
          .when().get("/jogos")
          .then()
             .statusCode(200);
    }

}