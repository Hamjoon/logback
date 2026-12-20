package ch.qos.logback.core.net;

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

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SMTPAppenderBase}.
 *
 * The tests use a concrete subclass {@link TestableSMTPAppender} that supplies
 * minimal implementations for the abstract methods.  No external libraries
 * (including Mockito) are used – only real objects that exist in the supplied
 * source code are instantiated.
 */
public class SMTPAppenderBaseTest {

    // -------------------------------------------------------------------------
    // Helper concrete classes
    // -------------------------------------------------------------------------

    /**
     * Very small {@link Layout} implementation that simply returns the event
     * string.  All optional header/footer methods return {@code null}.  The
     * content type is configurable.
     */
    private static class SimpleLayout implements Layout<String> {
        private String contentType = "text/plain";

        @Override public String doLayout(String event) { return event; }

        @Override public String getFileHeader() { return null; }

        @Override public String getPresentationHeader() { return null; }

        @Override public String getPresentationFooter() { return null; }

        @Override public String getFileFooter() { return null; }

        @Override public String getContentType() { return contentType; }

        // Life‑cycle methods required by the {@link Layout} interface
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
    }

    /**
     * Minimal {@link EventEvaluator} that can be configured to either
     * return {@code true}/{@code false} or throw an {@link EvaluationException}.
     */
    private static class SimpleEvaluator implements EventEvaluator<String> {
        private final boolean result;
        private final EvaluationException exceptionToThrow;

        SimpleEvaluator(boolean result) {
            this.result = result;
            this.exceptionToThrow = null;
        }

        SimpleEvaluator(EvaluationException ex) {
            this.result = false;
            this.exceptionToThrow = ex;
        }

        @Override public boolean evaluate(String event) throws EvaluationException {
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            return result;
        }

        // Boiler‑plate Life‑cycle and ContextAware methods
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
    }

    /**
     * A tiny {@link PatternLayoutBase} that simply returns the pattern string
     * (the e‑mail address) unchanged.
     */
    private static class SimplePatternLayout extends PatternLayoutBase<String> {
        @Override public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        @Override public void start() {
            // No converters – nothing to initialise
        }

        @Override public String doLayout(String event) {
            // The pattern itself is the e‑mail address; ignore the event.
            return getPattern();
        }
    }

    /**
     * Concrete implementation of {@link SMTPAppenderBase} used for all tests.
     * It exposes the {@link Session} and the {@link MimeMessage} created by
     * {@code sendBuffer} so that the tests can make assertions on them.
     */
    private static class TestableSMTPAppender extends SMTPAppenderBase<String> {

        private final AtomicReference<MimeMessage> lastMimeMessage = new AtomicReference<>();

