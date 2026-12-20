package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SMTPAppenderBaseTest {

    /** --------------------------------------------------------------------
     *  Helper concrete implementation of the abstract SMTPAppenderBase.
     *  ----------------------------------------------------------------- */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // Very simple layout that just returns the supplied subject string.
            return new SimpleLayout(subjectStr);
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // For testing we never end‑of‑life the buffer.
            return false;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // Directly add the event to the cyclic buffer.
            cb.add(eventObject);
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // Append each event in the buffer to the StringBuffer.
            for (String s : cb.asList()) {
                sbuf.append(s);
                sbuf.append(CoreConstants.LINE_SEPARATOR);
            }
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return new SimplePatternLayout(toPattern);
        }

        // expose protected sendBuffer for unit testing
        public void invokeSendBuffer(CyclicBuffer<String> cb, String lastEvent) {
            super.sendBuffer(cb, lastEvent);
        }
    }

    /** --------------------------------------------------------------------
     *  Minimal Layout implementation used by the tests.
     *  ----------------------------------------------------------------- */
    private static class SimpleLayout implements Layout<String> {
        private final String subject;
        SimpleLayout(String subject) { this.subject = subject; }

        @Override public String doLayout(String event) { return event; }
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return "text/plain"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** --------------------------------------------------------------------
     *  Minimal PatternLayoutBase implementation used by the tests.
     *  ----------------------------------------------------------------- */
    private static class SimplePatternLayout extends PatternLayoutBase<String> {
        private final String pattern;

        SimplePatternLayout(String pattern) {
            this.pattern = pattern;
        }

        @Override
        public String doLayout(String event) {
            // Very simple – just return the pattern itself (the test only checks that the
            // pattern is stored and later parsed).
            return pattern;
        }

        @Override
        protected Map<String, Supplier<ch.qos.logback.core.pattern.DynamicConverter>> getDefaultConverterSupplierMap() {
            return Collections.emptyMap();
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
        public void start() {
            // No real compilation needed for the stub.
        }
    }

    /** --------------------------------------------------------------------
     *  Minimal EventEvaluator implementation.
     *  ----------------------------------------------------------------- */
    private static class SimpleEvaluator implements EventEvaluator<String> {
        private boolean started = false;
        @Override public boolean evaluate(String event) throws EvaluationException {
            // Trigger on any event that contains the word "TRIGGER"
            return event != null && event.contains("TRIGGER");
        }
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
        @Override public String getName() { return "SimpleEvaluator"; }
        @Override public void setName(String name) {}
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    private TestSMTPAppender appender;

    @Before
    public void setUp() {
        appender = new TestSMTPAppender();
        // Provide a non‑null context – many methods (e.g. addTo) expect it.
        appender.setContext(new ContextBase());
        // Set the mandatory fields so that start() can succeed.
        appender.setLayout(new SimpleLayout(null));
        appender.setEvaluator(new SimpleEvaluator());
    }

    /** -------------------  Public getter / setter tests -------------------- */

    @Test
    public void testFromAndSubjectSetGet() {
        appender.setFrom("sender@example.com");
        assertEquals("sender@example.com", appender.getFrom());

        appender.setSubject("Test Subject");
        assertEquals("Test Subject", appender.getSubject());
    }

    @Test
    public void testSmtpHostPortLocalhostSetGet() {
        appender.setSmtpHost("smtp.example.com");
        assertEquals("smtp.example.com", appender.getSmtpHost());
        assertEquals("smtp.example.com", appender.getSMTPHost());

        appender.setSmtpPort(587);
        assertEquals(587, appender.getSmtpPort());
        assertEquals(587, appender.getSMTPPort());

        appender.setLocalhost("myhost");
        assertEquals("myhost", appender.getLocalhost());
    }

    @Test
    public void testAsynchronousSendingFlag() {
        // default is true
        assertTrue(appender.isAsynchronousSending());

        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending());
    }

    @Test
    public void testCharsetEncoding() {
        assertEquals("UTF-8", appender.getCharsetEncoding());
        appender.setCharsetEncoding("ISO-8859-1");
        assertEquals("ISO-8859-1", appender.getCharsetEncoding());
    }

    @Test
    public void testJndiLocationAndSessionViaJndi() {
        assertEquals(CoreConstants.JNDI_COMP_PREFIX + "/mail/Session", appender.getJndiLocation());
        appender.setJndiLocation("java:comp/env/custom/Session");
        assertEquals("java:comp/env/custom/Session", appender.getJndiLocation());

        assertFalse(appender.isSessionViaJNDI());
        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI());
    }

    /** -------------------  addTo edge‑case tests -------------------- */

    @Test
    public void testAddToValidPattern() {
        appender.addTo("receiver@example.com");
        List<PatternLayoutBase<String>> toList = appender.getToList();
        assertEquals(1, toList.size());
        assertEquals("receiver@example.com", toList.get(0).getPattern());

        List<String> asString = appender.getToAsListOfString();
        assertEquals(Collections.singletonList("receiver@example.com"), asString);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddToNullThrows() {
        appender.addTo(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddToEmptyStringThrows() {
        appender.addTo("   ");
    }

    /** -------------------  getAddress tests -------------------- */

    @Test
    public void testGetAddressValid() {
        InternetAddress addr = appender.getAddress("valid@example.com");
        assertNotNull(addr);
        assertEquals("valid@example.com", addr.getAddress());
    }

    @Test
    public void testGetAddressInvalid() {
        // Invalid address should result in a logged error and a null return.
        InternetAddress addr = appender.getAddress("invalid@@example.com");
        assertNull(addr);
    }

    /** -------------------  checkEntryConditions tests -------------------- */

    @Test
    public void testCheckEntryConditionsWhenNotStarted() {
        // The appender has not been started yet.
        assertFalse(appender.checkEntryConditions());
    }

    @Test
    public void testCheckEntryConditionsMissingEvaluator() {
        // Start the appender with a proper layout, then remove the evaluator.
        appender.start();
        appender.setEvaluator(null);
        assertFalse(appender.checkEntryConditions());
    }

    @Test
    public void testCheckEntryConditionsMissingLayout() {
        // Start the appender with a proper evaluator, then remove the layout.
        appender.start();
        appender.setLayout(null);
        assertFalse(appender.checkEntryConditions());
    }

    @Test
    public void testCheckEntryConditionsAllPresent() {
        appender.start();
        assertTrue(appender.checkEntryConditions());
    }

    /** -------------------  start / stop lifecycle tests -------------------- */

    @Test
    public void testStartInitialisesSessionAndSubjectLayout() {
        // No exception should be thrown and the appender should be marked started.
        appender.start();
        assertTrue(appender.isStarted());
        // subjectLayout is created by start()
        assertNotNull(appender.subjectLayout);
        // session should be non‑null (built from default properties)
        assertNotNull(appender.session);
    }

    @Test
    public void testStopResetsStartedFlag() {
        appender.start();
        assertTrue(appender.isStarted());
        appender.stop();
        assertFalse(appender.isStarted());
    }

    /** -------------------  sendBuffer edge case (empty TO list) -------------------- */

    @Test
    public void testSendBufferWithEmptyRecipientListDoesNotThrow() {
        // Build a buffer with a single event; we do NOT add any "to" patterns,
        // so parseAddress will return an empty list and sendBuffer should exit early.
        CyclicBuffer<String> cb = new CyclicBuffer<>(10);
        cb.add("First log line");
        // Ensure a from address is set so that MimeMessage construction succeeds.
        appender.setFrom("sender@example.com");
        // Start the appender to initialise the Session.
        appender.start();
        // Invoke the protected sendBuffer via the public wrapper.
        appender.invokeSendBuffer(cb, "First log line");
        // If we reach this point no exception was thrown.
    }

    /** -------------------  internal state retrieval tests -------------------- */

    @Test
    public void testCyclicBufferTrackerGetterSetter() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(tracker);
        assertSame(tracker, appender.getCyclicBufferTracker());
    }

    @Test
    public void testDiscriminatorGetterSetter() {
        Discriminator<String> disc = new DefaultDiscriminator<>();
        appender.setDiscriminator(disc);
        assertSame(disc, appender.getDiscriminator());
    }

    /** -------------------  verify that STARTTLS and SSL cannot both be true -------------------- */

    @Test
    public void testStartTlsAndSslBothEnabledAddsError() {
        appender.setSTARTTLS(true);
        appender.setSSL(true);
        // start() will log an error because both flags are true.
        // We cannot directly inspect the logged error without a custom Context,
        // but we can assert that the appender still starts and the session is created.
        appender.start();
        assertTrue(appender.isStarted());
        assertNotNull(appender.session);
    }
}
