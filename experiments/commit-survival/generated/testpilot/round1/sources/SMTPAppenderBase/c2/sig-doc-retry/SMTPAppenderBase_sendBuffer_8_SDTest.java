package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import javax.mail.Address;
import javax.mail.Message;
import javax.mail.internet.InternetAddress;
import java.util.Properties;

import static org.junit.Assert.*;

public class SMTPAppenderBase_sendBuffer_8_SDTest {

    /* --------------------------------------------------------------
     * Minimal stub implementation of the JavaMail API (javax.mail)
     * -------------------------------------------------------------- */
    // package javax.mail
    public static class Session {
        private final Properties props;

        private Session(Properties props) {
            this.props = props;
        }

        public static Session getInstance(Properties props) {
            return new Session(props);
        }
    }

    public static class Transport {
        public static void send(Message msg) {
            // no‑op – we never really send anything
        }
    }

    public static abstract class Message {
        public static class RecipientType {
        }

        public static final RecipientType TO = new RecipientType();

        public abstract void setSubject(String subject) throws Exception;

        public abstract void setFrom(Address address) throws Exception;

        public abstract void setRecipients(RecipientType type, Address[] addresses) throws Exception;

        public abstract void setContent(Object content, String type) throws Exception;

        public abstract String getSubject() throws Exception;

        public abstract Address[] getFrom() throws Exception;

        public abstract Address[] getRecipients(RecipientType type) throws Exception;

        public abstract Object getContent() throws Exception;
    }

    // package javax.mail.internet
    public static class InternetAddress extends Address {
        private final String address;

        public InternetAddress(String address) {
            this.address = address;
        }

        public static InternetAddress[] parse(String list) {
            String[] parts = list.split("\\s*,\\s*");
            InternetAddress[] result = new InternetAddress[parts.length];
            for (int i = 0; i < parts.length; i++) {
                result[i] = new InternetAddress(parts[i]);
            }
            return result;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof InternetAddress)) return false;
            InternetAddress that = (InternetAddress) o;
            return address.equalsIgnoreCase(that.address);
        }

        @Override
        public int hashCode() {
            return address.toLowerCase().hashCode();
        }

        @Override
        public String toString() {
            return address;
        }
    }

    public static class MimeMessage extends Message {
        private final Session session;
        private String subject;
        private Address[] from;
        private Address[] to;
        private Object content;
        private String contentType;

        public MimeMessage(Session session) {
            this.session = session;
        }

        @Override
        public void setSubject(String subject) {
            this.subject = subject;
        }

        @Override
        public void setFrom(Address address) {
            this.from = new Address[]{address};
        }

        @Override
        public void setRecipients(RecipientType type, Address[] addresses) {
            if (type == TO) {
                this.to = addresses;
            }
        }

        @Override
        public void setContent(Object content, String type) {
            this.content = content;
            this.contentType = type;
        }

        @Override
        public String getSubject() {
            return subject;
        }

        @Override
        public Address[] getFrom() {
            return from;
        }

        @Override
        public Address[] getRecipients(RecipientType type) {
            if (type == TO) {
                return to;
            }
            return null;
        }

        @Override
        public Object getContent() {
            return content;
        }
    }

    /* --------------------------------------------------------------
     * Test specific concrete implementation of SMTPAppenderBase
     * -------------------------------------------------------------- */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        private Message capturedMessage;

        @Override
        protected void send(Message msg) {
            // Capture the message instead of really sending it.
            this.capturedMessage = msg;
        }

        public Message getCapturedMessage() {
            return capturedMessage;
        }

        // expose the protected method for the test
        public void publicSendBuffer(CyclicBuffer<String> cb, String lastEventObject) {
            super.sendBuffer(cb, lastEventObject);
        }

        // Minimal Session creation – we do not need a real mail server.
        @Override
        protected javax.mail.Session createSession() {
            Properties props = new Properties();
            // No real SMTP host is contacted because we override send().
            return javax.mail.Session.getInstance(props);
        }

        // -----------------------------------------------------------------
        // Helper setters that directly manipulate the protected fields of
        // SMTPAppenderBase (they are protected in the original source).
        // -----------------------------------------------------------------
        public void setSMTPHost(String host) {
            this.smtpHost = host;
        }

        public void setFrom(String from) {
            this.from = from;
        }

        public void setTo(String to) {
            this.to = to;
        }

        public void setSubject(String subject) {
            this.subject = subject;
        }

        // -----------------------------------------------------------------
        // Required abstract method from SMTPAppenderBase
        // -----------------------------------------------------------------
        @Override
        protected Layout<String> makeNewToPatternLayout(String pattern) {
            // Not needed for this test – return a dummy layout.
            return null;
        }
    }

    @Test
    public void testSendBuffer() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        // Simple layout that just returns the event string.
        Layout<String> layout = new Layout<String>() {
            @Override
            public String doLayout(String event) {
                return event + System.lineSeparator();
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
            public String getContentType() {
                return "text/plain";
            }
        };

        appender.setLayout(layout);
        // Use the helper setters that manipulate the protected fields directly.
        appender.setSMTPHost("localhost");               // dummy host
        appender.setFrom("from@example.com");
        appender.setTo("to@example.com");
        appender.setSubject("TestSubject");
        appender.start(); // initialise the appender (calls layout.start(), etc.)

        // Build a cyclic buffer with two events.
        CyclicBuffer<String> buffer = new CyclicBuffer<>(5);
        buffer.add("first event");
        buffer.add("second event");
        String lastEvent = "second event";

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        appender.publicSendBuffer(buffer, lastEvent);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        Message msg = appender.getCapturedMessage();
        assertNotNull("Message should have been captured", msg);

        // Subject
        assertEquals("TestSubject", msg.getSubject());

        // From address
        Address[] from = msg.getFrom();
        assertNotNull(from);
        assertEquals(1, from.length);
        assertEquals(new InternetAddress("from@example.com"), from[0]);

        // To address
        Address[] to = msg.getRecipients(Message.RecipientType.TO);
        assertNotNull(to);
        assertEquals(1, to.length);
        assertEquals(new InternetAddress("to@example.com"), to[0]);

        // Content – should contain both events in order.
        Object content = msg.getContent();
        assertTrue("Message content should be a String", content instanceof String);
        String body = (String) content;
        assertThat(body, org.hamcrest.Matchers.containsString("first event"));
        assertThat(body, org.hamcrest.Matchers.containsString("second event"));
        // Ensure ordering (first before second)
        assertTrue("First event should appear before second event",
                body.indexOf("first event") < body.indexOf("second event"));
    }
}
