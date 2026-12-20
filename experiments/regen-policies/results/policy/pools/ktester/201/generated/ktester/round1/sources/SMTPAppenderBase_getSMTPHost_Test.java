package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getSMTPHost_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used only for testing the non‑abstract behaviour.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for testing
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Not needed for these tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // Not needed for these tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for testing
        }

        /**
         * Expose the protected {@code getSmtpHost()} for consistency checks.
         */
        String exposeGetSmtpHost() {
            return super.getSmtpHost();
        }
    }

    private static class OverwriteScenario {

        final String first;

        final String second;

        final String expected;

        final String description;

        OverwriteScenario(String first, String second, String expected, String description) {
            this.first = first;
            this.second = second;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test (good practice).
        if (appender != null) {
            appender.stop();
        }
    }

    /* Overwrite order – two scenarios, expressed as a parameterized test */
    private static Stream<OverwriteScenario> overwriteScenarios() {
        return Stream.of(new OverwriteScenario("first.host", "final.host.org", "final.host.org", "setSMTPHost then setSmtpHost, last call wins"), new OverwriteScenario("initial.host", "override.host.com", "override.host.com", "setSmtpHost then setSMTPHost, last call wins"));
    }

    @Test
    @DisplayName("getSMTPHost() returns null when no host has been configured")
    void returnsNullWhenNotSet() {
        // Given: a freshly created appender with no SMTP host configured
        // (setup is performed in @BeforeEach)
        // When
        String host = appender.getSMTPHost();
        // Then
        assertNull(host, "Expected SMTP host to be null when not configured");
    }

    @Test
    @DisplayName("getSMTPHost() returns the value set via setSMTPHost")
    void returnsValueSetViaSetter() {
        // Given
        String expectedHost = "mail.example.com";
        // delegate to setSmtpHost internally
        appender.setSMTPHost(expectedHost);
        // When
        String actualHost = appender.getSMTPHost();
        // Then
        assertEquals(expectedHost, actualHost, "getSMTPHost() should return the value previously set with setSMTPHost()");
    }

    @Test
    @DisplayName("getSMTPHost() returns the value set via setSmtpHost")
    void returnsValueSetViaLegacySetter() {
        // Given
        String expectedHost = "smtp.legacy.org";
        // direct legacy setter
        appender.setSmtpHost(expectedHost);
        // When
        String actualHost = appender.getSMTPHost();
        // Then
        assertEquals(expectedHost, actualHost, "getSMTPHost() should return the value previously set with setSmtpHost()");
    }

    @Test
    @DisplayName("SMTP Host Retrieval - Default State")
    void defaultState_returnsNull() {
        // When no SMTP host has been configured, getSMTPHost() should return null.
        assertNull(appender.getSMTPHost(), "Expected null when SMTP host is not configured");
    }

    @Test
    @DisplayName("SMTP Host Retrieval - Using setSMTPHost")
    void setSMTPHost_returnsConfiguredValue() {
        String expected = "mail.example.com";
        // delegates to setSmtpHost internally
        appender.setSMTPHost(expected);
        assertEquals(expected, appender.getSMTPHost(), "getSMTPHost() should return the value set via setSMTPHost()");
    }

    @Test
    @DisplayName("SMTP Host Retrieval - Using setSmtpHost (legacy setter)")
    void setSmtpHost_returnsConfiguredValue() {
        String expected = "smtp.internal.net";
        // direct legacy setter
        appender.setSmtpHost(expected);
        assertEquals(expected, appender.getSMTPHost(), "getSMTPHost() should return the value set via setSmtpHost()");
    }

    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("overwriteScenarios")
    @DisplayName("SMTP Host Retrieval - Overwrite Order")
    void overwriteOrder_returnsLastSetValue(OverwriteScenario sc) {
        // Apply the first setter (type depends on scenario index)
        if (sc.description.contains("setSMTPHost then setSmtpHost")) {
            appender.setSMTPHost(sc.first);
            appender.setSmtpHost(sc.second);
        } else {
            appender.setSmtpHost(sc.first);
            appender.setSMTPHost(sc.second);
        }
        assertEquals(sc.expected, appender.getSMTPHost(), "The last setter call should determine the stored host");
    }

    @Test
    @DisplayName("SMTP Host Retrieval - Consistency with getSmtpHost")
    void consistencyWithProtectedGetter() {
        String expected = "consistent.host";
        appender.setSMTPHost(expected);
        // Public alias
        String viaPublic = appender.getSMTPHost();
        // Protected method accessed via subclass exposure
        String viaProtected = appender.exposeGetSmtpHost();
        assertAll(() -> assertEquals(expected, viaPublic, "getSMTPHost() should return the configured host"), () -> assertEquals(expected, viaProtected, "Protected getSmtpHost() should return the same value"));
    }

    @Test
    @DisplayName("SMTP Host Retrieval - Empty String")
    void emptyString_isReturnedAsIs() {
        appender.setSMTPHost("");
        assertEquals("", appender.getSMTPHost(), "Empty string should be returned unchanged (not converted to null)");
    }

    @Test
    @DisplayName("SMTP Host Retrieval - Null Reset")
    void nullReset_clearsPreviousValue() {
        appender.setSMTPHost("valid.host");
        // reset to null
        appender.setSMTPHost(null);
        assertNull(appender.getSMTPHost(), "Setting host to null should clear the previously stored value");
    }

    @Test
    @DisplayName("SMTP Host Retrieval - Whitespace Preservation")
    void whitespaceIsPreserved() {
        String spaced = "  spaced.host.com  ";
        appender.setSMTPHost(spaced);
        assertEquals(spaced, appender.getSMTPHost(), "Leading/trailing whitespace must be preserved");
    }

    @Test
    @DisplayName("SMTP Host Retrieval - Unaffected by Port Setting")
    void hostUnaffectedByPortChange() {
        String host = "host.only.com";
        appender.setSMTPHost(host);
        // change port
        appender.setSMTPPort(2525);
        assertEquals(host, appender.getSMTPHost(), "Changing the SMTP port must not modify the stored host");
    }

    @Test
    @DisplayName("SMTP Host Retrieval - After Start Lifecycle")
    void afterStart_withoutHost_stillNull() {
        // No host configured
        // lifecycle start
        appender.start();
        assertNull(appender.getSMTPHost(), "Starting the appender must not implicitly set a host");
    }

    @Test
    @DisplayName("SMTP Host Retrieval - After Stop Lifecycle")
    void afterStop_hostPersists() {
        appender.setSmtpHost("persistent.host.net");
        appender.start();
        // stop lifecycle
        appender.stop();
        assertEquals("persistent.host.net", appender.getSMTPHost(), "Stopping the appender must not clear the configured host");
    }
}