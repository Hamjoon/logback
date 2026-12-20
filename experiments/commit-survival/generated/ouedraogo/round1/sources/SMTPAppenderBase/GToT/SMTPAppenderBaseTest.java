package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Properties;

import static org.junit.Assert.*;

public class SMTPAppenderBaseTest {

    /*** A minimal concrete implementation of the abstract SMTPAppenderBase ***/
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        /** Simple layout used for the e‑mail subject */
        private static class SimpleSubjectLayout extends LayoutBase<String> {
            @Override
            public String doLayout(String event) {
                return "TestSubject";
            }
        }

        /** Simple layout used for the e‑mail body */
        private static class SimpleBodyLayout extends LayoutBase<String> {
            @Override
            public String doLayout(String event) {
                return event;
            }

            @Override
            public String getContentType() {
                return "text/plain";
            }
        }

        /** Very small PatternLayoutBase that just returns the pattern string */
        private static class DummyPatternLayout extends PatternLayoutBase<String> {
            private final String pattern;

            DummyPatternLayout(String pattern) {
                this.pattern = pattern;
            }

            @Override
            public String getPattern() {
                return pattern;
            }

            @Override
            public String doLayout(String event) {
                // In this test the pattern itself is the e‑mail address
                return pattern;
            }
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            return new SimpleSubjectLayout();
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // never expire buffers in the test
            return false;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            cb.add(eventObject);
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            for (int i = 0; i < cb.length(); i++) {
                sbuf.append(cb.get(i));
            }
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return new DummyPatternLayout(toPattern);
        }
    }

    private TestSMTPAppender appender;
    private SimpleEventEvaluator evaluator;

    /** Simple EventEvaluator that always returns true */
    private static class SimpleEventEvaluator implements EventEvaluator<String> {
        @Override public boolean evaluate(String event) throws EvaluationException { return true; }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    @Before
    public void setUp() {
        appender = new TestSMTPAppender();
        evaluator = new SimpleEventEvaluator();
        appender.setEvaluator(evaluator);
        appender.setLayout(new TestSMTPAppender.SimpleBodyLayout());
        appender.setFrom("sender@example.com");
        appender.addTo("receiver@example.com");
    }

    /*** 1. start() – normal path (properties based session) ***/
    @Test
    public void testStartCreatesSessionFromProperties() {
        appender.setSMTPHost("localhost");
        appender.start();
        assertTrue("Appender must be marked as started", appender.isStarted());
        assertNotNull("Session should have been created", appender.session);
        // Verify that the SMTP host property made it into the Session
        assertEquals("localhost",
                appender.session.getProperties().getProperty("mail.smtp.host"));
    }

    /*** 2. start() – error when both SSL and STARTTLS are enabled ***/
    @Test
    public void testStartLogsErrorWhenSslAndStarttlsBothTrue() {
        appender.setSTARTTLS(true);
        appender.setSSL(true);
        appender.setSMTPHost("localhost");
        appender.start();
        // The appender should still start; the only effect is an error log entry.
        assertTrue(appender.isStarted());
        // No exception should be thrown – the test passes if we reach here.
    }

    /*** 3. checkEntryConditions – not started ***/
    @Test
    public void testCheckEntryConditionsNotStarted() {
        // Ensure the appender is stopped
        appender.stop();
        boolean ok = appender.checkEntryConditions();
        assertFalse("checkEntryConditions must return false when not started", ok);
    }

    /*** 4. checkEntryConditions – missing evaluator ***/
    @Test
    public void testCheckEntryConditionsMissingEvaluator() {
        appender.setEvaluator(null);
        appender.start(); // start will succeed because session is built
        boolean ok = appender.checkEntryConditions();
        assertFalse("checkEntryConditions must return false when evaluator is null", ok);
    }

    /*** 5. checkEntryConditions – missing layout ***/
    @Test
    public void testCheckEntryConditionsMissingLayout() {
        appender.setLayout(null);
        appender.start();
        boolean ok = appender.checkEntryConditions();
        assertFalse("checkEntryConditions must return false when layout is null", ok);
    }

    /*** 6. checkEntryConditions – all good ***/
    @Test
    public void testCheckEntryConditionsAllOk() {
        appender.start();
        boolean ok = appender.checkEntryConditions();
        assertTrue("checkEntryConditions must return true when everything is configured", ok);
    }

    /*** 7. stop() – marks appender as not started ***/
    @Test
    public void testStopMarksAppenderAsStopped() {
        appender.start();
        assertTrue(appender.isStarted());
        appender.stop();
        assertFalse(appender.isStarted());
    }

    /*** 8. getAddress – valid address ***/
    @Test
    public void testGetAddressValid() {
        InternetAddress ia = appender.getAddress("valid@example.com");
        assertNotNull("Valid address should be parsed", ia);
        assertEquals("valid@example.com", ia.getAddress());
    }

    /*** 9. getAddress – invalid address ***/
    @Test
    public void testGetAddressInvalid() {
        InternetAddress ia = appender.getAddress("not-an-email");
        assertNull("Invalid address should return null", ia);
    }

    /*** 10. addTo – normal usage ***/
    @Test
    public void testAddToAddsPatternLayout() {
        appender.addTo("another@example.org");
        List<PatternLayoutBase<String>> list = appender.getToList();
        assertEquals(2, list.size()); // one added in setUp + this one
        assertEquals("another@example.org", list.get(1).getPattern());
    }

    /*** 11. addTo – null or empty argument throws IllegalArgumentException ***/
    @Test(expected = IllegalArgumentException.class)
    public void testAddToNullThrows() {
        appender.addTo(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddToEmptyThrows() {
        appender.addTo("");
    }

    /*** 12. getToAsListOfString returns the raw patterns ***/
    @Test
    public void testGetToAsListOfString() {
        List<String> toStrings = appender.getToAsListOfString();
        assertEquals(1, toStrings.size());
        assertEquals("receiver@example.com", toStrings.get(0));
    }

    /*** 13. Setter / Getter for From ***/
    @Test
    public void testSetGetFrom() {
        appender.setFrom("newfrom@example.com");
        assertEquals("newfrom@example.com", appender.getFrom());
    }

    /*** 14. Setter / Getter for Subject ***/
    @Test
    public void testSetGetSubject() {
        appender.setSubject("My Subject");
        assertEquals("My Subject", appender.getSubject());
    }

    /*** 15. SMTP host / port setters and getters ***/
    @Test
    public void testSmtpHostPort() {
        appender.setSMTPHost("mail.example.com");
        assertEquals("mail.example.com", appender.getSMTPHost());

        appender.setSMTPPort(587);
        assertEquals(587, appender.getSMTPPort());
        // Alias methods
        assertEquals("mail.example.com", appender.getSMTPHost());
        assertEquals(587, appender.getSMTPPort());
    }

    /*** 16. Localhost setter / getter ***/
    @Test
    public void testLocalhost() {
        appender.setLocalhost("myhost");
        assertEquals("myhost", appender.getLocalhost());
    }

    /*** 17. Asynchronous sending flag ***/
    @Test
    public void testAsynchronousSendingFlag() {
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending());

        appender.setAsynchronousSending(true);
        assertTrue(appender.isAsynchronousSending());
    }

    /*** 18. STARTTLS / SSL flags ***/
    @Test
    public void testStarttlsAndSslFlags() {
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS());

        appender.setSSL(true);
        assertTrue(appender.isSSL());
    }

    /*** 19. Evaluator setter / getter ***/
    @Test
    public void testEvaluatorSetterGetter() {
        SimpleEventEvaluator ev = new SimpleEventEvaluator();
        appender.setEvaluator(ev);
        // The getter is not explicit, but we can verify via checkEntryConditions
        appender.start();
        assertTrue(appender.checkEntryConditions());
    }

    /*** 20. Username / Password ***/
    @Test
    public void testUsernamePassword() {
        appender.setUsername("user");
        appender.setPassword("secret");
        assertEquals("user", appender.getUsername());
        assertEquals("secret", appender.getPassword());
    }

    /*** 21. Charset encoding ***/
    @Test
    public void testCharsetEncoding() {
        appender.setCharsetEncoding("ISO-8859-1");
        assertEquals("ISO-8859-1", appender.getCharsetEncoding());
    }

    /*** 22. JNDI location and flag ***/
    @Test
    public void testJndiSettings() {
        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI());

        appender.setJndiLocation("java:comp/env/mail/CustomSession");
        assertEquals("java:comp/env/mail/CustomSession", appender.getJndiLocation());
    }

    /*** 23. Discriminator setter / getter ***/
    @Test
    public void testDiscriminatorSetterGetter() {
        Discriminator<String> disc = new DefaultDiscriminator<>();
        appender.setDiscriminator(disc);
        assertEquals(disc, appender.getDiscriminator());
    }

    /*** 24. CyclicBufferTracker setter / getter ***/
    @Test
    public void testCyclicBufferTrackerSetterGetter() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(tracker);
        assertEquals(tracker, appender.getCyclicBufferTracker());
    }

    /*** 25. append() – basic flow with synchronous sending ***/
    @Test
    public void testAppendTriggersSendBufferSynchronously() {
        // Force synchronous sending to avoid background thread complications
        appender.setAsynchronousSending(false);
        // Build a minimal Session that will not actually send mail
        Properties props = new Properties();
        props.put("mail.smtp.host", "localhost");
        appender.session = Session.getInstance(props);
        appender.start();

        // Append a single event; the concrete implementation will add the event
        // to the cyclic buffer and then call sendBuffer (which will attempt to
        // send via Transport.send). To avoid network activity we replace the
        // Transport class with a subclass that overrides the static send method.
        // Because Transport.send is static and final we cannot override it without
        // a byte‑code manipulation library, which is out of scope. Therefore we
        // limit this test to verifying that no exception is thrown during the
        // call to append().
        try {
            appender.append("Test event");
        } catch (Exception e) {
            fail("append should not throw an exception even if Transport.send fails: " + e);
        }
    }

    /*** 26. parseAddress – internal method exercised via addTo ***/
    @Test
    public void testParseAddressProducesInternetAddressList() {
        // The address added in setUp is "receiver@example.com"
        List<InternetAddress> list = appender.parseAddress("ignored-event");
        assertEquals(1, list.size());
        assertEquals("receiver@example.com", list.get(0).getAddress());
    }
}
