package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code setContextForConverters} method of {@link PatternLayoutBase}.
 */
public class PatternLayoutBase_setContextForConverters_4_SBDTest {

    /**
     * A concrete {@link PatternLayoutBase} that exposes the protected
     * {@code setContextForConverters} method for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {
        void exposeSetContextForConverters(Converter<String> head) {
            // call the protected method from the superclass
            super.setContextForConverters(head);
        }

        @Override
        public String doLayout(String event) {
            // not needed for this test
            return null;
        }
    }

    /**
     * Simple {@link Converter} implementation that records the {@link Context}
     * it receives via {@code setContext}.
     */
    private static class DummyConverter extends Converter<String> {
        private Context receivedContext;

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void setContext(Context context) {
            this.receivedContext = context;
            super.setContext(context);
        }

        Context getReceivedContext() {
            return receivedContext;
        }
    }

    @Test
    public void testSetContextForConverters() {
        // Arrange: create a mock Context and a layout instance
        Context mockContext = Mockito.mock(Context.class);
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);

        // Build a small converter chain: head -> tail
        DummyConverter head = new DummyConverter();
        DummyConverter tail = new DummyConverter();
        head.setNext(tail); // link the chain

        // Act: invoke the protected method via the exposing subclass
        layout.exposeSetContextForConverters(head);

        // Assert: both converters must have received the same Context instance
        assertNotNull("Head converter should have received a context", head.getReceivedContext());
        assertNotNull("Tail converter should have received a context", tail.getReceivedContext());
        assertSame("Head converter should receive the layout's context", mockContext, head.getReceivedContext());
        assertSame("Tail converter should receive the layout's context", mockContext, tail.getReceivedContext());
    }
}
