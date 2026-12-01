@profile-lifecycle.update-long-address
Feature: Profile updates

  Scenario: I can update a profile
    Given I ensure a profile for user "Fin"
    When I update profile "Fin" with
      | postalCode | gender | preferences.gender |
      | 6545NB     | MAN    | WOMAN              |
    Then the response status should be 200

    When I retrieve "/profiles/Fin"
    Then the response should be
    """
    {}
    """