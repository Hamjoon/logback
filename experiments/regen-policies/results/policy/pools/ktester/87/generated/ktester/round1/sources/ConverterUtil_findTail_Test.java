package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class ConverterUtil_findTail_Test {

    @Test
    void findTailReturnsNullWhenHeadIsNull() {
        // Given
        Converter<Object> head = null;
        // When
        Converter<Object> tail = ConverterUtil.findTail(head);
        // Then
        assertNull(tail, "Tail should be null when head is null");
    }

    @Test
    void findTailReturnsHeadWhenSingleElement() {
        // Given
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class);
        when(head.getNext()).thenReturn(null);
        // When
        Converter<Object> tail = ConverterUtil.findTail(head);
        // Then
        assertSame(head, tail, "Tail should be the same as head when there is only one element");
    }

    @Test
    void findTailReturnsLastElementInChain() {
        // Given a chain: head -> middle -> last
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> middle = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> last = mock(Converter.class);
        when(head.getNext()).thenReturn(middle);
        when(middle.getNext()).thenReturn(last);
        when(last.getNext()).thenReturn(null);
        // When
        Converter<Object> tail = ConverterUtil.findTail(head);
        // Then
        assertSame(last, tail, "Tail should be the last element in the chain");
    }

    @Test
    void findTailHandlesLongerChainsCorrectly() {
        // Build a chain of 5 converters to ensure the loop works for more than 2 hops.
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> c2 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> c3 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> c4 = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> tail = mock(Converter.class);
        when(head.getNext()).thenReturn(c2);
        when(c2.getNext()).thenReturn(c3);
        when(c3.getNext()).thenReturn(c4);
        when(c4.getNext()).thenReturn(tail);
        when(tail.getNext()).thenReturn(null);
        Converter<Object> result = ConverterUtil.findTail(head);
        assertSame(tail, result, "Tail should be the last node in a longer chain");
    }

    /**
     * 1. Exception propagation – RuntimeException **
     */
    @Test
    void findTailPropagatesRuntimeExceptionFromGetNext() {
        // Given a mock that throws RuntimeException when getNext() is invoked
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class);
        when(head.getNext()).thenThrow(new RuntimeException("boom"));
        // When / Then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> ConverterUtil.findTail(head), "RuntimeException should propagate unchanged");
        assertEquals("boom", thrown.getMessage());
    }

    /**
     * 2. Call‑count verification for a three‑node chain **
     */
    @Test
    void findTailVisitsEachNodeExactlyOnce() {
        // Chain: A -> B -> C (null)
        @SuppressWarnings("unchecked")
        Converter<Object> a = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> b = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> c = mock(Converter.class);
        AtomicInteger callCounter = new AtomicInteger(0);
        when(a.getNext()).thenAnswer(invocation -> {
            callCounter.incrementAndGet();
            return b;
        });
        when(b.getNext()).thenAnswer(invocation -> {
            callCounter.incrementAndGet();
            return c;
        });
        when(c.getNext()).thenAnswer(invocation -> {
            callCounter.incrementAndGet();
            return null;
        });
        // When
        Converter<Object> tail = ConverterUtil.findTail(a);
        // Then
        assertSame(c, tail, "The tail should be the last converter (C)");
        assertEquals(3, callCounter.get(), "getNext() must be called exactly once per node (3 times total)");
    }

    /**
     * 3. Cycle detection – infinite loop (A → B → C → A) **
     */
    @Test
    void findTailDoesNotTerminateWhenChainContainsSimpleCycle() {
        // Build a 3‑node cycle: A -> B -> C -> A
        @SuppressWarnings("unchecked")
        Converter<Object> a = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> b = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> c = mock(Converter.class);
        when(a.getNext()).thenReturn(b);
        when(b.getNext()).thenReturn(c);
        // cycle
        when(c.getNext()).thenReturn(a);
        // The method has no cycle detection, so it will loop forever.
        // We assert that it does NOT finish within a short timeout.
        assertThrows(AssertionError.class, () -> assertTimeoutPreemptively(Duration.ofMillis(200), () -> ConverterUtil.findTail(a)), "Method should not terminate within the timeout because of the cycle");
    }

    /**
     * 4. Cycle detection – longer cycle (A → B → C → D → B) **
     */
    @Test
    void findTailDoesNotTerminateWhenChainContainsLongerCycle() {
        // Build a 4‑node chain with a back‑edge: A -> B -> C -> D -> B
        @SuppressWarnings("unchecked")
        Converter<Object> a = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> b = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> c = mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> d = mock(Converter.class);
        when(a.getNext()).thenReturn(b);
        when(b.getNext()).thenReturn(c);
        when(c.getNext()).thenReturn(d);
        // creates a cycle of length 3
        when(d.getNext()).thenReturn(b);
        assertThrows(AssertionError.class, () -> assertTimeoutPreemptively(Duration.ofMillis(200), () -> ConverterUtil.findTail(a)), "Method should not terminate within the timeout because of the cycle");
    }

    /**
     * 5. Propagation of NullPointerException **
     */
    @Test
    void findTailPropagatesNullPointerExceptionFromGetNext() {
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class);
        when(head.getNext()).thenThrow(new NullPointerException("null ptr"));
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> ConverterUtil.findTail(head));
        assertEquals("null ptr", thrown.getMessage());
    }

    /**
     * 6. Propagation of IllegalArgumentException **
     */
    @Test
    void findTailPropagatesIllegalArgumentExceptionFromGetNext() {
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class);
        when(head.getNext()).thenThrow(new IllegalArgumentException("bad arg"));
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConverterUtil.findTail(head));
        assertEquals("bad arg", thrown.getMessage());
    }

    /**
     * 7. Propagation of AssertionError (Error subclass) **
     */
    @Test
    void findTailPropagatesAssertionErrorFromGetNext() {
        @SuppressWarnings("unchecked")
        Converter<Object> head = mock(Converter.class);
        when(head.getNext()).thenThrow(new AssertionError("assertion failed"));
        AssertionError thrown = assertThrows(AssertionError.class, () -> ConverterUtil.findTail(head));
        assertEquals("assertion failed", thrown.getMessage());
    }
}
