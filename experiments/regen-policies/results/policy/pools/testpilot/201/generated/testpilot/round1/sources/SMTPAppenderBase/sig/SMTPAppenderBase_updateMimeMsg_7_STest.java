package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.mail.Session;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

/**
 * Tests the protected {@code updateMimeMsg} method of {@link SMTPAppenderBase}.
 */
public class SMTPAppenderBase_updateMimeMsg_7_STest {

    /**
     * A minimal concrete subclass that exposes {@code updateMimeMsg}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<ILoggingEvent> {
        void callUpdateMimeMsg(MimeMessage mimeMsg,
                               CyclicBuffer<ILoggingEvent> cb,
                               ILoggingEvent lastEvent) {
            // The method we want to test is protected, so we simply delegate to it.
            updateMimeMsg(mimeMsg, cb, lastEvent);
        }
    }

    /**
     * Very small {@link Layout} implementation that just returns the formatted
     * message of the logging event followed by a line separator.
     */
    private static class SimpleLayout implements Layout<ILoggingEvent> {
        @Override
        public String doLayout(ILoggingEvent event) {
            return event.getFormattedMessage() + CoreConstants.LINE_SEPARATOR;
        }

        @Override
        public String getContentType() {
            return "text/plain";
        }

        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    @Test
    public void testUpdateMimeMsg() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a MimeMessage (needs a dummy Session)
        // --------------------------------------------------------------------
        Session session = Session.getInstance(new Properties());
        MimeMessage mimeMsg = new MimeMessage(session);

        // --------------------------------------------------------------------
        // 2. Create the appender and install a simple layout
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        SimpleLayout layout = new SimpleLayout();
        appender.setLayout(layout);
        // start the appender so that internal state (e.g. subject layout) is ready
        appender.start();

        // --------------------------------------------------------------------
        // 3. Build a CyclicBuffer with two mock logging events
        // --------------------------------------------------------------------
        CyclicBuffer<ILoggingEvent> buffer = new CyclicBuffer<>(2);

        ILoggingEvent ev1 = Mockito.mock(ILoggingEvent.class);
        Mockito.when(ev1.getFormattedMessage()).thenReturn("first message");
        ILoggingEvent ev2 = Mockito.mock(ILoggingEvent.class);
        Mockito.when(ev2.getFormattedMessage()).thenReturn("second message");

        buffer.add(ev1);
        buffer.add(ev2); // ev2 will be the "lastEventObject"

        // --------------------------------------------------------------------
        // 4. Invoke the method under test
        // --------------------------------------------------------------------
        appender.callUpdateMimeMsg(mimeMsg, buffer, ev2);

        // --------------------------------------------------------------------
        // 5. Verify that the MimeMessage body contains both formatted messages
        // --------------------------------------------------------------------
        Object contentObj = mimeMsg.getContent();
        assertTrue("MimeMessage content should be a String", contentObj instanceof String);
        String body = (String) contentObj;

        // Both messages must appear in the body, each followed by a line separator
        assertThat(body, Matchers.containsString("first message"));
        assertThat(body, Matchers.containsString("second message"));
        // The content type set by the appender should be the one reported by the layout
        assertEquals("text/plain", mimeMsg.getContentType());

        // --------------------------------------------------------------------
        // 6. Subject is not set by the default implementation (it stays null/empty)
        // --------------------------------------------------------------------
        assertNull("Subject should be null when no subject layout is configured", mimeMsg.getSubject());
    }
}
