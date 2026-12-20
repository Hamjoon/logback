package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ConverterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConverterUtil#findTail(Converter)}.
 */
public class ConverterUtil_findTail_2_SBTest {

    @Test
    public void testFindTail() {
        // Create a chain of three mock converters: head -> middle -> tail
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
        assertThat("The tail of the chain should be returned", result, sameInstance(tail));

        // Edge case: when the head is null the method should return null
        assertThat("Null head should yield null tail", ConverterUtil.findTail(null), is(nullValue()));
    }
}
