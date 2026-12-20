package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import jakarta.mail.BodyPart;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import java.util.Properties;

import static org.junit.Assert.*;

public class SMTPAppenderBase_updateMimeMsg_7_SBTest {

    /**
     * A minimal concrete subclass of {@link SMTPAppenderBase} that exposes the
     * protected {@code updateMimeMsg} method for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        // expose the protected method
        public void publicUpdateMimeMsg(MimeMessage mimeMsg,
                                        CyclicBuffer<String> cb,
                                        String lastEventObject) {
            super.updateMimeMsg(mimeMsg, cb, lastEventObject);
        }

        // -----------------------------------------------------------------
        // Required abstract method implementations (they are not used in this
        // test, but the compiler demands them)
        // -----------------------------------------------------------------
        @Override
        protected void append(String eventObject) {
            // no‑op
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
        protected Layout<String> makeNewToPatternLayout(String toPattern) {
            // a dummy layout – the test never uses the result of this method
            return new Layout<String>() {
                @Override
                public String doLayout(String event) {
                    return event;
                }

                @Override
                public void start() { }

                @Override
                public void stop() { }

                @Override
                public boolean isStarted() { return true; }

                @Override
                public String getFileHeader() { return null; }

                @Override
                public String getPresentationHeader() { return null; }

                @Override
                public String getPresentationFooter() { return null; }

                @Override
                public String getFileFooter() { return null; }

                @Override
                public String getContentType() { return "text/plain"; }
            };
        }
    }

    /**
     * Verify that {@code updateMimeMsg} builds a multipart message whose first
     * body part contains the concatenated layout output of the events in the
     * cyclic buffer plus the explicitly supplied {@code lastEventObject}.
     */
    @Test
    public void testUpdateMimeMsg() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a dummy MimeMessage (requires a Session)
        // -----------------------------------------------------------------
        Session session = Session.getInstance(new Properties());
        MimeMessage mimeMsg = new MimeMessage(session);

        // -----------------------------------------------------------------
        // 2. Create the appender and configure the minimal required fields
        // -----------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        // a) a trivial layout that simply returns the event string
        Layout<String> layout = new Layout<String>() {
            @Override
            public String doLayout(String event) {
                return event;
            }

            @Override
            public void start() { }

            @Override
            public void stop() { }

            @Override
            public boolean isStarted() { return true; }

            @Override
            public String getFileHeader() { return null; }

            @Override
            public String getPresentationHeader() { return null; }

            @Override
            public String getPresentationFooter() { return null; }

            @Override
            public String getFileFooter() { return null; }

            @Override
            public String getContentType() { return "text/plain"; }
        };
        appender.setLayout(layout);
        appender.setSubject("TestSubject");
        appender.setFrom("sender@example.com");
        appender.addTo("receiver@example.com");

        // -----------------------------------------------------------------
        // 3. Populate a CyclicBuffer with two events
        // -----------------------------------------------------------------
        CyclicBuffer<String> cb = new CyclicBuffer<>(10);
        cb.add("first");
        cb.add("second");

        // -----------------------------------------------------------------
        // 4. Call the method under test
        // -----------------------------------------------------------------
        appender.publicUpdateMimeMsg(mimeMsg, cb, "third");

        // -----------------------------------------------------------------
        // 5. Verify the resulting MimeMessage
        // -----------------------------------------------------------------
        // Subject must be set
        assertEquals("TestSubject", mimeMsg.getSubject());

        // The content must be a multipart with a single body part
        Object content = mimeMsg.getContent();
        assertTrue("MimeMessage content should be a MimeMultipart", content instanceof MimeMultipart);
        MimeMultipart multipart = (MimeMultipart) content;
        assertEquals("Exactly one body part expected", 1, multipart.getCount());

        BodyPart bodyPart = multipart.getBodyPart(0);
        // The body part content should be the concatenation of the three strings
        String body = (String) bodyPart.getContent();
        assertEquals("firstsecondthird", body);
    }
}
