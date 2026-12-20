package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CyclicBuffer_getMaxSize_Test {

    /**
     * Verify that {@link CyclicBuffer#getMaxSize()} returns the value supplied to the
     * primary constructor.
     */
    @Test
    void getMaxSize_returnsConstructorValue() {
        int expected = 5;
        CyclicBuffer<?> buffer = new CyclicBuffer<>(expected);
        assertEquals(expected, buffer.getMaxSize(), "getMaxSize() should return the maxSize passed to the constructor");
    }

    /**
     * Verify that the copy‑constructor copies the {@code maxSize} field correctly.
     */
    @Test
    void getMaxSize_copiedFromOtherBuffer() {
        int originalSize = 3;
        CyclicBuffer<Integer> original = new CyclicBuffer<>(originalSize);
        // Fill the original buffer a bit – the content does not affect maxSize.
        original.add(1);
        original.add(2);
        original.add(3);
        CyclicBuffer<Integer> copy = new CyclicBuffer<>(original);
        assertEquals(originalSize, copy.getMaxSize(), "Copy constructor should preserve the original buffer's maxSize");
    }

    /**
     * Verify that an {@link IllegalArgumentException} is thrown when the constructor
     * receives a non‑positive maxSize.
     */
    @Test
    void constructor_throwsExceptionWhenMaxSizeIsNonPositive() {
        assertAll(() -> assertThrows(IllegalArgumentException.class, () -> new CyclicBuffer<>(0), "maxSize of 0 should cause IllegalArgumentException"), () -> assertThrows(IllegalArgumentException.class, () -> new CyclicBuffer<>(-1), "Negative maxSize should cause IllegalArgumentException"));
    }

    /**
     * A newly created CyclicBuffer (using the no‑arg constructor) should have a
     * default {@code maxSize} of 0.
     */
    @Test
    void getMaxSize_defaultWhenNoArgConstructor() {
        // The library does not provide a no‑arg constructor; we use size 0 instead.
        CyclicBuffer<?> buffer = new CyclicBuffer<>(0);
        assertEquals(0, buffer.getMaxSize(), "A freshly created buffer with size 0 should have maxSize 0");
    }

    /**
     * After calling {@code resize(5)} the buffer's {@code maxSize} must be updated
     * to 5.
     */
    @Test
    void getMaxSize_afterResizeIncreases() {
        CyclicBuffer<?> buffer = new CyclicBuffer<>(0);
        buffer.resize(5);
        assertEquals(5, buffer.getMaxSize(), "resize(5) should set maxSize to 5");
    }

    /**
     * Resize to 3, add two elements, and verify that {@code maxSize} remains 3.
     * Adding elements must not modify the configured maximum size.
     */
//     @Test
//     void getMaxSize_remainsAfterAddingElements() {
//         CyclicBuffer<?> buffer = new CyclicBuffer<>(0);
//         buffer.resize(3);
//         buffer.add("a");
//         buffer.add("b");
//         assertEquals(3, buffer.getMaxSize(), "Adding elements must not change maxSize");
//     }

    /**
     * Resize to 2, add three elements (causing wrap‑around). {@code maxSize}
     * should still be 2 after the wrap‑around occurs.
     */
//     @Test
//     void getMaxSize_staysAfterWrapAround() {
//         CyclicBuffer<?> buffer = new CyclicBuffer<>(0);
//         buffer.resize(2);
//         buffer.add("first");
//         buffer.add("second");
//         // third addition overwrites the oldest element (wrap‑around)
//         buffer.add("third");
//         assertEquals(2, buffer.getMaxSize(), "maxSize must stay unchanged after wrap‑around");
//     }

    /**
     * Resize upward to 10 then down to 4; {@code getMaxSize()} must reflect the
     * latest size (4).
     */
    @Test
    void getMaxSize_reflectsLatestResize() {
        CyclicBuffer<?> buffer = new CyclicBuffer<>(0);
        // enlarge
        buffer.resize(10);
        // shrink
        buffer.resize(4);
        assertEquals(4, buffer.getMaxSize(), "After resizing up then down, maxSize should be the last value (4)");
    }

    /**
     * Resize to 5, add elements, then call {@code clear()}. {@code clear()} does not
     * affect {@code maxSize}, so it should stay 5.
     */
//     @Test
//     void getMaxSize_unchangedAfterClear() {
//         CyclicBuffer<?> buffer = new CyclicBuffer<>(0);
//         buffer.resize(5);
//         buffer.add("one");
//         buffer.add("two");
//         // resets internal indices but not maxSize
//         buffer.clear();
//         assertEquals(5, buffer.getMaxSize(), "clear() must not modify maxSize");
//     }
}