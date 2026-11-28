
package com.scholarsphere.eurekaserver;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
    "eureka.client.register-with-eureka=false",
    "eureka.client.fetch-registry=false",
    "server.port=0"
})
class EurekaServerTest {

    @Test
    void contextLoads() {
        // Test passes if Spring Boot starts successfully
    }
}
