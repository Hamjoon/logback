package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.layout.PatternLayout;
import ch.qos.logback.core.layout.PatternLayoutBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link SMTPAppenderBase#append(Object)}.
 * The test creates a concrete subclass of {@code SMTPAppenderBase},
 * injects a mocked {@link EventEvaluator} that always returns {@code true},
 * and verifies that the protected {@code sendBuffer} method is invoked
 * when an event is appended.
 */
public class SMTPAppenderBase_append_2_SDTest {

    /**
     * Concrete implementation of {@code SMTPAppenderBase} that records
     * whether {@code sendBuffer} has been called.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<DeferredProcessingAware> {

        boolean sendBufferCalled = false;

        @Override
        protected void sendBuffer(CyclicBuffer<DeferredProcessingAware> cb) {
            // Record the invocation – the real implementation would send e‑mail.
            sendBufferCalled = true;
        }

        // The abstract method {@code getSubject} is required by the concrete class.
        @Override
        public String getSubject() {
            return "Test Subject";
        }

        // Required abstract method – we provide a minimal PatternLayout implementation.
        @Override
        protected PatternLayoutBase<DeferredProcessingAware> makeNewToPatternLayout(String pattern) {
            PatternLayout<DeferredProcessingAware> pl = new PatternLayout<>();
            pl.setPattern(pattern);
            pl.setContext(getContext());
            pl.start();
            return pl;
        }
    }

    @Test
    public void testAppend() {
        // Mock an evaluator that always evaluates to true.
        @SuppressWarnings("unchecked")
        EventEvaluator<DeferredProcessingAware> evaluator = Mockito.mock(EventEvaluator.class);
        DeferredProcessingAware event = Mockito.mock(DeferredProcessingAware.class);
        Mockito.when(evaluator.evaluate(event)).thenReturn(true);

        // Mock a layout – its behaviour is irrelevant for this test.
        @SuppressWarnings("unchecked")
        Layout<DeferredProcessingAware> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.doLayout(event)).thenReturn("formatted message");

        // Create the concrete appender and configure the minimal required properties.
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setEvaluator(evaluator);
        appender.setLayout(layout);
        appender.setBufferSize(5);
        // SMTPAppenderBase requires a host, from and to addresses to start successfully.
        appender.setSMTPHost("localhost");
        appender.setFrom("test@example.com");
        appender.setTo("receiver@example.com");
        appender.start();

        // Ensure the appender started correctly.
        assertTrue("Appender should be started", appender.isStarted());

        // Append the event – this should trigger sendBuffer because the evaluator returns true.
        appender.append(event);

        // Verify that sendBuffer was indeed called.
        assertTrue("sendBuffer should have been invoked", appender.sendBufferCalled);
    }
}
