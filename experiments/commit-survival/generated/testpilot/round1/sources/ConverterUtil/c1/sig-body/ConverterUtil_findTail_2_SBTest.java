package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConverterUtil_findTail_2_SBTest {

    @Test
    public void testFindTail() {
        // ----- scenario 1: a chain of three converters -----
        @SuppressWarnings("unchecked")
        Converter<String> c1 = (Converter<String>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<String> c2 = (Converter<String>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<String> c3 = (Converter<String>) Mockito.mock(Converter.class);

        // set up the chain: c1 -> c2 -> c3 -> null
        Mockito.when(c1.getNext()).thenReturn(c2);
        Mockito.when(c2.getNext()).thenReturn(c3);
        Mockito.when(c3.getNext()).thenReturn(null);

        // verify that the tail is c3
        Converter<String> tail = ConverterUtil.findTail(c1);
        assertSame("The tail of a three‑element chain should be the last element", c3, tail);

        // ----- scenario 2: a single‑element chain -----
        @SuppressWarnings("unchecked")
        Converter<String> single = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(single.getNext()).thenReturn(null);

        Converter<String> tailSingle = ConverterUtil.findTail(single);
        assertSame("The tail of a single‑element chain should be the element itself", single, tailSingle);

        // ----- scenario 3: null head -----
        Converter<String> tailNull = ConverterUtil.findTail(null);
        assertNull("The tail of a null head should be null", tailNull);
    }
}
