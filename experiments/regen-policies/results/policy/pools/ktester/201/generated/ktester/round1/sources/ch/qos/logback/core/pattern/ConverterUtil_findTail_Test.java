package ch.qos.logback.core.pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.stubbing.Answer;

@ExtendWith(MockitoExtension.class)
class ConverterUtil_findTail_Test {

    /**
     * Provides different chain configurations together with the expected tail.
     * Each argument consists of:
     * <ul>
     *   <li>the head mock</li>
     *   <li>the expected tail mock</li>
     *   <li>a description for the test output</li>
     * </ul>
     */
    private static Stream<Arguments> chainProvider() {
        // ---- two‑element chain ----
        @SuppressWarnings("unchecked")
        Converter<Integer> head2 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Integer> tail2 = mock(Converter.class);
        when(head2.getNext()).thenReturn(tail2);
        when(tail2.getNext()).thenReturn(null);
        // ---- three‑element chain ----
        @SuppressWarnings("unchecked")
        Converter<Integer> head3 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Integer> middle3 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Integer> tail3 = mock(Converter.class);
        when(head3.getNext()).thenReturn(middle3);
        when(middle3.getNext()).thenReturn(tail3);
        when(tail3.getNext()).thenReturn(null);
        // ---- five‑element chain ----
        @SuppressWarnings("unchecked")
        Converter<Integer> head5 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Integer> n2 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Integer> n3 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Integer> n4 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Integer> tail5 = mock(Converter.class);
        when(head5.getNext()).thenReturn(n2);
        when(n2.getNext()).thenReturn(n3);
        when(n3.getNext()).thenReturn(n4);
        when(n4.getNext()).thenReturn(tail5);
        when(tail5.getNext()).thenReturn(null);
        return Stream.of(Arguments.of(head2, tail2, "two‑element chain"), Arguments.of(head3, tail3, "three‑element chain"), Arguments.of(head5, tail5, "five‑element chain"));
    }

    /**
     * Verifies that a {@code null} head results in a {@code null} tail.
     */
    @Test
    void findTail_nullHead_returnsNull() {
        Converter<Object> tail = ConverterUtil.findTail(null);
        assertNull(tail, "Tail should be null when head is null");
    }

    /**
     * Verifies that a chain consisting of a single converter returns that
     * converter as the tail.
     */
    @Test
    void findTail_singleElement_returnsSameInstance() {
        @SuppressWarnings("unchecked")
        Converter<String> head = mock(Converter.class);
        // The single element has no next element.
        when(head.getNext()).thenReturn(null);
        Converter<String> tail = ConverterUtil.findTail(head);
        assertSame(head, tail, "Tail should be the same instance as the head when there is only one element");
    }

    /**
     * Verifies that a chain with multiple converters returns the last converter
     * in the chain.
     */
    @Test
    void findTail_multipleElements_returnsLast() {
        @SuppressWarnings("unchecked")
        Converter<Integer> first = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Integer> second = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Integer> third = mock(Converter.class);
        // Build the chain: first -> second -> third -> null
        when(first.getNext()).thenReturn(second);
        when(second.getNext()).thenReturn(third);
        when(third.getNext()).thenReturn(null);
        Converter<Integer> tail = ConverterUtil.findTail(first);
        assertSame(third, tail, "Tail should be the last element in the chain");
    }

    @ParameterizedTest(name = "findTail returns correct tail for {2}")
    @MethodSource("chainProvider")
    void findTail_variousLengths_returnsExpectedTail(Converter<Integer> head, Converter<Integer> expectedTail, String description) {
        Converter<Integer> actualTail = ConverterUtil.findTail(head);
        assertSame(expectedTail, actualTail, () -> "Tail should be the last element for " + description);
    }

    /**
     * The head's {@code getNext()} throws a {@link RuntimeException}.
     * The method must not catch it – the exception should propagate.
     */
    @Test
    void findTail_headGetNextThrowsRuntimeException_propagates() {
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class);
        when(head.getNext()).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ConverterUtil.findTail(head), "RuntimeException should propagate from getNext()");
        assertEquals("boom", ex.getMessage());
    }

    /**
     * The head's {@code getNext()} throws a {@link NullPointerException}.
     * The method must not catch it – the exception should propagate.
     */
    @Test
    void findTail_headGetNextThrowsNullPointerException_propagates() {
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class);
        when(head.getNext()).thenThrow(new NullPointerException("null pointer"));
        NullPointerException ex = assertThrows(NullPointerException.class, () -> ConverterUtil.findTail(head), "NullPointerException should propagate from getNext()");
        assertEquals("null pointer", ex.getMessage());
    }

    /**
     * Simulates a malformed chain that would cause an infinite loop.
     * The mock is configured to return a next element a few times and then
     * throw an {@link IllegalStateException}. The test verifies that the
     * exception propagates, proving that the method does not silently loop.
     */
    @Test
    // safeguard against accidental infinite loops
    @Timeout(2)
    void findTail_cyclicChain_throwsIllegalStateException() {
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> second = mock(Converter.class);
        // First call: head -> second, second -> head (cycle)
        when(head.getNext()).thenReturn(second);
        // second.getNext() will return head on the first call,
        // then throw IllegalStateException on the second call to break the loop.
        when(second.getNext()).thenAnswer(new Answer<Converter<Object>>() {

            private int invocations = 0;

            @Override
            public Converter<Object> answer(org.mockito.invocation.InvocationOnMock invocation) {
                if (invocations++ == 0) {
                    // create a cycle
                    return head;
                }
                throw new IllegalStateException("Detected cycle");
            }
        });
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConverterUtil.findTail(head), "A cycle should eventually cause an IllegalStateException");
        assertEquals("Detected cycle", ex.getMessage());
    }
}
