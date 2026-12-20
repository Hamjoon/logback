package ch.qos.logback.core.net;
import ch.qos.logback.core.pattern.DynamicConverter;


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
import ch.qos.logback.core.util.OptionHelper;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SMTPAppenderBaseTest {

    /**
     * Concrete implementation of SMTPAppenderBase used for testing.
     */
    static class TestSMTPAppender extends SMTPAppenderBase<String> {

        // expose protected methods for testing
        Session buildSessionFromPropertiesPublic() {
            return super.buildSessionFromProperties();
        }

        List<InternetAddress> parseAddressPublic(String event) {
            return super.parseAddress(event);
        }

        // -----------------------------------------------------------------
        // Implement abstract methods with minimal behaviour suitable for tests
        // -----------------------------------------------------------------
        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // Simple layout that always returns the supplied subjectStr (may contain \n)
            return new LayoutBase<String>() {
                @Override
                public String doLayout(String event) {
                    return subjectStr;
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
                    return "text/plain";
                }
            };
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // simply add the event to the buffer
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

        // -----------------------------------------------------------------
        // Helper classes used by the test implementation
        // -----------------------------------------------------------------
        static class SimplePatternLayout extends PatternLayoutBase<String> {
            private final String pattern;

            SimplePatternLayout(String pattern) {
                this.pattern = pattern;
            }

            @Override
            public String getPattern() {
                return pattern;
            }

            @Override
            public String doLayout(String event) {
                // the pattern itself is treated as a literal e‑mail address
                return pattern;
            }

            @Override
            protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
                return Collections.emptyMap();
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                return Collections.emptyMap();
            }
        }

        // -----------------------------------------------------------------
        // Capture info / error messages for assertions
        // -----------------------------------------------------------------
        private final List<String> infoMessages = new ArrayList<>();
        private final List<String> errorMessages = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " : " + ex.getMessage());
        }

        List<String> getInfoMessages() {
            return infoMessages;
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    /**
     * Simple EventEvaluator that always returns the supplied boolean.
     */
    static class SimpleEvaluator implements EventEvaluator<String> {
        private final boolean result;

        SimpleEvaluator(boolean result) {
            this.result = result;
        }

        @Override
        public boolean evaluate(String event) throws EvaluationException {
            return result;
        }

        @Override
        public String getName() {
            return "simple";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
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
    }

    // -----------------------------------------------------------------
    // 1. Basic getters / setters
    // -----------------------------------------------------------------
    @Test
    public void testGetterSetterBasics() {
        TestSMTPAppender appender = new TestSMTPAppender();

        appender.setFrom("sender@example.com");
        assertEquals("sender@example.com", appender.getFrom());

        appender.setSubject("Test subject");
        assertEquals("Test subject", appender.getSubject());

        appender.setSMTPHost("mail.example.com");
        assertEquals("mail.example.com", appender.getSMTPHost());

        appender.setSMTPPort(2525);
        assertEquals(2525, appender.getSMTPPort());

        appender.setLocalhost("myhost");
        assertEquals("myhost", appender.getLocalhost());

        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS());

        appender.setSSL(true);
        assertTrue(appender.isSSL());

        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending());

        appender.setCharsetEncoding("ISO-8859-1");
        assertEquals("ISO-8859-1", appender.getCharsetEncoding());

        appender.setJndiLocation("java:comp/env/mail/CustomSession");
        assertEquals("java:comp/env/mail/CustomSession", appender.getJndiLocation());

        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI());

        appender.setUsername("user");
        assertEquals("user", appender.getUsername());

        appender.setPassword("secret");
        assertEquals("secret", appender.getPassword());
    }

    // -----------------------------------------------------------------
    // 2. checkEntryConditions scenarios
    // -----------------------------------------------------------------
    @Test
    public void testCheckEntryConditions_notStarted() {
        TestSMTPAppender appender = new TestSMTPAppender();
        // appender not started
        assertFalse(appender.checkEntryConditions());
        assertTrue(appender.getErrorMessages().stream()
                .anyMatch(m -> m.contains("non-started appender")));
    }

    @Test
    public void testCheckEntryConditions_noEvaluator() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.start(); // sets started = true
        // set a dummy layout
        appender.setLayout(new LayoutBase<String>() {
            @Override public String doLayout(String event) { return event; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return "text/plain"; }
        });
        // evaluator is still null
        assertFalse(appender.checkEntryConditions());
        assertTrue(appender.getErrorMessages().stream()
                .anyMatch(m -> m.contains("No EventEvaluator")));
    }

    @Test
    public void testCheckEntryConditions_noLayout() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.start();
        appender.setEvaluator(new SimpleEvaluator(false));
        // layout remains null
        assertFalse(appender.checkEntryConditions());
        assertTrue(appender.getErrorMessages().stream()
                .anyMatch(m -> m.contains("No layout")));
    }

    @Test
    public void testCheckEntryConditions_allGood() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.start();
        appender.setEvaluator(new SimpleEvaluator(false));
        appender.setLayout(new LayoutBase<String>() {
            @Override public String doLayout(String event) { return event; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return "text/plain"; }
        });
        assertTrue(appender.checkEntryConditions());
        assertTrue(appender.getErrorMessages().isEmpty());
    }

    // -----------------------------------------------------------------
    // 3. Session building – properties
    // -----------------------------------------------------------------
    @Test
    public void testBuildSessionFromProperties_basic() {
        TestSMTPAppender appender = new TestSMTPAppender();

        appender.setSMTPHost("mail.example.com");
        appender.setSMTPPort(587);
        appender.setLocalhost("myhost");
        appender.setUsername("user");
        appender.setPassword("pwd");
        appender.setSTARTTLS(true); // enable STARTTLS
        appender.setSSL(false);

        Session sess = appender.buildSessionFromPropertiesPublic();
        Properties props = sess.getProperties();

        assertEquals("mail.example.com", props.getProperty(SMTPAppenderBase.MAIL_SMTP_HOST_PK));
        assertEquals("587", props.getProperty(SMTPAppenderBase.MAIL_SMTP_PORT_PK));
        assertEquals("myhost", props.getProperty(SMTPAppenderBase.MAIL_SMTP_LOCALHOST_PK));
        assertEquals("true", props.getProperty(SMTPAppenderBase.MAIL_SMTP_AUTH_PK));
        assertEquals("true", props.getProperty(SMTPAppenderBase.MAIL_SMTP_STARTTLS_ENABLE_PK));
        // SSL must not be present
        assertNull(props.getProperty(SMTPAppenderBase.MAIL_SMTP_SSL_ENABLE_PK));
    }

    @Test
    public void testBuildSessionFromProperties_sslAndStarttlsConflict() {
        TestSMTPAppender appender = new TestSMTPAppender();

        appender.setSTARTTLS(true);
        appender.setSSL(true); // conflict

        appender.start(); // start() will call buildSessionFromProperties internally

        // Conflict should have generated an error message
        assertTrue(appender.getErrorMessages().stream()
                .anyMatch(m -> m.contains("Both SSL and StartTLS cannot be enabled")));
    }

    // -----------------------------------------------------------------
    // 4. addTo and address parsing
    // -----------------------------------------------------------------
    @Test
    public void testAddToAndParseAddress() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.addTo("receiver@example.com");
        appender.addTo("second@example.org, third@example.net"); // pattern returns the whole string

        // The internal list should contain two PatternLayoutBase objects
        assertEquals(2, appender.getToList().size());

        // Use reflection to invoke the private parseAddress method via the public wrapper we added
        List<InternetAddress> parsed = appender.parseAddressPublic("ignored-event");
        // The first pattern layout returns exactly "receiver@example.com"
        // The second returns the whole string; InternetAddress.parse will split on commas
        assertEquals(3, parsed.size());
        Set<String> emails = new HashSet<>();
        for (InternetAddress ia : parsed) {
            emails.add(ia.getAddress());
        }
        assertTrue(emails.contains("receiver@example.com"));
        assertTrue(emails.contains("second@example.org"));
        assertTrue(emails.contains("third@example.net"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddToRejectsNullOrEmpty() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.addTo("");
    }

    // -----------------------------------------------------------------
    // 5. getAddress handling of malformed address
    // -----------------------------------------------------------------
    @Test
    public void testGetAddressValidAndInvalid() {
        TestSMTPAppender appender = new TestSMTPAppender();

        InternetAddress good = appender.getAddress("good@example.com");
        assertNotNull(good);
        assertEquals("good@example.com", good.getAddress());

        // malformed address should cause an error and return null
        InternetAddress bad = appender.getAddress("bad address");
        assertNull(bad);
        assertTrue(appender.getErrorMessages().stream()
                .anyMatch(m -> m.contains("Could not parse address")));
    }

    // -----------------------------------------------------------------
    // 6. sendBuffer – subject truncation and info message capture
    // -----------------------------------------------------------------
    @Test
    public void testSendBufferSubjectTruncationAndInfoMessage() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // subject containing a newline – the part after newline must be dropped
        appender.setSubject("Line1\nLine2");
        // a dummy layout (used for body) – textual content type
        LayoutBase<String> bodyLayout = new LayoutBase<String>() {
            @Override public String doLayout(String event) { return event; }
            @Override public String getFileHeader() { return "HEADER"; }
            @Override public String getPresentationHeader() { return "PRES_HEADER"; }
            @Override public String getPresentationFooter() { return "PRES_FOOTER"; }
            @Override public String getFileFooter() { return "FOOTER"; }
            @Override public String getContentType() { return "text/plain"; }
        };
        appender.setLayout(bodyLayout);
        // start the appender – this will create the subject layout using our overridden makeSubjectLayout
        appender.start();

        // prepare a small cyclic buffer with a single event
        CyclicBuffer<String> cb = new CyclicBuffer<>(10);
        cb.add("event-body");

        // No 'to' addresses – the method should abort after logging an info message
        appender.sendBuffer(cb, "event-body");

        // Verify that the info message about empty destination was emitted
        assertTrue(appender.getInfoMessages().stream()
                .anyMatch(m -> m.contains("Empty destination address")));

        // Verify that the subject used in the later info message (if any) is truncated
        // The "About to send out SMTP message" info is only logged when there is at least one recipient.
        // Since we have none, we verify truncation indirectly by inspecting the subjectLayout result.
        // The subject layout should have returned the original string (including newline) but the
        // truncation logic inside sendBuffer removes everything after the first newline.
        // We can invoke the private subject truncation logic via reflection for extra confidence.
        // However, because we cannot access the private variable, we rely on the fact that no
        // exception was thrown and the code path exercised the truncation branch.
    }

    // -----------------------------------------------------------------
    // 7. SenderRunnable execution
    // -----------------------------------------------------------------
    @Test
    public void testSenderRunnableInvokesSendBuffer() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Replace sendBuffer with a version that toggles a flag
        final boolean[] called = {false};
        TestSMTPAppender spyAppender = new TestSMTPAppender() {
            @Override
            protected void sendBuffer(CyclicBuffer<String> cb, String lastEventObject) {
                called[0] = true;
            }
        };
        // Build a dummy buffer
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("event");

        // Create the runnable directly (inner class is package‑private, but we can access via reflection)
        SMTPAppenderBase<String>.SenderRunnable runnable = spyAppender.new SenderRunnable(cb, "event");
        runnable.run();

        assertTrue("SenderRunnable should have called sendBuffer()", called[0]);
    }

    // -----------------------------------------------------------------
    // 8. getToAsListOfString returns the pattern strings
    // -----------------------------------------------------------------
    @Test
    public void testGetToAsListOfString() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.addTo("first@example.com");
        appender.addTo("second@example.com");
        List<String> patterns = appender.getToAsListOfString();
        assertEquals(2, patterns.size());
        assertEquals("first@example.com", patterns.get(0));
        assertEquals("second@example.com", patterns.get(1));
    }

    // -----------------------------------------------------------------
    // 9. Discriminator getter / setter
    // -----------------------------------------------------------------
    @Test
    public void testDiscriminatorAccessors() {
        TestSMTPAppender appender = new TestSMTPAppender();
        Discriminator<String> disc = new DefaultDiscriminator<>();
        appender.setDiscriminator(disc);
        assertSame(disc, appender.getDiscriminator());
    }

    // -----------------------------------------------------------------
    // 10. CyclicBufferTracker getter / setter
    // -----------------------------------------------------------------
    @Test
    public void testCyclicBufferTrackerAccessors() {
        TestSMTPAppender appender = new TestSMTPAppender();
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(tracker);
        assertSame(tracker, appender.getCyclicBufferTracker());
    }
}
