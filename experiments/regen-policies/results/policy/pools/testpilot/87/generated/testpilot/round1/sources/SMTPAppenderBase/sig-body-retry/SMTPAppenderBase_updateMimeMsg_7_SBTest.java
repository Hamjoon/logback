package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import javax.mail.Session;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.util.Properties;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsString;

/**
 * Fixed test for {@link SMTPAppenderBase#updateMimeMsg(javax.mail.internet.MimeMessage,
 * ch.qos.logback.core.helpers.CyclicBuffer, Object)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>required abstract methods of {@link SMTPAppenderBase} were not implemented;</li>
 *   <li>the {@link Layout} implementation missed several methods introduced in newer Logback versions;</li>
 *   <li>the correct way to add a recipient is {@code addTo(String)} rather than a non‑existent {@code setTo(String)}.</li>
 * </ul>
 * All those issues are addressed below.
 */
public class SMTPAppenderBase_updateMimeMsg_7_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that supplies the
     * abstract methods required for the test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String makeSubject(Object eventObject) {
            return "test subject";
        }

        @Override
        protected String makeBody(Object eventObject) {
            // Not used by {@code updateMimeMsg}; body is built from the layout.
            return "unused body";
        }

        /**
         * {@link SMTPAppenderBase} requires a concrete {@link PatternLayout}
         * for the {@code to} address pattern.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            pl.start();
            return pl;
        }

        // Expose the protected method for the test.
        public void callUpdateMimeMsg(MimeMessage mimeMsg,
                                      CyclicBuffer<Object> cb,
                                      Object lastEventObject) {
            super.updateMimeMsg(mimeMsg, cb, lastEventObject);
        }
    }

    /**
     * Very small {@link Layout} implementation that satisfies the full
     * {@link Layout} contract required by the current Logback version.
     */
    private static class SimpleLayout implements Layout<Object> {

        private boolean started = false;

        @Override
        public String doLayout(Object event) {
            return (event == null ? "null" : event.toString()) + System.lineSeparator();
        }

        @Override
        public String getContentType() {
            return "text/plain";
        }

        @Override
        public String getHeader() {
            return "";
        }

        @Override
        public String getFooter() {
            return "";
        }

        @Override
        public String getFileHeader() {
            return "";
        }

        @Override
        public String getFileFooter() {
            return "";
        }

        @Override
        public String getPresentationHeader() {
            return "";
        }

        @Override
        public String getPresentationFooter() {
            return "";
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    @Test
    public void testUpdateMimeMsg() throws Exception {
        // -----------------------------------------------------------------
        // Prepare the appender with a simple layout and mandatory fields.
        // -----------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        SimpleLayout layout = new SimpleLayout();
        layout.start();
        appender.setLayout(layout);
        appender.setFrom("from@example.com");
        // The correct way to add a recipient in SMTPAppenderBase is addTo().
        appender.addTo("to@example.com");
        // start the appender so that internal state (e.g., context) is ready
        appender.start();

        // -----------------------------------------------------------------
        // Build a cyclic buffer containing three events.
        // -----------------------------------------------------------------
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(3);
        buffer.add("event-1");
        buffer.add("event-2");
        buffer.add("event-3"); // this will also be the lastEventObject

        Object lastEvent = "event-3";

        // -----------------------------------------------------------------
        // Create a real MimeMessage (no real mail server needed).
        // -----------------------------------------------------------------
        Session session = Session.getInstance(new Properties());
        MimeMessage mimeMsg = new MimeMessage(session);
        mimeMsg.setFrom(new InternetAddress("from@example.com"));
        mimeMsg.addRecipient(MimeMessage.RecipientType.TO,
                new InternetAddress("to@example.com"));

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        appender.callUpdateMimeMsg(mimeMsg, buffer, lastEvent);

        // -----------------------------------------------------------------
        // Verify that the subject was set correctly.
        // -----------------------------------------------------------------
        assertEquals("test subject", mimeMsg.getSubject());

        // -----------------------------------------------------------------
        // Verify that the content is a MimeMultipart with a single body part
        // containing the formatted events.
        // -----------------------------------------------------------------
        Object contentObj = mimeMsg.getContent();
        assertTrue("Content should be a MimeMultipart", contentObj instanceof MimeMultipart);
        MimeMultipart multipart = (MimeMultipart) contentObj;
        assertEquals("Exactly one body part expected", 1, multipart.getCount());

        MimeBodyPart bodyPart = (MimeBodyPart) multipart.getBodyPart(0);
        Object bodyContent = bodyPart.getContent();
        assertTrue("Body part content should be a String", bodyContent instanceof String);
        String bodyText = (String) bodyContent;

        // The body should contain each event (including the last one) in order.
        assertThat(bodyText, containsString("event-1"));
        assertThat(bodyText, containsString("event-2"));
        assertThat(bodyText, containsString("event-3"));

        // Ensure that the layout was applied (i.e., each event ends with a newline).
        String[] lines = bodyText.split("\\R"); // split on any line terminator
        int nonEmptyLines = 0;
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                nonEmptyLines++;
            }
        }
        assertEquals("Three formatted event lines expected", 3, nonEmptyLines);
    }
}
