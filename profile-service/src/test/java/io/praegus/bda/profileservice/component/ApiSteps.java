package io.praegus.bda.profileservice.component;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.Collections;

import static io.restassured.RestAssured.given;
import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;
import static org.assertj.core.api.Assertions.assertThat;

public class ApiSteps {

    @LocalServerPort
    private int port;

    @Autowired
    private ProfileScenarioState state;

    @When("user {string} retrieves {string}")
    public void get(String username, String url) {
        var response = baseRequest(username).get(url);
        state.setLatestResponse(response);
    }

    @Then("the response should be")
    public void responseBodyShouldBe(String expectedBody) {
        assertThatJson(state.getLatestResponse().prettyPrint()).isEqualTo(expectedBody);
    }

    @Then("the response status should be {int}")
    public void responseStatusShouldBe(int expectedStatus) {
        assertThat(state.getLatestResponse().statusCode()).isEqualTo(expectedStatus);
    }

    public RequestSpecification baseRequest(String username) {
        return given()
                .port(port)
                .contentType(ContentType.JSON)
                .auth()
                .oauth2(AuthorizationServerWireMock.generateJwtToken(username, Collections.emptyList()));
    }
}
