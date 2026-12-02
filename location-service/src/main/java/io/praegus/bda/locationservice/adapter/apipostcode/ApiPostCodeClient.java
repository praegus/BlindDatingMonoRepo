package io.praegus.bda.locationservice.adapter.apipostcode;

import org.openapitools.model.Address;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Collections;

@Repository
public class ApiPostCodeClient {

    Logger logger = LoggerFactory.getLogger(ApiPostCodeClient.class);

    RestTemplate restTemplate = new RestTemplate();

    public Address retrieveLocation(Address address) {
        logger.info("attempting to retrieve location with postalcode {} and street number {}", address.getPostalCode(), address.getStreetNumber());
        var response = getAddressResponse(address.getPostalCode(), address.getStreetNumber());

        if (response.getStatusCode().value() != 200) {
            address.setValid(false);
            return address;
        }

        address.setLongitude(new BigDecimal(String.valueOf(response.getBody().geo().lon())));
        address.setLatitude(new BigDecimal(String.valueOf(response.getBody().geo().lat())));
        address.setValid(true);
        return address;
    }

    private ResponseEntity<AddressResponse> getAddressResponse(String zipCode, String houseNumber) {
        if (zipCode == null || houseNumber == null) {
            return ResponseEntity.notFound().build();
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.setBearerAuth("e5d2e31c-6a94-41c5-9e0c-1d4a38db9f98");

        HttpEntity<Void> entity = new HttpEntity<>(headers);
        try {
            return restTemplate.exchange(
                    "https://postcode.tech/api/v1/postcode/full?postcode="
                            + zipCode.replaceAll(" ", "")
                            + "&number=" + houseNumber,
                    HttpMethod.GET,
                    entity,
                    AddressResponse.class
            );
        } catch (Exception e) {
            logger.error("Error retrieving postcode details", e);
            return ResponseEntity.notFound().build();
        }
    }
}
