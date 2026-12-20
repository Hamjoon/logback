package ch.qos.logback.core.net;
import ch.qos.logback.core.Layout;


import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.AddressException;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Concrete implementation of {@link SMTPAppenderBase} used only for testing.
 * The generic type is {@code String} – the event object is simply a text line.
 */
class TestSMTPAppender extends SMTPAppenderBase<String> {

    /** Simple layout that returns the event string unchanged. */
    private static class SimpleLayout extends LayoutBase<String> {
        @Override
        public String doLayout(String event) {
            return event == null ? "" : event;
        }

        @Override
        public String getContentType() {
            return "text/plain";
        }
    }

    /** Very small PatternLayoutBase implementation – it just returns the pattern as the result. */
    private static class SimplePatternLayout extends PatternLayoutBase<String> {
        private final String pattern;

        SimplePatternLayout(String pattern) {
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
        public String doLayout(String event) {
            // In our tests the pattern itself is the e‑mail address, we ignore the event.
            return pattern;
        }
    }

    /** Dummy evaluator – behaviour can be switched via the constructor. */
    private static class DummyEvaluator implements EventEvaluator<String> {
        private final boolean result;

        DummyEvaluator(boolean result) {
            this.result = result;
        }

        @Override
        public boolean evaluate(String event) throws EvaluationException {
            return result;
        }

        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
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

    TestSMTPAppender() {
        // Use a simple layout for the body of the e‑mail.
        setLayout(new SimpleLayout());
        // Use a dummy evaluator that always returns true – this makes the
        // appender think the event triggers an e‑mail.
        setEvaluator(new DummyEvaluator(true));
    }

    @Override
    protected Layout<String> makeSubjectLayout(String subjectStr) {
        // Very small layout that just returns the subject string.
        return new LayoutBase<String>() {
            @Override public String doLayout(String event) { return subjectStr; }
            @Override public String getContentType() { return "text/plain"; }
        };
    }

    @Override
    protected boolean eventMarksEndOfLife(String eventObject) {
        // For the purpose of these tests we never end‑of‑life an event.
        return false;
    }

    @Override
    protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
        // The default behaviour is to store the event in the cyclic buffer.
        cb.add(eventObject);
    }

    @Override
    protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
        // Append each buffered event on a new line.
        for (int i = 0; i < cb.length(); i++) {
            sbuf.append(cb.get(i)).append(CoreConstants.LINE_SEPARATOR);
        }
    }

    @Override
    protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
        return new SimplePatternLayout(toPattern);
    }

    /**
     * Helper that makes {@link #sendBuffer(CyclicBuffer, String)} visible for tests.
     */
    void invokeSendBuffer(CyclicBuffer<String> cb, String lastEvent) {
        sendBuffer(cb, lastEvent);
    }
}

/**
 * JUnit‑4 test suite for {@link SMTPAppenderBase}.
 *
 * The suite covers:
 * <ul>
 *   <li>Public getter / setter methods.</li>
 *   <li>Lifecycle (start / stop) handling.</li>
 *   <li>Entry‑condition checks.</li>
 *   <li>Address parsing (valid, invalid, empty).</li>
 *   <li>Behaviour of {@code addTo(String)} with normal and illegal arguments.</li>
 *   <li>Edge cases such as STARTTLS/SSL conflict and empty destination list.</li>
 * </ul>
 */
public class SMTPAppenderBaseTest {

    private TestSMTPAppender appender;

    @Before
    public void setUp() {
        appender = new TestSMTPAppender();
        // The appender needs a context; a simple stub context is sufficient.
        appender.setContext(new ch.qos.logback.core.ContextBase());
    }

    /** --------------------------------------------------------------------- *
     *  Public getter / setter tests
     *  --------------------------------------------------------------------- */
    @Test
    public void testFromAndSubjectSettersAndGetters() {
        appender.setFrom("sender@example.com");
        assertEquals("sender@example.com", appender.getFrom());

        appender.setSubject("Test Subject");
        assertEquals("Test Subject", appender.getSubject());
    }

    @Test
    public void testSmtpHostPortAndLocalhost() {
        appender.setSMTPHost("mail.example.com");
        assertEquals("mail.example.com", appender.getSMTPHost());

        appender.setSmtpPort(587);
        assertEquals(587, appender.getSMTPPort());

        appender.setLocalhost("localhost.example");
        assertEquals("localhost.example", appender.getLocalhost());
    }

    @Test
    public void testAsynchronousSendingFlag() {
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending());

