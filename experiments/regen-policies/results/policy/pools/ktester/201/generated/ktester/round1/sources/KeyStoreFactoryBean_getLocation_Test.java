package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_getLocation_Test {

    /**
     * Instance under test.
     */
    private KeyStoreFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the reference – helps the garbage collector in larger suites.
        factoryBean = null;
    }

    /**
     * Provides a set of {@code setLocation} inputs together with the expected
     * {@code getLocation} output. The contract is that the getter returns exactly
     * the value that was supplied to the setter, without any transformation.
     */
    private static Stream<Arguments> locationProvider() {
        return Stream.of(// typical file system path
        Arguments.of("/etc/keystore.jks", "/etc/keystore.jks"), // whitespace‑only string – should be returned unchanged
        Arguments.of("   ", "   "), // classpath resource identifier
        Arguments.of("classpath:mykeystore.p12", "classpath:mykeystore.p12"));
    }

    @Test
    @DisplayName("getLocation() returns null when location has not been set")
    void getLocation_ReturnsNull_ByDefault() {
        // given – a newly constructed bean (setup in @BeforeEach)
        // when
        String location = factoryBean.getLocation();
        // then
        assertNull(location, "Location should be null before any setter is invoked");
    }

    @Test
    @DisplayName("getLocation() returns the value previously set via setLocation(String)")
    void getLocation_ReturnsValue_AfterSetLocation() {
        // given
        String expected = "classpath:mykeystore.jks";
        // when
        factoryBean.setLocation(expected);
        String actual = factoryBean.getLocation();
        // then
        assertEquals(expected, actual, "Location getter should return the exact value supplied to the setter");
    }

    @Test
    @DisplayName("getLocation() returns null when setLocation(null) is called")
    void getLocation_ReturnsNull_AfterSetLocationNull() {
        // given
        factoryBean.setLocation(null);
        // when
        String location = factoryBean.getLocation();
        // then
        assertNull(location, "Location should be null after explicitly setting it to null");
    }

    @Test
    @DisplayName("getLocation() correctly returns an empty string when setLocation(\"\") is called")
    void getLocation_ReturnsEmptyString_AfterSetLocationEmpty() {
        // given
        factoryBean.setLocation("");
        // when
        String location = factoryBean.getLocation();
        // then
        assertEquals("", location, "Location should return an empty string when set to empty");
    }

    @ParameterizedTest(name = "setLocation(''{0}'') → getLocation() returns ''{1}''")
    @MethodSource("locationProvider")
    @DisplayName("getLocation() returns the exact value passed to setLocation(String)")
    void getLocation_ReturnsExactValue_ForVariousInputs(String input, String expected) {
        // given
        factoryBean.setLocation(input);
        // when
        String actual = factoryBean.getLocation();
        // then
        assertEquals(expected, actual, () -> "Location getter should return the exact string that was set. Input: '" + input + "'");
    }

    @Test
    @DisplayName("getLocation() reflects the most recent value after multiple setLocation calls")
    void getLocation_ReflectsMostRecentValueAfterMultipleSets() {
        // given – set an initial value
        factoryBean.setLocation("oldLocation");
        // when – overwrite with a new value
        factoryBean.setLocation("newLocation");
        String actual = factoryBean.getLocation();
        // then
        assertEquals("newLocation", actual, "Location should reflect the latest value after successive setLocation invocations");
    }
}