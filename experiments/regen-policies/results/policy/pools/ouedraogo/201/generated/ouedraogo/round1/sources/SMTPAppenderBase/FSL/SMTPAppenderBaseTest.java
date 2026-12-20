package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.util.ContentTypeUtil;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.AddressException;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SMTPAppenderBaseTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that works with
     * {@code String} events.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // simple layout that returns the subject string unchanged
            return new LayoutBase<String>() {
                @Override
                public String doLayout(String event) {
                    return subjectStr != null ? subjectStr : "static-subject";
                }

                @Override
                public String getContentType() {
                    return "text/plain";
                }
            };
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // never end of life for the purpose of the tests
            return false;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // simply add the event to the buffer
            cb.add(eventObject);
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // concatenate all events separated by a newline
            for (int i = 0; i < cb.length(); i++) {
                sbuf.append(cb.get(i)).append('\n');
            }
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // Very small concrete PatternLayoutBase implementation that just returns the pattern as‑is
            return new PatternLayoutBase<String>() {
                @Override
                protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
                    return Collections.emptyMap();
                }

                @Override
                public Map<String, String> getDefaultConverterMap() {
                    return Collections.emptyMap();
                }

                @Override
                public String doLayout(String event) {
                    // ignore the event – the pattern itself is the e‑mail address
                    return getPattern();
                }
            };
        }

        @Override
        protected void updateMimeMsg(MimeMessage mimeMsg, CyclicBuffer<String> cb, String lastEventObject) {
            // No additional headers needed for the tests
        }
    }

    private TestSMTPAppender appender;
    private ContextBase context;

    @Before
    public void setUp() {
        context = new ContextBase();
        appender = new TestSMTPAppender();
        appender.setContext(context);
    }

    // -------------------------------------------------------------------------
    // Basic getters / setters
    // -------------------------------------------------------------------------

    @Test
    public void testFromAndSubjectSettersAndGetters() {
        appender.setFrom("sender@example.com");
        appender.setSubject("Test subject");
        assertEquals("sender@example.com", appender.getFrom());
        assertEquals("Test subject", appender.getSubject());
    }

    @Test
    public void testSmtpHostPortAliases() {
        appender.setSMTPHost("mail.example.com");
        assertEquals("mail.example.com", appender.getSmtpHost());
        assertEquals("mail.example.com", appender.getSMTPHost());

        appender.setSMTPPort(587);
        assertEquals(587, appender.getSmtpPort());
        assertEquals(587, appender.getSMTPPort());
    }

    @Test
    public void testLocalhostAndJndiProperties() {
        appender.setLocalhost("myhost");
        assertEquals("myhost", appender.getLocalhost());

        appender.setJndiLocation("java:comp/env/mail/TestSession");
        assertEquals("java:comp/env/mail/TestSession", appender.getJndiLocation());

        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI());
    }

    @Test
    public void testSslAndStarttlsFlags() {
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS());
        appender.setSTARTTLS(false);
        assertFalse(appender.isSTARTTLS());

        appender.setSSL(true);
        assertTrue(appender.isSSL());
        appender.setSSL(false);
        assertFalse(appender.isSSL());
    }

    @Test
    public void testCharsetEncoding() {
        // default
        assertEquals("UTF-8", appender.getCharsetEncoding());
        appender.setCharsetEncoding("ISO-8859-1");
        assertEquals("ISO-8859-1", appender.getCharsetEncoding());
    }

    // -------------------------------------------------------------------------
    // addTo / getToList / getToAsListOfString
    // -------------------------------------------------------------------------

    @Test
    public void testAddToAndRetrievePatterns() {
        appender.addTo("receiver1@example.com");
        appender.addTo(" receiver2@example.com  "); // spaces are trimmed

        List<PatternLayoutBase<String>> toList = appender.getToList();
        assertEquals(2, toList.size());

        List<String> asString = appender.getToAsListOfString();
        assertEquals(Arrays.asList("receiver1@example.com", "receiver2@example.com"), asString);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddToRejectsNull() {
        appender.addTo(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddToRejectsEmptyString() {
        appender.addTo("   ");
    }

    // -------------------------------------------------------------------------
    // getAddress – valid and invalid address handling
    // -------------------------------------------------------------------------

    @Test
    public void testGetAddressValid() {
        InternetAddress addr = appender.getAddress("valid@example.com");
        assertNotNull(addr);
        assertEquals("valid@example.com", addr.getAddress());
    }

    @Test
    public void testGetAddressInvalid() {
        InternetAddress addr = appender.getAddress("invalid@@example.com");
        assertNull(addr);
        // an error status should have been recorded
        List<Status> errors = context.getStatusManager().getCopyOfStatusList();
        assertTrue(errors.stream().anyMatch(s -> s.getMessage().contains("Could not parse address")));
    }

    // -------------------------------------------------------------------------
    // checkEntryConditions – various failure modes
    // -------------------------------------------------------------------------

    @Test
    public void testCheckEntryConditionsAllSatisfied() {
        // prepare required components
        appender.setLayout(new SimpleStringLayout());
        appender.setEvaluator(new AlwaysTrueEvaluator());
        appender.start(); // start() will set started = true

        assertTrue(appender.checkEntryConditions());
    }

    @Test
    public void testCheckEntryConditionsNotStarted() {
        appender.setLayout(new SimpleStringLayout());
        appender.setEvaluator(new AlwaysTrueEvaluator());

        // deliberately do NOT start
        assertFalse(appender.checkEntryConditions());

        List<Status> msgs = context.getStatusManager().getCopyOfStatusList();
        assertTrue(msgs.stream().anyMatch(s -> s.getMessage().contains("non-started appender")));
    }

    @Test
    public void testCheckEntryConditionsMissingEvaluator() {
        appender.setLayout(new SimpleStringLayout());
        appender.start();
        assertFalse(appender.checkEntryConditions());

        List<Status> msgs = context.getStatusManager().getCopyOfStatusList();
        assertTrue(msgs.stream().anyMatch(s -> s.getMessage().contains("No EventEvaluator")));
    }

    @Test
    public void testCheckEntryConditionsMissingLayout() {
        appender.setEvaluator(new AlwaysTrueEvaluator());
        appender.start();
        assertFalse(appender.checkEntryConditions());

        List<Status> msgs = context.getStatusManager().getCopyOfStatusList();
        assertTrue(msgs.stream().anyMatch(s -> s.getMessage().contains("No layout set")));
    }

    // -------------------------------------------------------------------------
    // start() – session creation and error handling for SSL/StartTLS conflict
    // -------------------------------------------------------------------------

    @Test
    public void testStartCreatesSessionAndSubjectLayout() {
        appender.setSMTPHost("mail.example.com");
        appender.setSMTPPort(2525);
        appender.setLayout(new SimpleStringLayout());
        appender.setEvaluator(new AlwaysTrueEvaluator());
        appender.setSubject("MySubject");

        appender.start();

        assertTrue(appender.isStarted());
        assertNotNull(appender.session);
        assertEquals("mail.example.com", appender.session.getProperty(SMTPAppenderBase.MAIL_SMTP_HOST_PK));
        assertEquals("2525", appender.session.getProperty(SMTPAppenderBase.MAIL_SMTP_PORT_PK));

        // subject layout must be non‑null after start()
        assertNotNull(appender.subjectLayout);
        assertEquals("MySubject", appender.subjectLayout.doLayout("any"));
    }

    @Test
    public void testStartLogsErrorWhenSslAndStarttlsBothEnabled() {
        appender.setSTARTTLS(true);
        appender.setSSL(true);
        appender.setLayout(new SimpleStringLayout());
        appender.setEvaluator(new AlwaysTrueEvaluator());

        appender.start();

        List<Status> msgs = context.getStatusManager().getCopyOfStatusList();
        assertTrue(msgs.stream().anyMatch(s -> s.getMessage().contains("Both SSL and StartTLS cannot be enabled")));
    }

    // -------------------------------------------------------------------------
    // Miscellaneous getters / setters for tracker and discriminator
    // -------------------------------------------------------------------------

    @Test
    public void testCyclicBufferTrackerGetterAndSetter() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        appender.setCyclicBufferTracker(tracker);
        assertSame(tracker, appender.getCyclicBufferTracker());
    }

    @Test
    public void testDiscriminatorGetterAndSetter() {
        Discriminator<String> disc = new DefaultDiscriminator<>();
        appender.setDiscriminator(disc);
        assertSame(disc, appender.getDiscriminator());
    }

    // -------------------------------------------------------------------------
    // Helper concrete classes used in the tests
    // -------------------------------------------------------------------------

    /**
     * Very small {@link Layout} implementation that returns the event string unchanged.
     */
    private static class SimpleStringLayout extends LayoutBase<String> {
        @Override
        public String doLayout(String event) {
            return event;
        }

        @Override
        public String getContentType() {
            return "text/plain";
        }
    }

    /**
     * EventEvaluator that always returns {@code true}.
     */
    private static class AlwaysTrueEvaluator implements EventEvaluator<String> {
        @Override
        public boolean evaluate(String event) throws EvaluationException {
            return true;
        }

        @Override
        public String getName() {
            return "alwaysTrue";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }
    }
}
