package ch.qos.logback.core.net;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

import static org.junit.Assert.*;

public class SMTPAppenderBase_updateMimeMsg_7_SDTest {

    /**
     * Concrete subclass that makes the protected {@code updateMimeMsg} method
     * accessible for the test and supplies the missing abstract method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // The concrete implementation required by SMTPAppenderBase.
            // For the purpose of this test the pattern is irrelevant,
            // so we simply return a new, empty PatternLayout.
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            pl.start();
            return pl;
        }

        @Override
        public void start() {
            // No‑op – we only need the object to be in a started state
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }
    }

    @Test
    public void testUpdateMimeMsg() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a minimal appender with a simple layout and subject layout
        // -----------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        // Layout that simply returns the event string
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                return event;
            }

            @Override
            public String getContentType() {
                return "text/plain";
            }
        };
        appender.setLayout(layout);

        // Subject layout that always returns the same subject
        LayoutBase<String> subjectLayout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                return "TestSubject";
            }

            @Override
            public String getContentType() {
                return "text/plain";
            }
        };
        // setSubjectLayout is public in the Logback implementation
        appender.setSubjectLayout(subjectLayout);

        // The appender must be started so that internal flags are set
        appender.start();

        // ---------------------------------------------------------------
        // 2. Prepare a MimeMessage and a CyclicBuffer with a few events
        // ---------------------------------------------------------------
        Session session = Session.getInstance(new Properties());
        MimeMessage mimeMsg = new MimeMessage(session);

        CyclicBuffer<String> buffer = new CyclicBuffer<>(5);
        buffer.add("first line");
        buffer.add("second line");

        // The "lastEventObject" is the most recent event; we pass the same as
        // the last element added to the buffer.
        String lastEvent = "second line";

        // ---------------------------------------------------------------
        // 3. Invoke the protected method via reflection
        // ---------------------------------------------------------------
        java.lang.reflect.Method m = SMTPAppenderBase.class
                .getDeclaredMethod("updateMimeMsg",
                        MimeMessage.class,
                        CyclicBuffer.class,
                        Object.class);
        m.setAccessible(true);
        m.invoke(appender, mimeMsg, buffer, lastEvent);

        // ---------------------------------------------------------------
        // 4. Verify that the MimeMessage has been populated correctly
        // ---------------------------------------------------------------
        // Subject must come from the subject layout
        assertEquals("TestSubject", mimeMsg.getSubject());

        // Content type must be the one reported by the layout
        assertTrue(mimeMsg.getContentType().toLowerCase().contains("text/plain"));

        // The body must contain the formatted events in order, each followed by a line separator
        Object contentObj = mimeMsg.getContent();
        assertTrue("Content should be a String", contentObj instanceof String);
        String content = (String) contentObj;

        // The expected content (layout does not add its own line separator, the appender does)
        String expected = "first line" + System.getProperty("line.separator")
                        + "second line" + System.getProperty("line.separator");
        assertEquals(expected, content);
    }
}
