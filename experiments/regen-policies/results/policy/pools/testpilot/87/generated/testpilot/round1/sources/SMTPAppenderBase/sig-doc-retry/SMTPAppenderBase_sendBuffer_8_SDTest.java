package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;

import java.io.IOException;
import java.util.Properties;

import static org.junit.Assert.*;

public class SMTPAppenderBase_sendBuffer_8_SDTest {

    /**
     * A minimal concrete subclass of {@link SMTPAppenderBase} that captures the
     * {@link MimeMessage} that would be sent.  The {@code sendMessage} method is
     * overridden so that no real network activity occurs.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        private MimeMessage capturedMessage;

        TestSMTPAppender() {
            // a dummy Session – the transport will never be used because we
            // override {@code sendMessage}
            setSession(Session.getInstance(new Properties()));
        }

        @Override
        protected void sendMessage(MimeMessage message) throws MessagingException {
            // simply keep a reference for the test to inspect
            this.capturedMessage = message;
        }

        MimeMessage getCapturedMessage() {
            return capturedMessage;
        }

        /* --------------------------------------------------------------------
         * The abstract methods required by SMTPAppenderBase.
         * -------------------------------------------------------------------- */

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            pl.setContext(getContext());
            pl.start();
            return pl;
        }

        @Override
        protected PatternLayout makeNewSubjectPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            pl.setContext(getContext());
            pl.start();
            return pl;
        }
    }

    @Test
    public void testSendBuffer() throws MessagingException, IOException {
        // --------------------------------------------------------------------
        // 1. Prepare a simple layout that prefixes each event with "L:" and a
        //    line separator.
        // --------------------------------------------------------------------
        Layout<String> layout = new Layout<String>() {
            @Override
            public String doLayout(String event) {
                return "L:" + event + CoreConstants.LINE_SEPARATOR;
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
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            public boolean isStarted() {
                return true;
            }

            @Override
            public String getContentType() {
                return "text/plain";
            }
        };

        // --------------------------------------------------------------------
        // 2. Build the appender, inject the layout and a fixed subject.
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setLayout(layout);
        appender.setSubject("TestSubject");
        // start() is required because the base class checks the started flag
        appender.start();

        // --------------------------------------------------------------------
        // 3. Fill a CyclicBuffer with three events.
        // --------------------------------------------------------------------
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("a");
        buffer.add("b");
        buffer.add("c"); // this will also be passed as lastEventObject

        // --------------------------------------------------------------------
        // 4. Invoke the method under test.
        // --------------------------------------------------------------------
        appender.sendBuffer(buffer, "c");

        // --------------------------------------------------------------------
        // 5. Verify that a MimeMessage was captured and that its content
        //    reflects the three formatted events in the correct order.
        // --------------------------------------------------------------------
        MimeMessage msg = appender.getCapturedMessage();
        assertNotNull("The message should have been captured", msg);
        assertEquals("Subject must be the one we set", "TestSubject", msg.getSubject());

        Object contentObj = msg.getContent();
        assertTrue("Message content should be a String", contentObj instanceof String);
        String content = (String) contentObj;

        // Expected lines (order matters)
        String[] expectedLines = {
                "L:a" + CoreConstants.LINE_SEPARATOR,
                "L:b" + CoreConstants.LINE_SEPARATOR,
                "L:c" + CoreConstants.LINE_SEPARATOR
        };
        // The content produced by SMTPAppenderBase concatenates the formatted
        // events without extra separators, so we simply check the sequence.
        int pos = 0;
        for (String line : expectedLines) {
            int idx = content.indexOf(line, pos);
            assertTrue("Line '" + line.trim() + "' should appear in order", idx >= 0);
            pos = idx + line.length();
        }

        // Also ensure no extra unexpected text is present (apart from possible
        // trailing newline added by the appender).
        assertTrue("Content should end with the last formatted event",
                content.trim().endsWith("L:c"));
    }
}
