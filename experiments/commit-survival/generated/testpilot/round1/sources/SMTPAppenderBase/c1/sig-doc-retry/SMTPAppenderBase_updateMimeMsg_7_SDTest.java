package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

import static org.junit.Assert.*;

public class SMTPAppenderBase_updateMimeMsg_7_SDTest {

    /**
     * Concrete SMTPAppenderBase implementation that simply forwards the protected
     * {@code updateMimeMsg} method so it can be exercised from the test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        // --------------------------------------------------------------------
        // Required abstract methods from SMTPAppenderBase
        // --------------------------------------------------------------------
        @Override
        protected String makeSubject(String event) {
            // For the purpose of this test we just return the already‑set subject.
            return getSubject();
        }

        @Override
        protected LayoutBase<String> makeNewToPatternLayout(String pattern) {
            // Not needed for this test – return a no‑op layout.
            return null;
        }

        // --------------------------------------------------------------------
        // Helper to expose the protected method for testing.
        // --------------------------------------------------------------------
        void callUpdateMimeMsg(MimeMessage mimeMsg,
                               CyclicBuffer<String> cb,
                               String lastEventObject) {
            super.updateMimeMsg(mimeMsg, cb, lastEventObject);
        }
    }

    /**
     * Very small Layout implementation that prefixes the event with a constant
     * string and reports a fixed content type.
     */
    private static class DummyLayout extends LayoutBase<String> {

        @Override
        public String doLayout(String event) {
            return "LAYOUT:" + event + System.lineSeparator();
        }

        @Override
        public String getContentType() {
            return "text/plain";
        }
    }

    @Test
    public void testUpdateMimeMsg() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a MimeMessage (needs a Session – we use a dummy one)
        // --------------------------------------------------------------------
        Properties props = new Properties();
        Session session = Session.getInstance(props);
        MimeMessage mimeMsg = new MimeMessage(session);

        // --------------------------------------------------------------------
        // Prepare the appender with a subject and a dummy layout
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setSubject("TestSubject");
        appender.setLayout(new DummyLayout());

        // --------------------------------------------------------------------
        // Fill a CyclicBuffer with two events
        // --------------------------------------------------------------------
        CyclicBuffer<String> buffer = new CyclicBuffer<>(5);
        buffer.add("firstEvent");
        buffer.add("secondEvent");

        // --------------------------------------------------------------------
        // Invoke the method under test
        // --------------------------------------------------------------------
        appender.callUpdateMimeMsg(mimeMsg, buffer, "secondEvent");

        // --------------------------------------------------------------------
        // Verify that the subject was set
        // --------------------------------------------------------------------
        assertEquals("TestSubject", mimeMsg.getSubject());

        // --------------------------------------------------------------------
        // Verify that the content type reflects the layout's content type
        // --------------------------------------------------------------------
        // MimeMessage#getContentType returns a string that also contains charset,
        // we only need to ensure it contains the expected base type.
        assertTrue(mimeMsg.getContentType().toLowerCase().contains("text/plain"));

        // --------------------------------------------------------------------
        // Verify that the body consists of the layout output for each buffered event
        // --------------------------------------------------------------------
        String expectedBody = new DummyLayout().doLayout("firstEvent")
                            + new DummyLayout().doLayout("secondEvent");
        Object content = mimeMsg.getContent();
        assertTrue("MimeMessage content should be a String", content instanceof String);
        assertEquals(expectedBody, content);
    }
}
