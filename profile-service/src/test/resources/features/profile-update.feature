@profile-lifecycle.update-long-address
Feature: Profile updates

  Scenario: I can update a profile
    Given I ensure a profile for user "Fin"
    When user "Fin" updates his profile with
      | username | postalCode | gender | preferences.gender |
      | Fin      | 6545NB     | MAN    | WOMAN              |
    Then the response status should be 200

    When user "Fin" retrieves "/profiles/Fin"
    Then the response should be
    """
    {
        "additionalInfo": "",
        "address": {
            "street": "Damrak",
            "streetNumber": "1",
            "postalCode": "6545NB",
            "city": "Amsterdam",
            "valid": false
        },
        "dates": [

        ],
        "dislikes": {
            "gender": "MAN",
            "favoriteColor": "",
            "pets": false,
            "hairColor": "BROWN",
            "tattoos": false,
            "sports": "",
            "musicGenres": [
                "DANCE"
            ]
        },
        "firstname": "Fin",
        "lastname": "Kingma",
        "personalInformation": {
            "gender": "MAN",
            "favoriteColor": "",
            "pets": false,
            "hairColor": "BROWN",
            "tattoos": false,
            "sports": "",
            "musicGenres": [
                "DANCE"
            ]
        },
        "preferences": {
            "gender": "WOMAN",
            "favoriteColor": "",
            "pets": false,
            "hairColor": "BROWN",
            "tattoos": false,
            "sports": "",
            "musicGenres": [
                "DANCE"
            ]
        },
        "username": "Fin"
    }
    """