package io.praegus.bda.profileservice.component;

import io.cucumber.java.DataTableType;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import org.openapitools.model.Characteristics;
import org.openapitools.model.Address;
import org.openapitools.model.Gender;
import org.openapitools.model.HairColor;
import org.openapitools.model.MusicGenre;
import org.openapitools.model.Profile;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class ProfileUpdateSteps {

    @Autowired
    ApiSteps apiSteps;

    @Autowired
    ProfileScenarioState state;

    @Given("I ensure a profile for user {string}")
    public void createProfileForUser(String username) {
        state.setUsername(username.substring(0, Math.min(username.length(), 4))
                + UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        state.setLatestResponse(apiSteps.baseRequest()
                .put("/account/profile"));

        assertThat(state.getLatestResponse().statusCode()).isEqualTo(200);
        assertThat(state.getLatestResponse().jsonPath().getString("username")).isEqualTo(state.getUsername());
    }

    @DataTableType(replaceWithEmptyString = "[empty]")
    public Profile transform(Map<String, String> entry) {
        return Profile.builder()
                .username(entry.getOrDefault("username", state.getUsername()))
                .firstname(entry.getOrDefault("firstname", "Fin"))
                .lastname(entry.getOrDefault("lastname", "Kingma"))
                .additionalInfo(entry.getOrDefault("additionalInfo", ""))
                .address(Address.builder()
                        .street(entry.getOrDefault("street", "Damrak"))
                        .streetNumber(entry.getOrDefault("streetNumber", "1"))
                        .postalCode(entry.getOrDefault("postalCode", "1234AA"))
                        .city(entry.getOrDefault("city", "Amsterdam"))
                        .build())
                .personalInformation(characteristics(entry, ""))
                .preferences(characteristics(entry, "preferences."))
                .dislikes(characteristics(entry, "dislikes."))
                .build();
    }

    private Characteristics characteristics(Map<String, String> entry, String prefix) {
        return Characteristics.builder()
                .gender(Gender.fromValue(entry.getOrDefault(prefix + "gender", "MAN").trim().toUpperCase(Locale.ROOT)))
                .favoriteColor(entry.getOrDefault(prefix + "favoriteColor", ""))
                .pets(booleanValue(entry, prefix + "pets"))
                .hairColor(HairColor.fromValue(entry.getOrDefault(prefix + "hairColor", "BROWN").trim().toUpperCase(Locale.ROOT)))
                .tattoos(booleanValue(entry, prefix + "tattoos"))
                .sports(entry.getOrDefault(prefix + "sports", ""))
                .musicGenres(Arrays.stream(entry.getOrDefault(prefix + "musicGenres", "DANCE").split(","))
                        .map(String::trim)
                        .filter(value -> !value.isEmpty())
                        .map(value -> MusicGenre.fromValue(value.toUpperCase(Locale.ROOT)))
                        .toList())
                .build();
    }

    private boolean booleanValue(Map<String, String> entry, String key) {
        String value = entry.getOrDefault(key, "false").trim();
        if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false")) {
            throw new IllegalArgumentException(key + " must be true or false, got: " + value);
        }
        return Boolean.parseBoolean(value);
    }

    @When("I update profile {string} with")
    public void updateProfileWith(String username, Profile profile) {
        state.setLatestResponse(apiSteps.baseRequest()
                .body(profile)
                .put("/profiles/{username}", username));
    }
}
