package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

// retained from template; no mocks are used here
@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_getLocation_Test {

    private KeyStoreFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        factoryBean = null;
    }

    /**
     * Provides a stream of arguments: the value passed to {@code setLocation}
     * and the expected result from {@code getLocation}.
     *
     * <p>Four scenarios are covered:
     *
     * <ol>
     *   <li>Normal non‑empty string</li>
     *   <li>Empty string</li>
     *   <li>Explicit {@code null}</li>
     * </ol>
     */
    private static Stream<Arguments> locationProvider() {
        return Stream.of(// Normal non‑empty string
        Arguments.of("classpath:keystore.jks", "classpath:keystore.jks"), // Empty string (should be returned as‑is, not converted to null)
        Arguments.of("", ""), // Explicit null (should result in null)
        Arguments.of(null, null));
    }

    @Test
    void getLocation_returnsNullWhenNotSet() {
        assertNull(factoryBean.getLocation(), "Location should be null before it is set");
    }

    @Test
    void getLocation_returnsValueAfterSet() {
        String expectedLocation = "classpath:test-keystore.jks";
        factoryBean.setLocation(expectedLocation);
        assertEquals(expectedLocation, factoryBean.getLocation(), "Location should match the value that was set");
    }

    @ParameterizedTest(name = "[{index}] setLocation({0}) → getLocation() = {1}")
    @MethodSource("locationProvider")
    void getLocation_behaviourBasedOnSetLocation(String inputLocation, String expectedLocation) {
        // Act: set the location (may be null or empty)
        factoryBean.setLocation(inputLocation);
        // Assert: getLocation should reflect exactly what was set
        assertEquals(expectedLocation, factoryBean.getLocation(), () -> "After setLocation(" + String.valueOf(inputLocation) + "), " + "getLocation() should return " + String.valueOf(expectedLocation));
    }
}