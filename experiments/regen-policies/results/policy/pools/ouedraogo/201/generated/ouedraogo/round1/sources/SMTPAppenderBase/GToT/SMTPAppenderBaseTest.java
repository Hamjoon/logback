package ch.qos.logback.core.net;
import ch.qos.logback.core.boolex.EvaluationException;


import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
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
import jakarta.mail.Message;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SMTPAppenderBase}.
 *
 * The test class defines a concrete minimal implementation ( {@code TestSMTPAppender} )
 * that supplies the abstract methods required by {@code SMTPAppenderBase}.  Real
 * objects are used – no mocking of Logback classes – in order to respect the
 * constraints of the exercise.
 */
public class SMTPAppenderBaseTest {

    // -------------------------------------------------------------------------
    // Helper concrete implementations
    // -------------------------------------------------------------------------

    /**
     * Very small {@link Layout} implementation that simply returns the event
     * string.  All optional header/footer methods return {@code null}.
     */
    static class SimpleLayout implements Layout<String> {
        @Override public String doLayout(String event) { return event; }
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return "text/plain"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /**
     * Minimal {@link EventEvaluator} that always returns {@code true}
     * (or can be configured to throw an {@link EvaluationException}).
     */
    static class TrueEvaluator implements EventEvaluator<String> {
        private boolean throwException = false;
        @Override public boolean evaluate(String event) throws EvaluationException {
            if (throwException) {
                throw new EvaluationException("forced");
            }
            return true;
        }
        @Override public String getName() { return "TrueEvaluator"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        void setThrowException(boolean flag) {
            this.throwException = flag;
        }
    }

    /**
     * Minimal concrete {@link PatternLayoutBase} that simply returns the pattern
     * string as the formatted result.  The required abstract methods return empty
     * maps because no conversion is needed for the tests.
     */
    static class DummyPatternLayout extends PatternLayoutBase<String> {
        private final String pattern;
        DummyPatternLayout(String pattern) { this.pattern = pattern; }
        @Override public String getPattern() { return pattern; }
        @Override public void start() {}
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override protected Map<String, Supplier<ch.qos.logback.core.pattern.DynamicConverter>> getDefaultConverterSupplierMap() {
            return Collections.emptyMap();
        }
        @Override public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }
    }

    /**
     * Concrete subclass of {@link SMTPAppenderBase} used for all tests.
     * It implements the abstract methods with the simplest possible behaviour.
     * The {@code updateMimeMsg} method is overridden to capture the generated
     * {@link MimeMessage} for assertions.
     */
    static class TestSMTPAppender extends SMTPAppenderBase<String> {

        /** Captured message from the last call to {@code sendBuffer}. */
        MimeMessage capturedMessage = null;

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // simple layout that just returns the supplied subject string
            return new Layout<String>() {
                @Override public String doLayout(String event) { return subjectStr; }
                @Override public String getFileHeader() { return null; }
                @Override public String getPresentationHeader() { return null; }
                @Override public String getPresentationFooter() { return null; }
                @Override public String getFileFooter() { return null; }
                @Override public String getContentType() { return "text/plain"; }
                @Override public void start() {}
                @Override public void stop() {}
                @Override public boolean isStarted() { return true; }
                @Override public void setContext(Context context) {}
                @Override public Context getContext() { return null; }
                @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
                @Override public void addInfo(String msg) {}
                @Override public void addInfo(String msg, Throwable ex) {}
                @Override public void addWarn(String msg) {}
                @Override public void addWarn(String msg, Throwable ex) {}
                @Override public void addError(String msg) {}
                @Override public void addError(String msg, Throwable ex) {}
            };
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // for the purpose of tests we never end‑of‑life the buffer
            return false;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            cb.add(eventObject);
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return new DummyPatternLayout(toPattern);
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // concatenate all events in the buffer
            for (int i = 0; i < cb.length(); i++) {
                sbuf.append(cb.get(i));
            }
        }

        @Override
        protected void updateMimeMsg(MimeMessage mimeMsg,
                                     CyclicBuffer<String> cb,
                                     String lastEventObject) {
            // store the message so tests can inspect it later
            this.capturedMessage = mimeMsg;
        }

        // -----------------------------------------------------------------
        // Public wrappers for protected members (used by the tests)
        // -----------------------------------------------------------------
        public boolean callCheckEntryConditions() {
            return checkEntryConditions();
        }

        public List<PatternLayoutBase<String>> exposeToList() {
            return getToList();
        }

        public void exposeSendBuffer(CyclicBuffer<String> cb, String lastEvent) {
            sendBuffer(cb, lastEvent);
        }

        public InternetAddress exposeGetAddress(String addr) {
            return getAddress(addr);
        }

        public List<String> exposeGetToAsListOfString() {
            return getToAsListOfString();
        }
    }

    // -------------------------------------------------------------------------
    // Test fixture
    // -------------------------------------------------------------------------

    private TestSMTPAppender appender;
    private ContextBase context;

    @Before
    public void setUp() {
        context = new ContextBase();
        appender = new TestSMTPAppender();
        appender.setContext(context);
    }

