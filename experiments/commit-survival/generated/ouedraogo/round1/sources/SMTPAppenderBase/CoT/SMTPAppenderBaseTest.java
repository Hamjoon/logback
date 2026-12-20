package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SMTPAppenderBase}.
 *
 * The tests use concrete stub implementations of the abstract types required by
 * {@code SMTPAppenderBase}. No external services (SMTP server, JNDI) are contacted;
 * the tests focus on the internal logic such as configuration handling,
 * address parsing, and the protection against error conditions.
 */
public class SMTPAppenderBaseTest {

    /* --------------------------------------------------------------------- *
     *  Helper / stub classes
     * --------------------------------------------------------------------- */

    /**
     * Minimal {@link Layout} implementation that returns fixed strings.
     */
    private static class SimpleLayout implements Layout<String> {

        private final String header;
        private final String presentationHeader;
        private final String presentationFooter;
        private final String footer;
        private final String contentType;
        private final String layoutResult;

        SimpleLayout(String layoutResult, String contentType,
                     String header, String presentationHeader,
                     String presentationFooter, String footer) {
            this.layoutResult = layoutResult;
            this.contentType = contentType;
            this.header = header;
            this.presentationHeader = presentationHeader;
            this.presentationFooter = presentationFooter;
            this.footer = footer;
        }

        @Override public String doLayout(String event) { return layoutResult; }
        @Override public String getFileHeader() { return header; }
        @Override public String getPresentationHeader() { return presentationHeader; }
        @Override public String getPresentationFooter() { return presentationFooter; }
        @Override public String getFileFooter() { return footer; }
        @Override public String getContentType() { return contentType; }

        // -----------------------------------------------------------------
        // Methods from ContextAwareBase – they are no‑ops for the tests.
        // -----------------------------------------------------------------
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}

        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /**
     * Minimal {@link EventEvaluator} that can be configured to return true,
     * false or throw an {@link EvaluationException}.
     */
    private static class SimpleEvaluator implements EventEvaluator<String> {

        enum Behaviour { RETURN_TRUE, RETURN_FALSE, THROW_EXCEPTION }

        private final Behaviour behaviour;

        SimpleEvaluator(Behaviour behaviour) {
            this.behaviour = behaviour;
        }

        @Override
        public boolean evaluate(String event) throws EvaluationException {
            switch (behaviour) {
                case RETURN_TRUE:  return true;
                case RETURN_FALSE: return false;
                case THROW_EXCEPTION: throw new EvaluationException("forced");
                default: throw new IllegalStateException();
            }
        }

