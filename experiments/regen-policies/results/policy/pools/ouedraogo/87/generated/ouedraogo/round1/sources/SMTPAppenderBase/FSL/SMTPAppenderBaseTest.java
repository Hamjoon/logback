package ch.qos.logback.core.net;
import ch.qos.logback.core.LayoutBase;


import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMultipart;

import ch.qos.logback.core.*;
import ch.qos.logback.core.boolex.*;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.layout.LayoutBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

/**
 * Unit tests for {@link SMTPAppenderBase}.  The tests use a concrete
 * subclass defined inside the test class so that the abstract methods can be
 * exercised without relying on any external implementation.
 */
public class SMTPAppenderBaseTest {

    /* -------------------------------------------------------------
     *  Helper classes used by the tests
     * ------------------------------------------------------------- */

    /**
     * Minimal {@link Layout} implementation that returns a configurable string.
     */
    private static class SimpleLayout extends LayoutBase<String> {
        private final String result;
        private final String contentType;

        SimpleLayout(String result, String contentType) {
            this.result = result;
            this.contentType = contentType;
        }

        @Override
        public String doLayout(String event) {
            return result;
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

        @Override
        public String getContentType() {
            return contentType;
        }
    }

    /**
     * Very small {@link PatternLayoutBase} that simply returns the pattern
     * string supplied at construction time.  This allows us to control the
     * e‑mail address strings returned by {@code addTo}.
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
        public String getPattern() {
            return pattern;
        }

        @Override
        public void setPattern(String pattern) {
            // no‑op – pattern is immutable for the test
        }
    }

    /**
     * Minimal {@link EventEvaluator} that can be configured to return a
     * predetermined boolean value.
     */
    private static class SimpleEvaluator implements EventEvaluator<String> {
        private final boolean result;
        private boolean started = false;

        SimpleEvaluator(boolean result) {
            this.result = result;
        }

        @Override
        public boolean evaluate(String event) throws EvaluationException {
            return result;
        }

