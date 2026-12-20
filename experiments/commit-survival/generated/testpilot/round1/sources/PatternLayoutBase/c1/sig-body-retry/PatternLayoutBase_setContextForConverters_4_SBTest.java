package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for the protected {@code setContextForConverters} method of {@link PatternLayoutBase}.
 */
public class PatternLayoutBase_setContextForConverters_4_SBTest {

    /**
     * Concrete subclass exposing the protected method for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {
        @Override
        public String doLayout(String event) {
            // No actual layout needed for this test.
            return null;
        }

        /** Exposes the protected method so the test can invoke it. */
        void exposeSetContextForConverters(Converter<String> head) {
            super.setContextForConverters(head);
        }

        /** Required abstract method – we don't need any converters for this test. */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }
    }

    /**
     * Simple concrete converter that records the context set on it.
     */
    private static class MyConverter extends Converter<String> {
        @Override
        protected String convert(String event) {
            // No conversion needed for this test.
            return null;
        }

        /** Expose the (possibly protected) ContextAwareBase#getContext() as public. */
        @Override
        public Context getContext() {
            return super.getContext();
        }
    }

    @Test
    public void testSetContextForConverters() {
        // Arrange: mock context and layout instance
        Context mockContext = Mockito.mock(Context.class);
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);

        // Build a small converter chain: head -> tail
        MyConverter head = new MyConverter();
        MyConverter tail = new MyConverter();
        head.setNext(tail);

        // Pre‑condition: converters have no context
        assertNull("Head converter should start with null context", head.getContext());
        assertNull("Tail converter should start with null context", tail.getContext());

        // Act: invoke the method under test
        layout.exposeSetContextForConverters(head);

        // Assert: both converters now hold the layout's context
        assertSame("Head converter should receive the layout's context",
                mockContext, head.getContext());
        assertSame("Tail converter should receive the layout's context",
                mockContext, tail.getContext());

        // Additional check: passing a null head should be a no‑op and not throw
        layout.exposeSetContextForConverters(null);
        // No exception means the test passes for the null case.
    }
}
