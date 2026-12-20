package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.layout.PatternLayout;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_start_1_SDTest {

    /**
     * Concrete subclass that supplies the only abstract method required by
     * {@link SMTPAppenderBase}.  All other behaviour is inherited unchanged.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // a very small, never‑used implementation – the test never triggers
            // the creation of a “to” pattern layout, but the method must exist.
            PatternLayout<Object> pl = new PatternLayout<>();
            pl.setPattern(pattern);
            pl.start();
            return pl;
        }
    }

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1. Happy‑path: all mandatory properties are supplied.
        // -----------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        // required SMTP configuration
        appender.setSMTPHost("localhost");
        appender.setFrom("sender@example.com");
        // the base class expects a comma‑separated list of recipients
        appender.addTo("receiver@example.com");
        appender.setSubject("Test mail");

        // a minimal Layout implementation
        Layout<Object> layout = new Layout<Object>() {
            @Override public String doLayout(Object event) { return "msg"; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public String getContentType() { return "text/plain"; }
            @Override public String getFileHeader() { return null; }
            @Override public String getFileFooter() { return null; }
        };
        appender.setLayout(layout);

        // a minimal EventEvaluator implementation
        EventEvaluator<Object> evaluator = new EventEvaluator<Object>() {
            @Override public boolean evaluate(Object event) throws EvaluationException { return true; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void setName(String name) {}
        };
        appender.setEvaluator(evaluator);

        // buffer size – the value we will later verify
        final int bufferSize = 12;
        appender.setBufferSize(bufferSize);

        // invoke start()
        appender.start();

        // the appender should be marked as started
        assertTrue("Appender should be started when all required fields are set", appender.isStarted());

        // a CyclicBufferTracker must have been created
        CyclicBufferTracker<Object> tracker = appender.getCyclicBufferTracker();
        assertNotNull("CyclicBufferTracker must be non‑null after start()", tracker);

        // the underlying CyclicBuffer must have the configured size
        CyclicBuffer<Object> cyclicBuffer = tracker.getCyclicBuffer();
        assertNotNull("CyclicBuffer inside the tracker must be non‑null", cyclicBuffer);
        assertEquals("CyclicBuffer size must match the configured bufferSize",
                bufferSize, cyclicBuffer.getMaxSize());

        // -----------------------------------------------------------------
        // 2. Failure path: missing mandatory Layout – appender must NOT start.
        // -----------------------------------------------------------------
        TestSMTPAppender brokenAppender = new TestSMTPAppender();

        // supply everything except the layout
        brokenAppender.setSMTPHost("localhost");
        brokenAppender.setFrom("sender@example.com");
        brokenAppender.addTo("receiver@example.com");
        brokenAppender.setSubject("Test mail");
        brokenAppender.setEvaluator(evaluator);
        brokenAppender.setBufferSize(bufferSize);

        // invoke start()
        brokenAppender.start();

        // without a layout the appender must stay stopped
        assertFalse("Appender should NOT be started when layout is missing", brokenAppender.isStarted());
        // and no tracker should be created
        assertNull("CyclicBufferTracker must be null when start fails", brokenAppender.getCyclicBufferTracker());
    }
}
