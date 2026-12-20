package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_setContextForConverters_4_STest {

    /**
     * A concrete {@link PatternLayoutBase} that exposes the protected
     * {@code setContextForConverters} method for testing and provides a
     * minimal implementation of the required abstract method.
     */
    private static class TestLayout extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No default converters are needed for this test.
            return new HashMap<>();
        }

        /** Exposes the protected method so the test can call it. */
        void exposeSetContextForConverters(Converter<Object> head) {
            super.setContextForConverters(head);
        }
    }

    /**
     * Simple {@link Converter} implementation that does nothing but inherit
     * the {@link ContextAwareBase} behaviour. The test will verify that the
     * context set by {@code setContextForConverters} is stored in the
     * converter (via {@link #getContext()}).
     */
    private static class RecordingConverter extends Converter<Object> {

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
        assertSame("First converter should receive the layout's context",
                mockContext, c1.getContext());
        assertSame("Second converter should receive the layout's context",
                mockContext, c2.getContext());
        assertSame("Third converter should receive the layout's context",
                mockContext, c3.getContext());

        // Also verify that calling the method with a null head does not throw
        layout.exposeSetContextForConverters(null);
    }
}
