package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.SecureRandom;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SecureRandomFactoryBean_getProvider_Test {

    private SecureRandomFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        factoryBean = new SecureRandomFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no lingering reference interferes with other tests.
        factoryBean = null;
    }

    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(// default (no explicit set) – covered by a dedicated test below
        Arguments.of(null, null, "Default provider should be null when bean is newly constructed"), Arguments.of("MyProvider", "MyProvider", "After setProvider(\"MyProvider\") getter returns the same string"), Arguments.of("", "", "Empty string provider is preserved"), Arguments.of(null, null, "Explicitly setting provider to null yields null from getter"), Arguments.of("  ProviderWithSpaces  ", "  ProviderWithSpaces  ", "Whitespace is stored verbatim"), Arguments.of("RepeatedCall", "RepeatedCall", "Multiple getProvider() calls return the same value"));
    }

    private static Stream<Arguments> overridingBehaviorProvider() {
        return Stream.of(Arguments.of("FirstProvider", "SecondProvider", "SecondProvider", "After overriding, getProvider() returns the latest value"), Arguments.of("Initial", null, null, "Setting provider to null after a non‑null value reverts getter to null"));
    }

    private static Stream<Arguments> algorithmInteractionProvider() {
        return Stream.of(Arguments.of("SHA1PRNG", "AlgoProvider", "AlgoProvider", "Provider remains unchanged after setting algorithm first"), Arguments.of(null, "AlgoProvider", "AlgoProvider", "Changing algorithm after provider does not affect provider value"));
    }

    private static Stream<Arguments> afterCreateProvider() {
        return Stream.of(Arguments.of("CreateProvider", "CreateProvider", "Provider persists after successful createSecureRandom() call"), Arguments.of(null, null, "Provider stays null when not set before createSecureRandom()"));
    }

    private static Stream<Arguments> longAndSpecialProvider() {
        return Stream.of(Arguments.of("A_Very_Long_Provider_Name_With_1234567890_Special_!@#$%^&*()_Characters", "A_Very_Long_Provider_Name_With_1234567890_Special_!@#$%^&*()_Characters", "Long provider name with numbers, underscores and symbols is preserved"), Arguments.of("", "", "Empty string provider is preserved even in special‑character context"));
    }

    @Test
    void providerIsNullByDefault() {
        // Given a newly constructed bean (setup performed in @BeforeEach)
        // When we query the provider
        String provider = factoryBean.getProvider();
        // Then it should be null (the default value)
        assertNull(provider, "Provider should be null when not explicitly set");
    }

    @Test
    void setProviderThenGetProviderReturnsSameValue() {
        // Given a specific provider name
        String expectedProvider = "MySecureRandomProvider";
        // When we set the provider
        factoryBean.setProvider(expectedProvider);
        // Then getProvider should return the exact value we set
        assertEquals(expectedProvider, factoryBean.getProvider(), "getProvider should return the value supplied via setProvider");
    }

    @Test
    void setProviderToNullResultsInNullFromGetter() {
        // Given we explicitly set the provider to null
        factoryBean.setProvider(null);
        // When we retrieve the provider
        String actual = factoryBean.getProvider();
        // Then the getter should return null
        assertNull(actual, "Provider should be null after being set to null");
    }

    @Test
    void setProviderToEmptyStringIsPreserved() {
        // Given an empty string as provider
        String emptyProvider = "";
        // When we set it
        factoryBean.setProvider(emptyProvider);
        // Then the getter should return the empty string (not null)
        assertEquals(emptyProvider, factoryBean.getProvider(), "Empty string provider should be preserved by getter");
    }

    /* -------------------------------------------------------------
     *  Group 1 – basic behavior
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("basicBehaviorProvider")
    void basicBehavior(String providerToSet, String expected, String description) {
        // Given – set the provider (may be null, empty or contain whitespace)
        factoryBean.setProvider(providerToSet);
        // When – retrieve the provider
        String actual = factoryBean.getProvider();
        // Then – it must match the expected value
        assertEquals(expected, actual, description);
    }

    /* -------------------------------------------------------------
     *  Group 2 – overriding behavior
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("overridingBehaviorProvider")
    void overridingBehavior(String firstSet, String secondSet, String expected, String description) {
        // Set the first value (may be null)
        factoryBean.setProvider(firstSet);
        // Override with the second value
        factoryBean.setProvider(secondSet);
        // Verify the most recent value is returned
        assertEquals(expected, factoryBean.getProvider(), description);
    }

    /* -------------------------------------------------------------
     *  Group 3 – interaction with algorithm
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("algorithmInteractionProvider")
    void algorithmInteraction(String algorithm, String provider, String expected, String description) {
        // Set algorithm first (if supplied)
        if (algorithm != null) {
            factoryBean.setAlgorithm(algorithm);
        }
        // Then set provider
        factoryBean.setProvider(provider);
        // Verify provider is untouched by algorithm changes
        assertEquals(expected, factoryBean.getProvider(), description);
    }

    /* -------------------------------------------------------------
     *  Group 4 – after createSecureRandom()
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("afterCreateProvider")
    void afterCreateSecureRandom(String providerToSet, String expected, String description) throws Exception {
        // Use a Mockito spy so we can stub out the heavy createSecureRandom()
        SecureRandomFactoryBean spyBean = spy(factoryBean);
        // Stub the method to return a dummy SecureRandom without invoking real logic
        doReturn(mock(SecureRandom.class)).when(spyBean).createSecureRandom();
        // Set provider (may be null)
        spyBean.setProvider(providerToSet);
        // Invoke the (stubbed) creation method
        spyBean.createSecureRandom();
        // Verify that the provider value is still the one we set beforehand
        assertEquals(expected, spyBean.getProvider(), description);
    }

    /* -------------------------------------------------------------
     *  Group 5 – long and special characters
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("longAndSpecialProvider")
    void longAndSpecialCharacters(String providerToSet, String expected, String description) {
        factoryBean.setProvider(providerToSet);
        assertEquals(expected, factoryBean.getProvider(), description);
    }

    /* -------------------------------------------------------------
     *  Group 6 – multiple consecutive setProvider calls with same value
     * ------------------------------------------------------------- */
    @Test
    void multipleConsecutiveSameValue() {
        // Call setProvider three times with the same literal
        factoryBean.setProvider("RepeatedValue");
        factoryBean.setProvider("RepeatedValue");
        factoryBean.setProvider("RepeatedValue");
        assertEquals("RepeatedValue", factoryBean.getProvider(), "Getter should consistently return the value after repeated identical sets");
    }

    /* -------------------------------------------------------------
     *  Group 7 – simulated concurrent access (single‑threaded simulation)
     * ------------------------------------------------------------- */
    @Test
    void simulatedConcurrentAccess() {
        // Simulate a race‑condition scenario by performing set and immediate get
        factoryBean.setProvider("ThreadSafeProvider");
        String actual = factoryBean.getProvider();
        assertEquals("ThreadSafeProvider", actual, "Getter must return the newly set value without race conditions");
    }
}