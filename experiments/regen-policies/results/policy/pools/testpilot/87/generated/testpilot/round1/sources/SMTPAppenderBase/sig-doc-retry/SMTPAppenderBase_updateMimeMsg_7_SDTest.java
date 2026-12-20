package ch.qos.logback.core.net;

import ch.qos.logback.classic.PatternLayout;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import javax.mail.Session;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

import static org.junit.Assert.*;

public class SMTPAppenderBase_updateMimeMsg_7_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that supplies the
     * abstract configuration methods required for the test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<ILoggingEvent> {

        @Override
        public String getSubject() {
            return "TestSubject";
        }

        @Override
        public String getFrom() {
            return "from@example.com";
        }

        @Override
        public String getTo() {
            return "to@example.com";
        }

        @Override
        public String getSMTPHost() {
            // The host is never contacted in this test – any non‑null value works.
            return "localhost";
        }

        /**
         * The {@code SMTPAppenderBase} requires a concrete {@code PatternLayout}
         * implementation for the “to” address pattern.  For the purpose of this
         * test a simple {@link PatternLayout} that does not perform any formatting
         * is sufficient.
         */
        @Override
        protected PatternLayoutBase<ILoggingEvent> makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            layout.setContext(getContext());
            layout.start();
            return layout;
        }

        // The remaining abstract methods are not used by {@code updateMimeMsg}
        // and can stay as defaults.
    }

    @Test
    public void testUpdateMimeMsg() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a concrete appender instance and a dummy JavaMail session.
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        // start() initialises the internal state (e.g., layout) as in real usage.
        appender.start();

        Session session = Session.getInstance(new Properties());
        MimeMessage mimeMsg = new MimeMessage(session);

        // ---------------------------------------------------------------
        // 2. Create a LoggingEvent that will be the "lastEventObject".
        // ---------------------------------------------------------------
        String threadName = "testThread";
        LoggingEvent event = new LoggingEvent(
                "fqcn",                     // logger FQCN (unused here)
                null,                       // Logger (null is fine for this test)
                ch.qos.logback.classic.Level.INFO,
                "test message",
                null,                       // throwable
                null);                      // argument array
        event.setThreadName(threadName);

        // ---------------------------------------------------------------
        // 3. Populate a CyclicBuffer with the event (size 10 is arbitrary).
        // ---------------------------------------------------------------
        CyclicBuffer<ILoggingEvent> cb = new CyclicBuffer<>(10);
        cb.add(event);

        // ---------------------------------------------------------------
        // 4. Invoke the protected updateMimeMsg method via reflection.
        // ---------------------------------------------------------------
        java.lang.reflect.Method updateMethod = SMTPAppenderBase.class
                .getDeclaredMethod("updateMimeMsg",
                        MimeMessage.class,
                        CyclicBuffer.class,
                        Object.class);
        updateMethod.setAccessible(true);
        updateMethod.invoke(appender, mimeMsg, cb, event);

        // ---------------------------------------------------------------
        // 5. Verify that the MimeMessage has been populated as expected.
        // ---------------------------------------------------------------
        // Subject must match the value returned by getSubject()
        assertEquals("TestSubject", mimeMsg.getSubject());

        // From address must be set to the value returned by getFrom()
        InternetAddress[] fromAddrs = (InternetAddress[]) mimeMsg.getFrom();
        assertNotNull("From address should not be null", fromAddrs);
        assertEquals(1, fromAddrs.length);
        assertEquals("from@example.com", fromAddrs[0].getAddress());

        // The custom header "X-Logback-Thread" should contain the thread name
        // of the last logging event.
        String[] threadHeaders = mimeMsg.getHeader("X-Logback-Thread");
        assertNotNull("X-Logback-Thread header should be present", threadHeaders);
        assertEquals(1, threadHeaders.length);
        assertEquals(threadName, threadHeaders[0]);

        // Clean up
        appender.stop();
    }
}
