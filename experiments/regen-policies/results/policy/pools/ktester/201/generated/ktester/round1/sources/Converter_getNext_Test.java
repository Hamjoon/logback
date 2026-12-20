package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Converter#getNext()} and {@link Converter#setNext(Converter)}.
 *
 * The tests verify that the chaining behaviour of {@link Converter} works as expected:
 * <ul>
 *   <li>the default value is {@code null}</li>
 *   <li>setting a next converter returns the same instance</li>
 *   <li>the chain can be modified (overwrite, clear, self‑reference)</li>
 *   <li>inheritance does not interfere with the base‑class implementation</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
class Converter_getNext_Test {

    private TestConverter head;
    private TestConverter tail;

    /**
     * Simple concrete implementation of {@link Converter} used for testing.
     */
    private static class TestConverter extends Converter<String> {

        @Override
        public String convert(String event) {
            // trivial implementation
            return event;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            buf.append(event);
        }
    }

    /**
     * Subclass that adds extra state to ensure inheritance does not affect {@code getNext()}.
     */
    private static class ExtendedConverter extends TestConverter {

        private final String extraInfo;

        ExtendedConverter(String extraInfo) {
            this.extraInfo = extraInfo;
        }

        String getExtraInfo() {
            return extraInfo;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test to avoid cross‑test interference.
        head = new TestConverter();
        tail = new TestConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and make sure references are cleared.
        head = null;
        tail = null;
    }

    @Test
    @DisplayName("getNext() returns null when no next converter has been set")
    void getNextReturnsNullByDefault() {
        // given – a freshly created converter (head) with no next set
        // when
        Converter<String> result = head.getNext();
        // then
        assertNull(result, "Expected getNext() to return null when no next converter is assigned");
    }

    @Test
    @DisplayName("getNext() returns the converter that was set via setNext()")
    void getNextReturnsAssignedConverter() {
        // given – a head converter and a tail converter
        // when
        head.setNext(tail);
        Converter<String> result = head.getNext();
        // then
        assertNotNull(result, "Expected getNext() to return a non‑null value after setNext()");
        assertSame(tail, result, "Expected getNext() to return the exact instance passed to setNext()");
    }

    @Test
    @DisplayName("Chaining multiple converters preserves order via successive getNext() calls")
    void chainingMultipleConvertersPreservesOrder() {
        // given
        TestConverter middle = new TestConverter();
        head.setNext(middle);
        middle.setNext(tail);
        // when
        Converter<String> firstNext = head.getNext();
        Converter<String> secondNext = firstNext.getNext();
        // then
        assertSame(middle, firstNext, "First getNext() should return the middle converter");
        assertSame(tail, secondNext, "Second getNext() should return the tail converter");
    }

    @Test
    @DisplayName("setNext(null) clears the previously set next converter")
    void setNextNullClearsPreviousReference() {
        // given
        head.setNext(tail);
        assertNotNull(head.getNext(), "Pre‑condition: next should be set before clearing");
        // when
        head.setNext(null);
        // then
        assertNull(head.getNext(), "Expected getNext() to return null after setNext(null) clears the link");
    }

    @Test
    @DisplayName("getNext() returns the most recently set converter after multiple setNext calls")
    void mostRecentSetNextWins() {
        // given
        TestConverter middle = new TestConverter();
        head.setNext(middle);
        // when
        // overwrite previous reference
        head.setNext(tail);
        // then
        assertSame(tail, head.getNext(), "Expected getNext() to return the last assigned converter (tail)");
    }

    @Test
    @DisplayName("getNext() returns the converter itself when setNext is called with the same instance")
    void selfReferenceIsAllowed() {
        // given
        head.setNext(head);
        // when
        Converter<String> result = head.getNext();
        // then
        assertSame(head, result, "Expected getNext() to return the same instance when setNext(self) is used");
    }

    @Test
    @DisplayName("getNext correctly reflects a multi‑level chain of converters")
    void multiLevelChainPreservesAllLinks() {
        // given
        TestConverter middle = new TestConverter();
        head.setNext(middle);
        middle.setNext(tail);
        // when
        Converter<String> first = head.getNext();
        Converter<String> second = first.getNext();
        // then
        assertSame(middle, first, "First link should point to the middle converter");
        assertSame(tail, second, "Second link should point to the tail converter");
    }

    @Test
    @DisplayName("getNext returns the same instance after setting the same next converter repeatedly")
    void idempotentSetNextAssignments() {
        // given
        head.setNext(tail);
        // when
        // repeat assignment
        head.setNext(tail);
        // then
        assertSame(tail, head.getNext(),
                "Repeated setNext with the same instance must not change the reference");
    }

    @Test
    @DisplayName("getNext works with a subclass that adds additional state")
    void getNextWorksAcrossInheritanceHierarchy() {
        // given
        ExtendedConverter extended = new ExtendedConverter("extra");
        // when
        extended.setNext(tail);
        // then
        assertSame(tail, extended.getNext(),
                "ExtendedConverter should correctly expose the next converter set via the base class method");
        // also verify that the extra state is intact (sanity check)
        assertEquals("extra", extended.getExtraInfo(),
                "ExtendedConverter's additional field should retain its value");
    }
}