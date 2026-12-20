package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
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
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SMTPAppenderBaseTest {

    /** --------------------------------------------------------------------
     *  A small concrete subclass that implements all abstract members of
     *  {@link SMTPAppenderBase}.  The implementation is deliberately tiny –
     *  it only provides the behaviour needed for the unit‑tests.
     *  ----------------------------------------------------------------- */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        // ----------------------------------------------------------------
        // Simple Layout implementation used for the subject line
        // ----------------------------------------------------------------
        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            return new Layout<String>() {
                @Override public String doLayout(String event) { return subjectStr != null ? subjectStr : "default-subject"; }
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
            };
        }

        // ----------------------------------------------------------------
        // The event never signals “end of life” – this keeps the buffer alive.
        // ----------------------------------------------------------------
        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        // ----------------------------------------------------------------
        // Simply adds the event to the cyclic buffer.
        // ----------------------------------------------------------------
        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            cb.add(eventObject);
        }

        // ----------------------------------------------------------------
        // A very small PatternLayoutBase implementation that returns the
        // pattern string unchanged – it is used for the “to” address.
        // ----------------------------------------------------------------
        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return new PatternLayoutBase<String>() {
                private String pattern;

                @Override public String getPattern() { return pattern; }
                @Override public void setPattern(String p) { this.pattern = p; }

                @Override public String doLayout(String event) { return pattern; }

                // ---- methods required by the abstract super‑class ----------
                @Override public Map<String, String> getDefaultConverterMap() { return Collections.emptyMap(); }
                @Override public Map<String, String> getEffectiveConverterMap() { return Collections.emptyMap(); }
                @Override public void setPostCompileProcessor(ch.qos.logback.core.pattern.PostCompileProcessor<String> p) {}
                @Override protected void setContextForConverters(ch.qos.logback.core.pattern.Converter<String> head) {}
                @Override protected String writeLoopOnConverters(String event) { return ""; }
                @Override public String getInstanceConverterMap() { return null; }
                @Override protected String getPresentationHeaderPrefix() { return null; }
                @Override public boolean isOutputPatternAsHeader() { return false; }
                @Override public void setOutputPatternAsHeader(boolean outputPatternAsHeader) {}
                @Override public String getPresentationHeader() { return null; }

                // ---- LayoutBase implementation ---------------------------
                @Override public String getFileHeader() { return null; }
                @Override public String getPresentationHeader() { return null; }
                @Override public String getPresentationFooter() { return null; }
                @Override public String getFileFooter() { return null; }
                @Override public String getContentType() { return null; }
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
            };
        }

        // ----------------------------------------------------------------
        // Concatenates the buffer content into the supplied StringBuffer.
        // ----------------------------------------------------------------
        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            for (String s : cb.asList()) {
                sbuf.append(s);
            }
        }

        // ----------------------------------------------------------------
        // Helper that makes the protected sendBuffer method visible to tests.
        // ----------------------------------------------------------------
        public void invokeSendBuffer(CyclicBuffer<String> cb, String lastEvent) {
            sendBuffer(cb, lastEvent);
        }
    }

    /** --------------------------------------------------------------------
     *  A trivial EventEvaluator that always returns the value supplied in the
     *  constructor.  It also implements the LifeCycle methods with no‑ops.
     *  ----------------------------------------------------------------- */
    private static class SimpleEvaluator implements EventEvaluator<String> {
        private final boolean result;

        SimpleEvaluator(boolean result) { this.result = result; }

        @Override
        public boolean evaluate(String event) throws EvaluationException {
            return result;
        }

        @Override public String getName() { return "simple"; }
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
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    private TestSMTPAppender appender;
    private Layout<String> dummyLayout;
    private EventEvaluator<String> dummyEvaluator;

    @Before
    public void setUp() {
        appender = new TestSMTPAppender();

        // a very small Layout used for the message body
        dummyLayout = new Layout<String>() {
            @Override public String doLayout(String event) { return event; }
            @Override public String getFileHeader() { return "HEADER\n"; }
            @Override public String getPresentationHeader() { return "PRE-HDR\n"; }
            @Override public String getPresentationFooter() { return "PRE-FTR\n"; }
            @Override public String getFileFooter() { return "FOOTER\n"; }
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
        };

        dummyEvaluator = new SimpleEvaluator(false);
    }

    /** --------------------------------------------------------------------
     *  1.  Public method list (extracted from the class source)
     *  ----------------------------------------------------------------- */
    @Test
    public void listPublicMethods() {
        // The test simply asserts that the class indeed declares the expected
        // public methods.  This is a sanity‑check; the real verification is
        // performed by the subsequent tests.
        List<String> expected = Arrays.asList(
                "void start()",
                "boolean checkEntryConditions()",
                "void stop()",
                "InternetAddress getAddress(String)",
                "List<PatternLayoutBase<E>> getToList()",
                "List<String> getToAsListOfString()",
                "boolean isSTARTTLS()",
                "void setSTARTTLS(boolean)",
                "boolean isSSL()",
                "void setSSL(boolean)",
                "void setEvaluator(EventEvaluator<E>)",
                "String getUsername()",
                "void setUsername(String)",
                "String getPassword()",
                "void setPassword(String)",
                "String getCharsetEncoding()",
                "String getJndiLocation()",
                "void setJndiLocation(String)",
                "boolean isSessionViaJNDI()",
                "void setSessionViaJNDI(boolean)",
                "void setCharsetEncoding(String)",
                "Layout<E> getLayout()",
                "void setLayout(Layout<E>)",
                "void addTo(String)",
                "void setSMTPHost(String)",
                "void setSmtpHost(String)",
                "String getSMTPHost()",
                "String getSmtpHost()",
                "void setSMTPPort(int)",
                "void setSmtpPort(int)",
                "int getSMTPPort()",
                "int getSmtpPort()",
                "String getLocalhost()",
                "void setLocalhost(String)",
                "CyclicBufferTracker<E> getCyclicBufferTracker()",
                "void setCyclicBufferTracker(CyclicBufferTracker<E>)",
                "Discriminator<E> getDiscriminator()",
                "void setDiscriminator(Discriminator<E>)",
                "boolean isAsynchronousSending()",
                "void setAsynchronousSending(boolean)",
                "String getFrom()",
                "String getSubject()",
                "void setFrom(String)",
                "void setSubject(String)"
        );

        // Reflection based verification
        java.lang.reflect.Method[] methods = SMTPAppenderBase.class.getMethods();
        Set<String> signatures = new HashSet<>();
        for (java.lang.reflect.Method m : methods) {
            if (m.getDeclaringClass() == SMTPAppenderBase.class) {
                signatures.add(m.getReturnType().getSimpleName() + " " + m.getName() + "(" +
                        java.util.stream.Stream.of(m.getParameterTypes())
                                .map(Class::getSimpleName)
                                .reduce((a, b) -> a + "," + b)
                                .orElse("") + ")");
            }
        }

        for (String exp : expected) {
            assertTrue("Expected method not found: " + exp, signatures.stream().anyMatch(sig -> sig.contains(exp)));
        }
    }

    /** --------------------------------------------------------------------
     *  2.  Basic start() behaviour – session creation and subject layout.
     *  ----------------------------------------------------------------- */
    @Test
    public void testStartInitialisesSessionAndSubjectLayout() {
        appender.setLayout(dummyLayout);
        appender.setEvaluator(dummyEvaluator);
        appender.setSMTPHost("localhost");
        appender.start();

        assertTrue("Appender should be marked as started", appender.isStarted());
        assertNotNull("Subject layout must be created", appender.subjectLayout);
        assertNotNull("Mail Session must be created", appender.session);
    }

    /** --------------------------------------------------------------------
     *  3.  checkEntryConditions() – not started.
     *  ----------------------------------------------------------------- */
    @Test
    public void testCheckEntryConditionsWhenNotStarted() {
        appender.setLayout(dummyLayout);
        appender.setEvaluator(dummyEvaluator);
        // deliberately do NOT call start()
        assertFalse("checkEntryConditions must return false when not started", appender.checkEntryConditions());
    }

    /** --------------------------------------------------------------------
     *  4.  checkEntryConditions() – missing evaluator.
     *  ----------------------------------------------------------------- */
    @Test
    public void testCheckEntryConditionsMissingEvaluator() {
        appender.setLayout(dummyLayout);
        // evaluator left null
        appender.start(); // start will succeed because evaluator is not needed for start()
        assertFalse("checkEntryConditions must return false when evaluator is null", appender.checkEntryConditions());
    }

    /** --------------------------------------------------------------------
     *  5.  checkEntryConditions() – missing layout.
     *  ----------------------------------------------------------------- */
    @Test
    public void testCheckEntryConditionsMissingLayout() {
        appender.setEvaluator(dummyEvaluator);
        appender.start();
        assertFalse("checkEntryConditions must return false when layout is null", appender.checkEntryConditions());
    }

    /** --------------------------------------------------------------------
     *  6.  getAddress() – valid and invalid strings.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetAddressValidAndInvalid() {
        InternetAddress valid = appender.getAddress("test@example.com");
        assertNotNull("Valid address should be parsed", valid);
        assertEquals("test@example.com", valid.getAddress());

        InternetAddress invalid = appender.getAddress("not-an-email");
        assertNull("Invalid address should return null", invalid);
    }

    /** --------------------------------------------------------------------
     *  7.  addTo() – normal usage and illegal arguments.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddToValidAndInvalid() {
        // valid address
        appender.addTo("receiver@example.com");
        List<PatternLayoutBase<String>> list = appender.getToList();
        assertEquals(1, list.size());
        assertEquals("receiver@example.com", list.get(0).getPattern());

        // illegal null – expect IAE
        try {
            appender.addTo(null);
            fail("addTo(null) should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) { /* ok */ }

        // illegal empty string – expect IAE
        try {
            appender.addTo("");
            fail("addTo(\"\") should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) { /* ok */ }
    }

    /** --------------------------------------------------------------------
     *  8.  getToAsListOfString reflects the patterns added via addTo().
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetToAsListOfString() {
        appender.addTo("first@example.com");
        appender.addTo("second@example.org");
        List<String> toStrings = appender.getToAsListOfString();
        assertEquals(Arrays.asList("first@example.com", "second@example.org"), toStrings);
    }

    /** --------------------------------------------------------------------
     *  9.  STARTTLS and SSL flag getters / setters.
     *  ----------------------------------------------------------------- */
    @Test
    public void testStartTLSAndSSLSetters() {
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS());
        appender.setSTARTTLS(false);
        assertFalse(appender.isSTARTTLS());

        appender.setSSL(true);
        assertTrue(appender.isSSL());
        appender.setSSL(false);
        assertFalse(appender.isSSL());
    }

    /** --------------------------------------------------------------------
     * 10.  Charset encoding getter / setter.
     *  ----------------------------------------------------------------- */
    @Test
    public void testCharsetEncoding() {
        assertEquals("UTF-8", appender.getCharsetEncoding());
        appender.setCharsetEncoding("ISO-8859-1");
        assertEquals("ISO-8859-1", appender.getCharsetEncoding());
    }

    /** --------------------------------------------------------------------
     * 11.  SMTP host / port getters and setters (including alias methods).
     *  ----------------------------------------------------------------- */
    @Test
    public void testSmtpHostAndPort() {
        appender.setSMTPHost("mail.example.com");
        assertEquals("mail.example.com", appender.getSMTPHost());

        appender.setSmtpHost("mail2.example.com");
        assertEquals("mail2.example.com", appender.getSmtpHost());

        appender.setSMTPPort(2525);
        assertEquals(2525, appender.getSMTPPort());

        appender.setSmtpPort(587);
        assertEquals(587, appender.getSmtpPort());
    }

    /** --------------------------------------------------------------------
     * 12.  Localhost getter / setter.
     *  ----------------------------------------------------------------- */
    @Test
    public void testLocalhost() {
        assertNull(appender.getLocalhost());
        appender.setLocalhost("myhost");
        assertEquals("myhost", appender.getLocalhost());
    }

    /** --------------------------------------------------------------------
     * 13.  Asynchronous sending flag.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAsynchronousSendingFlag() {
        assertTrue(appender.isAsynchronousSending()); // default true
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending());
    }

    /** --------------------------------------------------------------------
     * 14.  From / Subject getters and setters.
     *  ----------------------------------------------------------------- */
    @Test
    public void testFromAndSubject() {
        assertNull(appender.getFrom());
        assertNull(appender.getSubject());

        appender.setFrom("sender@example.com");
        appender.setSubject("Test Subject");
        assertEquals("sender@example.com", appender.getFrom());
        assertEquals("Test Subject", appender.getSubject());
    }

    /** --------------------------------------------------------------------
     * 15.  stop() clears the started flag.
     *  ----------------------------------------------------------------- */
    @Test
    public void testStopClearsStartedFlag() {
        appender.setLayout(dummyLayout);
        appender.setEvaluator(dummyEvaluator);
        appender.start();
        assertTrue(appender.isStarted());
        appender.stop();
        assertFalse(appender.isStarted());
    }

    /** --------------------------------------------------------------------
     * 16.  sendBuffer() returns early when the recipient list is empty.
     *      (We expose the protected method via a public wrapper in the test
     *       subclass.)  No exception should be thrown.
     *  ----------------------------------------------------------------- */
    @Test
    public void testSendBufferEarlyReturnWhenNoRecipients() {
        appender.setLayout(dummyLayout);
        appender.setEvaluator(dummyEvaluator);
        appender.setFrom("sender@example.com");
        appender.start();

        // No call to addTo() – the recipient list stays empty.
        CyclicBuffer<String> cb = new CyclicBuffer<>(10);
        cb.add("single log line");

        // invokeSendBuffer should complete without throwing.
        appender.invokeSendBuffer(cb, "single log line");
        // No assertions – the absence of an exception is the success criterion.
    }

    /** --------------------------------------------------------------------
     * 17.  JNDI related setters – ensure they are stored correctly.
     *  ----------------------------------------------------------------- */
    @Test
    public void testJndiSettings() {
        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI());

        appender.setJndiLocation("java:comp/env/custom/Session");
        assertEquals("java:comp/env/custom/Session", appender.getJndiLocation());
    }
}