    // -------------------------------------------------------------------------
    // 1. start() – session creation and subject layout initialisation
    // -------------------------------------------------------------------------

    @Test
    public void testStartCreatesSessionAndSubjectLayout() {
        appender.setSmtpHost("localhost");
        appender.setSubject("TestSubject");
        appender.setLayout(new SimpleLayout());
        appender.setEvaluator(new TrueEvaluator());

        appender.start();

        assertTrue("Appender should be marked as started", appender.isStarted());
        assertNotNull("Session must be created", appender.session);
        assertNotNull("Subject layout must be created", appender.subjectLayout);
    }

    // -------------------------------------------------------------------------
    // 2. checkEntryConditions() – various failure modes
    // -------------------------------------------------------------------------

    @Test
    public void testCheckEntryConditions_NotStarted() {
        // appender not started on purpose
        assertFalse("checkEntryConditions must return false when not started",
                appender.callCheckEntryConditions());
    }

    @Test
    public void testCheckEntryConditions_NoEvaluator() {
        appender.setLayout(new SimpleLayout());
        appender.start(); // now started
        // deliberately do NOT set an evaluator
        assertFalse("checkEntryConditions must return false when evaluator missing",
                appender.callCheckEntryConditions());
    }

    @Test
    public void testCheckEntryConditions_NoLayout() {
        appender.setEvaluator(new TrueEvaluator());
        appender.start(); // started
        // deliberately do NOT set a layout
        assertFalse("checkEntryConditions must return false when layout missing",
                appender.callCheckEntryConditions());
    }

    @Test
    public void testCheckEntryConditions_AllOk() {
        appender.setLayout(new SimpleLayout());
        appender.setEvaluator(new TrueEvaluator());
        appender.start();
        assertTrue("All conditions satisfied → true", appender.callCheckEntryConditions());
    }

    // -------------------------------------------------------------------------
    // 3. stop()
    // -------------------------------------------------------------------------

    @Test
    public void testStopResetsStartedFlag() {
        appender.setLayout(new SimpleLayout());
        appender.setEvaluator(new TrueEvaluator());
        appender.start();
        assertTrue(appender.isStarted());
        appender.stop();
        assertFalse(appender.isStarted());
    }

    // -------------------------------------------------------------------------
    // 4. getAddress() – valid and invalid address handling
    // -------------------------------------------------------------------------

    @Test
    public void testGetAddress_Valid() {
        InternetAddress addr = appender.exposeGetAddress("user@example.com");
        assertNotNull("Valid address must be parsed", addr);
        assertEquals("user@example.com", addr.getAddress());
    }

    @Test
    public void testGetAddress_Invalid() {
        InternetAddress addr = appender.exposeGetAddress("invalid@@example.com");
        assertNull("Malformed address should result in null", addr);
    }

    // -------------------------------------------------------------------------
    // 5. addTo() / getToList() / getToAsListOfString()
    // -------------------------------------------------------------------------

