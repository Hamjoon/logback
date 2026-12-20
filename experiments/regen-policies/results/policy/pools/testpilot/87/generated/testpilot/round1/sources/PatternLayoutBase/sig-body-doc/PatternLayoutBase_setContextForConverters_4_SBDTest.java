package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PatternLayoutBase_setContextForConverters_4_SBDTest {

    @Test
    public void testSetContextForConverters() {
        // Mock a Context that will be supplied to the layout
        Context mockContext = Mockito.mock(Context.class);

        // Create a concrete instance of the abstract PatternLayoutBase
        PatternLayoutBase<String> layout = new PatternLayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                return null; // not needed for this test
            }
        };
        // Attach the mocked context to the layout
        layout.setContext(mockContext);

        // Mock two Converter instances to form a simple linked list
        @SuppressWarnings("unchecked")
        Converter<String> head = (Converter<String>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<String> next = (Converter<String>) Mockito.mock(Converter.class);

        // Wire the converters together (head -> next -> null)
        Mockito.when(head.getNext()).thenReturn(next);
        Mockito.when(next.getNext()).thenReturn(null);

        // Invoke the protected method under test
        layout.setContextForConverters(head);

        // Verify that each converter received the same Context instance
        Mockito.verify(head).setContext(mockContext);
        Mockito.verify(next).setContext(mockContext);
    }
}
