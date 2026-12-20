package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import javax.mail.Session;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

import static org.junit.Assert.*;

public class SMTPAppenderBase_updateMimeMsg_7_STest {

    /**
     * A tiny concrete subclass that simply exposes the protected {@code updateMimeMsg}
     * method for testing.
     */
    private static class TestAppender extends SMTPAppenderBase<String> {
        // expose the protected method
        void invokeUpdateMimeMsg(MimeMessage mimeMsg,
                                 CyclicBuffer<String> cb,
                                 String lastEvent) {
            super.updateMimeMsg(mimeMsg, cb, lastEvent);
        }

        // No‑op implementations of the abstract methods from AppenderBase
        @Override
        protected void append(String eventObject) {
            // not used in this test
        }
    }

    /**
     * A very small layout that simply prefixes the event string.
     */
    private static class SimpleLayout extends PatternLayoutBase<String> implements Layout<String> {
        @Override
        public String doLayout(String event) {
            return "formatted:" + event + System.lineSeparator();
        }

        @Override
        public void start() {
            // nothing to initialise
        }

        @Override
        public void stop() {
            // nothing to clean up
        }
    }

    @Test
    public void testUpdateMimeMsg() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare the appender with a layout and a fixed subject
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender();
        SimpleLayout layout = new SimpleLayout();
        layout.start();                     // required by the contract
        appender.setLayout(layout);
        appender.setSubject("TestSubject");
        appender.start();                   // initialise internal state

        // -----------------------------------------------------------------
        // 2. Build a MimeMessage that will be populated by updateMimeMsg
        // -----------------------------------------------------------------
        Session session = Session.getInstance(new Properties());
        MimeMessage mimeMsg = new MimeMessage(session);

        // -----------------------------------------------------------------
        // 3. Create a CyclicBuffer with a few events
        // -----------------------------------------------------------------
        CyclicBuffer<String> buffer = new CyclicBuffer<>(5);
        buffer.add("event1");
        buffer.add("event2");
        buffer.add("event3");               // this will also be the lastEvent

        // -----------------------------------------------------------------
        // 4. Invoke the method under test
        // -----------------------------------------------------------------
        appender.invokeUpdateMimeMsg(mimeMsg, buffer, "event3");

        // -----------------------------------------------------------------
        // 5. Verify that the subject was set
        // -----------------------------------------------------------------
        assertEquals("TestSubject", mimeMsg.getSubject());

        // -----------------------------------------------------------------
        // 6. Verify that the content of the message is the concatenation of
        //    the layout output for each buffered event (in order)
        // -----------------------------------------------------------------
        String expectedContent = ""
                + layout.doLayout("event1")
                + layout.doLayout("event2")
                + layout.doLayout("event3");
        Object contentObj = mimeMsg.getContent();
        assertTrue("MimeMessage content should be a String", contentObj instanceof String);
        assertEquals(expectedContent, contentObj);
    }
}
