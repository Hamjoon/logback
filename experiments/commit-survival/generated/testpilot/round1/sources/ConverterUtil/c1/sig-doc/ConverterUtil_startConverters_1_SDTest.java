package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ConverterUtil_startConverters_1_SDTest {

    @Test
    public void testStartConverters() {
        // Create a chain of three mock converters
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> middle = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> tail = mock(Converter.class);

        // Wire the chain: head -> middle -> tail -> null
        when(head.getNext()).thenReturn(middle);
        when(middle.getNext()).thenReturn(tail);
        when(tail.getNext()).thenReturn(null);

        // Invoke the method under test
        ConverterUtil.startConverters(head);

        // Verify that start() was called exactly once on each converter in the chain
        verify(head, times(1)).start();
        verify(middle, times(1)).start();
        verify(tail, times(1)).start();

        // Ensure no other interactions occurred
        verifyNoMoreInteractions(head, middle, tail);
    }
}
