package io.praegus.bda.locationservice.adapter.apipostcode;

public record AddressResponse(String street, String city, String number,
                              String postcode,
                              Geo geo,
                              String province) {
}