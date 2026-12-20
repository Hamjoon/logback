package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ConverterUtil#startConverters(Converter)}.
 */
public class ConverterUtil_startConverters_1_STest {

    @Test
    @SuppressWarnings("unchecked")
    public void testStartConverters() {
        // Create a chain of three mock converters
        Converter<String> c1 = Mockito.mock(Converter.class);
        Converter<String> c2 = Mockito.mock(Converter.class);
        Converter<String> c3 = Mockito.mock(Converter.class);

        // Stub the linked‑list navigation
        Mockito.when(c1.getNext()).thenReturn(c2);
        Mockito.when(c2.getNext()).thenReturn(c3);
        Mockito.when(c3.getNext()).thenReturn(null);

        // Call the method under test
        ConverterUtil.startConverters(c1);

        // Verify that start() was invoked on each converter exactly once
        Mockito.verify((LifeCycle) c1).start();
        Mockito.verify((LifeCycle) c2).start();
        Mockito.verify((LifeCycle) c3).start();

        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(c1, c2, c3);
    }
}
