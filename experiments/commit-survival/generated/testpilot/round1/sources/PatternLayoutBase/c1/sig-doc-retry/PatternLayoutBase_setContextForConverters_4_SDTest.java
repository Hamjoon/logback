package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;

public class PatternLayoutBase_setContextForConverters_4_SDTest {

    /**
     * Simple concrete {@link Converter} implementation used for spying.
     */
    private static class TestConverter extends Converter<Object> {
        @Override
        protected String convert(Object event) {
            return null; // conversion not needed for this test
        }
    }

    @Test
    public void testSetContextForConverters() {
        // Mock the Context that will be injected into the layout
        Context mockContext = Mockito.mock(Context.class);

        // Create a concrete PatternLayoutBase instance – we need to implement the two abstract methods.
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            protected Converter<Object> getConverter(String name) {
                return null; // not used in this test
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                return new HashMap<>(); // empty map is sufficient for the test
            }
        };
        layout.setContext(mockContext);

        // Build a chain of two spy converters: head -> next -> null
        TestConverter realHead = new TestConverter();
        TestConverter realNext = new TestConverter();

        TestConverter head = spy(realHead);
        TestConverter next = spy(realNext);

        // Stub the linked‑list navigation
        doReturn(next).when(head).getNext();
        doReturn(null).when(next).getNext();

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
