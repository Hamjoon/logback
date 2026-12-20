package ch.qos.logback.core.net;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import jakarta.mail.BodyPart;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import java.util.Properties;

import static org.junit.Assert.*;

public class SMTPAppenderBase_updateMimeMsg_7_SBDTest {

    /**
     * Minimal concrete subclass that exposes the protected {@code updateMimeMsg}
     * method for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<ILoggingEvent> {

        // expose the protected method
        void callUpdateMimeMsg(MimeMessage mimeMsg,
                               CyclicBuffer<ILoggingEvent> cb,
                               ILoggingEvent lastEventObject) {
            super.updateMimeMsg(mimeMsg, cb, lastEventObject);
        }

        // --------------------------------------------------------------------
        // Implement the abstract members required by SMTPAppenderBase
        // --------------------------------------------------------------------
        @Override
        public String getSubject() {
            return "test-subject";
        }

        @Override
        public String getFrom() {
            return "test-from@example.com";
        }

        @Override
        public String getTo() {
            return "test-to@example.com";
        }

        @Override
        public String getSMTPHost() {
            return "localhost";
        }

        @Override
        public int getSMTPPort() {
            return 25;
        }

        @Override
        protected Layout<ILoggingEvent> makeNewToPatternLayout(String pattern) {
            // The layout is injected from the test, so returning null here is fine.
            return null;
        }
    }

    @Test
    public void testUpdateMimeMsg() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a dummy Jakarta Mail session and MimeMessage
        // --------------------------------------------------------------------
        Session session = Session.getInstance(new Properties());
        MimeMessage mimeMsg = new MimeMessage(session);

        // --------------------------------------------------------------------
        // Prepare a mock Layout that returns a predictable string for each event
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<ILoggingEvent> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.doLayout(Mockito.any(ILoggingEvent.class)))
                .thenAnswer(invocation -> {
                    ILoggingEvent ev = invocation.getArgument(0);
                    // use the event's message as the formatted output
                    return ev.getMessage() + System.lineSeparator();
                });

        // --------------------------------------------------------------------
        // Create the test appender and inject the mock layout
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setLayout(layout);

        // --------------------------------------------------------------------
        // Build a CyclicBuffer with two events
        // --------------------------------------------------------------------
        CyclicBuffer<ILoggingEvent> cb = new CyclicBuffer<>(2);

        ILoggingEvent ev1 = Mockito.mock(ILoggingEvent.class);
        Mockito.when(ev1.getMessage()).thenReturn("first-event");
        ILoggingEvent ev2 = Mockito.mock(ILoggingEvent.class);
        Mockito.when(ev2.getMessage()).thenReturn("second-event");

        cb.add(ev1);
        cb.add(ev2); // this will be the "lastEventObject"

        // --------------------------------------------------------------------
        // Invoke the method under test
        // --------------------------------------------------------------------
        appender.callUpdateMimeMsg(mimeMsg, cb, ev2);

        // --------------------------------------------------------------------
        // Verify that the MimeMessage now contains a multipart with the
        // formatted events in the first body part.
        // --------------------------------------------------------------------
        assertTrue("Content should be a MimeMultipart", mimeMsg.getContent() instanceof MimeMultipart);
        MimeMultipart multipart = (MimeMultipart) mimeMsg.getContent();

        // The first part is the text body containing the formatted log events
        BodyPart bodyPart = multipart.getBodyPart(0);
        Object bodyContent = bodyPart.getContent();
        assertTrue("Body part content should be a String", bodyContent instanceof String);
        String bodyString = (String) bodyContent;

        // Both events must appear in the body, in the order they were added
        assertTrue("Body should contain first event", bodyString.contains("first-event"));
        assertTrue("Body should contain second event", bodyString.contains("second-event"));
    }
}