        @Override
        public String getName() {
            return "SimpleEvaluator";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public void setContext(Context context) {
            // no‑op
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void addStatus(Status status) {
            // no‑op
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    /**
     * Concrete subclass of {@link SMTPAppenderBase} that provides trivial
     * implementations for the abstract methods.  It also captures the
     * {@link MimeMessage} passed to {@code updateMimeMsg} so that tests can
     * inspect its state.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        /** Captured mime message for inspection. */
        MimeMessage capturedMimeMessage = null;

        /** Simple subject layout (may be {@code null}). */
        private Layout<String> subjectLayoutInstance = null;

        TestSMTPAppender() {
            // give the appender a name and a context so that the base class
            // can log status messages without NPEs.
            setName("testAppender");
            setContext(new ContextBase());
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // If a subject string is supplied we wrap it in a layout that simply
            // returns the string; otherwise we return null (the base class will
            // fall back to a default subject).
            if (subjectStr == null) {
                return null;
            }
            subjectLayoutInstance = new SimpleLayout(subjectStr, "text/plain");
            return subjectLayoutInstance;
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // For the purpose of the tests we never end the life of a buffer.
            return false;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            cb.add(eventObject);
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return new SimplePatternLayout(toPattern);
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            for (String s : cb.asList()) {
                sbuf.append(s);
            }
        }

        @Override
        protected void updateMimeMsg(MimeMessage mimeMsg, CyclicBuffer<String> cb, String lastEventObject) {
            // Capture the message so that the test can assert on its content.
            this.capturedMimeMessage = mimeMsg;
        }
    }

    /* -------------------------------------------------------------
     *  Actual test cases
     * ------------------------------------------------------------- */

    @Test
    public void testCheckEntryConditions_NotStarted() {
        TestSMTPAppender app = new TestSMTPAppender();
        // app is not started yet
        boolean ok = app.checkEntryConditions();
        assertFalse("checkEntryConditions should be false when appender not started", ok);
    }

    @Test
    public void testCheckEntryConditions_NoEvaluator() {
        TestSMTPAppender app = new TestSMTPAppender();
        app.start(); // this sets started = true
        // deliberately do NOT set an evaluator
        app.setLayout(new SimpleLayout("body", "text/plain"));
        boolean ok = app.checkEntryConditions();
        assertFalse("checkEntryConditions should be false when evaluator is null", ok);
    }

    @Test
    public void testCheckEntryConditions_NoLayout() {
        TestSMTPAppender app = new TestSMTPAppender();
        app.start();
        app.setEvaluator(new SimpleEvaluator(false));
        // deliberately leave layout null
        boolean ok = app.checkEntryConditions();
        assertFalse("checkEntryConditions should be false when layout is null", ok);
    }

    @Test
    public void testCheckEntryConditions_AllGood() {
        TestSMTPAppender app = new TestSMTPAppender();
        app.start();
        app.setEvaluator(new SimpleEvaluator(false));
        app.setLayout(new SimpleLayout("body", "text/plain"));
        boolean ok = app.checkEntryConditions();
        assertTrue("checkEntryConditions should be true when all prerequisites are satisfied", ok);
    }

    @Test
    public void testGetAddress_ValidAndInvalid() {
        TestSMTPAppender app = new TestSMTPAppender();
        InternetAddress good = app.getAddress("good@example.com");
        assertNotNull("Valid address should be parsed", good);
        assertEquals("good@example.com", good.getAddress());

        InternetAddress bad = app.getAddress("not-an-email");
        assertNull("Invalid address should return null", bad);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTo_NullThrows() {
        TestSMTPAppender app = new TestSMTPAppender();
        app.addTo(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTo_EmptyThrows() {
        TestSMTPAppender app = new TestSMTPAppender();
        app.addTo("");
    }

    @Test
    public void testAddTo_ValidAddsPattern() {
        TestSMTPAppender app = new TestSMTPAppender();
        app.addTo("alice@example.com");
        List<String> patterns = app.getToAsListOfString();
        assertThat(patterns, hasSize(1));
        assertEquals("alice@example.com", patterns.get(0));
    }

    @Test
    public void testParseAddressThroughSendBuffer() throws Exception {
        TestSMTPAppender app = new TestSMTPAppender();
        // configure appender
        app.setEvaluator(new SimpleEvaluator(false));
        app.setLayout(new SimpleLayout("body", "text/plain"));
        app.setSubject("TestSubject");
        app.addTo("bob@example.com, carol@example.com");
        app.start(); // builds a Session (uses localhost)

        // Prepare a cyclic buffer with a single event (content is irrelevant)
        CyclicBuffer<String> cb = new CyclicBuffer<>(10);
        cb.add("dummy");

        // invoke sendBuffer – the overridden updateMimeMsg will capture the MimeMessage
        app.sendBuffer(cb, "lastEvent");

        MimeMessage mime = app.capturedMimeMessage;
        assertNotNull("MimeMessage should have been captured", mime);
        // Verify that the recipients were parsed correctly
        Message.RecipientType type = Message.RecipientType.TO;
        InternetAddress[] recipients = (InternetAddress[]) mime.getRecipients(type);
        assertThat(recipients, arrayWithSize(2));
        List<String> addrStrings = new ArrayList<>();
        for (InternetAddress ia : recipients) {
            addrStrings.add(ia.getAddress());
        }
        assertThat(addrStrings, containsInAnyOrder("bob@example.com", "carol@example.com"));
    }

    @Test
    public void testSubjectTruncationAtNewLine() throws Exception {
        TestSMTPAppender app = new TestSMTPAppender();
        app.setEvaluator(new SimpleEvaluator(false));
        // Subject layout will return a string containing a newline
        app.setSubject("Line1\nLine2");
        app.setLayout(new SimpleLayout("body", "text/plain"));
        app.addTo("dave@example.com");
        app.start();

        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("event");

        app.sendBuffer(cb, "event");

        MimeMessage mime = app.capturedMimeMessage;
        assertNotNull(mime);
        assertEquals("Subject should be truncated before the first newline", "Line1", mime.getSubject());
    }

    @Test
    public void testCharsetEncodingGetterSetter() {
        TestSMTPAppender app = new TestSMTPAppender();
        assertEquals("UTF-8", app.getCharsetEncoding());
        app.setCharsetEncoding("ISO-8859-1");
        assertEquals("ISO-8859-1", app.getCharsetEncoding());
    }

    @Test
    public void testAsynchronousSendingFlag() {
        TestSMTPAppender app = new TestSMTPAppender();
        assertTrue("Default should be asynchronous", app.isAsynchronousSending());
        app.setAsynchronousSending(false);
        assertFalse(app.isAsynchronousSending());
    }

    @Test
    public void testStartBuildsSessionWhenNotUsingJNDI() {
        TestSMTPAppender app = new TestSMTPAppender();
        app.setSMTPHost("localhost");
        app.setEvaluator(new SimpleEvaluator(false));
        app.setLayout(new SimpleLayout("body", "text/plain"));
        app.start();
        assertNotNull("Session should be created when sessionViaJNDI is false", app.session);
    }

    @Test
    public void testSTARTTLSAndSSLMutualExclusionError() {
        TestSMTPAppender app = new TestSMTPAppender();
        app.setSTARTTLS(true);
        app.setSSL(true);
        // The error is logged via addError; we only verify that start() does not throw.
        app.setEvaluator(new SimpleEvaluator(false));
        app.setLayout(new SimpleLayout("body", "text/plain"));
        app.start(); // should not throw despite the mis‑configuration
        // No further assertions – the purpose is to ensure the code path is exercised.
    }
}
