package ch.qos.logback.core.net;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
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
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SMTPAppenderBase}.
 *
 * <p>The tests are written against a concrete subclass
 * {@link TestableSMTPAppender} defined at the bottom of this file.
 * The subclass provides minimal implementations for all abstract methods
 * and overrides {@code addInfo}/{@code addError} to capture log messages
 * without needing a real {@link ch.qos.logback.core.Context} implementation.</p>
 *
 * <p>All tests use only the public API that is present in the source
 * snippet and the auxiliary signatures supplied in the task description.
 * No external mocking of library classes (except the {@link org.mockito.Mock}
 * {@code Context} interface) is performed.</p>
 */
public class SMTPAppenderBaseTest {

    private TestableSMTPAppender appender;
    private MockContext mockContext;

    @Before
    public void setUp() {
        mockContext = new MockContext();
        appender = new TestableSMTPAppender();
        appender.setContext(mockContext);
    }

    /* -------------------------------------------------------------
     *  1. getAddress() – valid and invalid e‑mail strings
     * ------------------------------------------------------------- */
    @Test
    public void getAddress_validAddress_returnsInternetAddress() {
        InternetAddress ia = appender.getAddress("john.doe@example.com");
        assertNotNull("Valid address should be parsed", ia);
        assertEquals("john.doe@example.com", ia.getAddress());
    }

    @Test
    public void getAddress_invalidAddress_returnsNullAndLogsError() {
        InternetAddress ia = appender.getAddress("invalid@@example..com");
        assertNull("Invalid address should return null", ia);
        assertTrue("Error should be logged",
                appender.getErrorMessages().stream()
                        .anyMatch(m -> m.contains("Could not parse address")));
    }

    /* -------------------------------------------------------------
     *  2. checkEntryConditions() – various failure modes
     * ------------------------------------------------------------- */
    @Test
    public void checkEntryConditions_notStarted_returnsFalseAndLogsError() {
        // deliberately do NOT start the appender
        appender.setLayout(new SimpleLayout());
        appender.setEvaluator(new TrueEvaluator());

        boolean ok = appender.checkEntryConditions();

        assertFalse("Appender not started → condition false", ok);
        assertTrue(appender.getErrorMessages().stream()
                .anyMatch(m -> m.contains("Attempting to append to a non-started appender")));
    }

    @Test
    public void checkEntryConditions_missingEvaluator_returnsFalseAndLogsError() {
        appender.start();                     // marks 'started' true
        appender.setLayout(new SimpleLayout());
        // evaluator left null
        boolean ok = appender.checkEntryConditions();

        assertFalse("Missing evaluator → condition false", ok);
        assertTrue(appender.getErrorMessages().stream()
                .anyMatch(m -> m.contains("No EventEvaluator is set")));
    }

    @Test
    public void checkEntryConditions_missingLayout_returnsFalseAndLogsError() {
        appender.start();
        appender.setEvaluator(new TrueEvaluator());
        // layout left null
        boolean ok = appender.checkEntryConditions();

        assertFalse("Missing layout → condition false", ok);
        assertTrue(appender.getErrorMessages().stream()
                .anyMatch(m -> m.contains("No layout set for appender")));
    }

    @Test
    public void checkEntryConditions_allSet_returnsTrue() {
        appender.start();
        appender.setLayout(new SimpleLayout());
        appender.setEvaluator(new TrueEvaluator());

        assertTrue("All required objects set → condition true",
                appender.checkEntryConditions());
    }

