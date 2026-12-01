package io.praegus.bda.profileservice;

import io.praegus.bda.profileservice.support.LocationServiceLandscapeInitializer;
import io.praegus.bda.profileservice.support.PostgresTestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@Import(PostgresTestConfiguration.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(initializers = LocationServiceLandscapeInitializer.class)
public abstract class BaseIntegrationTest {

}