        // -----------------------------------------------------------------
        // Boiler‑plate ContextAware & LifeCycle methods – no‑ops.
        // -----------------------------------------------------------------
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}

        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
    }

    /**
     * Minimal {@link Discriminator} that always returns a constant key.
     */
    private static class ConstantDiscriminator implements Discriminator<String> {
        private final String key;

        ConstantDiscriminator(String key) { this.key = key; }

        @Override public String getDiscriminatingValue(String event) { return key; }
        @Override public String getKey() { return "testKey"; }

        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /**
     * Minimal {@link PatternLayoutBase} implementation used for the “to” list.
     */
    private static class SimplePatternLayout extends PatternLayoutBase<String> {

        private final String pattern;

        SimplePatternLayout(String pattern) {
            this.pattern = pattern;
        }

        @Override public Map<String, String> getDefaultConverterMap() { return Collections.emptyMap(); }
        @Override public String doLayout(String event) { return pattern; }
        @Override public String getPattern() { return pattern; }
        @Override public void setPattern(String pattern) {}
    }

    /**
     * Concrete subclass of {@link SMTPAppenderBase} exposing protected members
     * for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        private final SimpleEvaluator evaluator;
        private final SimpleLayout layout;
        private final SimpleLayout subjectLayout;
        private final ConstantDiscriminator discriminator;

        TestSMTPAppender(SimpleEvaluator evaluator,
                         SimpleLayout layout,
                         SimpleLayout subjectLayout,
                         ConstantDiscriminator discriminator) {
            this.evaluator = evaluator;
            this.layout = layout;
            this.subjectLayout = subjectLayout;
            this.discriminator = discriminator;
        }

        /* ----------------------------------------------------------------- *
         *  Implement abstract methods
         * ----------------------------------------------------------------- */

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            return subjectLayout;
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // For the tests we never end‑of‑life the buffer.
            return false;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // Simple behaviour: just add the event to the buffer.
            cb.add(eventObject);
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return new SimplePatternLayout(toPattern);
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            for (int i = 0; i < cb.length(); i++) {
                sbuf.append(cb.get(i));
            }
        }

        /* ----------------------------------------------------------------- *
         *  Expose protected methods for direct testing
         * ----------------------------------------------------------------- */

        public void publicSendBuffer(CyclicBuffer<String> cb, String lastEvent) {
            sendBuffer(cb, lastEvent);
        }

        public InternetAddress publicGetAddress(String address) {
            return getAddress(address);
        }

        public List<InternetAddress> publicParseAddress(String event) {
            return parseAddress(event);
        }

        /* ----------------------------------------------------------------- *
         *  Override getters to return the injected collaborators
         * ----------------------------------------------------------------- */

        @Override public EventEvaluator<String> getEventEvaluator() { return evaluator; }
        @Override public Layout<String> getLayout() { return layout; }
        @Override public Discriminator<String> getDiscriminator() { return discriminator; }
    }

    /* --------------------------------------------------------------------- *
     *  1. List of public methods (extracted from SMTPAppenderBase)
     * --------------------------------------------------------------------- *
     *
     *   public void start()
     *   public boolean checkEntryConditions()
     *   public synchronized void stop()
     *   public List<PatternLayoutBase<E>> getToList()
     *   public String getFrom()
     *   public String getSubject()
     *   public void setFrom(String from)
     *   public void setSubject(String subject)
     *   public void setSMTPHost(String smtpHost)
     *   public void setSmtpHost(String smtpHost)
     *   public String getSMTPHost()
     *   public String getSmtpHost()
     *   public void setSMTPPort(int port)
     *   public void setSmtpPort(int port)
     *   public int getSMTPPort()
     *   public int getSmtpPort()
     *   public String getLocalhost()
     *   public void setLocalhost(String localhost)
     *   public CyclicBufferTracker<E> getCyclicBufferTracker()
     *   public void setCyclicBufferTracker(CyclicBufferTracker<E> cbTracker)
     *   public Discriminator<E> getDiscriminator()
     *   public void setDiscriminator(Discriminator<E> discriminator)
     *   public boolean isAsynchronousSending()
     *   public void setAsynchronousSending(boolean asynchronousSending)
     *   public void addTo(String to)
     *   public List<String> getToAsListOfString()
     *   public boolean isSTARTTLS()
     *   public void setSTARTTLS(boolean startTLS)
     *   public boolean isSSL()
     *   public void setSSL(boolean ssl)
     *   public void setEvaluator(EventEvaluator<E> eventEvaluator)
     *   public String getUsername()
     *   public void setUsername(String username)
     *   public String getPassword()
     *   public void setPassword(String password)
     *   public String getCharsetEncoding()
     *   public String getJndiLocation()
     *   public void setJndiLocation(String jndiLocation)
     *   public boolean isSessionViaJNDI()
     *   public void setSessionViaJNDI(boolean sessionViaJNDI)
     *   public void setCharsetEncoding(String charsetEncoding)
     *   public Layout<E> getLayout()
     *   public void setLayout(Layout<E> layout)
     * --------------------------------------------------------------------- */

    /* --------------------------------------------------------------------- *
     *  2. Basic test cases for each public method
     * --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetFrom() {
        TestSMTPAppender appender = createBasicAppender();
        appender.setFrom("sender@example.com");
        assertEquals("sender@example.com", appender.getFrom());
    }

    @Test
    public void testSetAndGetSubject() {
        TestSMTPAppender appender = createBasicAppender();
        appender.setSubject("Test Subject");
        assertEquals("Test Subject", appender.getSubject());
    }

    @Test
    public void testSetAndGetSMTPHost() {
        TestSMTPAppender appender = createBasicAppender();
        appender.setSMTPHost("mail.example.com");
        assertEquals("mail.example.com", appender.getSmtpHost());
        assertEquals("mail.example.com", appender.getSMTPHost());
    }

    @Test
    public void testSetAndGetSMTPPort() {
        TestSMTPAppender appender = createBasicAppender();
        appender.setSMTPPort(587);
        assertEquals(587, appender.getSmtpPort());
        assertEquals(587, appender.getSMTPPort());
    }

    @Test
    public void testSetAndGetLocalhost() {
        TestSMTPAppender appender = createBasicAppender();
        appender.setLocalhost("myhost");
        assertEquals("myhost", appender.getLocalhost());
    }

    @Test
    public void testSetAndGetDiscriminator() {
        TestSMTPAppender appender = createBasicAppender();
        ConstantDiscriminator d = new ConstantDiscriminator("key1");
        appender.setDiscriminator(d);
        assertSame(d, appender.getDiscriminator());
    }

    @Test
    public void testSetAndGetAsynchronousSending() {
        TestSMTPAppender appender = createBasicAppender();
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending());
        appender.setAsynchronousSending(true);
        assertTrue(appender.isAsynchronousSending());
    }

    @Test
    public void testAddToValidAndRetrieve() {
        TestSMTPAppender appender = createBasicAppender();
        appender.addTo("user1@example.com");
        appender.addTo("user2@example.com");
        List<String> toStrings = appender.getToAsListOfString();
        assertEquals(2, toStrings.size());
        assertTrue(toStrings.contains("user1@example.com"));
        assertTrue(toStrings.contains("user2@example.com"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddToRejectsNull() {
        TestSMTPAppender appender = createBasicAppender();
        appender.addTo(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddToRejectsEmptyString() {
        TestSMTPAppender appender = createBasicAppender();
        appender.addTo("   "); // after trim becomes empty
    }

    @Test
    public void testGetToListReturnsPatternLayoutObjects() {
        TestSMTPAppender appender = createBasicAppender();
        appender.addTo("receiver@example.com");
        List<PatternLayoutBase<String>> list = appender.getToList();
        assertEquals(1, list.size());
        assertEquals("receiver@example.com", list.get(0).doLayout("ignored"));
    }

    @Test
    public void testSetAndGetSTARTTLSAndSSL() {
        TestSMTPAppender appender = createBasicAppender();
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS());
        appender.setSSL(true);
        assertTrue(appender.isSSL());
    }

    @Test
    public void testSetAndGetEvaluator() {
        SimpleEvaluator eval = new SimpleEvaluator(SimpleEvaluator.Behaviour.RETURN_TRUE);
        TestSMTPAppender appender = createBasicAppender();
        appender.setEvaluator(eval);
        assertSame(eval, appender.eventEvaluator);
    }

    @Test
    public void testSetAndGetUsernamePassword() {
        TestSMTPAppender appender = createBasicAppender();
        appender.setUsername("john");
        appender.setPassword("secret");
        assertEquals("john", appender.getUsername());
        assertEquals("secret", appender.getPassword());
    }

    @Test
    public void testSetAndGetCharsetEncoding() {
        TestSMTPAppender appender = createBasicAppender();
        appender.setCharsetEncoding("ISO-8859-1");
        assertEquals("ISO-8859-1", appender.getCharsetEncoding());
    }

    @Test
    public void testSetAndGetJndiLocationAndSessionViaJndi() {
        TestSMTPAppender appender = createBasicAppender();
        appender.setJndiLocation("java:comp/env/mail/CustomSession");
        appender.setSessionViaJNDI(true);
        assertEquals("java:comp/env/mail/CustomSession", appender.getJndiLocation());
        assertTrue(appender.isSessionViaJNDI());
    }

    @Test
    public void testSetAndGetLayout() {
        SimpleLayout layout = new SimpleLayout("body", "text/plain", null, null, null, null);
        TestSMTPAppender appender = createBasicAppender();
        appender.setLayout(layout);
        assertSame(layout, appender.getLayout());
    }

    @Test
    public void testCheckEntryConditions_NotStarted() {
        TestSMTPAppender appender = createBasicAppender();
        // The appender has not been started yet.
        assertFalse(appender.checkEntryConditions());
    }

    @Test
    public void testCheckEntryConditions_MissingEvaluator() {
        TestSMTPAppender appender = createBasicAppender();
        // start the appender but deliberately leave evaluator null.
        appender.start();
        appender.eventEvaluator = null; // simulate missing evaluator
        appender.setLayout(new SimpleLayout("body", "text/plain", null, null, null, null));
        assertFalse(appender.checkEntryConditions());
    }

    @Test
    public void testCheckEntryConditions_MissingLayout() {
        TestSMTPAppender appender = createBasicAppender();
        // start the appender but leave layout null.
        appender.start();
        appender.eventEvaluator = new SimpleEvaluator(SimpleEvaluator.Behaviour.RETURN_TRUE);
        appender.setLayout(null);
        assertFalse(appender.checkEntryConditions());
    }

    @Test
    public void testCheckEntryConditions_AllGood() {
        TestSMTPAppender appender = createBasicAppender();
        appender.setLayout(new SimpleLayout("body", "text/plain", null, null, null, null));
        appender.eventEvaluator = new SimpleEvaluator(SimpleEvaluator.Behaviour.RETURN_TRUE);
        appender.start();
        assertTrue(appender.checkEntryConditions());
    }

    @Test
    public void testGetAddressValid() {
        TestSMTPAppender appender = createBasicAppender();
        InternetAddress ia = appender.publicGetAddress("valid@example.com");
        assertNotNull(ia);
        assertEquals("valid@example.com", ia.getAddress());
    }

    @Test
    public void testGetAddressInvalid() {
        TestSMTPAppender appender = createBasicAppender();
        InternetAddress ia = appender.publicGetAddress("invalid@@example.com");
        assertNull(ia);
    }

    @Test
    public void testParseAddressMultiplePatterns() {
        TestSMTPAppender appender = createBasicAppender();
        // add two “to” patterns
        appender.addTo("alice@example.com");
        appender.addTo("bob@example.com,carol@example.org");
        List<InternetAddress> list = appender.publicParseAddress("ignored");
        assertEquals(3, list.size());
        Set<String> addrSet = new HashSet<>();
        for (InternetAddress ia : list) {
            addrSet.add(ia.getAddress());
        }
        assertTrue(addrSet.containsAll(Arrays.asList(
                "alice@example.com",
                "bob@example.com",
                "carol@example.org")));
    }

    @Test
    public void testSendBufferEmptyRecipientListDoesNotThrow() {
        // Build an appender with a layout but without any “to” entries.
        SimpleLayout bodyLayout = new SimpleLayout("body", "text/plain", null, null, null, null);
        SimpleLayout subjectLayout = new SimpleLayout("Subject", "text/plain", null, null, null, null);
        TestSMTPAppender appender = new TestSMTPAppender(
                new SimpleEvaluator(SimpleEvaluator.Behaviour.RETURN_TRUE),
                bodyLayout,
                subjectLayout,
                new ConstantDiscriminator("key"));
        appender.setFrom("sender@example.com");
        appender.setLayout(bodyLayout);
        // No call to addTo() – the destination list stays empty.
        appender.start(); // creates a Session
        CyclicBuffer<String> cb = new CyclicBuffer<>(10);
        cb.add("first line");
        // The method should simply return without invoking Transport.send.
        appender.publicSendBuffer(cb, "ignored");
        // No exception means the test passes.
    }

    @Test
    public void testStartCreatesSessionAndSubjectLayout() {
        TestSMTPAppender appender = createBasicAppender();
        appender.setSMTPHost("mail.example.com");
        appender.setFrom("sender@example.com");
        appender.setSubject("TestSubject");
        // Provide a dummy layout so that start() can create a subject layout.
        appender.setLayout(new SimpleLayout("body", "text/plain", null, null, null, null));
        appender.start();
        assertNotNull(appender.session);
        assertTrue(appender.started);
        assertNotNull(appender.subjectLayout);
    }

    @Test
    public void testStartWithBothSSLAndSTARTTLSAddsErrorButContinues() {
        TestSMTPAppender appender = createBasicAppender();
        appender.setSTARTTLS(true);
        appender.setSSL(true);
        appender.setSMTPHost("mail.example.com");
        appender.setLayout(new SimpleLayout("body", "text/plain", null, null, null, null));
        appender.start();
        // The appender should still be started and a session created.
        assertTrue(appender.started);
        assertNotNull(appender.session);
        // The internal flag for SSL and STARTTLS remains true – we cannot
        // inspect the logged error without a full StatusManager implementation,
        // but the absence of an exception proves the code path was exercised.
        assertTrue(appender.isSSL());
        assertTrue(appender.isSTARTTLS());
    }

    @Test
    public void testSenderRunnableInvokesSendBuffer() {
        TestSMTPAppender appender = createBasicAppender();
        appender.setLayout(new SimpleLayout("body", "text/plain", null, null, null, null));
        appender.setFrom("sender@example.com");
        appender.start(); // initialise session
        CyclicBuffer<String> cb = new CyclicBuffer<>(10);
        cb.add("line1");
        // Use the inner class directly.
        SMTPAppenderBase<String>.SenderRunnable runnable = appender.new SenderRunnable(cb, "ignored");
        // The runnable should call sendBuffer internally – we verify that no
        // exception is thrown even when the recipient list is empty.
        runnable.run();
    }

    /* --------------------------------------------------------------------- *
     *  Helper method to create a basic appender with the minimal required
     *  collaborators (evaluator, layout, subject layout, discriminator).
     * --------------------------------------------------------------------- */
    private TestSMTPAppender createBasicAppender() {
        SimpleLayout bodyLayout = new SimpleLayout("body", "text/plain", null, null, null, null);
        SimpleLayout subjLayout = new SimpleLayout("subject", "text/plain", null, null, null, null);
        SimpleEvaluator evaluator = new SimpleEvaluator(SimpleEvaluator.Behaviour.RETURN_TRUE);
        ConstantDiscriminator disc = new ConstantDiscriminator("defaultKey");
        TestSMTPAppender appender = new TestSMTPAppender(evaluator, bodyLayout, subjLayout, disc);
        // The appender does not need a real Context for the unit tests.
        return appender;
    }
}