    /* -------------------------------------------------------------
     *  3. start() – building a Session from properties
     * ------------------------------------------------------------- */
    @Test
    public void start_buildsSessionFromProperties_andSetsSubjectLayout() {
        appender.setSMTPHost("smtp.example.com");
        appender.setUsername("user");
        appender.setPassword("secret");
        appender.setSTARTTLS(true);
        appender.setSubject("Test subject");
        appender.start();

        Session session = appender.getSession();
        assertNotNull("Session should be created", session);
        Properties props = session.getProperties();
        assertEquals("smtp.example.com", props.getProperty(SMTPAppenderBase.MAIL_SMTP_HOST_PK));
        assertEquals("true", props.getProperty(SMTPAppenderBase.MAIL_SMTP_AUTH_PK));
        assertEquals("true", props.getProperty(SMTPAppenderBase.MAIL_SMTP_STARTTLS_ENABLE_PK));

        // verify that subject layout is not null and produces the supplied subject
        Layout<String> subjectLayout = appender.getSubjectLayout();
        assertNotNull("Subject layout must be created", subjectLayout);
        assertEquals("Test subject", subjectLayout.doLayout("ignored"));
    }

    @Test
    public void start_withBothSTARTTLSandSSL_logsError() {
        appender.setSTARTTLS(true);
        appender.setSSL(true);
        appender.start();

        assertTrue(appender.getErrorMessages().stream()
                .anyMatch(m -> m.contains("Both SSL and StartTLS cannot be enabled simultaneously")));
    }

    /* -------------------------------------------------------------
     *  4. sendBuffer() – empty destination address handling
     * ------------------------------------------------------------- */
    @Test
    public void sendBuffer_emptyToList_logsInfoAndReturns() {
        // Configure layout & subject layout (required for sendBuffer)
        appender.setLayout(new SimpleLayout());
        appender.setSubject("No‑to‑address");
        appender.start();   // creates Session

        // No "to" patterns added → parseAddress returns empty list
        CyclicBuffer<String> cb = new CyclicBuffer<>(10);
        cb.add("event 1");
        appender.sendBuffer(cb, "event 1");

        assertTrue(appender.getInfoMessages().stream()
                .anyMatch(m -> m.contains("Empty destination address. Aborting email transmission")));
    }

    /* -------------------------------------------------------------
     *  5. append() – evaluator true triggers sendBuffer (synchronous)
     * ------------------------------------------------------------- */
    @Test
    public void append_whenEvaluatorTrue_callsSendBufferSynchronously() {
        // Minimal layout that returns simple text
        appender.setLayout(new SimpleLayout());
        appender.setSubject("Subject");
        // add a valid "to" pattern
        appender.addTo("receiver@example.com");
        // evaluator that always returns true
        appender.setEvaluator(new TrueEvaluator());
        // make sending synchronous for test determinism
        appender.setAsynchronousSending(false);
        appender.start();

        // invoke append – this should cause sendBuffer to be executed
        appender.append("test‑event");

        // The overridden sendBuffer in TestableSMTPAppender records a flag
        assertTrue("sendBuffer should have been invoked", appender.isSendBufferInvoked());
        // After sending, the buffer for the default discriminator key must be cleared
        assertEquals("Cyclic buffer should be empty after sending",
                0, appender.getCyclicBufferTracker().getComponentCount());
    }

    /* -------------------------------------------------------------
     *  Helper classes used by the tests
     * ------------------------------------------------------------- */

    /**
     * Simple {@link Layout} implementation returning static strings.
     */
    private static class SimpleLayout implements Layout<String> {
        @Override public String doLayout(String event) { return event; }
        @Override public String getFileHeader() { return "FILE_HEADER\n"; }
        @Override public String getPresentationHeader() { return "PRES_HEADER\n"; }
        @Override public String getPresentationFooter() { return "PRES_FOOTER\n"; }
        @Override public String getFileFooter() { return "FILE_FOOTER\n"; }
        @Override public String getContentType() { return "text/plain"; }
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /**
     * Minimal {@link PatternLayoutBase} that simply returns the pattern string
     * as the rendered result.  This is sufficient for the {@code addTo} logic.
     */
    private static class SimplePatternLayout extends PatternLayoutBase<String> {
        private String pattern;

        SimplePatternLayout(String pattern) {
            this.pattern = pattern;
        }

        @Override public Map<String, String> getDefaultConverterMap() { return Collections.emptyMap(); }
        @Override public String getPattern() { return pattern; }
        @Override public void setPattern(String pattern) { this.pattern = pattern; }
        @Override protected String writeLoopOnConverters(String event) { return pattern; }
    }

