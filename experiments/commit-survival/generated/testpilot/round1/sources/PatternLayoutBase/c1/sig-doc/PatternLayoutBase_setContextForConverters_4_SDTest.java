package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class PatternLayoutBase_setContextForConverters_4_SDTest {

    @Test
    public void testSetContextForConverters() {
        // Mock the Context that will be injected into the layout
        Context mockContext = Mockito.mock(Context.class);

        // Create a simple concrete PatternLayoutBase instance (the abstract method is irrelevant for this test)
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            protected Converter<Object> getConverter(String name) {
                return null; // not used in this test
            }
        };
        layout.setContext(mockContext);

        // Build a chain of two mock converters: head -> next -> null
        @SuppressWarnings("unchecked")
        Converter<Object> head = (Converter<Object>) mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> next = (Converter<Object>) mock(Converter.class);

        // Define the linked‑list navigation
        when(head.getNext()).thenReturn(next);
        when(next.getNext()).thenReturn(null);

        // Invoke the protected method (accessible because the test resides in the same package)
        layout.setContextForConverters(head);

        // Verify that each converter in the chain received the layout's context
        verify(head, times(1)).setContext(mockContext);
        verify(next, times(1)).setContext(mockContext);

        // Ensure no other interactions occurred on the converters
        verifyNoMoreInteractions(head, next);

        // Additionally, calling the method with a null head must be a no‑op and not throw
        layout.setContextForConverters(null);
    }
}
