package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.internet.MimeBodyPart;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.Future;

/**
 * Unit tests for {@link SMTPAppenderBase}.
 */
public class SMTPAppenderBaseTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        private final Layout<String> bodyLayout;
        private final Layout<String> subjectLayoutImpl;
        private final List<String> addedEvents = new ArrayList<>();

        TestSMTPAppender(Layout<String> bodyLayout, Layout<String> subjectLayoutImpl) {
            this.bodyLayout = bodyLayout;
            this.subjectLayoutImpl = subjectLayoutImpl;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // ignore subjectStr – we already have a ready layout
            return subjectLayoutImpl;
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // never end of life for the test
            return false;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            cb.add(eventObject);
            addedEvents.add(eventObject);
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            for (int i = 0; i < cb.length(); i++) {
                sbuf.append(cb.get(i));
            }
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return new SimplePatternLayout(toPattern);
        }

        public List<String> getAddedEvents() {
            return Collections.unmodifiableList(addedEvents);
        }
    }

    /**
     * Simple Layout that returns a constant string.
     */
    private static class SimpleLayout extends LayoutBase<String> {
        private final String content;
        private final String contentType;

        SimpleLayout(String content, String contentType) {
            this.content = content;
            this.contentType = contentType;
        }

        @Override
        public String doLayout(String event) {
            return content;
        }

        @Override
        public String getContentType() {
            return contentType;
        }
    }

    /**
     * Simple EventEvaluator that evaluates to true when the event contains the word "TRIGGER".
     */
    private static class SimpleEventEvaluator implements EventEvaluator<String> {
        @Override public boolean evaluate(String event) throws EvaluationException {
            return event != null && event.contains("TRIGGER");
        }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /**
     * Very small concrete PatternLayoutBase that simply returns the pattern string.
     */
    private static class SimplePatternLayout extends PatternLayoutBase<String> {
        private final String pattern;

        SimplePatternLayout(String pattern) {
            this.pattern = pattern;
        }

        @Override
        public String doLayout(String event) {
            return pattern;
        }

        @Override
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        @Override
        public String getContentType() {
            return "text/plain";
        }

        @Override
        public String getFileHeader() { return null; }
        @Override
        public String getPresentationHeader() { return null; }
        @Override
        public String getPresentationFooter() { return null; }
        @Override
        public String getFileFooter() { return null; }
    }

    /**
     * Simple Discriminator that always returns the same key.
     */
    private static class SimpleDiscriminator implements Discriminator<String> {
        @Override public String getDiscriminatingValue(String e) { return "default"; }
        @Override public String getKey() { return "key"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /* --------------------------------------------------------------------- */
    /*                     BASIC GETTER / SETTER TESTS                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGettersAndSetters() {
        TestSMTPAppender appender = new TestSMTPAppender(
                new SimpleLayout("body", "text/plain"),
                new SimpleLayout("subject", "text/plain")
        );

        // from / subject
        appender.setFrom("sender@example.com");
        assertEquals("sender@example.com", appender.getFrom());

        appender.setSubject("TestSubject");
        assertEquals("TestSubject", appender.getSubject());

        // SMTP host / port
        appender.setSmtpHost("mail.example.com");
        assertEquals("mail.example.com", appender.getSmtpHost());

        appender.setSmtpPort(2525);
        assertEquals(2525, appender.getSmtpPort());

        // localhost
        appender.setLocalhost("myhost");
        assertEquals("myhost", appender.getLocalhost());

        // STARTTLS / SSL flags
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS());

        appender.setSSL(true);
        assertTrue(appender.isSSL());

        // asynchronous flag
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending());

        // charset
        appender.setCharsetEncoding("ISO-8859-1");
        assertEquals("ISO-8859-1", appender.getCharsetEncoding());

        // JNDI related
        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI());

        appender.setJndiLocation("java:comp/env/mail/MySession");
        assertEquals("java:comp/env/mail/MySession", appender.getJndiLocation());
    }

    /* --------------------------------------------------------------------- */
    /*                         STARTUP LOGIC TESTS                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartCreatesSessionAndSubjectLayout() {
        SimpleLayout bodyLayout = new SimpleLayout("body", "text/plain");
        SimpleLayout subjectLayout = new SimpleLayout("MySubject", "text/plain");

        TestSMTPAppender appender = new TestSMTPAppender(bodyLayout, subjectLayout);
        appender.setSmtpHost("smtp.example.com");
        appender.setSubject("IgnoredBecauseSubjectLayoutIsProvided");
        // start should build a Session and invoke makeSubjectLayout
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertNotNull("Session must be created", appender.session);
        assertNotNull("Subject layout must be created", appender.subjectLayout);
        // our SimpleLayout returns constant string, verify it
        assertEquals("MySubject", appender.subjectLayout.doLayout("any"));
    }

    /* --------------------------------------------------------------------- */
    /*                     checkEntryConditions tests                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCheckEntryConditions_NotStarted() {
        TestSMTPAppender appender = new TestSMTPAppender(
                new SimpleLayout("body", "text/plain"),
                new SimpleLayout("subject", "text/plain")
        );
        // deliberately do NOT start the appender
        appender.setEvaluator(new SimpleEventEvaluator());
        appender.setLayout(new SimpleLayout("body", "text/plain"));

        boolean ok = appender.checkEntryConditions();
        assertFalse("checkEntryConditions should be false when appender not started", ok);
    }

    @Test
    public void testCheckEntryConditions_MissingEvaluator() {
        TestSMTPAppender appender = new TestSMTPAppender(
                new SimpleLayout("body", "text/plain"),
                new SimpleLayout("subject", "text/plain")
        );
        // start the appender (no need for real session)
        appender.start();

        // set layout but leave evaluator null
        appender.setLayout(new SimpleLayout("body", "text/plain"));
        boolean ok = appender.checkEntryConditions();
        assertFalse("checkEntryConditions should be false when evaluator is missing", ok);
    }

    @Test
    public void testCheckEntryConditions_MissingLayout() {
        TestSMTPAppender appender = new TestSMTPAppender(
                new SimpleLayout("body", "text/plain"),
                new SimpleLayout("subject", "text/plain")
        );
        appender.start();
        appender.setEvaluator(new SimpleEventEvaluator());
        // layout is null
        boolean ok = appender.checkEntryConditions();
        assertFalse("checkEntryConditions should be false when layout is missing", ok);
    }

    @Test
    public void testCheckEntryConditions_AllGood() {
        TestSMTPAppender appender = new TestSMTPAppender(
                new SimpleLayout("body", "text/plain"),
                new SimpleLayout("subject", "text/plain")
        );
        appender.start();
        appender.setEvaluator(new SimpleEventEvaluator());
        appender.setLayout(new SimpleLayout("body", "text/plain"));
        boolean ok = appender.checkEntryConditions();
        assertTrue("checkEntryConditions should be true when everything is set", ok);
    }

    /* --------------------------------------------------------------------- */
    /*                         TO‑ADDRESS HANDLING                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddToAndGetToAsListOfString() {
        TestSMTPAppender appender = new TestSMTPAppender(
                new SimpleLayout("body", "text/plain"),
                new SimpleLayout("subject", "text/plain")
        );
        appender.addTo("alice@example.com");
        appender.addTo("bob@example.org");

        List<String> patterns = appender.getToAsListOfString();
        assertEquals(2, patterns.size());
        assertEquals("alice@example.com", patterns.get(0));
        assertEquals("bob@example.org", patterns.get(1));

        // also verify internal list reference
        List<PatternLayoutBase<String>> internal = appender.getToList();
        assertEquals(2, internal.size());
        assertEquals("alice@example.com", internal.get(0).getPattern());
        assertEquals("bob@example.org", internal.get(1).getPattern());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddToRejectsNullOrEmpty() {
        TestSMTPAppender appender = new TestSMTPAppender(
                new SimpleLayout("body", "text/plain"),
                new SimpleLayout("subject", "text/plain")
        );
        appender.addTo(""); // should throw
    }

    /* --------------------------------------------------------------------- */
    /*                     SEND BUFFER (early‑return)                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSendBufferWithEmptyToListReturnsEarly() {
        // Create appender with a body layout and a subject layout.
        SimpleLayout bodyLayout = new SimpleLayout("body", "text/plain");
        SimpleLayout subjectLayout = new SimpleLayout("subject", "text/plain");
        TestSMTPAppender appender = new TestSMTPAppender(bodyLayout, subjectLayout);

        // Minimal configuration needed for start()
        appender.setSmtpHost("localhost");
        appender.start();

        // No 'to' addresses have been added – the list is empty.
        // Build a tiny cyclic buffer containing a single event.
        CyclicBuffer<String> cb = new CyclicBuffer<>(10);
        cb.add("test event");

        // invoke sendBuffer – it should simply return without throwing.
        try {
            appender.sendBuffer(cb, "test event");
        } catch (Exception e) {
            fail("sendBuffer should not throw when destination list is empty: " + e);
        }
    }

    /* --------------------------------------------------------------------- */
    /*               APPEND LOGIC WITH EVALUATOR TRIGGERING SEND              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAppendTriggersSendBufferSynchronously() {
        SimpleLayout bodyLayout = new SimpleLayout("body", "text/plain");
        SimpleLayout subjectLayout = new SimpleLayout("subject", "text/plain");
        TestSMTPAppender appender = new TestSMTPAppender(bodyLayout, subjectLayout);

        // configure required pieces
        appender.setSmtpHost("localhost");
        appender.setEvaluator(new SimpleEventEvaluator());
        appender.setLayout(bodyLayout);
        appender.setAsynchronousSending(false); // force synchronous sending
        appender.start();

        // add a valid recipient so that sendBuffer does not abort early
        appender.addTo("receiver@example.com");

        // The event contains the trigger word, causing evaluation to true
        appender.append("THIS IS A TRIGGER EVENT");

        // Verify that the event was added to the internal buffer (subAppend called)
        List<String> added = appender.getAddedEvents();
        assertEquals(1, added.size());
        assertEquals("THIS IS A TRIGGER EVENT", added.get(0));
        // Since sending is synchronous, no Future should be stored
        assertNull("asynchronousSendingFuture should be null for synchronous mode", appender.asynchronousSendingFuture);
    }

    @Test
    public void testAppendTriggersSendBufferAsynchronously() throws Exception {
        SimpleLayout bodyLayout = new SimpleLayout("body", "text/plain");
        SimpleLayout subjectLayout = new SimpleLayout("subject", "text/plain");
        TestSMTPAppender appender = new TestSMTPAppender(bodyLayout, subjectLayout);

        appender.setSmtpHost("localhost");
        appender.setEvaluator(new SimpleEventEvaluator());
        appender.setLayout(bodyLayout);
        appender.setAsynchronousSending(true); // default, but set explicitly
        appender.start();

        // add a recipient
        appender.addTo("receiver@example.com");

        // Trigger event
        appender.append("TRIGGER EVENT");

        // The asynchronous future should have been set
        Future<?> future = appender.asynchronousSendingFuture;
        assertNotNull("Future should be non‑null when asynchronous sending is enabled", future);
        // Wait for completion to avoid stray threads
        future.get(); // should complete quickly (sendBuffer will attempt to send and fail quietly)
    }

    /* --------------------------------------------------------------------- */
    /*   INTERNAL HELPERS – ensure they behave as expected (fillBuffer)   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFillBufferConcatenatesEvents() {
        SimpleLayout bodyLayout = new SimpleLayout("ignored", "text/plain");
        SimpleLayout subjectLayout = new SimpleLayout("ignored", "text/plain");
        TestSMTPAppender appender = new TestSMTPAppender(bodyLayout, subjectLayout);

        // Simulate a buffer with three events
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("first");
        cb.add("second");
        cb.add("third");

        StringBuffer sb = new StringBuffer();
        appender.fillBuffer(cb, sb);
        assertEquals("firstsecondthird", sb.toString());
    }
}
