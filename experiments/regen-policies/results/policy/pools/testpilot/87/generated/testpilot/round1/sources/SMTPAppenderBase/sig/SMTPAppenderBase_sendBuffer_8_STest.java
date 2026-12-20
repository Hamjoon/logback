package ch.qos.logback.core.net;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.net.SMTPAppender;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_sendBuffer_8_STest {

    /**
     * A thin wrapper around {@link SMTPAppender} that makes {@code sendBuffer}
     * publicly accessible and captures the message that would be sent.
     */
    private static class TestSMTPAppender extends SMTPAppender {

        String capturedMessage = null;

        @Override
        protected void send(String message) {
            // Instead of really sending an e‑mail, just capture the message.
            this.capturedMessage = message;
        }

        /** Expose the protected {@code sendBuffer} for testing. */
        public void publicSendBuffer(CyclicBuffer<ILoggingEvent> cb,
                                    ILoggingEvent lastEventObject) {
            super.sendBuffer(cb, lastEventObject);
        }
    }

    @Test
    public void testSendBuffer() {
        // --------------------------------------------------------------------
        // 1. Build a very small layout that adds a header, formats each event
        //    as its raw message plus a newline, and adds a footer.
        // --------------------------------------------------------------------
        LayoutBase<ILoggingEvent> layout = new LayoutBase<ILoggingEvent>() {
            @Override
            public String doLayout(ILoggingEvent event) {
                return event.getFormattedMessage() + "\n";
            }
        };
        layout.setHeader("===HEADER===\n");
        layout.setFooter("===FOOTER===\n");
        layout.start();

        // --------------------------------------------------------------------
        // 2. Create the test appender and plug the layout into it.
        // --------------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setLayout(layout);
        // Minimal required configuration – the concrete SMTPAppender supplies
        // default values for the other abstract methods.
        appender.setFrom("from@example.com");
        appender.setTo("to@example.com");
        appender.setSubject("TestSubject");
        appender.setSMTPHost("localhost");
        appender.start(); // start the appender so that internal state is ready

        // --------------------------------------------------------------------
        // 3. Prepare a CyclicBuffer with a few logging events.
        // --------------------------------------------------------------------
        CyclicBuffer<ILoggingEvent> buffer = new CyclicBuffer<>(5);
        Logger logger = (Logger) org.slf4j.LoggerFactory.getLogger("testLogger");

        LoggingEvent ev1 = new LoggingEvent(
                Logger.FQCN, logger, ch.qos.logback.classic.Level.INFO,
                "first message", null, null);
        LoggingEvent ev2 = new LoggingEvent(
                Logger.FQCN, logger, ch.qos.logback.classic.Level.WARN,
                "second message", null, null);
        LoggingEvent ev3 = new LoggingEvent(
                Logger.FQCN, logger, ch.qos.logback.classic.Level.ERROR,
                "third message", null, null);

        buffer.add(ev1);
        buffer.add(ev2);
        buffer.add(ev3);

        // --------------------------------------------------------------------
        // 4. Invoke the method under test.
        // --------------------------------------------------------------------
        appender.publicSendBuffer(buffer, ev3);

        // --------------------------------------------------------------------
        // 5. Verify that the captured message contains header, all formatted
        //    events (in order), and footer.
        // --------------------------------------------------------------------
        assertNotNull("The message should have been captured", appender.capturedMessage);
        String msg = appender.capturedMessage;

        // Header must be first
        assertTrue("Message should start with the header", msg.startsWith("===HEADER===\n"));

        // All three events must appear in order
        assertTrue("Message should contain first event", msg.contains("first message\n"));
        assertTrue("Message should contain second event", msg.contains("second message\n"));
        assertTrue("Message should contain third event", msg.contains("third message\n"));
        // Ensure ordering (simple check by index)
        assertTrue("Events should appear in the order they were added",
                msg.indexOf("first message\n") < msg.indexOf("second message\n") &&
                msg.indexOf("second message\n") < msg.indexOf("third message\n"));

        // Footer must be last (ignoring possible trailing newline)
        assertTrue("Message should end with the footer",
                msg.trim().endsWith("===FOOTER==="));
    }
}
