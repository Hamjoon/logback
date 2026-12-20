package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getSMTPHost_Test {

    private TestSMTPAppender appender;

    /**
     * A concrete implementation of {@link SMTPAppenderBase} used only for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // No‑op implementations of abstract methods – they are irrelevant for this test.
        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // nothing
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
            // nothing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the instance reference to help GC and avoid accidental reuse.
        appender = null;
    }

    @Test
    void getSMTPHost_returnsNullWhenNotSet() {
        // By default the host has not been configured, so the getter should return null.
        assertNull(appender.getSMTPHost(), "Expected getSMTPHost() to return null when no host has been set");
    }

    @Test
    void getSMTPHost_returnsValueSetViaSetSMTPHost() {
        String expectedHost = "mail.example.com";
        // public setter defined in the base class
        appender.setSMTPHost(expectedHost);
        assertEquals(expectedHost, appender.getSMTPHost(), "getSMTPHost() should return the value previously set via setSMTPHost()");
    }

    @Test
    void getSMTPHost_returnsValueSetViaSetSmtpHost() {
        // The class also provides a camel‑case variant of the setter.
        String expectedHost = "smtp.another.org";
        appender.setSmtpHost(expectedHost);
        assertEquals(expectedHost, appender.getSMTPHost(), "getSMTPHost() should return the value previously set via setSmtpHost()");
    }

    @Test
    void getSMTPHost_reflectsLatestChange() {
        appender.setSMTPHost("first.host");
        assertEquals("first.host", appender.getSMTPHost());
        // Change the value using the other setter and verify the getter reflects the update.
        appender.setSmtpHost("second.host");
        assertEquals("second.host", appender.getSMTPHost(), "The getter should reflect the most recent value set, regardless of which setter was used");
    }

    @Test
    void getSMTPHost_returnsNullAfterClearingWithNull() {
        appender.setSMTPHost("temp.example.com");
        assertEquals("temp.example.com", appender.getSMTPHost(), "Pre‑condition: host should be set");
        // Clear the host
        appender.setSMTPHost(null);
        assertNull(appender.getSMTPHost(), "Setting the host to null should make getSMTPHost() return null");
    }

    @Test
    void getSMTPHost_unchangedAfterStartAndStop() {
        appender.setSMTPHost("live.example.com");
        // may initialise internal state
        appender.start();
        // stop should not reset the host
        appender.stop();
        assertEquals("live.example.com", appender.getSMTPHost(), "Host must survive start/stop lifecycle");
    }

    @Test
    void getSMTPHost_acceptsEmptyString() {
        appender.setSMTPHost("");
        assertEquals("", appender.getSMTPHost(), "Empty string should be stored and returned as‑is");
    }

    @Test
    void getSMTPHost_acceptsWhitespaceOnlyString() {
        String ws = "   ";
        appender.setSMTPHost(ws);
        assertEquals(ws, appender.getSMTPHost(), "Whitespace‑only host should be preserved exactly");
    }

    @Test
    void getSMTPHost_acceptsVeryLongHostName() {
        String longHost = "a...........................................................................................................example.com";
        appender.setSMTPHost(longHost);
        assertEquals(longHost, appender.getSMTPHost(), "Very long host names must not be truncated");
    }

    @Test
    void getSMTPHost_preservesSpecialCharacters() {
        String special = "mail_!#$%&'*+-.example.com";
        appender.setSMTPHost(special);
        assertEquals(special, appender.getSMTPHost(), "Special characters allowed in DNS names must be preserved");
    }

    @Test
    void getSMTPHost_setAfterStart() {
        // initialise internal structures first
        appender.start();
        appender.setSMTPHost("post.start.example.com");
        assertEquals("post.start.example.com", appender.getSMTPHost(), "Host set after start() must be reflected");
    }

    @Test
    void getSMTPHost_setBeforeStartRemainsAfterStart() {
        appender.setSMTPHost("pre.start.example.com");
        appender.start();
        assertEquals("pre.start.example.com", appender.getSMTPHost(), "Host configured before start() must survive the start call");
    }

    @Test
    void getSMTPHost_unaffectedByOtherSetters() {
        appender.setSMTPHost("stable.example.com");
        appender.setUsername("user1");
        appender.setPassword("secret");
        appender.setAsynchronousSending(false);
        assertEquals("stable.example.com", appender.getSMTPHost(), "Changing unrelated properties must not modify the stored host");
    }

    @Test
    void getSMTPHost_reSetAfterClearing() {
        appender.setSMTPHost("first.example.com");
        appender.setSMTPHost(null);
        appender.setSMTPHost("second.example.com");
        assertEquals("second.example.com", appender.getSMTPHost(), "After clearing, a new non‑null host must be stored correctly");
    }

    @Test
    void getSMTPHost_aliasSetterOrderReversed() {
        appender.setSmtpHost("alias.first.com");
        assertEquals("alias.first.com", appender.getSMTPHost());
        appender.setSMTPHost("alias.second.com");
        assertEquals("alias.second.com", appender.getSMTPHost(), "Later call to setSMTPHost must override earlier setSmtpHost");
    }

    @Test
    void getSMTPHost_repeatedIdenticalAssignments() {
        appender.setSMTPHost("repeat.example.com");
        appender.setSMTPHost("repeat.example.com");
        assertEquals("repeat.example.com", appender.getSMTPHost(), "Multiple identical assignments should leave the value unchanged");
    }
}