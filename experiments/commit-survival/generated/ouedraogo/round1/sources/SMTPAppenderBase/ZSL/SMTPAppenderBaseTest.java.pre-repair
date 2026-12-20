package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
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

/**
 * Unit tests for {@link SMTPAppenderBase}.
 *
 * The tests use a concrete subclass {@link TestSMTPAppender} that implements the
 * abstract methods with minimal behaviour.  The {@code sendBuffer} method is
 * overridden to capture the generated {@link MimeMessage} instead of actually
 * sending it via {@link Transport#send(Message)}.
 */
public class SMTPAppenderBaseTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} for testing.
     */
    static class TestSMTPAppender extends SMTPAppenderBase<String> {

        private MimeMessage capturedMessage;

        /** expose captured message for assertions */
        MimeMessage getCapturedMessage() {
            return capturedMessage;
        }

        /** expose protected {@code getAddress} for testing */
        public InternetAddress getAddressPublic(String address) {
            return getAddress(address);
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // Simple layout that always returns the supplied subject string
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
            // For the purpose of these tests we never end‑of‑life the buffer
            return false;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // simply add the event to the cyclic buffer
            cb.add(eventObject);
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // concatenate all events separated by line‑feeds
            for (int i = 0; i < cb.length(); i++) {
                sbuf.append(cb.get(i));
                if (i < cb.length() - 1) {
                    sbuf.append('\n');
                }
            }
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // Very small PatternLayout that returns the pattern unchanged.
            return new PatternLayoutBase<String>() {
                private final String pattern = toPattern;
                @Override public Map<String, String> getDefaultConverterMap() {
                    return Collections.emptyMap();
                }
                @Override public String doLayout(String event) {
                    return pattern; // pattern is a static e‑mail address for tests
                }
                @Override public String getContentType() { return "text/plain"; }
            };
        }

        /**
         * Override {@code sendBuffer} so that it builds the {@link MimeMessage}
         * but does **not** invoke {@link Transport#send(Message)}.
         */
        @Override
        protected void sendBuffer(CyclicBuffer<String> cb, String lastEventObject) {
            try {
                MimeBodyPart part = new MimeBodyPart();

                StringBuilder sb = new StringBuilder();

                String header = layout.getFileHeader();
                if (header != null) sb.append(header);
                String presHeader = layout.getPresentationHeader();
                if (presHeader != null) sb.append(presHeader);
                fillBuffer(cb, sb);
                String presFooter = layout.getPresentationFooter();
                if (presFooter != null) sb.append(presFooter);
                String footer = layout.getFileFooter();
                if (footer != null) sb.append(footer);

                String subject = "Undefined subject";
                if (subjectLayout != null) {
                    subject = subjectLayout.doLayout(lastEventObject);
                    int nl = subject.indexOf('\n');
                    if (nl > -1) {
                        subject = subject.substring(0, nl);
                    }
                }

                MimeMessage mimeMsg = new MimeMessage(session);
                if (from != null) {
                    mimeMsg.setFrom(getAddress(from));
                } else {
                    mimeMsg.setFrom();
                }
                mimeMsg.setSubject(subject, charsetEncoding);

                List<InternetAddress> dest = parseAddress(lastEventObject);
                if (dest.isEmpty()) {
                    addInfo("Empty destination address. Aborting email transmission");
                    return;
                }
                InternetAddress[] toArray = dest.toArray(EMPTY_IA_ARRAY);
                mimeMsg.setRecipients(Message.RecipientType.TO, toArray);

                String ct = layout.getContentType();
                if (ContentTypeUtil.isTextual(ct)) {
                    part.setText(sb.toString(), charsetEncoding, ContentTypeUtil.getSubType(ct));
                } else {
                    part.setContent(sb.toString(), ct);
                }

                Multipart mp = new MimeMultipart();
                mp.addBodyPart(part);
                mimeMsg.setContent(mp);

                updateMimeMsg(mimeMsg, cb, lastEventObject);
                mimeMsg.setSentDate(new Date());

                // Store the message for later assertions instead of sending it.
                capturedMessage = mimeMsg;
            } catch (Exception e) {
                addError("Error while building test MimeMessage", e);
            }
        }
    }

    /** Simple {@link EventEvaluator} that can be programmed to return a fixed boolean. */
    static class FixedEventEvaluator implements EventEvaluator<String> {
        private final boolean result;
        FixedEventEvaluator(boolean result) { this.result = result; }
        @Override public boolean evaluate(String event) throws EvaluationException { return result; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public String getName() { return "fixed"; }
        @Override public void setName(String name) {}
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Simple {@link Layout} implementation used for the body of the e‑mail. */
    static class SimpleStringLayout implements Layout<String> {
        private final String contentType;
        SimpleStringLayout(String contentType) { this.contentType = contentType; }
        @Override public String doLayout(String event) { return event; }
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return contentType; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    @Test
    public void testStartInitialisesSessionAndSubjectLayout() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setSMTPHost("localhost");
        appender.setLayout(new SimpleStringLayout("text/plain"));
        appender.setEvaluator(new FixedEventEvaluator(false)); // evaluator not used here
        appender.start();

        assertTrue("Appender should be started", appender.isStarted());
        assertNotNull("Session must not be null after start()", appender.session);
        assertNotNull("Subject layout must be created", appender.subjectLayout);
    }

    @Test
    public void testCheckEntryConditionsVariousScenarios() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setSMTPHost("localhost");
        appender.setLayout(new SimpleStringLayout("text/plain"));
        appender.setEvaluator(new FixedEventEvaluator(false));
        appender.start();

        // all required components are present -> true
        assertTrue(appender.checkEntryConditions());

        // --- missing evaluator -------------------------------------------------
        // use reflection to null out the evaluator
        try {
            java.lang.reflect.Field f = SMTPAppenderBase.class.getDeclaredField("eventEvaluator");
            f.setAccessible(true);
            f.set(appender, null);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
        assertFalse("checkEntryConditions should be false when evaluator is missing",
                appender.checkEntryConditions());

        // restore evaluator for next part
        appender.setEvaluator(new FixedEventEvaluator(false));

        // --- missing layout ----------------------------------------------------
        try {
            java.lang.reflect.Field f = SMTPAppenderBase.class.getDeclaredField("layout");
            f.setAccessible(true);
            f.set(appender, null);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
        assertFalse("checkEntryConditions should be false when layout is missing",
                appender.checkEntryConditions());
    }

    @Test
    public void testAddToAndGetToAsListOfString() {
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.addTo("receiver@example.com");
        List<String> toList = appender.getToAsListOfString();
        assertEquals(1, toList.size());
        assertEquals("receiver@example.com", toList.get(0));
    }

    @Test
    public void testAppendTriggersSendBufferAndMessageContent() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // configure the appender
        appender.setSMTPHost("localhost");
        appender.setFrom("sender@example.com");
        appender.setSubject("TestSubject");
        appender.setLayout(new SimpleStringLayout("text/plain"));
        appender.setEvaluator(new FixedEventEvaluator(true)); // always fire
        appender.setAsynchronousSending(false); // synchronous for deterministic test

        // add a single static recipient
        appender.addTo("receiver@example.com");

        // a trivial discriminator that returns a constant key
        appender.setDiscriminator(new Discriminator<String>() {
            @Override public String getDiscriminatingValue(String e) { return "key"; }
            @Override public String getKey() { return "key"; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        });

        // start the appender (creates the Session, subject layout, etc.)
        appender.start();

        // invoke append – this should cause sendBuffer to be called and the
        // MimeMessage to be captured.
        appender.append("First line\nSecond line");

        MimeMessage msg = appender.getCapturedMessage();
        assertNotNull("MimeMessage should have been captured", msg);

        try {
            // From
            InternetAddress[] fromAddrs = (InternetAddress[]) msg.getFrom();
            assertEquals(1, fromAddrs.length);
            assertEquals("sender@example.com", fromAddrs[0].getAddress());

            // To
            InternetAddress[] toAddrs = (InternetAddress[]) msg.getRecipients(Message.RecipientType.TO);
            assertEquals(1, toAddrs.length);
            assertEquals("receiver@example.com", toAddrs[0].getAddress());

            // Subject (no new‑line truncation required here)
            assertEquals("TestSubject", msg.getSubject());

            // Content type and body
            Object content = msg.getContent();
            assertTrue(content instanceof Multipart);
            Multipart mp = (Multipart) content;
            assertEquals(1, mp.getCount());
            MimeBodyPart body = (MimeBodyPart) mp.getBodyPart(0);
            String bodyText = (String) body.getContent();
            // The body should contain exactly the two lines we appended
            assertEquals("First line\nSecond line", bodyText.trim());

            // Charset should be the default UTF‑8 (set by the appender)
            assertEquals("UTF-8", body.getEncoding());

        } catch (Exception e) {
            fail("Exception while inspecting captured MimeMessage: " + e);
        }
    }

    @Test
    public void testGetAddressHandlesInvalidAddressGracefully() {
        TestSMTPAppender appender = new TestSMTPAppender();
        InternetAddress addr = appender.getAddressPublic("invalid@@address");
        assertNull("Invalid address should result in null", addr);
        // The appender should have recorded an error – we cannot easily inspect the
        // internal status manager without a full Context, but the null return is enough.
    }

    @Test
    public void testSettersAndGetters() {
        TestSMTPAppender appender = new TestSMTPAppender();

        appender.setFrom("from@example.com");
        assertEquals("from@example.com", appender.getFrom());

        appender.setSubject("my subject");
        assertEquals("my subject", appender.getSubject());

        appender.setSMTPHost("mail.example.org");
        assertEquals("mail.example.org", appender.getSMTPHost());

        appender.setSmtpPort(587);
        assertEquals(587, appender.getSmtpPort());

        appender.setLocalhost("myhost");
        assertEquals("myhost", appender.getLocalhost());

        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS());

        appender.setSSL(true);
        assertTrue(appender.isSSL());

        appender.setUsername("user");
        assertEquals("user", appender.getUsername());

        appender.setPassword("secret");
        assertEquals("secret", appender.getPassword());

        appender.setCharsetEncoding("ISO-8859-1");
        assertEquals("ISO-8859-1", appender.getCharsetEncoding());

        appender.setJndiLocation("java:comp/env/customMailSession");
        assertEquals("java:comp/env/customMailSession", appender.getJndiLocation());

        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI());

        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending());
    }
}
