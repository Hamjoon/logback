package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class ConverterUtil_startConverters_1_SDTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testStartConverters() {
        // Create a chain of three mock converters
        Converter<Object> c1 = (Converter<Object>) mock(Converter.class);
        Converter<Object> c2 = (Converter<Object>) mock(Converter.class);
        Converter<Object> c3 = (Converter<Object>) mock(Converter.class);

        // Stub the getNext() calls to form the chain: c1 -> c2 -> c3 -> null
        when(c1.getNext()).thenReturn(c2);
        when(c2.getNext()).thenReturn(c3);
        when(c3.getNext()).thenReturn(null);

        // Invoke the method under test
        ConverterUtil.startConverters(c1);

        // Verify that start() was called on each converter in the correct order
        InOrder inOrder = inOrder(c1, c2, c3);
        inOrder.verify(c1).start();
        inOrder.verify(c2).start();
        inOrder.verify(c3).start();

        // Ensure no other interactions occurred
        verifyNoMoreInteractions(c1, c2, c3);

        // Also verify that passing a null head does not throw an exception
        ConverterUtil.startConverters(null);
    }
}
