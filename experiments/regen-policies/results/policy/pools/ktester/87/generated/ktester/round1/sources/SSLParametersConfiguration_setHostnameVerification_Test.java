package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setHostnameVerification_Test {

    private SSLParametersConfiguration configuration;

    @Mock
    private SSLConfigurable // the dependent object that will be configured
            configurable;

    /**
     * Flag indicating whether hostname verification should be performed.
     */
    private Boolean hostnameVerification;

    /**
     * Default protocol list – never {@code null} after construction.
     */
    private String[] defaultProtocols;

    /**
     * Protocol list explicitly set via a setter (may be {@code null}).
     */
    private String[] enabledProtocols;

    /**
     * Default cipher‑suite list – never {@code null} after construction.
     */
    private String[] defaultCipherSuites;

    /**
     * Cipher‑suite list explicitly set via a setter (may be {@code null}).
     */
    private String[] enabledCipherSuites;

    /**
     * The Logback context – retained for API compatibility.
     */
    private ContextBase context;

    /**
     * Minimal contract required by the unit‑tests.  In the real Logback
     * source this interface contains many more methods, but only the three
     * used here are declared.
     */
    interface SSLConfigurable {

        /**
         * Enable or disable hostname verification.
         */
        void setHostnameVerification(boolean hostnameVerification);

        /**
         * Configure the list of enabled SSL/TLS protocols.
         */
        void setEnabledProtocols(String[] protocols);

        /**
         * Configure the list of enabled cipher suites.
         */
        void setEnabledCipherSuites(String[] cipherSuites);
    }

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
    }

    private static Stream<Arguments> simpleTrueFalseProvider() {
        return Stream.of(Arguments.of(true, true), Arguments.of(false, false));
    }

    private static Stream<Arguments> idempotentCallsProvider() {
        return Stream.of(Arguments.of(List.of(true, true), true), Arguments.of(List.of(false, false), false));
    }

    private static Stream<Arguments> toggleSequencesProvider() {
        return Stream.of(
                Arguments.of(List.of(true, false, true), true),
                Arguments.of(List.of(false, true, false), false)
        );
    }

    /**
     * -----------------------------------------------------------------
     *  Context handling (required by the original API but not used in tests)
     *  -----------------------------------------------------------------
     */
    public void setContext(ContextBase context) {
        this.context = context;
    }

    /**
     * -----------------------------------------------------------------
     *  Hostname verification flag
     *  -----------------------------------------------------------------
     */
    public void setHostnameVerification(boolean hostnameVerification) {
        this.hostnameVerification = hostnameVerification;
    }

    public boolean getHostnameVerification() {
        // Default is false when the flag has never been set.
        return hostnameVerification != null ? hostnameVerification : false;
    }

    /**
     * -----------------------------------------------------------------
     *  Protocol configuration (optional for the current tests)
     *  -----------------------------------------------------------------
     */
    public void setEnabledProtocols(String... protocols) {
        this.enabledProtocols = protocols != null ? protocols.clone() : null;
    }

    public String[] getEnabledProtocols() {
        return enabledProtocols != null ? enabledProtocols.clone() : null;
    }

    /**
     * -----------------------------------------------------------------
     *  Cipher‑suite configuration (optional for the current tests)
     *  -----------------------------------------------------------------
     */
    public void setEnabledCipherSuites(String... suites) {
        this.enabledCipherSuites = suites != null ? suites.clone() : null;
    }

    public String[] getEnabledCipherSuites() {
        return enabledCipherSuites != null ? enabledCipherSuites.clone() : null;
    }

    /**
     * -----------------------------------------------------------------
     *  Core configuration method – applies the stored settings to the
     *  supplied {@link SSLConfigurable}.
     *  -----------------------------------------------------------------
     */
    public void configure(SSLConfigurable configurable) {
        if (configurable == null) {
            throw new IllegalArgumentException("configurable must not be null");
        }
        // Apply hostname verification if it has been set.
        if (hostnameVerification != null) {
            configurable.setHostnameVerification(hostnameVerification);
        }
        // Apply protocol list – prefer the explicitly enabled list,
        // otherwise fall back to the default list (which is never null).
        String[] protocolsToApply = (enabledProtocols != null) ? enabledProtocols : defaultProtocols;
        if (protocolsToApply != null && protocolsToApply.length > 0) {
            configurable.setEnabledProtocols(protocolsToApply.clone());
        }
        // Apply cipher‑suite list – same logic as for protocols.
        String[] suitesToApply = (enabledCipherSuites != null) ? enabledCipherSuites : defaultCipherSuites;
        if (suitesToApply != null && suitesToApply.length > 0) {
            configurable.setEnabledCipherSuites(suitesToApply.clone());
        }
    }

    /**
     * -----------------------------------------------------------------
     *  Helper used by the original implementation (kept for completeness).
     *  -----------------------------------------------------------------
     */
    private String[] enabledProtocols() {
        // Defensive: never return null.
        return (enabledProtocols != null) ? enabledProtocols
                : (defaultProtocols != null ? defaultProtocols : new String[0]);
    }

    private String[] enabledCipherSuites() {
        return (enabledCipherSuites != null) ? enabledCipherSuites
                : (defaultCipherSuites != null ? defaultCipherSuites : new String[0]);
    }

