package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConverterUtil_findTail_2_SBTest {

    @Test
    public void testFindTail() {
        // Create a chain of three converters: head -> middle -> tail
        @SuppressWarnings("unchecked")
        Converter<Object> head = (Converter<Object>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> middle = (Converter<Object>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> tail = (Converter<Object>) Mockito.mock(Converter.class);

        // Stub the getNext() calls to form the chain
        Mockito.when(head.getNext()).thenReturn(middle);
        Mockito.when(middle.getNext()).thenReturn(tail);
        Mockito.when(tail.getNext()).thenReturn(null);

        // Verify that findTail returns the last element (tail)
        Converter<Object> result = ConverterUtil.findTail(head);
        assertSame("The tail of the chain should be returned", tail, result);

        // Also verify that a null head yields a null result
        assertNull("findTail(null) should return null", ConverterUtil.findTail(null));
    }
}
