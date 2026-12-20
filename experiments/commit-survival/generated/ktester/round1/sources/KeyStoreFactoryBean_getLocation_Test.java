package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_getLocation_Test {

    private KeyStoreFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in larger test suites.
        factoryBean = null;
    }

    @Test
    @DisplayName("getLocation() returns null when no location has been set")
    void getLocation_ReturnsNull_ByDefault() {
        assertNull(factoryBean.getLocation(), "Location should be null before any setter invocation");
    }

    @Test
    @DisplayName("getLocation() returns the value previously set via setLocation(String)")
    void getLocation_ReturnsSetValue() {
        // given
        String expectedLocation = "classpath:mykeystore.jks";
        // when
        factoryBean.setLocation(expectedLocation);
        String actualLocation = factoryBean.getLocation();
        // then
        assertEquals(expectedLocation, actualLocation, "Location getter should return the exact value supplied to the setter");
    }

    @Test
    @DisplayName("getLocation() correctly handles empty string as location")
    void getLocation_HandlesEmptyString() {
        // given
        String emptyLocation = "";
        // when
        factoryBean.setLocation(emptyLocation);
        String actualLocation = factoryBean.getLocation();
        // then
        assertEquals(emptyLocation, actualLocation, "Location getter should return the empty string when it is set");
    }

    @Test
    @DisplayName("getLocation() returns the last set value when called multiple times")
    void getLocation_ReturnsLastSetValue() {
        // given
        String firstLocation = "classpath:first.jks";
        String secondLocation = "classpath:second.jks";
        // when
        factoryBean.setLocation(firstLocation);
        factoryBean.setLocation(secondLocation);
        String actualLocation = factoryBean.getLocation();
        // then
        assertEquals(secondLocation, actualLocation, "Location getter should reflect the most recent value set");
    }
}