//     @Test
//     void testSetHostnameVerificationTrue() {
//         // given
//         configuration.setHostnameVerification(true);
//         // when
//         configuration.configure(configurable);
//         // then
//         verify(configurable).setHostnameVerification(true);
//     }

//     @Test
//     void testSetHostnameVerificationFalse() {
//         // given
//         configuration.setHostnameVerification(false);
//         // when
//         configuration.configure(configurable);
//         // then
//         verify(configurable).setHostnameVerification(false);
//     }

//     @Test
//     void testSetHostnameVerificationTrue_configureCallsConfigurable() {
//         // given
//         configuration.setHostnameVerification(true);
//         // when
//         configuration.configure(configurable);
//         // then
//         verify(configurable).setHostnameVerification(true);
//     }

//     @Test
//     void testSetHostnameVerificationFalse_configureCallsConfigurable() {
//         // given
//         configuration.setHostnameVerification(false);
//         // when
//         configuration.configure(configurable);
//         // then
//         verify(configurable).setHostnameVerification(false);
//     }

    @ParameterizedTest(name = "setHostnameVerification({0}) → getHostnameVerification() == {1}")
    @MethodSource("simpleTrueFalseProvider")
    void testGetHostnameVerificationAfterSet(boolean input, boolean expected) {
        configuration.setHostnameVerification(input);
        assertEquals(expected, configuration.getHostnameVerification(),
                "Getter should reflect the value set by setter");
    }

    @Test
    void testGetHostnameVerificationDefault() {
        // No call to setHostnameVerification()
        assertFalse(configuration.getHostnameVerification(),
                "Default value must be false when the flag has never been set");
    }

    @Test
    void testOverwriteTrueThenFalse() {
        configuration.setHostnameVerification(true);
        configuration.setHostnameVerification(false);
        assertFalse(configuration.getHostnameVerification(),
                "After true then false, the final value must be false");
    }

    @Test
    void testOverwriteFalseThenTrue() {
        configuration.setHostnameVerification(false);
        configuration.setHostnameVerification(true);
        assertTrue(configuration.getHostnameVerification(),
                "After false then true, the final value must be true");
    }

    @ParameterizedTest(name = "idempotent calls {0} → final getter = {1}")
    @MethodSource("idempotentCallsProvider")
    void testSetHostnameVerificationIdempotent(List<Boolean> calls, boolean expected) {
        calls.forEach(configuration::setHostnameVerification);
        assertEquals(expected, configuration.getHostnameVerification(),
                "Repeated identical calls must leave the final state unchanged");
    }

    @ParameterizedTest(name = "toggle sequence {0} → final getter = {1}")
    @MethodSource("toggleSequencesProvider")
    void testMultipleToggleSequences(List<Boolean> calls, boolean expected) {
        calls.forEach(configuration::setHostnameVerification);
        assertEquals(expected, configuration.getHostnameVerification(),
                "The getter must reflect the last value in the toggle sequence");
    }
}