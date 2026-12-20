package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConverterUtil#findTail(Converter)}.
 */
public class ConverterUtil_findTail_2_STest {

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

        // Also verify that a single‑element chain returns itself
        Mockito.when(tail.getNext()).thenReturn(null); // already null, just explicit
        Converter<Object> singleResult = ConverterUtil.findTail(tail);
        assertSame("A solitary converter should be its own tail", tail, singleResult);

        // Finally, a null head should yield null
        assertNull("Null head should produce null tail", ConverterUtil.findTail(null));
    }
}
