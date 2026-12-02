*** Settings ***
Documentation    API-test om de Location service te controleren.
Library     RequestsLibrary
Library     Collections

*** Variables ***
${base_url}      http://location-service.blinddatingapp.finkingma.com
&{coordinate_1}     longitude=      latitude=
&{coordinate_2}     longitude=      latitude=

*** Test Cases ***
Doe check met postcode en huisnummer
    [Documentation]     voer een request uit voor een geldige postcode en huisnummer

    Create Session   test   ${base_url}
    &{request_body }        Create Dictionary   streetNumber=25     postalCode=3811HM
    ${response}             POST On Session     test        /location       json=${request_body}

    Status Should Be  200   ${response}

Zoek een locatie tussen 2 coördinaten
    [Documentation]     vind een locatie halverwege 2 coördinaten

    Create Session    test    ${base_url}

    Set To Dictionary    ${coordinate_1}    longitude=${5.3826838}     latitude=${52.156864}
    Set To Dictionary    ${coordinate_2}    longitude=${5.3826838}     latitude=${52.156864}

    @{coordinates_list}     Create List     ${coordinate_1}     ${coordinate_2}
    ${response}             POST On Session     test        /date-location       json=${coordinates_list}

    Status Should Be  200   ${response}

