package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Test for {@link PatternLayoutBase#setContextForConverters(Converter)}.
 */
public class PatternLayoutBase_setContextForConverters_4_SBTest {

    /**
     * Concrete subclass exposing the protected method for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            return null; // not needed for this test
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // Return an empty map – the actual contents are irrelevant for this test.
            return new HashMap<>();
        }

        public void exposeSetContextForConverters(Converter<Object> head) {
            super.setContextForConverters(head);
        }
    }

    /**
     * Minimal concrete converter used to build a chain.
     */
    private static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not needed for this test
        }
    }

    @Test
    public void testSetContextForConverters() {
        // Arrange: mock a Context and build a two‑node converter chain
        Context mockContext = Mockito.mock(Context.class);
        DummyConverter head = new DummyConverter();
        DummyConverter child = new DummyConverter();
        head.setNext(child); // link the chain

        // Create the layout and inject the mocked Context
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);

        // Act: invoke the protected method via the public wrapper
        layout.exposeSetContextForConverters(head);

        // Assert: both converters in the chain should have received the same Context
        assertSame("Head converter should have the layout's context",
                mockContext, head.getContext());
        assertSame("Child converter should have the layout's context",
                mockContext, child.getContext());
    }
}
