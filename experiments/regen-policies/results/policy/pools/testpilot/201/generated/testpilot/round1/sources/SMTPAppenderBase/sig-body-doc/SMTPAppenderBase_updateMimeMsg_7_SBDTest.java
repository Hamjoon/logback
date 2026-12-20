package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import javax.mail.Session;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

import static org.junit.Assert.*;

public class SMTPAppenderBase_updateMimeMsg_7_SBDTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} that works with plain
     * {@link Object} events. It supplies a trivial {@link Layout} that simply returns the
     * {@code toString()} representation of the event.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {

        private final Layout<Object> layout = new Layout<Object>() {
            @Override
            public String doLayout(Object event) {
                return event.toString();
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
            }

            @Override
            public void stop() {
            }

            @Override
            public boolean isStarted() {
                return true;
            }
        };

        @Override
        protected String getSubjectStr() {
            return "TestSubject";
        }

        @Override
        protected String getFrom() {
            return "sender@example.com";
        }

        @Override
        protected String getTo() {
            return "receiver@example.com";
        }

        @Override
        protected String getSMTPHost() {
            return "localhost";
        }

        @Override
        public Layout<Object> getLayout() {
            return layout;
        }

        // expose the protected method for the test
        public void invokeUpdateMimeMsg(MimeMessage mimeMsg,
                                        CyclicBuffer<Object> cb,
                                        Object lastEventObject) throws Exception {
            super.updateMimeMsg(mimeMsg, cb, lastEventObject);
        }
    }

    @Test
    public void testUpdateMimeMsg() throws Exception {
        // Prepare a simple MimeMessage (no real mail server needed)
        Session session = Session.getInstance(new Properties());
        MimeMessage mimeMsg = new MimeMessage(session);

        // Prepare a cyclic buffer with two events
        CyclicBuffer<Object> cb = new CyclicBuffer<>(2);
        cb.add("first-event");
        cb.add("second-event");

        // Instantiate the test appender and invoke the protected method
        TestAppender appender = new TestAppender();
        appender.invokeUpdateMimeMsg(mimeMsg, cb, "second-event");

        // Verify that the subject was set by the appender
        assertEquals("TestSubject", mimeMsg.getSubject());

        // Verify that the content of the message contains the formatted events
        Object contentObj = mimeMsg.getContent();
        assertTrue("Message content should be a String", contentObj instanceof String);
        String content = (String) contentObj;

        // The layout simply concatenates the toString() of each event; the order is the
        // order in which they appear in the cyclic buffer.
        assertThat(content, org.hamcrest.Matchers.containsString("first-event"));
        assertThat(content, org.hamcrest.Matchers.containsString("second-event"));
    }
}
