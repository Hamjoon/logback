package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getToList_6_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code getToList()}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public void start() {
            // No‑op for the test
        }

        @Override
        public void stop() {
            // No‑op for the test
        }

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for the test
        }
    }

    @Test
    public void testGetToList() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the list should be empty
        assertTrue("Initial toList should be empty", appender.getToList().isEmpty());

        // Set a comma‑separated list of recipients
        appender.setTo("alice@example.com, bob@example.com");

        // Verify that getToList reflects the values we set
        List<String> toList = appender.getToList();
        assertEquals("Expected two recipients after setTo", 2, toList.size());
        assertEquals("First recipient mismatch", "alice@example.com", toList.get(0).trim());
        assertEquals("Second recipient mismatch", "bob@example.com", toList.get(1).trim());
    }
}
