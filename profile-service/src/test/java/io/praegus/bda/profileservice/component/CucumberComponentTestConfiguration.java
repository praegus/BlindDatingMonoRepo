package io.praegus.bda.profileservice.component;

import io.cucumber.spring.CucumberContextConfiguration;
import io.praegus.bda.profileservice.support.LocationServiceLandscapeInitializer;
import io.praegus.bda.profileservice.support.PostgresTestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(PostgresTestConfiguration.class)
@ContextConfiguration(initializers = {
        LocationServiceLandscapeInitializer.class,
        AuthorizationServerWireMock.class}
)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class CucumberComponentTestConfiguration {

}
