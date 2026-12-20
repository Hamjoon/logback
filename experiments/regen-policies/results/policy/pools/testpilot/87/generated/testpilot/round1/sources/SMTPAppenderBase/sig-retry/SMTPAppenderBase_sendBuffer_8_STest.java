package ch.qos.logback.core.net;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.EventEvaluator;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Fixed test for {@link SMTPAppenderBase#sendBuffer}.
 *
 * <p>This version avoids any dependency on {@code logback‑classic}.  It
 * creates a concrete subclass of {@link SMTPAppenderBase} that works with
 * simple {@code String} events, supplies the minimal abstract method
 * implementations required by the base class, and captures the message
 * that would be sent.</p>
 */
public class SMTPAppenderBase_sendBuffer_8_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that works
     * with {@code String} events.  All abstract configuration methods return
     * harmless dummy values.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        /** Captured message instead of actually sending an e‑mail. */
        String capturedMessage = null;

        @Override
        protected void send(String message) {
            // Capture the message for later verification.
            this.capturedMessage = message;
        }

        /** Expose the protected {@code sendBuffer} for testing. */
        public void publicSendBuffer(CyclicBuffer<String> cb, String lastEventObject) {
            super.sendBuffer(cb, lastEventObject);
        }

        /* -----------------------------------------------------------------
         *  The following abstract methods are required by the base class.
         *  They return static dummy values that are sufficient for the
         *  {@code sendBuffer} logic (which does not use them).
         * ----------------------------------------------------------------- */

        @Override
        protected String getSubject() {
            return "TestSubject";
        }

        @Override
        protected String getFrom() {
            return "from@example.com";
        }

        @Override
        protected String getTo() {
            return "to@example.com";
        }

        @Override
        protected String getSMTPHost() {
            return "localhost";
        }

        @Override
        protected int getSMTPPort() {
            return 25;
        }

        @Override
        protected String getUsername() {
            return null;
        }

        @Override
        protected String getPassword() {
            return null;
        }

        @Override
        protected boolean getSSL() {
            return false;
        }

        @Override
        protected boolean getSTARTTLS() {
            return false;
        }

        @Override
        public EventEvaluator<String> getEvaluator() {
            // No evaluation needed for this test.
            return null;
        }
    }

    @Test
    public void testSendBuffer() {
        // --------------------------------------------------------------------
        // 1. Build a tiny layout that adds a header, formats each event
        //    (a simple String) with a newline, and adds a footer.
        // --------------------------------------------------------------------
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                return event + "\n";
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
        // Minimal required configuration – the concrete subclass supplies
        // default values for the other abstract methods.
        appender.start(); // initialise internal state

        // --------------------------------------------------------------------
        // 3. Prepare a CyclicBuffer with a few simple string events.
        // --------------------------------------------------------------------
        CyclicBuffer<String> buffer = new CyclicBuffer<>(5);
        buffer.add("first message");
        buffer.add("second message");
        buffer.add("third message");

        // --------------------------------------------------------------------
        // 4. Invoke the method under test.
        // --------------------------------------------------------------------
        appender.publicSendBuffer(buffer, "third message");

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
