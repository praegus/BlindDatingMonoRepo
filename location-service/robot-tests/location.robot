*** Settings ***
Documentation    API-test om de Location service te controleren.
Library     RequestsLibrary
Library     Collections

*** Variables ***
${base_url}      http://location-service.blinddatingapp.finkingma.com

*** Test Cases ***
Doe check met postcode en huisnummer
    [Documentation]     voer een request uit voor een geldige postcode en huisnummer

    Create Session   test   ${base_url}
    &{request_body }        Create Dictionary   streetNumber=15     postalCode=5411CE
    ${response}             POST On Session     test        /location       json=${request_body}

    Status Should Be  200   ${response}

Zoek een locatie tussen 2 coördinaten
    [Documentation]     vind een locatie halverwege 2 coördinaten

    Create Session    test    ${base_url}
    &{coordinate_1}             Create Dictionary       longitude=${5.3826838}     latitude=${52.156864}
    &{coordinate_2}             Create Dictionary        longitude=${5.66723}     latitude=${51.6941}

    @{coordinates_list}     Create List     ${coordinate_1}     ${coordinate_2}
    ${response}             POST On Session     test        /date-location       json=${coordinates_list}

    Status Should Be  200   ${response}

