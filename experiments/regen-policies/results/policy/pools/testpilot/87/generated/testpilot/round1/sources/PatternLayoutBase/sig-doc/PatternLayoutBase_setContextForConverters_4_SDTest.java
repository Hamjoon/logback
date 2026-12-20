package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class PatternLayoutBase_setContextForConverters_4_SDTest {

    /**
     * Subclass that exposes the protected {@code setContextForConverters} method.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        void invokeSetContextForConverters(Converter<Object> head) {
            // call the protected method from the superclass
            super.setContextForConverters(head);
        }
    }

    @Test
    public void testSetContextForConverters() {
        // Arrange: create a layout and a mock Context
        TestPatternLayout layout = new TestPatternLayout();
        Context mockContext = mock(Context.class);
        layout.setContext(mockContext);

        // Create a chain of two mock converters
        @SuppressWarnings("unchecked")
        Converter<Object> head = (Converter<Object>) mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> next = (Converter<Object>) mock(Converter.class);

        // Wire the linked list: head -> next -> null
        when(head.getNext()).thenReturn(next);
        when(next.getNext()).thenReturn(null);

        // Act: invoke the method under test
        layout.invokeSetContextForConverters(head);

        // Assert: each converter in the chain received the same Context
        verify(head, times(1)).setContext(mockContext);
        verify(next, times(1)).setContext(mockContext);

        // No other interactions should have occurred
        verifyNoMoreInteractions(head, next, mockContext);
    }
}
