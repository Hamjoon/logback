package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import javax.net.ssl.SSLParameters;

@ExtendWith(MockitoExtension.class)
class SSLParametersConfiguration_setHostnameVerification_Test {

//     private static MockSSLConfigurable configurable;

    private static SSLParametersConfiguration configuration;

    /**
     * A minimal in‑test implementation of {@link SSLConfigurable}.
     *
     * <p>Only the methods required for the current tests are implemented.
     * All other methods from the interface are omitted because they are not
     * part of the version of {@code SSLConfigurable} used in this project.</p>
     */
//     private static class SimpleSSLConfigurable implements SSLConfigurable {

        private boolean hostnameVerification;

        private SSLParameters sslParameters;

        @Override
        public void setHostnameVerification(boolean hostnameVerification) {
            this.hostnameVerification = hostnameVerification;
        }

//         @Override
//         public boolean getHostnameVerification() {
//             return hostnameVerification;
//         }

//         @Override
//         public void setSSLParameters(SSLParameters sslParameters) {
//             this.sslParameters = sslParameters;
//         }

//         @Override
//         public SSLParameters getSSLParameters() {
//             return sslParameters;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurable = new SimpleSSLConfigurable();
        configuration = new SSLParametersConfiguration();
        configuration.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        configurable = null;
        configuration = null;
    }

    private static Stream<Arguments> provideSingleSetValues() {
        return Stream.of(Arguments.of(true, true), Arguments.of(false, false));
    }

    private static Stream<Arguments> provideMultipleCalls() {
        return Stream.of(// true → false  => false
        Arguments.of(true, false, false), // false → true  => true
        Arguments.of(false, true, true), // true → true   => true
        Arguments.of(true, true, true), // false → false => false
        Arguments.of(false, false, false));
    }

    @Test
    void shouldEnableHostnameVerificationWhenSetToTrue() {
        // given
        configuration.setHostnameVerification(true);
        // when
        configuration.configure(configurable);
        // then
        assertTrue(configurable.getHostnameVerification(), "Hostname verification should be enabled after configuration");
    }

    @Test
    void shouldDisableHostnameVerificationWhenSetToFalse() {
        // given
        configuration.setHostnameVerification(false);
        // when
        configuration.configure(configurable);
        // then
        assertFalse(configurable.getHostnameVerification(), "Hostname verification should be disabled after configuration");
    }

    /**
     * Parameterized test for the simple set‑then‑get contract.
     *
     * @param input    the boolean value passed to {@code setHostnameVerification}
     * @param expected the expected result of {@code getHostnameVerification}
     */
    @ParameterizedTest(name = "setHostnameVerification({0}) → getHostnameVerification() == {1}")
    @MethodSource("provideSingleSetValues")
    void shouldStoreHostnameVerificationValue(boolean input, boolean expected) {
        // when
        configuration.setHostnameVerification(input);
        // then
        assertEquals(expected, configuration.getHostnameVerification(), "Getter should reflect the value set via setHostnameVerification");
    }

    /**
     * Verifies that, when the setter has never been called, the getter returns the
     * documented default value {@code false}. This checks the handling of the
     * internal {@code Boolean} field when it is {@code null}.
     */
    @Test
    void shouldReturnDefaultFalseWhenNeverSet() {
        // No call to setHostnameVerification()
        // then
        assertFalse(configuration.getHostnameVerification(), "Default hostname verification value should be false when not configured");
    }

    /**
     * Parameterized test covering multiple successive calls to the setter.
     * The last call should win, demonstrating that the internal state is simply
     * overwritten.
     *
     * @param first   value of the first call
     * @param second  value of the second call
     * @param expected result after the second call
     */
    @ParameterizedTest(name = "setHostnameVerification({0}) then ({1}) → getHostnameVerification() == {2}")
    @MethodSource("provideMultipleCalls")
    void shouldRespectLastSetHostnameVerification(boolean first, boolean second, boolean expected) {
        // when
        configuration.setHostnameVerification(first);
        configuration.setHostnameVerification(second);
        // then
        assertEquals(expected, configuration.getHostnameVerification(), "The last invocation of setHostnameVerification should determine the final state");
    }
}