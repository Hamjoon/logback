package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_getHostnameVerification_Test {

    private SSLParametersConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
    }

//     private static Stream<Arguments> stateTransitionProvider() {
//         return Stream.of(// true -> false
//         Arguments.of("Set true then false, final value should be false", (Runnable) () -> {
//             configuration.setHostnameVerification(true);
//             configuration.setHostnameVerification(false);
//         }, false), // false -> true
//         Arguments.of("Set false then true, final value should be true", (Runnable) () -> {
//             configuration.setHostnameVerification(false);
//             configuration.setHostnameVerification(true);
//         }, true), // true twice
//         Arguments.of("Set true twice, final value should remain true", (Runnable) () -> {
//             configuration.setHostnameVerification(true);
//             configuration.setHostnameVerification(true);
//         }, true));
//     }

    /**
     * Uses reflection to set the private {@code hostnameVerification} field of the
     * {@link SSLParametersConfiguration} instance.
     *
     * @param value the value to assign; may be {@code null} or any object (used for
     *              negative‑type tests)
     * @throws Exception if reflection fails
     */
    private void setHostnameVerificationField(Object value) throws Exception {
        Field field = SSLParametersConfiguration.class.getDeclaredField("hostnameVerification");
        field.setAccessible(true);
        field.set(configuration, value);
    }

    @Test
    void getHostnameVerification_returnsFalseWhenNotSet() {
        // Given: a fresh configuration (hostnameVerification == null)
        // When:
        boolean result = configuration.getHostnameVerification();
        // Then:
        assertFalse(result, "Expected getHostnameVerification() to return false when not configured");
    }

    @Test
    void getHostnameVerification_returnsTrueWhenSetToTrue() {
        // Given:
        configuration.setHostnameVerification(true);
        // When:
        boolean result = configuration.getHostnameVerification();
        // Then:
        assertTrue(result, "Expected getHostnameVerification() to return true after setting to true");
    }

    @Test
    void getHostnameVerification_returnsFalseWhenSetToFalse() {
        // Given:
        configuration.setHostnameVerification(false);
        // When:
        boolean result = configuration.getHostnameVerification();
        // Then:
        assertFalse(result, "Expected getHostnameVerification() to return false after setting to false");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("stateTransitionProvider")
    void getHostnameVerification_stateTransitions(String description, Runnable setup, boolean expected) {
        // Given: perform the specific sequence of setter calls
        setup.run();
        // When:
        boolean actual = configuration.getHostnameVerification();
        // Then:
        assertEquals(expected, actual, description);
    }

    @Test
    void getHostnameVerification_reflectionResetToNull_returnsDefaultFalse() throws Exception {
        // Given: set a true value first
        configuration.setHostnameVerification(true);
        // When: reset the private field to null via reflection
        setHostnameVerificationField(null);
        // Then: getter should fall back to default false
        assertFalse(configuration.getHostnameVerification(), "After reflection reset to null, getHostnameVerification() must return false");
    }

    @Test
    void getHostnameVerification_directReflectionNull_returnsDefaultFalse() throws Exception {
        // Given: without any prior setter, directly set the private field to null
        setHostnameVerificationField(null);
        // When:
        boolean result = configuration.getHostnameVerification();
        // Then:
        assertFalse(result, "Directly nullified field should cause getter to return false");
    }

    @Test
    void getHostnameVerification_invalidFieldType_Integer_throwsClassCastException() throws Exception {
        // Given: inject an Integer into the private Boolean field
        setHostnameVerificationField(Integer.valueOf(1));
        // When / Then: calling the getter should throw ClassCastException due to unboxing
        assertThrows(ClassCastException.class, configuration::getHostnameVerification, "Expected ClassCastException when hostnameVerification holds an Integer");
    }

    @Test
    void getHostnameVerification_invalidFieldType_String_throwsClassCastException() throws Exception {
        // Given: inject a String into the private Boolean field
        setHostnameVerificationField("true");
        // When / Then: calling the getter should throw ClassCastException
        assertThrows(ClassCastException.class, configuration::getHostnameVerification, "Expected ClassCastException when hostnameVerification holds a String");
    }
}