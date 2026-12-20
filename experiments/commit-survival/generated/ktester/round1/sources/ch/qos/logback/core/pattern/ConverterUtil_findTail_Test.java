package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ConverterUtil_findTail_Test {

    private static Stream<Arguments> genericChainProvider() {
        // String chain: head0 -> head1 -> tail
        @SuppressWarnings("unchecked")
        Converter<String> stringHead = mock(Converter.class, "stringHead");
        @SuppressWarnings("unchecked")
        Converter<String> stringMid = mock(Converter.class, "stringMid");
        @SuppressWarnings("unchecked")
        Converter<String> stringTail = mock(Converter.class, "stringTail");
        when(stringHead.getNext()).thenReturn(stringMid);
        when(stringMid.getNext()).thenReturn(stringTail);
        when(stringTail.getNext()).thenReturn(null);
        // Integer chain: head -> tail (two nodes)
        @SuppressWarnings("unchecked")
        Converter<Integer> intHead = mock(Converter.class, "intHead");
        @SuppressWarnings("unchecked")
        Converter<Integer> intTail = mock(Converter.class, "intTail");
        when(intHead.getNext()).thenReturn(intTail);
        when(intTail.getNext()).thenReturn(null);
        return Stream.of(arguments("String‑typed chain (3 nodes) should return the last String converter", stringHead, stringTail), arguments("Integer‑typed chain (2 nodes) should return the last Integer converter", intHead, intTail));
    }

    @Test
    void findTail_returnsNullWhenHeadIsNull() {
        // Given
        Converter<Object> head = null;
        // When
        Converter<Object> tail = ConverterUtil.findTail(head);
        // Then
        assertNull(tail, "Tail of a null head should be null");
    }

    @Test
    void findTail_returnsHeadWhenSingleElement() {
        // Given a single converter whose getNext() returns null
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class);
        when(head.getNext()).thenReturn(null);
        // When
        Converter<Object> tail = ConverterUtil.findTail(head);
        // Then
        assertSame(head, tail, "Tail of a single‑element chain should be the head itself");
        // ensure getNext() was called exactly once
        verify(head).getNext();
    }

    @Test
    void findTail_returnsLastElementInChain() {
        // Given a chain: head -> middle -> tail -> null
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class, "head");
        @SuppressWarnings("unchecked")
        Converter<Object> middle = mock(Converter.class, "middle");
        @SuppressWarnings("unchecked")
        Converter<Object> tail = mock(Converter.class, "tail");
        when(head.getNext()).thenReturn(middle);
        when(middle.getNext()).thenReturn(tail);
        when(tail.getNext()).thenReturn(null);
        // When
        Converter<Object> result = ConverterUtil.findTail(head);
        // Then
        assertSame(tail, result, "Tail should be the last converter in the chain");
        // Verify the traversal order
        verify(head).getNext();
        verify(middle).getNext();
        verify(tail).getNext();
    }

    @Test
    void findTail_handlesLongChainEfficiently() {
        // Build a chain of 10 converters dynamically
        final int length = 10;
        @SuppressWarnings("unchecked")
        Converter<Object>[] chain = new Converter[length];
        for (int i = 0; i < length; i++) {
            chain[i] = mock(Converter.class, "c" + i);
        }
        for (int i = 0; i < length - 1; i++) {
            when(chain[i].getNext()).thenReturn(chain[i + 1]);
        }
        when(chain[length - 1].getNext()).thenReturn(null);
        // When
        Converter<Object> tail = ConverterUtil.findTail(chain[0]);
        // Then
        assertSame(chain[length - 1], tail, "Tail should be the last element of a longer chain");
        // Verify each getNext() was invoked exactly once
        for (int i = 0; i < length; i++) {
            verify(chain[i]).getNext();
        }
    }

    @Test
    void findTail_returnsSecondElementInTwoNodeChain() {
        // Given a chain: head -> tail -> null
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class, "head");
        @SuppressWarnings("unchecked")
        Converter<Object> tail = mock(Converter.class, "tail");
        when(head.getNext()).thenReturn(tail);
        when(tail.getNext()).thenReturn(null);
        // When
        Converter<Object> result = ConverterUtil.findTail(head);
        // Then
        assertSame(tail, result, "Tail should be the second converter in a two‑node chain");
        verify(head).getNext();
        verify(tail).getNext();
    }

    @ParameterizedTest(name = "{index} => description={0}")
    @MethodSource("genericChainProvider")
    void findTail_isTypeAgnostic(String description, Converter<?> head, Converter<?> expectedTail) {
        // When
        Converter<?> tail = ConverterUtil.findTail(head);
        // Then
        assertSame(expectedTail, tail, description);
    }

    @Test
    void findTail_propagatesExceptionFromGetNext() {
        // Given a head whose getNext() throws NullPointerException
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class, "headThrows");
        when(head.getNext()).thenThrow(new NullPointerException("simulated NPE"));
        // When / Then
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> ConverterUtil.findTail(head), "Exception from getNext() should propagate unchanged");
        assertEquals("simulated NPE", thrown.getMessage());
        // ensure the method was actually invoked
        verify(head).getNext();
    }
}
