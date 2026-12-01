package io.praegus.bda.profileservice.component;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.Collections;
import java.util.Map;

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
        baseRequest(username).get(url);
    }

    @Then("the response should be")
    public void responseBodyShouldBe(String expectedBody) {
        assertThatJson(state.getLatestResponse().prettyPrint()).isEqualTo(expectedBody);
    }

    @Then("the response should have json path values")
    public void responseShouldHaveJsonPath(Map<String, String> expected) {
        expected.forEach((jsonPath, expectedValue) -> {
            var actualValue = state.getLatestResponse().jsonPath().getString(jsonPath);
            assertThat(actualValue).isEqualTo(expectedValue);
        });
    }

    @Then("the response status should be {int}")
    public void responseStatusShouldBe(int expectedStatus) {
        assertThat(state.getLatestResponse().statusCode()).isEqualTo(expectedStatus);
    }

    public RequestSpecification baseRequest(String username) {
        return given()
                .port(port)
                .contentType(ContentType.JSON)
                .filter((request, responseSpec, context) -> {
                    var response = context.next(request, responseSpec);
                    state.setLatestResponse(response);
                    return response;
                })
                .auth()
                .oauth2(AuthorizationServerWireMock.generateJwtToken(username, Collections.emptyList()));
    }
}
