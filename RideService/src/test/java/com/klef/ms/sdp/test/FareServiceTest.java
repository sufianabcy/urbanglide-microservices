package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klef.ms.sdp.entity.Fare;
import com.klef.ms.sdp.repository.FareRepository;
import com.klef.ms.sdp.service.FareServiceImpl;

// fare = (base + km * perKm + minutes * perMinute) * surge
@ExtendWith(MockitoExtension.class)
public class FareServiceTest
{
    @Mock
    private FareRepository repository;

    @InjectMocks
    private FareServiceImpl service;

    private void rates(double base, double perKm, double perMinute, double surge)
    {
        Fare fare = Fare.builder().id(1L).baseFare(base).perKmRate(perKm)
                .perMinuteRate(perMinute).surgeMultiplier(surge).build();
        when(repository.findById(1L)).thenReturn(Optional.of(fare));
    }

    @Test
    void testFareWithDefaultRates()
    {
        rates(50.0, 12.0, 2.0, 1.0);
        // 50 + 10 km * 12 + 20 min * 2 = 210
        assertEquals(210.0, service.calculateFare(10.0, 20.0), 0.001);
    }

    @Test
    void testSurgeMultipliesTheWholeFare()
    {
        rates(50.0, 12.0, 2.0, 1.5);
        assertEquals(315.0, service.calculateFare(10.0, 20.0), 0.001);
    }

    @Test
    void testZeroDistanceAndTimeIsTheBaseFare()
    {
        rates(50.0, 12.0, 2.0, 1.0);
        assertEquals(50.0, service.calculateFare(0.0, 0.0), 0.001);
    }

    @Test
    void testDefaultRatesAreCreatedWhenNoneAreSaved()
    {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        when(repository.save(any(Fare.class))).thenAnswer(call -> call.getArgument(0));
        // Built-in defaults: base 50, 12 per km, 2 per minute, surge 1
        assertEquals(110.0, service.calculateFare(5.0, 0.0), 0.001);
    }
}
