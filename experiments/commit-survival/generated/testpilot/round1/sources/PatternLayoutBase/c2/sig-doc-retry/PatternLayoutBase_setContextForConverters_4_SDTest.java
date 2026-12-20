package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the protected {@code setContextForConverters} method of {@link PatternLayoutBase}.
 */
public class PatternLayoutBase_setContextForConverters_4_SDTest {

    /**
     * Simple concrete converter used for the test.
     */
    private static class DummyConverter extends Converter<Object> {

        @Override
        public String convert(Object event) {
            // No conversion logic needed for this test.
            return null;
        }

        /** Expose the protected {@code getContext()} method for assertions. */
        public Context getContextPublic() {
            return super.getContext();
        }
    }

    /**
     * Subclass that exposes the protected method for testing and provides the required
     * abstract {@code getDefaultConverterMap()} implementation.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        void exposeSetContextForConverters(Converter<Object> head) {
            super.setContextForConverters(head);
        }

        @Override
        protected Map<String, Class<? extends Converter<?>>> getDefaultConverterMap() {
            // For this test an empty map is sufficient.
            return new HashMap<>();
        }
    }

    @Test
    public void testSetContextForConverters() {
        // Arrange – create a mock Context and a layout that uses it.
        Context mockContext = Mockito.mock(Context.class);
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);

        // Create a chain of two converters.
        DummyConverter head = new DummyConverter();
        DummyConverter tail = new DummyConverter();
        head.setNext(tail); // link the converters

        // Act – invoke the method under test.
        layout.exposeSetContextForConverters(head);

        // Assert – both converters should have received the layout's context.
        assertSame("Head converter should have the layout's context",
                mockContext, head.getContextPublic());
        assertSame("Tail converter should have the layout's context",
                mockContext, tail.getContextPublic());
    }
}