        appender.setAsynchronousSending(true);
        assertTrue(appender.isAsynchronousSending());
    }

    @Test
    public void testStartTlsAndSslFlags() {
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS());

        appender.setSSL(true);
        assertTrue(appender.isSSL());
    }

    @Test
    public void testJndiLocationAndFlag() {
        appender.setJndiLocation("java:comp/env/custom/Session");
        assertEquals("java:comp/env/custom/Session", appender.getJndiLocation());

        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI());

        appender.setSessionViaJNDI(false);
        assertFalse(appender.isSessionViaJNDI());
    }

    /** --------------------------------------------------------------------- *
     *  Lifecycle tests
     *  --------------------------------------------------------------------- */
    @Test
    public void testStartInitialisesSessionAndSubjectLayout() {
        // No explicit configuration – defaults are fine.
        appender.start();

        assertTrue(appender.isStarted());
        assertNotNull("Subject layout must be created on start()", appender.subjectLayout);
        assertNotNull("Session must be created on start()", appender.session);
    }

    @Test
    public void testStopClearsStartedFlag() {
        appender.start();
        assertTrue(appender.isStarted());

        appender.stop();
        assertFalse(appender.isStarted());
    }

    /** --------------------------------------------------------------------- *
     *  checkEntryConditions tests
     *  --------------------------------------------------------------------- */
    @Test
    public void testCheckEntryConditionsFailsWhenNotStarted() {
        // Appender has not been started.
        assertFalse(appender.checkEntryConditions());
    }

    @Test
    public void testCheckEntryConditionsFailsWhenEvaluatorMissing() {
        appender.start();
        // Remove evaluator deliberately.
        appender.setEvaluator(null);
        assertFalse(appender.checkEntryConditions());
    }

    @Test
    public void testCheckEntryConditionsFailsWhenLayoutMissing() {
        appender.start();
        // Remove layout deliberately.
        appender.setLayout(null);
        assertFalse(appender.checkEntryConditions());
    }

    @Test
    public void testCheckEntryConditionsSucceedsWhenAllSet() {
        appender.start();
        assertTrue(appender.checkEntryConditions());
    }

    /** --------------------------------------------------------------------- *
     *  addTo() tests
     *  --------------------------------------------------------------------- */
    @Test
    public void testAddToCreatesPatternLayout() {
        appender.addTo("test@example.com");
        List<PatternLayoutBase<String>> toList = appender.getToList();
        assertEquals(1, toList.size());
        assertEquals("test@example.com", toList.get(0).getPattern());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddToRejectsNull() {
        appender.addTo(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddToRejectsEmptyString() {
        appender.addTo("");
    }

    /** --------------------------------------------------------------------- *
     *  getAddress() tests (valid & invalid address strings)
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetAddressValid() {
        InternetAddress addr = appender.getAddress("valid@example.com");
        assertNotNull(addr);
        assertEquals("valid@example.com", addr.getAddress());
    }

    @Test
    public void testGetAddressInvalid() {
        InternetAddress addr = appender.getAddress("invalid@@example..com");
        assertNull(addr);
    }

    /** --------------------------------------------------------------------- *
     *  parseAddress() edge cases
     *  --------------------------------------------------------------------- */
    @Test
    public void testParseAddressProducesSingleValidAddress() {
        appender.addTo("recipient@example.com");
        List<InternetAddress> list = invokeParseAddress("dummy event");
        assertEquals(1, list.size());
        assertEquals("recipient@example.com", list.get(0).getAddress());
    }

    @Test
    public void testParseAddressIgnoresEmptyPatternResult() {
        // Pattern that resolves to an empty string – should be ignored.
        appender.addTo("");
        List<InternetAddress> list = invokeParseAddress("dummy event");
        assertTrue(list.isEmpty());
    }

    @Test
    public void testParseAddressHandlesInvalidAddressGracefully() {
        // This pattern will be parsed as an invalid address.
        appender.addTo("invalid@@example.com");
        List<InternetAddress> list = invokeParseAddress("dummy event");
        // The method returns whatever could be parsed before the error.
        assertTrue(list.isEmpty());
    }

    /** --------------------------------------------------------------------- *
     *  sendBuffer edge cases – we only test the early‑exit path (empty destination)
     *  --------------------------------------------------------------------- */
    @Test
    public void testSendBufferAbortsWhenNoDestination() {
        // No "to" addresses added – parseAddress will return an empty list.
        appender.start();

        // Build a tiny buffer – its content does not matter for this test.
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("first line");

        // The method should complete without throwing an exception.
        appender.invokeSendBuffer(buffer, "last event");
    }

    /** --------------------------------------------------------------------- *
     *  STARTTLS/SSL conflict handling
     *  --------------------------------------------------------------------- */
    @Test
    public void testStartLogsErrorWhenBothStartTlsAndSslEnabled() {
        appender.setSTARTTLS(true);
        appender.setSSL(true);
        // The appender will log an error during start(); we only verify that start()
        // does not throw and that the appender still becomes started.
        appender.start();
        assertTrue(appender.isStarted());
    }

    /** --------------------------------------------------------------------- *
     *  Helper method to invoke the private parseAddress() via reflection.
     *  --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private List<InternetAddress> invokeParseAddress(String event) {
        try {
            java.lang.reflect.Method m = SMTPAppenderBase.class.getDeclaredMethod("parseAddress", Object.class);
            m.setAccessible(true);
            return (List<InternetAddress>) m.invoke(appender, event);
        } catch (Exception e) {
            fail("Reflection error while invoking parseAddress: " + e.getMessage());
            return Collections.emptyList(); // unreachable
        }
    }
}
