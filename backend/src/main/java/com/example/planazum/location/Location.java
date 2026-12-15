package com.example.planazum.location;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Location {

    @Column(name = "location_name", nullable = false)
    private String name;

    @Column(name = "location_address", nullable = false)
    private String address;

    @Column(name = "location_city")
    private String city;

    // Geolocalización + integracion con Google Maps

    @Column(name = "location_latitude")
    private Double latitude;

    @Column(name = "location_longitude")
    private Double longitude;

    //ID de Google Places: identifica el lugar de forma estable
    @Column(name = "location_place_id")
    private String placeId;
}