package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_getNext_Test {

    private DummyConverter<String> head;
    private DummyConverter<String> tail;

    /**
     * Simple concrete subclass used only for testing the chaining logic.
     */
    private static class DummyConverter<E> extends Converter<E> {

        @Override
        public String convert(E event) {
            // No real conversion needed for the tests
            return "";
        }

        @Override
        public void write(StringBuilder buf, E event) {
            // No real writing needed for the tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances for each test to avoid cross‑test contamination.
        head = new DummyConverter<>();
        tail = new DummyConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references; helps the garbage collector and makes the intent explicit.
        head = null;
        tail = null;
    }

    @Test
    @DisplayName("getNext() returns null when no next converter has been set")
    void getNextReturnsNullByDefault() {
        // GIVEN – a freshly created converter (set up in @BeforeEach)
        // WHEN
        Converter<String> result = head.getNext();
        // THEN
        assertNull(result, "Expected getNext() to return null when no next converter is set");
    }

    @Test
    @DisplayName("getNext() returns the converter that was set via setNext()")
    void getNextReturnsPreviouslySetConverter() {
        // GIVEN
        head.setNext(tail);
        // WHEN
        Converter<String> result = head.getNext();
        // THEN
        assertSame(tail, result, "getNext() should return the exact instance passed to setNext()");
    }

    @Test
    @DisplayName("Chaining multiple converters works as expected")
    void chainingMultipleConverters() {
        // GIVEN
        DummyConverter<String> middle = new DummyConverter<>();
        head.setNext(middle);
        middle.setNext(tail);
        // WHEN
        Converter<String> firstNext = head.getNext();
        Converter<String> secondNext = firstNext.getNext();
        // THEN
        assertSame(middle, firstNext, "First link in the chain should be the middle converter");
        assertSame(tail, secondNext, "Second link in the chain should be the tail converter");
    }

    @Test
    @DisplayName("GetNextAfterReset – resetting the next reference to null")
    void getNextAfterResetReturnsNull() {
        // GIVEN – set a non‑null next converter first
        head.setNext(tail);
        assertNotNull(head.getNext(), "Precondition: next must be non‑null before resetting");
        // WHEN – reset the link
        head.setNext(null);
        // THEN – getNext() should now return null
        assertNull(head.getNext(), "After resetting with setNext(null), getNext() must return null");
    }

    @Test
    @DisplayName("GetNextSelfReference – a converter may reference itself")
    void getNextSelfReferenceReturnsSelf() {
        // GIVEN – a converter that points to itself
        head.setNext(head);
        // WHEN
        Converter<String> result = head.getNext();
        // THEN – the returned reference should be the same instance
        assertSame(head, result, "Self‑reference should be returned unchanged by getNext()");
    }

    @Test
    @DisplayName("GetNextChainMultiple – three‑node chain preserves order")
    void getNextChainMultiplePreservesOrder() {
        // GIVEN – three distinct converters A (head), B (middle), C (tail)
        DummyConverter<String> middle = new DummyConverter<>();
        DummyConverter<String> tail = new DummyConverter<>();
        head.setNext(middle);
        middle.setNext(tail);
        // WHEN – traverse the chain
        Converter<String> first = head.getNext();   // should be B
        Converter<String> second = first.getNext(); // should be C
        // THEN – verify each link points to the expected instance
        assertSame(middle, first, "A.getNext() must return B");
        assertSame(tail, second, "B.getNext() must return C");
    }
}