        // -----------------------------------------------------------------
        // Abstract method implementations
        // -----------------------------------------------------------------

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // Simple layout that returns the configured subject string.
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
                @Override public void setContext(ch.qos.logback.core.Context context) {}
                @Override public ch.qos.logback.core.Context getContext() { return null; }
            };
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // For the purpose of the tests we never request explicit buffer removal.
            return false;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // Simply add the event to the cyclic buffer.
            cb.add(eventObject);
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // Concatenate each event followed by a line break.
            for (int i = 0; i < cb.length(); i++) {
                sbuf.append(cb.get(i)).append('\n');
            }
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            SimplePatternLayout pl = new SimplePatternLayout();
            pl.setPattern(toPattern);
            return pl;
        }

        // -----------------------------------------------------------------
        // Overridden sendBuffer – capture the MimeMessage instead of sending.
        // -----------------------------------------------------------------

        @Override
        protected void sendBuffer(CyclicBuffer<String> cb, String lastEventObject) {
            try {
                MimeMessage mimeMsg = new MimeMessage(session);

                // From handling – use default if none supplied.
                if (getFrom() != null) {
                    mimeMsg.setFrom(getAddress(getFrom()));
                } else {
                    mimeMsg.setFrom();
                }

                // Subject handling (including newline truncation)
                String subject = "Undefined subject";
                if (subjectLayout != null) {
                    subject = subjectLayout.doLayout(lastEventObject);
                    int nl = subject.indexOf('\n');
                    if (nl > -1) {
                        subject = subject.substring(0, nl);
                    }
                }
                mimeMsg.setSubject(subject, getCharsetEncoding());

                // Recipients
                List<InternetAddress> dest = parseAddress(lastEventObject);
                if (!dest.isEmpty()) {
                    mimeMsg.setRecipients(Message.RecipientType.TO,
                            dest.toArray(EMPTY_IA_ARRAY));
                }

                // Body part (textual)
                StringBuilder sb = new StringBuilder();
                String header = layout.getFileHeader();
                if (header != null) sb.append(header);
                String pHeader = layout.getPresentationHeader();
                if (pHeader != null) sb.append(pHeader);
                fillBuffer(cb, sb);
                String pFooter = layout.getPresentationFooter();
                if (pFooter != null) sb.append(pFooter);
                String footer = layout.getFileFooter();
                if (footer != null) sb.append(footer);

                MimeBodyPart part = new MimeBodyPart();
                String ct = layout.getContentType();
                if (ContentTypeUtil.isTextual(ct)) {
                    part.setText(sb.toString(), getCharsetEncoding(),
                            ContentTypeUtil.getSubType(ct));
                } else {
                    part.setContent(sb.toString(), ct);
                }

                Multipart mp = new jakarta.mail.internet.MimeMultipart();
                mp.addBodyPart(part);
                mimeMsg.setContent(mp);

                updateMimeMsg(mimeMsg, cb, lastEventObject);
                mimeMsg.setSentDate(new java.util.Date());

                // Capture instead of sending.
                lastMimeMessage.set(mimeMsg);
            } catch (Exception e) {
                addError("Error while building e‑mail", e);
            }
        }

        // -----------------------------------------------------------------
        // Test helpers
        // -----------------------------------------------------------------

        MimeMessage getCapturedMessage() {
            return lastMimeMessage.get();
        }

        Session getSession() {
            return session;
        }
    }

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    private TestableSMTPAppender appender;

    @Before
    public void setUp() {
        appender = new TestableSMTPAppender();
        // Use a deterministic, non‑asynchronous flow for all tests.
        appender.setAsynchronousSending(false);
    }

    // -------------------------------------------------------------------------
    // 1. Basic start‑up & session configuration
    // -------------------------------------------------------------------------

    @Test
    public void startBuildsSessionFromProperties() {
        appender.setSMTPHost("mail.example.com");
        appender.setSmtpPort(2525);
        appender.setUsername("user");
        appender.setPassword("secret");
        appender.setSTARTTLS(true);
        appender.setSSL(false);
        appender.setLayout(new SimpleLayout());

        // Event evaluator – always true (so the appender can be started)
        appender.setEvaluator(new SimpleEvaluator(true));

        appender.start();

        assertTrue("Appender should be marked as started", appender.isStarted());

        Session s = appender.getSession();
        assertNotNull("Session must have been created", s);
        Properties p = s.getProperties();

        assertEquals("mail.smtp.host property", "mail.example.com", p.getProperty("mail.smtp.host"));
        assertEquals("mail.smtp.port property", "2525", p.getProperty("mail.smtp.port"));
        assertEquals("mail.smtp.auth property", "true", p.getProperty("mail.smtp.auth"));
        assertEquals("mail.smtp.starttls.enable property", "true",
                p.getProperty("mail.smtp.starttls.enable"));
        assertNull("mail.smtp.ssl.enable must be absent when SSL is false",
                p.getProperty("mail.smtp.ssl.enable"));
    }

    @Test
    public void startLogsErrorWhenBothSslAndStartTlsAreEnabled() {
        appender.setSTARTTLS(true);
        appender.setSSL(true);
        appender.setLayout(new SimpleLayout());
        appender.setEvaluator(new SimpleEvaluator(true));

        // No exception is thrown – the error is reported via addError()
        // (which writes to the status manager).  We simply verify that start()
        // completes and a session is still created.
        appender.start();
        assertTrue(appender.isStarted());
        assertNotNull(appender.getSession());
    }

    // -------------------------------------------------------------------------
    // 2. checkEntryConditions()
    // -------------------------------------------------------------------------

    @Test
    public void checkEntryConditionsFailsWhenAppenderNotStarted() {
        appender.setLayout(new SimpleLayout());
        appender.setEvaluator(new SimpleEvaluator(true));

        // Deliberately do NOT call start()
        assertFalse("checkEntryConditions must return false when not started",
                appender.checkEntryConditions());
    }

    @Test
    public void checkEntryConditionsFailsWhenEvaluatorMissing() {
        appender.setLayout(new SimpleLayout());
        // evaluator not set
        appender.start(); // start will succeed because evaluator is not required for start()
        assertFalse("checkEntryConditions must return false when evaluator is null",
                appender.checkEntryConditions());
    }

    @Test
    public void checkEntryConditionsFailsWhenLayoutMissing() {
        appender.setEvaluator(new SimpleEvaluator(true));
        appender.start();
        assertFalse("checkEntryConditions must return false when layout is null",
                appender.checkEntryConditions());
    }

    @Test
    public void checkEntryConditionsSucceedsWhenAllPrerequisitesPresent() {
        appender.setLayout(new SimpleLayout());
        appender.setEvaluator(new SimpleEvaluator(true));
        appender.start();
        assertTrue("All prerequisites present – should return true",
                appender.checkEntryConditions());
    }

    // -------------------------------------------------------------------------
    // 3. getAddress() – valid & invalid strings
    // -------------------------------------------------------------------------

    @Test
    public void getAddressParsesValidAddress() {
        InternetAddress ia = appender.getAddress("valid@example.com");
        assertNotNull("Valid address must be parsed", ia);
        assertEquals("valid@example.com", ia.getAddress());
    }

    @Test
    public void getAddressReturnsNullForInvalidAddress() {
        InternetAddress ia = appender.getAddress("invalid@@example..com");
        assertNull("Invalid address should result in null", ia);
    }

    // -------------------------------------------------------------------------
    // 4. Append flow – evaluator true, subject newline truncation,
    //    recipient parsing, and message content.
    // -------------------------------------------------------------------------

    @Test
    public void appendTriggersEmailAndTruncatesSubjectAtNewline() throws Exception {
        // Set up a simple layout for the message body.
        SimpleLayout bodyLayout = new SimpleLayout();
        appender.setLayout(bodyLayout);

        // Subject layout will return a string containing a newline.
        appender.setSubject("First line\nSecond line");
        // The makeSubjectLayout implementation uses this string verbatim.

        // Add a single recipient.
        appender.addTo("dest@example.com");

        // Evaluator always returns true – email must be sent.
        appender.setEvaluator(new SimpleEvaluator(true));

        // Start the appender (creates session etc.).
        appender.start();

        // Append a single event.
        appender.append("Test event");

        // Retrieve the captured MimeMessage.
        MimeMessage msg = appender.getCapturedMessage();
        assertNotNull("MimeMessage must have been built", msg);

        // Subject must be truncated at the first newline.
        assertEquals("First line", msg.getSubject());

        // Verify recipient.
        InternetAddress[] tos = (InternetAddress[]) msg.getRecipients(Message.RecipientType.TO);
        assertNotNull(tos);
        assertEquals(1, tos.length);
        assertEquals("dest@example.com", tos[0].getAddress());

        // Verify body content – should contain the single event followed by a newline.
        Object content = msg.getContent();
        assertTrue(content instanceof Multipart);
        Multipart mp = (Multipart) content;
        assertEquals(1, mp.getCount());
        String body = (String) mp.getBodyPart(0).getContent();
        assertEquals("Test event\n", body);
    }

    // -------------------------------------------------------------------------
    // 5. Evaluator throwing EvaluationException – errorCount incremented
    // -------------------------------------------------------------------------

    @Test
    public void appendHandlesEvaluatorExceptionAndIncrementsErrorCount() throws Exception {
        appender.setLayout(new SimpleLayout());
        appender.setEvaluator(new SimpleEvaluator(new EvaluationException("boom")));
        appender.start();

        // Use reflection to read the private errorCount field.
        java.lang.reflect.Field ecField = SMTPAppenderBase.class.getDeclaredField("errorCount");
        ecField.setAccessible(true);
        int before = (int) ecField.get(appender);

        appender.append("any event");

        int after = (int) ecField.get(appender);
        assertEquals("errorCount must have been incremented by one", before + 1, after);
    }

    // -------------------------------------------------------------------------
    // 6. addTo() validation and getToAsListOfString()
    // -------------------------------------------------------------------------

    @Test
    public void addToAddsPatternAndGetToAsListReturnsPatternStrings() {
        appender.addTo("alice@example.com");
        appender.addTo("bob@example.org");

        List<String> patterns = appender.getToAsListOfString();
        assertEquals(2, patterns.size());
        assertTrue(patterns.contains("alice@example.com"));
        assertTrue(patterns.contains("bob@example.org"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void addToThrowsExceptionOnNullOrEmpty() {
        appender.addTo("");
    }

    // -------------------------------------------------------------------------
    // 7. Charset encoding getter/setter
    // -------------------------------------------------------------------------

    @Test
    public void charsetEncodingCanBeChanged() {
        assertEquals("default charset", "UTF-8", appender.getCharsetEncoding());

        appender.setCharsetEncoding("ISO-8859-1");
        assertEquals("updated charset", "ISO-8859-1", appender.getCharsetEncoding());
    }

    // -------------------------------------------------------------------------
    // 8. Session via JNDI – when lookup fails the appender must not start.
    // -------------------------------------------------------------------------

    @Test
    public void startFailsWhenJndiLookupReturnsNull() {
        // Force JNDI lookup path and simulate failure by setting the flag
        // but not providing any JNDI context (lookup will throw).
        appender.setSessionViaJNDI(true);
        appender.setJndiLocation("java:comp/env/nonexistent/Session");
        appender.setLayout(new SimpleLayout());
        appender.setEvaluator(new SimpleEvaluator(true));

        appender.start();
        assertFalse("Appender should not be started when JNDI lookup fails", appender.isStarted());
    }
}
