package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ConverterUtil_startConverters_1_SDTest {

    @Test
    public void testStartConverters() {
        // Create a chain of three mock converters that also implement LifeCycle
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class, withSettings().extraInterfaces(LifeCycle.class));
        @SuppressWarnings("unchecked")
        Converter<Object> middle = mock(Converter.class, withSettings().extraInterfaces(LifeCycle.class));
        @SuppressWarnings("unchecked")
        Converter<Object> tail = mock(Converter.class, withSettings().extraInterfaces(LifeCycle.class));

        // Wire the chain: head -> middle -> tail -> null
        when(head.getNext()).thenReturn(middle);
        when(middle.getNext()).thenReturn(tail);
        when(tail.getNext()).thenReturn(null);

        // Invoke the method under test
        ConverterUtil.startConverters(head);

        // Verify that start() was called exactly once on each converter in the chain
        verify((LifeCycle) head, times(1)).start();
        verify((LifeCycle) middle, times(1)).start();
        verify((LifeCycle) tail, times(1)).start();

        // Ensure no other interactions occurred
        verifyNoMoreInteractions(head, middle, tail);
    }
}
