package io.praegus.bda.profileservice.support;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.event.ContextClosedEvent;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;

public final class LocationServiceLandscapeInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final WireMockServer locationService =
            new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());

    public static void stubUnresolvedLocationLookup() {
        locationService.stubFor(post(urlEqualTo("/location"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "valid": false
                                }
                                """)));
    }

    public static void verifyLocationLookupCalled() {
        locationService.verify(postRequestedFor(urlEqualTo("/location"))
                .withHeader("Content-Type", equalTo("application/json")));
    }

    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        locationService.start();
        stubUnresolvedLocationLookup();

        WireMock.configureFor(locationService.getOptions().bindAddress(), locationService.port());
        TestPropertyValues.of(
                "endpoints.locationService=" + locationService.baseUrl()
        ).applyTo(applicationContext);
        applicationContext.addApplicationListener(event -> {
            if (event instanceof ContextClosedEvent) {
                locationService.stop();
            }
        });
    }
}