    /**
     * EventEvaluator that always returns {@code true}.
     */
    private static class TrueEvaluator implements EventEvaluator<String> {
        @Override public boolean evaluate(String event) throws EvaluationException { return true; }
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public String getName() { return "trueEvaluator"; }
        @Override public void setName(String name) {}
    }

    /**
     * A concrete subclass of {@link SMTPAppenderBase} exposing protected members
     * for verification and providing trivial implementations of abstract methods.
     */
    private static class TestableSMTPAppender extends SMTPAppenderBase<String> {
        private final List<String> infoMessages = new ArrayList<>();
        private final List<String> errorMessages = new ArrayList<>();
        private boolean sendBufferInvoked = false;

        /* ---------- overrides to capture logging ---------- */
        @Override public void addInfo(String msg) { infoMessages.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infoMessages.add(msg + " : " + ex); }
        @Override public void addError(String msg) { errorMessages.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errorMessages.add(msg + " : " + ex); }

        List<String> getInfoMessages() { return infoMessages; }
        List<String> getErrorMessages() { return errorMessages; }

        /* ---------- concrete implementations of abstract methods ---------- */
        @Override protected Layout<String> makeSubjectLayout(String subjectStr) {
            // Returns a layout that simply outputs the supplied subject string.
            return new Layout<String>() {
                @Override public String doLayout(String event) { return subjectStr; }
                @Override public String getFileHeader() { return null; }
                @Override public String getPresentationHeader() { return null; }
                @Override public String getPresentationFooter() { return null; }
                @Override public String getFileFooter() { return null; }
                @Override public String getContentType() { return "text/plain"; }
                @Override public void setContext(ch.qos.logback.core.Context context) {}
                @Override public ch.qos.logback.core.Context getContext() { return null; }
                @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
                @Override public void addInfo(String msg) {}
                @Override public void addInfo(String msg, Throwable ex) {}
                @Override public void addWarn(String msg) {}
                @Override public void addWarn(String msg, Throwable ex) {}
                @Override public void addError(String msg) {}
                @Override public void addError(String msg, Throwable ex) {}
                @Override public void start() {}
                @Override public void stop() {}
                @Override public boolean isStarted() { return true; }
            };
        }

        @Override protected boolean eventMarksEndOfLife(String eventObject) {
            // For test purposes we never end‑of‑life a buffer.
            return false;
        }

        @Override protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // Simple behaviour – add the incoming event to the buffer.
            cb.add(eventObject);
        }

        @Override protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // Append each event in the buffer on a separate line.
            for (String ev : cb.asList()) {
                sbuf.append(ev).append('\n');
            }
        }

        @Override protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            SimplePatternLayout pl = new SimplePatternLayout(toPattern);
            pl.setContext(getContext());
            pl.start();
            return pl;
        }

        /* ---------- helpers for the tests ---------- */
        Session getSession() { return this.session; }
        Layout<String> getSubjectLayout() { return this.subjectLayout; }
        boolean isSendBufferInvoked() { return sendBufferInvoked; }

        @Override protected void sendBuffer(CyclicBuffer<String> cb, String lastEventObject) {
            // Record invocation and then delegate to the original implementation
            // (which will abort early if no destination address is configured).
            sendBufferInvoked = true;
            super.sendBuffer(cb, lastEventObject);
        }
    }

    /**
     * Minimal {@link ch.qos.logback.core.Context} implementation backed by Mockito.
     * Only {@code getStatusManager()} is required for the base class; the rest are
     * no‑ops.
     */
    private static class MockContext implements ch.qos.logback.core.Context {
        private final StatusManager statusManager = Mockito.mock(StatusManager.class);
        @Override public String getName() { return "mock"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public Object getObject(String key) { return null; }
        @Override public Object putObject(String key, Object value) { return null; }
        @Override public Object removeObject(String key) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public void putProperty(String key, String value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void reset() {}
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addShutdownHook(Runnable hook) {}
        @Override public void addScheduledTask(Runnable task) {}
    }
}
