Feature: Profile create

  Scenario: I can create a profile
    Given I ensure a profile for user "Fin12"

    When user "Fin12" retrieves "/profiles/Fin12"
    Then the response should be
    """
    {
      "address": { "valid": false },
      "dates": [],
      "dislikes": {
          "pets": false,
          "tattoos": false
      },
      "personalInformation": {
          "pets": false,
          "tattoos": false
      },
      "preferences": {
          "pets": false,
          "tattoos": false
      },
      "username": "Fin12"
  }
    """