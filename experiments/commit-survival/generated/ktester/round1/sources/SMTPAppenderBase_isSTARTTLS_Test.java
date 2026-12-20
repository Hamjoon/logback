package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.OptionHelper;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_isSTARTTLS_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation required for instantiation.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for testing
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for testing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        // The appender does not need to be started for the isSTARTTLS() tests,
        // except for the specific lifecycle tests where start()/stop() are invoked.
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure any background threads are stopped if the appender was started.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    @DisplayName("Default STARTTLS flag should be false")
    void defaultStarttlsIsFalse() {
        assertFalse(appender.isSTARTTLS(), "When a new SMTPAppenderBase instance is created, STARTTLS should be disabled by default.");
    }

    @Test
    @DisplayName("setSTARTTLS(true) should enable STARTTLS")
    void setStarttlsTrueEnablesFlag() {
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS(), "After calling setSTARTTLS(true) the flag should be true.");
    }

    @Test
    @DisplayName("setSTARTTLS(false) should disable STARTTLS even after being enabled")
    void setStarttlsFalseDisablesFlag() {
        // enable first
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS(), "Pre‑condition: flag should be true after enabling.");
        // then disable
        appender.setSTARTTLS(false);
        assertFalse(appender.isSTARTTLS(), "After calling setSTARTTLS(false) the flag should be false.");
    }

    @Test
    @DisplayName("Repeated calls to setSTARTTLS maintain the last supplied value")
    void repeatedSetStarttlsKeepsLastValue() {
        appender.setSTARTTLS(false);
        assertFalse(appender.isSTARTTLS());
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS());
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS());
        appender.setSTARTTLS(false);
        assertFalse(appender.isSTARTTLS());
    }

    @Test
    @DisplayName("STARTTLS persists after start()")
    void starttlsPersistsAfterStart() {
        appender.setSTARTTLS(true);
        // start() may log warnings if required properties are missing,
        // but it should not clear the STARTTLS flag.
        appender.start();
        assertTrue(appender.isSTARTTLS(), "STARTTLS flag must remain true after the appender is started.");
    }

    @Test
    @DisplayName("STARTTLS persists after stop() and start()")
    void starttlsPersistsAfterStopAndStart() {
        appender.setSTARTTLS(true);
        appender.start();
        // transition to stopped state
        appender.stop();
        // Re‑start the appender
        appender.start();
        assertTrue(appender.isSTARTTLS(), "STARTTLS flag must survive a stop/start lifecycle transition.");
    }

    @Test
    @DisplayName("Repeated enable calls keep flag true")
    void repeatedEnableCallsKeepFlagTrue() {
        appender.setSTARTTLS(true);
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS(), "Calling setSTARTTLS(true) multiple times should keep the flag true.");
    }

    @Test
    @DisplayName("Repeated disable calls keep flag false")
    void repeatedDisableCallsKeepFlagFalse() {
        appender.setSTARTTLS(false);
        appender.setSTARTTLS(false);
        assertFalse(appender.isSTARTTLS(), "Calling setSTARTTLS(false) multiple times should keep the flag false.");
    }

    @Test
    @DisplayName("Setting false when already false")
    void settingFalseWhenAlreadyFalse() {
        // No prior enable
        appender.setSTARTTLS(false);
        assertFalse(appender.isSTARTTLS(), "Setting STARTTLS to false when it is already false must leave it false.");
    }

    @Test
    @DisplayName("Setting true when already true")
    void settingTrueWhenAlreadyTrue() {
        appender.setSTARTTLS(true);
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS(), "Setting STARTTLS to true when it is already true must leave it true.");
    }

    @Test
    @DisplayName("STARTTLS unaffected by SSL flag")
    void starttlsUnaffectedBySSLFlag() {
        // enable SSL – unrelated flag
        appender.setSSL(true);
        // enable STARTTLS
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS(), "STARTTLS flag must be true regardless of the SSL flag state.");
    }

    @Test
    @DisplayName("STARTTLS unaffected by authentication settings")
    void starttlsUnaffectedByAuthentication() {
        appender.setUsername("user");
        appender.setPassword("pwd");
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS(), "STARTTLS flag must be true even when username/password are set.");
    }
}