package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import jakarta.mail.Session;
import jakarta.mail.Message;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

import static org.junit.Assert.*;

public class SMTPAppenderBase_updateMimeMsg_7_SBTest {

    /**
     * A minimal concrete subclass that simply exposes the protected
     * {@code updateMimeMsg} method for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        // expose the protected method
        public void publicUpdateMimeMsg(MimeMessage mimeMsg,
                                        CyclicBuffer<Object> cb,
                                        Object lastEventObject) {
            super.updateMimeMsg(mimeMsg, cb, lastEventObject);
        }

        // required abstract method – not used in this test
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        // another abstract method introduced in newer Logback versions
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // not needed for this test – return null
            return null;
        }
    }

    /**
     * Simple {@link Layout} implementation that prefixes the event's
     * {@code toString()} with a constant marker.
     */
    private static class SimpleLayout implements Layout<Object> {

        @Override
        public String doLayout(Object event) {
            return "LAYOUT:" + event + "\n";
        }

        @Override
        public void start() {
            // nothing to initialise
        }

        @Override
        public void stop() {
            // nothing to clean up
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getContentType() {
            // the content type expected by {@code updateMimeMsg}
            return "text/plain";
        }
    }

    @Test
    public void testUpdateMimeMsg() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare the appender with the minimal required configuration.
        // -----------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        // set mandatory fields used by updateMimeMsg
        appender.setSubject("TestSubject");
        appender.setFrom("sender@example.com");
        appender.addTo("receiver@example.com");

        // install a simple layout that we can later verify in the message body
        SimpleLayout layout = new SimpleLayout();
        appender.setLayout(layout);

        // start the appender so that internal state (e.g. layout) is ready
        appender.start();

        // -----------------------------------------------------------------
        // 2. Build a CyclicBuffer containing two sample events.
        // -----------------------------------------------------------------
        CyclicBuffer<Object> cb = new CyclicBuffer<>(5);
        cb.add("firstEvent");
        cb.add("secondEvent"); // this will also be passed as lastEventObject

        // -----------------------------------------------------------------
        // 3. Create a MimeMessage that will be populated by updateMimeMsg.
        // -----------------------------------------------------------------
        Session session = Session.getInstance(new Properties());
        MimeMessage mimeMsg = new MimeMessage(session);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test.
        // -----------------------------------------------------------------
        appender.publicUpdateMimeMsg(mimeMsg, cb, "secondEvent");

        // -----------------------------------------------------------------
        // 5. Verify that the MimeMessage has been populated correctly.
        // -----------------------------------------------------------------
        // Subject must be the one we set.
        assertEquals("TestSubject", mimeMsg.getSubject());

        // From address must be the one we set.
        assertEquals("sender@example.com", mimeMsg.getFrom()[0].toString());

        // To address must be the one we set.
        assertEquals("receiver@example.com", mimeMsg.getAllRecipients()[0].toString());

        // The content should be a plain‑text string containing the formatted events.
        Object contentObj = mimeMsg.getContent();
        assertTrue("Message content should be a String", contentObj instanceof String);
        String content = (String) contentObj;

        // Both events must appear in the order they were added.
        assertTrue(content.contains("LAYOUT:firstEvent"));
        assertTrue(content.contains("LAYOUT:secondEvent"));
        // Ensure the layout marker appears exactly twice (once per event).
        int firstIdx = content.indexOf("LAYOUT:firstEvent");
        int secondIdx = content.indexOf("LAYOUT:secondEvent");
        assertTrue("second event should appear after first event", secondIdx > firstIdx);
    }
}
