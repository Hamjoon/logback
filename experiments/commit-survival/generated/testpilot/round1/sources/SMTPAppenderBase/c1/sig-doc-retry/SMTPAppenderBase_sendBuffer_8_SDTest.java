package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import jakarta.mail.Address;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;
import java.util.Map;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsString;

/**
 * Fixed test for {@link SMTPAppenderBase#sendBuffer(CyclicBuffer, Object)}.
 *
 * <p>The original test failed because it depended on the old {@code javax.mail}
 * package which is not present in the current class‑path.  The test now uses the
 * {@code jakarta.mail} API that is available, and it provides the missing
 * abstract method implementations required by {@link SMTPAppenderBase}.</p>
 */
public class SMTPAppenderBase_sendBuffer_8_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that captures the
     * {@link MimeMessage} instead of really sending it.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        private MimeMessage capturedMessage;

        /* --------------------------------------------------------------------
         *  Required abstract method implementations
         * -------------------------------------------------------------------- */

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout() {
            return new SimpleStringLayout();
        }

        @Override
        protected PatternLayoutBase<String> makeNewSubjectPatternLayout() {
            return new SimpleStringLayout();
        }

        @Override
        protected PatternLayoutBase<String> makeNewFromPatternLayout() {
            return new SimpleStringLayout();
        }

        @Override
        protected PatternLayoutBase<String> makeNewCcPatternLayout() {
            return new SimpleStringLayout();
        }

        @Override
        protected PatternLayoutBase<String> makeNewBccPatternLayout() {
            return new SimpleStringLayout();
        }

        @Override
        protected PatternLayoutBase<String> makeNewReplyToPatternLayout() {
            return new SimpleStringLayout();
        }

        @Override
        protected PatternLayoutBase<String> makeNewMessageLayout() {
            return new SimpleStringLayout();
        }

        @Override
        protected MimeMessage makeNewMimeMessage(Session session) {
            // The real implementation would create a MimeMessage using the session.
            // For the test we simply instantiate the standard Jakarta Mail class.
            return new MimeMessage(session);
        }

        /* --------------------------------------------------------------------
         *  Overridden behaviour for the test
         * -------------------------------------------------------------------- */

        @Override
        protected Session getSession() {
            // Return a simple, non‑authenticated session – sufficient for building a MimeMessage.
            return Session.getInstance(new Properties());
        }

        @Override
        protected void send(MimeMessage message) {
            // Capture the message for later inspection instead of sending it over the network.
            this.capturedMessage = message;
        }

        MimeMessage getCapturedMessage() {
            return capturedMessage;
        }
    }

    /**
     * Very small layout that simply returns the event string followed by a newline.
     */
    private static class SimpleStringLayout extends PatternLayoutBase<String> {
        @Override
        public String doLayout(String event) {
            return event + System.lineSeparator();
        }

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No converters are required for this trivial layout.
            return Collections.emptyMap();
        }
    }

    @Test
    public void testSendBuffer() throws Exception {
        // --------------------------------------------------------------------
        // 1. Build the appender and configure the mandatory fields.
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setFrom("from@example.com");
        appender.setTo("to@example.com");
        appender.setSubject("TestSubject");

        // Use the simple layout defined above.
        SimpleStringLayout layout = new SimpleStringLayout();
        layout.setContext(appender.getContext());
        layout.start();
        appender.setLayout(layout);

        // Start the appender (required for internal checks).
        appender.start();

        // --------------------------------------------------------------------
        // 2. Prepare a cyclic buffer with a few events.
        // --------------------------------------------------------------------
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("first");
        buffer.add("second");

        // The last event that triggered the send.
        String lastEvent = "third";

        // --------------------------------------------------------------------
        // 3. Invoke the protected method under test.
        // --------------------------------------------------------------------
        appender.sendBuffer(buffer, lastEvent);

        // --------------------------------------------------------------------
        // 4. Verify that a message was built and that its content matches expectations.
        // --------------------------------------------------------------------
        MimeMessage message = appender.getCapturedMessage();
        assertNotNull("The message should have been captured", message);

        // Subject
        assertEquals("TestSubject", message.getSubject());

        // From address
        Address[] from = message.getFrom();
        assertNotNull(from);
        assertEquals(1, from.length);
        assertEquals(new InternetAddress("from@example.com"), from[0]);

        // To address
        Address[] to = message.getRecipients(Message.RecipientType.TO);
        assertNotNull(to);
        assertEquals(1, to.length);
        assertEquals(new InternetAddress("to@example.com"), to[0]);

        // Body – should contain all three events in order.
        Object contentObj = message.getContent();
        assertTrue("Message content should be a String", contentObj instanceof String);
        String content = (String) contentObj;

        // The layout adds a newline after each event, so we check for those substrings.
        assertThat(content, containsString("first"));
        assertThat(content, containsString("second"));
        assertThat(content, containsString("third"));

        // Ensure ordering: first, then second, then third.
        int idxFirst = content.indexOf("first");
        int idxSecond = content.indexOf("second");
        int idxThird = content.indexOf("third");
        assertTrue("Events should appear in the correct order", idxFirst < idxSecond && idxSecond < idxThird);
    }
}
