package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

class SMTPAppenderBase_isSSL_Test {

    private SMTPAppenderBase<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase.
        appender = new SMTPAppenderBase<Object>() {

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // Not needed for isSSL tests.
                return false;
            }

            @Override
            protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
                // No‑op for this test.
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
                // Return a dummy layout; not used in the current tests.
                return null;
            }

            @Override
            protected Layout<Object> makeSubjectLayout(String subjectStr) {
                // Return a dummy layout; not used in the current tests.
                return null;
            }

            @Override
            protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
                // No‑op for this test.
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    @DisplayName("Default SSL flag should be false")
    void defaultSslIsFalse() {
        // Given – a freshly created appender (setup in @BeforeEach)
        // When
        boolean ssl = appender.isSSL();
        // Then
        assertFalse(ssl, "SSL should be disabled by default");
    }

    @Test
    @DisplayName("Setting SSL to true should be reflected by isSSL()")
    void setSslTrue() {
        // Given
        appender.setSSL(true);
        // When
        boolean ssl = appender.isSSL();
        // Then
        assertTrue(ssl, "SSL flag should be true after setSSL(true)");
    }

    @Test
    @DisplayName("Setting SSL to false should be reflected by isSSL()")
    void setSslFalse() {
        // Given
        // first enable
        appender.setSSL(true);
        // then disable
        appender.setSSL(false);
        // When
        boolean ssl = appender.isSSL();
        // Then
        assertFalse(ssl, "SSL flag should be false after setSSL(false)");
    }

    @Test
    @DisplayName("SSL flag set before start() remains true after start")
    void setSslTrueBeforeStart() {
        // Given: SSL is enabled before the appender is started.
        appender.setSSL(true);
        // When: start the appender (the start method may perform internal checks,
        // but it must not reset the SSL flag).
        assertDoesNotThrow(() -> appender.start(), "Calling start() should not throw an exception");
        // Then
        assertTrue(appender.isSSL(), "SSL flag should stay true after start() when set beforehand");
    }

    @Test
    @DisplayName("SSL flag can be changed after start()")
    void setSslAfterStart() {
        // Given: start the appender first.
        assertDoesNotThrow(() -> appender.start(), "Calling start() should not throw an exception");
        // When: change the SSL flag after the appender has been started.
        appender.setSSL(true);
        // final state should be false
        appender.setSSL(false);
        // Then
        assertFalse(appender.isSSL(), "SSL flag should reflect the last setSSL(false) call even after start()");
    }
}