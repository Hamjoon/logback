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

    /**
     * Concrete SMTPAppenderBase that captures the {@link Message} passed to {@code send(Message)}.
     */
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
                // no-op
            }

            @Override
            public void stop() {
                // no-op
            }

            @Override
            public boolean isStarted() {
                return true;
            }
        };

        appender.setLayout(layout);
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
