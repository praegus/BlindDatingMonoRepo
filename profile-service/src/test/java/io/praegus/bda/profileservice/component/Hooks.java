package io.praegus.bda.profileservice.component;

import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import org.springframework.beans.factory.annotation.Autowired;

public class Hooks {

    @Autowired
    ProfileScenarioState state;

    @After
    public void after(Scenario scenario) {
        if (scenario.isFailed() && state.getLatestResponse() != null) {
            state.getLatestResponse().prettyPeek();
        }
    }
}
