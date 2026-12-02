package com.klef.ms.sdp.service;
import com.klef.ms.sdp.dto.FareRequest;
import com.klef.ms.sdp.dto.FareResponse;

public interface FareService {
    FareResponse getRates();
    FareResponse updateRates(FareRequest request);
    Double calculateFare(Double distanceKm, Double durationMinutes);
}
