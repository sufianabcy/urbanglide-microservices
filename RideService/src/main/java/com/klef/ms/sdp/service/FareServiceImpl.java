package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.FareRequest;
import com.klef.ms.sdp.dto.FareResponse;
import com.klef.ms.sdp.entity.Fare;
import com.klef.ms.sdp.repository.FareRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FareServiceImpl implements FareService {
    
    @Autowired
    private FareRepository repository;

    private FareResponse mapToResponse(Fare f) {
        if(f == null) return null;
        return FareResponse.builder()
                .id(f.getId())
                .baseFare(f.getBaseFare())
                .perKmRate(f.getPerKmRate())
                .perMinuteRate(f.getPerMinuteRate())
                .surgeMultiplier(f.getSurgeMultiplier())
                .build();
    }

    @Override
    public FareResponse getRates() {
        Fare fare = repository.findById(1L).orElseGet(() -> {
            Fare defaultFare = Fare.builder().baseFare(50.0).perKmRate(12.0).perMinuteRate(2.0).surgeMultiplier(1.0).build();
            return repository.save(defaultFare);
        });
        return mapToResponse(fare);
    }

    @Override
    public FareResponse updateRates(FareRequest request) {
        Fare fare = repository.findById(1L).orElse(new Fare());
        fare.setBaseFare(request.getBaseFare());
        fare.setPerKmRate(request.getPerKmRate());
        fare.setPerMinuteRate(request.getPerMinuteRate());
        fare.setSurgeMultiplier(request.getSurgeMultiplier());
        return mapToResponse(repository.save(fare));
    }

    @Override
    public Double calculateFare(Double distanceKm, Double durationMinutes) {
        Fare rates = repository.findById(1L).orElseGet(() -> repository.save(Fare.builder().baseFare(50.0).perKmRate(12.0).perMinuteRate(2.0).surgeMultiplier(1.0).build()));
        return (rates.getBaseFare() + (distanceKm * rates.getPerKmRate()) + (durationMinutes * rates.getPerMinuteRate())) * rates.getSurgeMultiplier();
    }
}
