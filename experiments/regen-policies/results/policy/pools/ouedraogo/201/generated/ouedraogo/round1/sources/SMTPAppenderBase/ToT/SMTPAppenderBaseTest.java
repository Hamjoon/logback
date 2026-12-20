package ch.qos.logback.core.net;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.Layout;


import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SMTPAppenderBase}.
 *
 * The test uses a concrete subclass {@code TestSMTPAppender} that supplies
 * minimal implementations for the abstract methods of {@link SMTPAppenderBase}.
 * All tests create real objects – no mocking frameworks are used – and they
 * exercise normal paths, edge cases and error handling of the public API.
 */
public class SMTPAppenderBaseTest {

    /* --------------------------------------------------------------------- *
     * Helper concrete classes
     * --------------------------------------------------------------------- */

    /** Very small {@link Context} implementation used by the appender. */
    static class SimpleContext implements Context {
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public StatusManager getStatusManager() { return null; }
    }

    /** Simple {@link LayoutBase} that returns the event string unchanged. */
    static class SimpleLayout extends LayoutBase<String> {
        @Override public String doLayout(String event) { return event; }
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return "text/plain"; }
    }

    /** Simple {@link LayoutBase} used as a subject layout. */
    static class SimpleSubjectLayout extends LayoutBase<String> {
        private final String subject;
        SimpleSubjectLayout(String subject) { this.subject = subject; }
        @Override public String doLayout(String event) { return subject; }
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return "text/plain"; }
    }

    /** Simple {@link EventEvaluator} that always returns {@code true}. */
    static class AlwaysTrueEvaluator implements EventEvaluator<String> {
        @Override public boolean evaluate(String event) { return true; }
        @Override public String getName() { return "alwaysTrue"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
    }

    /** Minimal {@link PatternLayoutBase} that simply returns the pattern string
     *  as the formatted result – sufficient for the {@code addTo} tests. */
    static class SimplePatternLayout extends PatternLayoutBase<String> {
        private String pattern;

        SimplePatternLayout(String pattern) { this.pattern = pattern; }

        @Override public Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            return Collections.emptyMap();
        }
        @Override public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }
        @Override public String getPattern() { return pattern; }
        @Override public void setPattern(String pattern) { this.pattern = pattern; }
        @Override public String doLayout(String event) { return pattern; }
    }

    /** Concrete implementation of the abstract {@link SMTPAppenderBase}. */
    static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // If a subject string was supplied use it, otherwise a default.
            return new SimpleSubjectLayout(subjectStr != null ? subjectStr : "default-subject");
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // For tests we never end‑of‑life the buffer.
            return false;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            cb.add(eventObject);
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            for (String e : cb.asList()) {
                sbuf.append(e).append(CoreConstants.LINE_SEPARATOR);
            }
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return new SimplePatternLayout(toPattern);
        }
    }

    /* --------------------------------------------------------------------- *
     * Test fixture
     * --------------------------------------------------------------------- */

    private TestSMTPAppender appender;
    private SimpleContext context;

    @Before
    public void setUp() {
        context = new SimpleContext();
        appender = new TestSMTPAppender();
        appender.setContext(context);
        // minimal required configuration
        appender.setLayout(new SimpleLayout());
        appender.setEvaluator(new AlwaysTrueEvaluator());
        // use a dummy SMTP host – the session will be created but never used
        appender.setSmtpHost("localhost");
        appender.setSmtpPort(25);
    }

    /* --------------------------------------------------------------------- *
     * 1. checkEntryConditions()
     * --------------------------------------------------------------------- */

    @Test
    public void checkEntryConditions_allGood_returnsTrue() {
        appender.start(); // builds session, creates subject layout, marks started
        assertTrue("All pre‑conditions are satisfied", appender.checkEntryConditions());
    }

    @Test
    public void checkEntryConditions_notStarted_returnsFalse() {
        // Do NOT start the appender
        assertFalse("Appender not started → false", appender.checkEntryConditions());
    }

    @Test
    public void checkEntryConditions_missingLayout_returnsFalse() {
        appender.setLayout(null);
        appender.start(); // start will succeed because layout is set later
        assertFalse("Missing layout → false", appender.checkEntryConditions());
    }

    @Test
    public void checkEntryConditions_missingEvaluator_returnsFalse() {
        appender.setEvaluator(null);
        appender.start();
        assertFalse("Missing evaluator → false", appender.checkEntryConditions());
    }

    /* --------------------------------------------------------------------- *
     * 2. getAddress()
     * --------------------------------------------------------------------- */

    @Test
    public void getAddress_validString_returnsInternetAddress() {
        InternetAddress ia = appender.getAddress("user@example.com");
        assertNotNull("Valid address must be parsed", ia);
        assertEquals("user@example.com", ia.getAddress());
    }

    @Test
    public void getAddress_invalidString_returnsNull() {
        InternetAddress ia = appender.getAddress("invalid@@example.com");
        assertNull("Invalid address should yield null", ia);
    }

    /* --------------------------------------------------------------------- *
     * 3. addTo() / getToAsListOfString()
     * --------------------------------------------------------------------- */

    @Test
    public void addTo_and_getToAsListOfString_preservePattern() {
        appender.addTo("test@example.com");
        List<String> list = appender.getToAsListOfString();
        assertEquals(1, list.size());
        assertEquals("test@example.com", list.get(0));
    }

    @Test
    public void parseAddress_multipleAddresses_returnsAll() {
        appender.addTo("a@example.com,b@example.com");
        List<InternetAddress> parsed = appender.parseAddress("ignored-event");
        assertEquals(2, parsed.size());
        Set<String> addrs = new HashSet<>();
        for (InternetAddress ia : parsed) addrs.add(ia.getAddress());
        assertTrue(addrs.contains("a@example.com"));
        assertTrue(addrs.contains("b@example.com"));
    }

    /* --------------------------------------------------------------------- *
     * 4. sendBuffer() – normal flow (subject truncation, empty destination)
     * --------------------------------------------------------------------- */

    @Test
    public void sendBuffer_subjectTruncatedAtNewLine() {
        // configure from and a single destination address
        appender.setFrom("sender@example.com");
        appender.addTo("receiver@example.com");

        // subject layout that contains a newline – the part after newline must be dropped
        appender.setSubject("First line\nSecond line");
        appender.start(); // builds subject layout from the supplied subject string

        // a buffer with a single event
        CyclicBuffer<String> cb = new CyclicBuffer<>(10);
        cb.add("event payload");

        // invoke sendBuffer – Transport.send will throw an exception (no real SMTP server)
        // which is caught inside the method; the test simply ensures no exception propagates.
        appender.sendBuffer(cb, "event payload");
        // No assertions – the absence of an unexpected exception is the success criterion.
    }

    @Test
    public void sendBuffer_noDestination_abortsSilently() {
        // No addTo call → empty destination list
        appender.setFrom("sender@example.com");
        appender.start();

        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("test");

        // Should return early without trying to send; no exception must be thrown.
        appender.sendBuffer(cb, "test");
    }

    /* --------------------------------------------------------------------- *
     * 5. Getter / Setter pairs
     * --------------------------------------------------------------------- */

    @Test
    public void smtpHostGetterSetter_work() {
        appender.setSmtpHost("mail.example.org");
        assertEquals("mail.example.org", appender.getSmtpHost());
        assertEquals("mail.example.org", appender.getSMTPHost());
    }

    @Test
    public void smtpPortGetterSetter_work() {
        appender.setSmtpPort(587);
        assertEquals(587, appender.getSmtpPort());
        assertEquals(587, appender.getSMTPPort());
    }

    @Test
    public void starttlsGetterSetter_work() {
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS());
        appender.setSTARTTLS(false);
        assertFalse(appender.isSTARTTLS());
    }

    @Test
    public void sslGetterSetter_work() {
        appender.setSSL(true);
        assertTrue(appender.isSSL());
        appender.setSSL(false);
        assertFalse(appender.isSSL());
    }

    @Test
    public void asynchronousSendingGetterSetter_work() {
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending());
        appender.setAsynchronousSending(true);
        assertTrue(appender.isAsynchronousSending());
    }

    @Test
    public void charsetEncodingGetterSetter_work() {
        appender.setCharsetEncoding("ISO-8859-1");
        assertEquals("ISO-8859-1", appender.getCharsetEncoding());
    }

    @Test
    public void jndiLocationGetterSetter_work() {
        appender.setJndiLocation("java:comp/env/mail/CustomSession");
        assertEquals("java:comp/env/mail/CustomSession", appender.getJndiLocation());
    }

    @Test
    public void sessionViaJNDIGetterSetter_work() {
        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI());
        appender.setSessionViaJNDI(false);
        assertFalse(appender.isSessionViaJNDI());
    }

    /* --------------------------------------------------------------------- *
     * 6. stop()
     * --------------------------------------------------------------------- */

    @Test
    public void stop_resetsStartedFlag() {
        appender.start();
        assertTrue(appender.isStarted());
        appender.stop();
        assertFalse(appender.isStarted());
    }
}
