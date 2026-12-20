package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setHostnameVerification_Test {

    private SSLParametersConfiguration configuration;

//     private MockSSLConfigurable configurable;

    /**
     * Holds the last value passed to {@code setHostnameVerification} on the mock.
     */
    private AtomicBoolean hostnameVerificationFlag;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the objects under test before each test case
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
        // Create a Mockito mock for SSLConfigurable and capture the hostname‑verification flag
//         configurable = mock(SSLConfigurable.class);
        hostnameVerificationFlag = new AtomicBoolean();
        // When the mock receives a call to setHostnameVerification(...), store the value
//         doAnswer(invocation -> {
            boolean value = invocation.getArgument(0);
            hostnameVerificationFlag.set(value);
            return null;
        }).when(configurable).setHostnameVerification(anyBoolean());
        // When the mock's isHostnameVerificationEnabled() is queried, return the stored value
        when(configurable.isHostnameVerificationEnabled()).thenAnswer(invocation -> hostnameVerificationFlag.get());
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> singleSetProvider() {
        return Stream.of(Arguments.of(true, true), Arguments.of(false, false));
    }

    @Test
    void testSetHostnameVerificationTrue() {
        // given
        configuration.setHostnameVerification(true);
        // when
        configuration.configure(configurable);
        // then
        assertTrue(configurable.isHostnameVerificationEnabled(), "Hostname verification should be enabled when set to true");
    }

    @Test
    void testSetHostnameVerificationFalse() {
        // given
        configuration.setHostnameVerification(false);
        // when
        configuration.configure(configurable);
        // then
        assertFalse(configurable.isHostnameVerificationEnabled(), "Hostname verification should be disabled when set to false");
    }

    /**
     * Verifies that the default value of {@code getHostnameVerification()}
     * is {@code false} when the setter has never been called.
     */
    @Test
    void defaultHostnameVerificationIsFalse() {
        // No call to setHostnameVerification()
        assertFalse(configuration.getHostnameVerification(), "Default hostname verification should be false (field is null).");
    }

    /**
     * Parameterised test for single‑set scenarios.
     *
     * @param input   the boolean value passed to {@code setHostnameVerification}
     * @param expected the expected result of {@code getHostnameVerification()}
     */
    @ParameterizedTest(name = "setHostnameVerification({0}) → getHostnameVerification() = {1}")
    @MethodSource("singleSetProvider")
    void singleSetScenarios(boolean input, boolean expected) {
        configuration.setHostnameVerification(input);
        assertEquals(expected, configuration.getHostnameVerification(), "Getter should reflect the value supplied to the setter.");
    }

    /**
     * Tests that a second call overwrites the previous value.
     */
    @Test
    void successiveDifferentValues_LastCallWins_TrueThenFalse() {
        configuration.setHostnameVerification(true);
        configuration.setHostnameVerification(false);
        assertFalse(configuration.getHostnameVerification(), "After setting true then false, getter should return false.");
    }

    @Test
    void successiveDifferentValues_LastCallWins_FalseThenTrue() {
        configuration.setHostnameVerification(false);
        configuration.setHostnameVerification(true);
        assertTrue(configuration.getHostnameVerification(), "After setting false then true, getter should return true.");
    }

    /**
     * Idempotent behaviour – setting the same value twice does not change the outcome.
     */
    @Test
    void idempotentTrue_Twice() {
        configuration.setHostnameVerification(true);
        configuration.setHostnameVerification(true);
        assertTrue(configuration.getHostnameVerification(), "Setting true twice should still result in true.");
    }

    @Test
    void idempotentFalse_Twice() {
        configuration.setHostnameVerification(false);
        configuration.setHostnameVerification(false);
        assertFalse(configuration.getHostnameVerification(), "Setting false twice should still result in false.");
    }

    /**
     * Ensures that unrelated setters do not affect the hostname‑verification flag.
     */
    @Test
    void unrelatedSetterSetNeedClientAuth_DoesNotChangeHostnameVerification() {
        configuration.setHostnameVerification(true);
        // unrelated setter
        configuration.setNeedClientAuth(Boolean.TRUE);
        assertTrue(configuration.getHostnameVerification(), "Hostname verification must stay true after calling setNeedClientAuth.");
    }

    @Test
    void unrelatedSetterSetIncludedProtocols_DoesNotChangeHostnameVerification() {
        configuration.setHostnameVerification(false);
        // unrelated setter
        configuration.setIncludedProtocols("TLSv1.2");
        assertFalse(configuration.getHostnameVerification(), "Hostname verification must stay false after calling setIncludedProtocols.");
    }
}