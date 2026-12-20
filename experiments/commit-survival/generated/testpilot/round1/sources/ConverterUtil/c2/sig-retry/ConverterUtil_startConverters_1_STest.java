package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import org.junit.Test;
import org.mockito.Mockito;

public class ConverterUtil_startConverters_1_STest {

    @Test
    public void testStartConverters() {
        // Create a chain of three mock converters
        @SuppressWarnings("unchecked")
        Converter<Object> c1 = (Converter<Object>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> c2 = (Converter<Object>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> c3 = (Converter<Object>) Mockito.mock(Converter.class);

        // Wire the linked list: c1 -> c2 -> c3 -> null
        Mockito.when(c1.getNext()).thenReturn(c2);
        Mockito.when(c2.getNext()).thenReturn(c3);
        Mockito.when(c3.getNext()).thenReturn(null);

        // Invoke the method under test
        ConverterUtil.startConverters(c1);

        // Verify that start() was called exactly once on each converter
        Mockito.verify(c1, Mockito.times(1)).start();
        Mockito.verify(c2, Mockito.times(1)).start();
        Mockito.verify(c3, Mockito.times(1)).start();

        // Ensure no other interactions occurred
        Mockito.verifyNoMoreInteractions(c1, c2, c3);

        // Also verify that a null head is tolerated (no exception should be thrown)
        ConverterUtil.startConverters(null);
    }
}