    @Test
    public void testAddToAndGetToList() {
        appender.addTo("alice@example.com");
        appender.addTo("bob@example.org, carol@example.net");
        List<PatternLayoutBase<String>> toList = appender.exposeToList();
        assertEquals(2, toList.size());

        List<String> patterns = appender.exposeGetToAsListOfString();
        assertEquals("alice@example.com", patterns.get(0));
        assertEquals("bob@example.org, carol@example.net", patterns.get(1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTo_NullOrEmptyThrows() {
        appender.addTo(null);
    }

    // -------------------------------------------------------------------------
    // 6. sendBuffer() – empty destination address shortcut
    // -------------------------------------------------------------------------

    @Test
    public void testSendBuffer_EmptyDestinationAbortsGracefully() {
        // No addTo() call → destination list will be empty
        appender.setLayout(new SimpleLayout());
        appender.setSubject("NoRecipient");
        appender.setFrom("sender@example.com");
        appender.start();

        CyclicBuffer<String> cb = new CyclicBuffer<>(10);
        cb.add("event 1");
        // invoke the protected method via the public wrapper
        appender.exposeSendBuffer(cb, "event 1");

        // No exception → test passes.  capturedMessage remains null because the
        // method returns before creating a MimeMessage.
        assertNull("No message should be created when destination list is empty",
                appender.capturedMessage);
    }

    // -------------------------------------------------------------------------
    // 7. sendBuffer() – subject truncation at newline
    // -------------------------------------------------------------------------

    @Test
    public void testSendBuffer_SubjectTruncationAtNewLine() {
        // Prepare a subject layout that returns a string containing a newline
        appender.setSubject("Line1\nLine2");
        appender.setFrom("sender@example.com");
        appender.addTo("receiver@example.com");
        appender.setLayout(new SimpleLayout());
        appender.start();

        CyclicBuffer<String> cb = new CyclicBuffer<>(10);
        cb.add("body line");

        // send the buffer – the overridden updateMimeMsg will capture the message
        appender.exposeSendBuffer(cb, "body line");

        MimeMessage msg = appender.capturedMessage;
        assertNotNull("MimeMessage must have been created", msg);
        try {
            assertEquals("Subject must be truncated before newline",
                    "Line1", msg.getSubject());
        } catch (Exception e) {
            fail("Unexpected exception while checking subject: " + e);
        }
    }

    // -------------------------------------------------------------------------
    // 8. sendBuffer() – textual vs non‑textual content types
    // -------------------------------------------------------------------------

    @Test
    public void testSendBuffer_TextualContentType() {
        // custom layout that reports a textual content type
        Layout<String> textualLayout = new Layout<String>() {
            @Override public String doLayout(String e) { return e; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return "text/plain; charset=UTF-8"; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return null; }
            @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };
        appender.setLayout(textualLayout);
        appender.setSubject("Subject");
        appender.setFrom("s@example.com");
        appender.addTo("r@example.com");
        appender.start();

        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("line1");
        cb.add("line2");

        appender.exposeSendBuffer(cb, "line2");

        MimeMessage msg = appender.capturedMessage;
        assertNotNull(msg);
        try {
            Object content = msg.getContent();
            assertTrue("Content should be a Multipart", content instanceof jakarta.mail.Multipart);
            jakarta.mail.Multipart mp = (jakarta.mail.Multipart) content;
            jakarta.mail.BodyPart part = mp.getBodyPart(0);
            assertEquals("text/plain", part.getContentType().split(";")[0].trim());
        } catch (Exception e) {
            fail("Exception while inspecting message content: " + e);
        }
    }

    // -------------------------------------------------------------------------
    // 9. Getter / Setter correctness for configuration properties
    // -------------------------------------------------------------------------

    @Test
    public void testConfigurationSettersAndGetters() {
        appender.setSMTPHost("mail.example.com");
        assertEquals("mail.example.com", appender.getSMTPHost());

        appender.setSMTPPort(587);
        assertEquals(587, appender.getSMTPPort());

        appender.setLocalhost("myhost");
        assertEquals("myhost", appender.getLocalhost());

        appender.setFrom("from@example.com");
        assertEquals("from@example.com", appender.getFrom());

        appender.setSubject("MySubject");
        assertEquals("MySubject", appender.getSubject());

        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS());

        appender.setSSL(true);
        assertTrue(appender.isSSL());

        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending());

        appender.setCharsetEncoding("ISO-8859-1");
        assertEquals("ISO-8859-1", appender.getCharsetEncoding());

        appender.setJndiLocation("java:comp/env/mail/MySession");
        assertEquals("java:comp/env/mail/MySession", appender.getJndiLocation());

        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI());

        Discriminator<String> disc = new DefaultDiscriminator<>();
        appender.setDiscriminator(disc);
        assertSame(disc, appender.getDiscriminator());

        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(tracker);
        assertSame(tracker, appender.getCyclicBufferTracker());

        appender.setUsername("user");
        assertEquals("user", appender.getUsername());

        appender.setPassword("secret");
        assertEquals("secret", appender.getPassword());
    }

    // -------------------------------------------------------------------------
    // 10. STARTTLS & SSL mutual exclusivity warning (no exception, just log)
    // -------------------------------------------------------------------------

    @Test
    public void testStarttlsAndSslBothEnabledLogsErrorButContinues() {
        appender.setSTARTTLS(true);
        appender.setSSL(true);
        // other mandatory properties
        appender.setLayout(new SimpleLayout());
        appender.setEvaluator(new TrueEvaluator());
        appender.start();

        // No exception should be thrown; the session is still built.
        assertNotNull(appender.session);
    }

    // -------------------------------------------------------------------------
    // 11. Evaluator that throws EvaluationException – errorCount handling
    // -------------------------------------------------------------------------

    @Test
    public void testEvaluatorThrowsEvaluationExceptionInAppend() {
        TrueEvaluator eval = new TrueEvaluator();
        eval.setThrowException(true);
        appender.setEvaluator(eval);
        appender.setLayout(new SimpleLayout());
        appender.start();

        // The event will trigger the evaluation exception
        appender.doAppend("triggering event");

        // errorCount is package‑private; we cannot read it directly.
        // Instead we verify that the appender is still started (i.e. it did not stop).
        assertTrue(appender.isStarted());
    }

    // -------------------------------------------------------------------------
    // 12. Asynchronous sending flag – ensure the flag is honoured
    // -------------------------------------------------------------------------

    @Test
    public void testAsynchronousSendingFlagIsRespected() throws Exception {
        // Force synchronous sending to make the test deterministic
        appender.setAsynchronousSending(false);
        appender.setLayout(new SimpleLayout());
        appender.setSubject("SyncTest");
        appender.setFrom("sender@example.com");
        appender.addTo("receiver@example.com");
        appender.setEvaluator(new TrueEvaluator());
        appender.start();

        // Build a small buffer and invoke append (which will call sendBuffer
        // synchronously because asynchronousSending == false)
        appender.doAppend("event1");

        // After synchronous send the capturedMessage must be non‑null
        assertNotNull("Message should have been sent synchronously", appender.capturedMessage);
    }

}
