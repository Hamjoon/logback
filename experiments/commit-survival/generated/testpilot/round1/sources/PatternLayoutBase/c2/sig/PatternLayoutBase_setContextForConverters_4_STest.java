package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PatternLayoutBase_setContextForConverters_4_STest {

    /**
     * A concrete PatternLayoutBase that exposes the protected
     * {@code setContextForConverters} method for testing.
     */
    private static class TestLayout extends PatternLayoutBase<Object> {
        void exposeSetContextForConverters(Converter<Object> head) {
            super.setContextForConverters(head);
        }
    }

    /**
     * Simple Converter implementation that records the Context it receives.
     */
    private static class RecordingConverter extends Converter<Object> {
        Context receivedContext;

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public String convert(Object event) {
            return null;
        }

        @Override
        public void setContext(Context context) {
            this.receivedContext = context;
            super.setContext(context);
        }
    }

    @Test
    public void testSetContextForConverters() {
        // Arrange: mock Context and a chain of three converters
        Context mockContext = Mockito.mock(Context.class);
        RecordingConverter c1 = new RecordingConverter();
        RecordingConverter c2 = new RecordingConverter();
        RecordingConverter c3 = new RecordingConverter();

        // Link the converters (c1 -> c2 -> c3)
        c1.setNext(c2);
        c2.setNext(c3);

        // Create layout and assign the mock context
        TestLayout layout = new TestLayout();
        layout.setContext(mockContext);

        // Act: invoke the protected method via the public wrapper
        layout.exposeSetContextForConverters(c1);

        // Assert: each converter should have received the same context
        assertSame("First converter should receive the layout's context", mockContext, c1.receivedContext);
        assertSame("Second converter should receive the layout's context", mockContext, c2.receivedContext);
        assertSame("Third converter should receive the layout's context", mockContext, c3.receivedContext);

        // Also verify that calling the method with a null head does not throw
        layout.exposeSetContextForConverters(null);
    }
}
