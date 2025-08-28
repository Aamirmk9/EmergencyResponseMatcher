package com.emergency.service;

import com.google.maps.DirectionsApi;
import com.google.maps.GeoApiContext;
import com.google.maps.model.DirectionsResult;
import com.google.maps.model.DirectionsRoute;
import com.google.maps.model.LatLng;
import com.google.maps.model.TravelMode;
import com.emergency.model.Location;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class GoogleMapsService {
    
    @Value("${google.maps.api.key:}")
    private String apiKey;
    
    private GeoApiContext context;
    
    @PostConstruct
    public void init() {
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            this.context = new GeoApiContext.Builder()
                    .apiKey(apiKey)
                    .build();
            log.info("Google Maps API initialized successfully");
        } else {
            log.warn("Google Maps API key not provided. Using fallback distance calculations.");
        }
    }
    
    public CompletableFuture<RouteInfo> getRouteAsync(Location origin, Location destination) {
        return CompletableFuture.supplyAsync(() -> getRoute(origin, destination));
    }
    
    public RouteInfo getRoute(Location origin, Location destination) {
        if (context == null) {
            // Fallback to direct distance calculation
            return getFallbackRoute(origin, destination);
        }
        
        try {
            LatLng originLatLng = new LatLng(origin.getLatitude(), origin.getLongitude());
            LatLng destLatLng = new LatLng(destination.getLatitude(), destination.getLongitude());
            
            DirectionsResult result = DirectionsApi.newRequest(context)
                    .origin(originLatLng)
                    .destination(destLatLng)
                    .mode(TravelMode.DRIVING)
                    .departureTimeNow()
                    .await();
            
            if (result.routes != null && result.routes.length > 0) {
                DirectionsRoute route = result.routes[0];
                if (route.legs != null && route.legs.length > 0) {
                    var leg = route.legs[0];
                    return new RouteInfo(
                            leg.distance.inMeters / 1000.0, // Convert to km
                            leg.duration.inSeconds / 60.0,  // Convert to minutes
                            leg.durationInTraffic != null ? leg.durationInTraffic.inSeconds / 60.0 : leg.duration.inSeconds / 60.0,
                            true
                    );
                }
            }
            
            log.warn("No route found between {} and {}", origin, destination);
            return getFallbackRoute(origin, destination);
            
        } catch (Exception e) {
            log.error("Error getting route from Google Maps API: {}", e.getMessage());
            return getFallbackRoute(origin, destination);
        }
    }
    
    private RouteInfo getFallbackRoute(Location origin, Location destination) {
        double distance = origin.distanceTo(destination);
        // Estimate travel time based on average speed (50 km/h for emergency vehicles)
        double estimatedTime = distance / 50.0 * 60; // Convert to minutes
        
        return new RouteInfo(distance, estimatedTime, estimatedTime, false);
    }
    
    public static class RouteInfo {
        private final double distanceKm;
        private final double durationMinutes;
        private final double durationWithTrafficMinutes;
        private final boolean fromGoogleMaps;
        
        public RouteInfo(double distanceKm, double durationMinutes, double durationWithTrafficMinutes, boolean fromGoogleMaps) {
            this.distanceKm = distanceKm;
            this.durationMinutes = durationMinutes;
            this.durationWithTrafficMinutes = durationWithTrafficMinutes;
            this.fromGoogleMaps = fromGoogleMaps;
        }
        
        public double getDistanceKm() { return distanceKm; }
        public double getDurationMinutes() { return durationMinutes; }
        public double getDurationWithTrafficMinutes() { return durationWithTrafficMinutes; }
        public boolean isFromGoogleMaps() { return fromGoogleMaps; }
        
        @Override
        public String toString() {
            return String.format("Route: %.2f km, %.1f min (%.1f min with traffic)", 
                    distanceKm, durationMinutes, durationWithTrafficMinutes);
        }
    }
}
