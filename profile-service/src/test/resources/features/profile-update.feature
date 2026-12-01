Feature: Profile updates

  Scenario: I can update a profile
    Given I ensure a profile for user "Fin"
    When user "Fin" updates his profile with
      | username | postalCode | gender | preferences.gender |
      | Fin      | 6545NB     | MAN    | WOMAN              |
    Then the response status should be 200

    When user "Fin" retrieves "/profiles/Fin"
    Then the response should have json path values
      | address.postalCode         | 6545NB |
      | personalInformation.gender | MAN    |
      | preferences.gender         | WOMAN  |
