package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;

class SSLParametersConfiguration_getHostnameVerification_Test {

    private SSLParametersConfiguration configuration;

    @BeforeEach
    void setupBeforeEach() {
        configuration = new SSLParametersConfiguration();
        // The method under test does not depend on a Context, but setting one mirrors the
        // normal usage pattern of the class and prevents potential NPEs if future
        // implementation changes.
        configuration.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up not required for this simple stateful object
        configuration = null;
    }

    @Test
    void defaultHostnameVerificationIsFalse() {
        // Given: a freshly created configuration (hostnameVerification == null)
        // When:
        boolean result = configuration.getHostnameVerification();
        // Then:
        assertFalse(result, "Hostname verification should be false when not set");
    }

    @Test
    void hostnameVerificationTrueWhenSet() {
        // Given:
        configuration.setHostnameVerification(true);
        // When:
        boolean result = configuration.getHostnameVerification();
        // Then:
        assertTrue(result, "Hostname verification should be true after being set to true");
    }

    @Test
    void hostnameVerificationFalseWhenSet() {
        // Given:
        configuration.setHostnameVerification(false);
        // When:
        boolean result = configuration.getHostnameVerification();
        // Then:
        assertFalse(result, "Hostname verification should be false after being set to false");
    }
}
