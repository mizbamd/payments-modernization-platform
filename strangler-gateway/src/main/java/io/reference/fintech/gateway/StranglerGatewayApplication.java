package io.reference.fintech.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The strangler facade. All clients point here. Internally it routes a controllable percentage of
 * traffic to the new services while the rest still hits the legacy core. As confidence grows the
 * weight shifts to 100% new and the legacy route is deleted -- the fig has strangled the host tree.
 */
@SpringBootApplication
public class StranglerGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(StranglerGatewayApplication.class, args);
    }
}
