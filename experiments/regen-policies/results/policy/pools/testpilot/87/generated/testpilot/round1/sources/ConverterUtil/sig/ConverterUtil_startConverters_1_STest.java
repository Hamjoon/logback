package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import org.mockito.InOrder;

public class ConverterUtil_startConverters_1_STest {

    @Test
    public void testStartConverters() {
        // Create a chain of three mock converters
        Converter<Object> c1 = Mockito.mock(Converter.class);
        Converter<Object> c2 = Mockito.mock(Converter.class);
        Converter<Object> c3 = Mockito.mock(Converter.class);

        // Stub the linked‑list navigation used by startConverters
        Mockito.when(c1.getNext()).thenReturn(c2);
        Mockito.when(c2.getNext()).thenReturn(c3);
        Mockito.when(c3.getNext()).thenReturn(null);

        // Call the method under test
        ConverterUtil.startConverters(c1);

        // Verify that start() was invoked on each converter, in order
        InOrder inOrder = Mockito.inOrder(c1, c2, c3);
        inOrder.verify(c1).start();
        inOrder.verify(c2).start();
        inOrder.verify(c3).start();

        // Ensure no other interactions occurred
        Mockito.verifyNoMoreInteractions(c1, c2, c3);
    }
}
