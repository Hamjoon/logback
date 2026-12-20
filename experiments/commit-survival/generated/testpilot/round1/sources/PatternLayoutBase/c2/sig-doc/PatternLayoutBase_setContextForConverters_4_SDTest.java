package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code setContextForConverters} method of {@link PatternLayoutBase}.
 */
public class PatternLayoutBase_setContextForConverters_4_SDTest {

    /**
     * Simple concrete converter used for the test.
     */
    private static class DummyConverter extends Converter<Object> {
        // No additional behaviour required.
    }

    /**
     * Subclass that exposes the protected method for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        void exposeSetContextForConverters(Converter<Object> head) {
            super.setContextForConverters(head);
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
                mockContext, head.getContext());
        assertSame("Tail converter should have the layout's context",
                mockContext, tail.getContext());
    }
}
