package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_isComponentStale_Test {

//     private TestableCyclicBufferTracker<Object> tracker;

    /**
     * Testable wrapper that makes the protected {@code isComponentStale}
     * method publicly accessible.
     */
    private static class TestableCyclicBufferTracker extends CyclicBufferTracker<Object> {

        @SuppressWarnings("unchecked")
        boolean isComponentStalePublic(CyclicBuffer<?> buffer) {
            // The implementation only inspects the buffer's internal state,
            // so the unchecked cast is safe for the purposes of this test.
            return super.isComponentStale((CyclicBuffer<Object>) buffer);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new TestableCyclicBufferTracker();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – not strictly required but keeps the pattern clear.
        tracker = null;
    }

    /**
     * Supplies the three test scenarios described in the JSON file:
     * <ul>
     *   <li>Empty buffer (size 10)</li>
     *   <li>Fully populated buffer (size 5)</li>
     *   <li>Null buffer reference</li>
     * </ul>
     */
    private static Stream<Arguments> provideBuffersForStalenessCheck() {
        // 1. Empty buffer
        CyclicBuffer<String> emptyBuffer = new CyclicBuffer<>(10);
        // 2. Fully populated buffer
        CyclicBuffer<Integer> fullBuffer = new CyclicBuffer<>(5);
        for (int i = 0; i < 5; i++) {
            fullBuffer.add(i);
        }
        // 3. Null buffer
        CyclicBuffer<?> nullBuffer = null;
        return Stream.of(Arguments.of("Empty CyclicBuffer<String>(10)", emptyBuffer, false), Arguments.of("Fully populated CyclicBuffer<Integer>(5)", fullBuffer, false), Arguments.of("Null CyclicBuffer reference", nullBuffer, false));
    }

    @Test
    void isComponentStale_returnsFalse_forNewEmptyBuffer() {
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(tracker.getBufferSize());
        assertFalse(tracker.isComponentStalePublic(buffer), "A newly created empty CyclicBuffer should not be considered stale.");
    }

    @Test
    void isComponentStale_returnsFalse_forBufferWithElements() {
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(tracker.getBufferSize());
        buffer.add(new Object());
        buffer.add(new Object());
        assertEquals(2, buffer.length(), "Buffer should contain two elements.");
        assertFalse(tracker.isComponentStalePublic(buffer), "A populated CyclicBuffer should not be considered stale.");
    }

    @Test
    void isComponentStale_returnsFalse_afterMultipleAddAndOverwrite() {
        // Fill the buffer to its capacity and then overwrite some entries.
        int size = tracker.getBufferSize();
        CyclicBuffer<Integer> buffer = new CyclicBuffer<>(size);
        for (int i = 0; i < size * 2; i++) {
            buffer.add(i);
        }
        assertEquals(size, buffer.length(), "Buffer length should equal its configured size after overwriting.");
        assertFalse(tracker.isComponentStalePublic(buffer), "Even after overwriting, the buffer should not be considered stale.");
    }

    @Test
    void isComponentStale_returnsFalse_forMultipleIndependentBuffers() {
        CyclicBuffer<Object> buffer1 = new CyclicBuffer<>(tracker.getBufferSize());
        CyclicBuffer<Object> buffer2 = new CyclicBuffer<>(tracker.getBufferSize());
        buffer1.add(new Object());
        // buffer2 stays empty
        assertAll(() -> assertFalse(tracker.isComponentStalePublic(buffer1), "First buffer should not be stale."), () -> assertFalse(tracker.isComponentStalePublic(buffer2), "Second (empty) buffer should not be stale."));
    }

    /* --------------------------------------------------------------
     *  Parameterized test covering the JSON test cases supplied.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideBuffersForStalenessCheck")
    void isComponentStale_behaviourBasedOnInput(String description, CyclicBuffer<?> buffer, boolean expected) {
        // Act
        boolean actual = tracker.isComponentStalePublic(buffer);
        // Assert
        assertEquals(expected, actual, () -> "Expected isComponentStale to return " + expected + " for case: " + description);
    }
}