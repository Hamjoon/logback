package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConverterUtil#findTail(Converter)}.
 */
public class ConverterUtil_findTail_2_SBTest {

    @Test
    public void testFindTail() {
        // Create a chain of three mock converters: c1 -> c2 -> c3 -> null
        @SuppressWarnings("unchecked")
        Converter<Object> c1 = (Converter<Object>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> c2 = (Converter<Object>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> c3 = (Converter<Object>) Mockito.mock(Converter.class);

        Mockito.when(c1.getNext()).thenReturn(c2);
        Mockito.when(c2.getNext()).thenReturn(c3);
        Mockito.when(c3.getNext()).thenReturn(null);

        // The tail of the chain should be c3
        Converter<Object> tail = ConverterUtil.findTail(c1);
        assertSame("The tail of the chain should be the last converter (c3).", c3, tail);

        // Passing a null head should return null
        assertNull("findTail(null) should return null.", ConverterUtil.findTail(null));
    }
}
