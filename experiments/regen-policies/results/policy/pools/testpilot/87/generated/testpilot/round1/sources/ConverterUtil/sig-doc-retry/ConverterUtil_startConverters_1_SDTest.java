package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class ConverterUtil_startConverters_1_SDTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testStartConverters() {
        // Create a mock chain of two converters
        Converter<Object> head = (Converter<Object>) mock(Converter.class);
        Converter<Object> second = (Converter<Object>) mock(Converter.class);

        // Stub the getNext() calls to form a chain: head -> second -> null
        when(head.getNext()).thenReturn(second);
        when(second.getNext()).thenReturn(null);

        // Invoke the method under test
        ConverterUtil.startConverters(head);

        // Verify that start() was called on each converter exactly once
        verify((LifeCycle) head, times(1)).start();
        verify((LifeCycle) second, times(1)).start();

        // Ensure no other interactions occurred
        verifyNoMoreInteractions(head, second);
    }
}
