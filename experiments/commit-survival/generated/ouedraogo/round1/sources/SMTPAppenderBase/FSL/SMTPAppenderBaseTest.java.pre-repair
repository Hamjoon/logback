package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.AddressException;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class SMTPAppenderBaseTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that can be used
     * in unit tests.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        /** Simple layout that just returns the supplied string. */
        private static class SimpleLayout extends LayoutBase<String> {
            private final String contentType;

            SimpleLayout(String contentType) {
                this.contentType = contentType;
            }

            @Override
            public String doLayout(String event) {
                return event;
            }

            @Override
            public String getContentType() {
                return contentType;
            }

            @Override
            public String getFileHeader() {
                return null;
            }

            @Override
            public String getPresentationHeader() {
                return null;
            }

            @Override
            public String getPresentationFooter() {
                return null;
            }

            @Override
            public String getFileFooter() {
                return null;
            }
        }

        /** Pattern layout used for the “to” address list. */
        private static class TestPatternLayout extends PatternLayoutBase<String> {
            private String pattern;

            TestPatternLayout(String pattern) {
                this.pattern = pattern;
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                return Collections.emptyMap();
            }

            @Override
            public String getPattern() {
                return pattern;
            }

            @Override
            public void setPattern(String pattern) {
                this.pattern = pattern;
            }

            @Override
            public String doLayout(String event) {
                // In the test we simply return the pattern itself – the
                // pattern is interpreted as the final address string.
                return pattern;
            }
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // Return a very small layout that simply returns the supplied
            // subject string (or “default” when null).
            final String subject = (subjectStr == null) ? "default-subject" : subjectStr;
            return new SimpleLayout("text/plain") {
                @Override
                public String doLayout(String event) {
                    return subject;
                }
            };
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return new TestPatternLayout(toPattern);
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // For the purpose of the tests we never end‑of‑life the buffer.
            return false;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // Just add the event to the cyclic buffer.
            cb.add(eventObject);
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // Concatenate all events in the buffer.
            for (int i = 0; i < cb.length(); i++) {
                sbuf.append(cb.get(i));
            }
        }
    }

    /**
     * Helper to retrieve the last {@link Status} added to the appender's
     * {@link StatusManager}.  The {@link ContextBase} used by the test appender
     * records all status objects, making it easy to assert on error/info
     * messages.
     */
    private Status getLastStatus(TestSMTPAppender appender) {
        Context context = appender.getContext();
        assertNotNull("Context should have been set", context);
        StatusManager sm = context.getStatusManager();
        List<Status> list = sm.getCopyOfStatusList();
        assertFalse("There should be at least one status entry", list.isEmpty());
        return list.get(list.size() - 1);
    }

    @Test
    public void testGetAddressValid() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setContext(new ContextBase());

        InternetAddress addr = appender.getAddress("user@example.com");
        assertNotNull(addr);
        assertEquals("user@example.com", addr.getAddress());
    }

    @Test
    public void testGetAddressInvalid() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setContext(new ContextBase());

        InternetAddress addr = appender.getAddress("invalid@@example.com");
        assertNull(addr);
        // Verify that an error status was logged.
        Status s = getLastStatus(appender);
        assertTrue(s.getMessage().contains("Could not parse address"));
    }

    @Test
    public void testAddToAndGetToList() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setContext(new ContextBase());

        appender.addTo("alice@example.com");
        appender.addTo("bob@example.com");

        List<PatternLayoutBase<String>> toList = appender.getToList();
        assertEquals(2, toList.size());
        assertEquals("alice@example.com", toList.get(0).getPattern());
        assertEquals("bob@example.com", toList.get(1).getPattern());

        List<String> asString = appender.getToAsListOfString();
        assertEquals(Arrays.asList("alice@example.com", "bob@example.com"), asString);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddToRejectsNull() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setContext(new ContextBase());

        appender.addTo(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddToRejectsEmpty() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setContext(new ContextBase());

        appender.addTo("   ");
    }

    @Test
    public void testParseAddressMultiple() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setContext(new ContextBase());

        // The pattern layout simply returns its pattern string.
        appender.addTo("first@example.com, second@example.com");
        // The internal parseAddress method is private – we reach it indirectly
        // via sendBuffer which calls it.  To avoid the actual send we keep the
        // “to” list non‑empty but set a dummy layout that produces no content.
        Layout<String> dummyLayout = new LayoutBase<String>() {
            @Override public String doLayout(String event) { return ""; }
            @Override public String getContentType() { return "text/plain"; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
        };
        dummyLayout.start();
        appender.setLayout(dummyLayout);
        appender.start(); // builds a Session

        // Build a tiny buffer (one dummy event) to trigger sendBuffer.
        CyclicBuffer<String> cb = new CyclicBuffer<>(10);
        cb.add("dummy");

        // Invoke sendBuffer – it will parse the address list and then abort
        // because the dummy layout yields no recipients after parsing (the
        // address parsing succeeds, the list is non‑empty, so the method will
        // continue and finally try to send – we prevent that by clearing the
        // list after parsing).
        // Instead we inspect the private parseAddress method via reflection.
        try {
            java.lang.reflect.Method m = SMTPAppenderBase.class
                    .getDeclaredMethod("parseAddress", Object.class);
            m.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<InternetAddress> result = (List<InternetAddress>) m.invoke(appender, "event");
            assertEquals(2, result.size());
            assertEquals("first@example.com", result.get(0).getAddress());
            assertEquals("second@example.com", result.get(1).getAddress());
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void testCheckEntryConditionsNotStarted() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setContext(new ContextBase());

        // Neither started nor evaluator nor layout are set.
        boolean ok = appender.checkEntryConditions();
        assertFalse(ok);
        Status s = getLastStatus(appender);
        assertTrue(s.getMessage().contains("non-started"));
    }

    @Test
    public void testCheckEntryConditionsMissingEvaluator() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setContext(new ContextBase());

        // Provide a layout but no evaluator.
        Layout<String> layout = new LayoutBase<String>() {
            @Override public String doLayout(String event) { return event; }
            @Override public String getContentType() { return "text/plain"; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
        };
        layout.start();
        appender.setLayout(layout);
        appender.start(); // marks started = true

        boolean ok = appender.checkEntryConditions();
        assertFalse(ok);
        Status s = getLastStatus(appender);
        assertTrue(s.getMessage().contains("No EventEvaluator"));
    }

    @Test
    public void testCheckEntryConditionsMissingLayout() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setContext(new ContextBase());

        // Provide a dummy evaluator.
        EventEvaluator<String> evaluator = new EventEvaluator<String>() {
            @Override public boolean evaluate(String event) throws EvaluationException { return false; }
            @Override public String getName() { return null; }
            @Override public void setName(String name) {}
        };
        evaluator.start();
        appender.setEvaluator(evaluator);
        appender.start(); // started = true

        boolean ok = appender.checkEntryConditions();
        assertFalse(ok);
        Status s = getLastStatus(appender);
        assertTrue(s.getMessage().contains("No layout"));
    }

    @Test
    public void testStartCreatesSession() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setContext(new ContextBase());

        // No special configuration – the default Session should be created.
        appender.start();
        assertNotNull("Session must be non‑null after start()", appender.session);
    }

    @Test
    public void testSendBufferEmptyRecipients() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setContext(new ContextBase());

        // No “to” addresses – the method should abort early.
        Layout<String> layout = new LayoutBase<String>() {
            @Override public String doLayout(String event) { return "body"; }
            @Override public String getContentType() { return "text/plain"; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
        };
        layout.start();
        appender.setLayout(layout);
        appender.start();

        CyclicBuffer<String> cb = new CyclicBuffer<>(10);
        cb.add("event1");
        // The buffer contains one event but there are no recipients.
        appender.sendBuffer(cb, "event1");

        // Verify that an informational status about empty destination was logged.
        Status s = getLastStatus(appender);
        assertTrue(s.getMessage().contains("Empty destination address"));
    }

    @Test
    public void testSetAndGetSimpleProperties() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setContext(new ContextBase());

        appender.setFrom("sender@example.com");
        assertEquals("sender@example.com", appender.getFrom());

        appender.setSubject("Test subject");
        assertEquals("Test subject", appender.getSubject());

        appender.setSMTPHost("mail.example.com");
        assertEquals("mail.example.com", appender.getSMTPHost());

        appender.setSmtpPort(587);
        assertEquals(587, appender.getSmtpPort());

        appender.setLocalhost("myhost");
        assertEquals("myhost", appender.getLocalhost());

        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS());

        appender.setSSL(false);
        assertFalse(appender.isSSL());

        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending());

        appender.setUsername("user");
        assertEquals("user", appender.getUsername());

        appender.setPassword("secret");
        assertEquals("secret", appender.getPassword());

        appender.setCharsetEncoding("ISO-8859-1");
        assertEquals("ISO-8859-1", appender.getCharsetEncoding());

        appender.setJndiLocation("java:comp/env/mail/AltSession");
        assertEquals("java:comp/env/mail/AltSession", appender.getJndiLocation());

        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI());
    }

    @Test
    public void testDiscriminatorAndCyclicBufferTrackerAccessors() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setContext(new ContextBase());

        Discriminator<String> disc = new DefaultDiscriminator<>();
        appender.setDiscriminator(disc);
        assertSame(disc, appender.getDiscriminator());

        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(tracker);
        assertSame(tracker, appender.getCyclicBufferTracker());
    }
}
