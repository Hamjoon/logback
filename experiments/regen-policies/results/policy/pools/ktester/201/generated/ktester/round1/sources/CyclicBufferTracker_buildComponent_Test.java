package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_buildComponent_Test {

    private ExposedCyclicBufferTracker<Object> tracker;

    /**
     * Sub‑class that simply exposes the protected {@code buildComponent}
     * method as {@code public} so that it can be exercised from the test
     * code.
     */
    private static class ExposedCyclicBufferTracker<E> extends CyclicBufferTracker<E> {

        @Override
        public CyclicBuffer<E> buildComponent(String key) {
            return super.buildComponent(key);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new ExposedCyclicBufferTracker<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in long test suites.
        tracker = null;
    }

    /**
     * Fill the buffer up to {@code capacity} and verify length does not exceed it.
     */
    private void fillBufferAndAssertCapacity(CyclicBuffer<Object> buffer, int capacity) {
        for (int i = 0; i < capacity; i++) {
            buffer.add(new Object());
        }
        assertEquals(capacity, buffer.length(), "Buffer length should equal the expected capacity after filling it");
        // Adding one more element must not increase the length (overflow case)
        buffer.add(new Object());
        assertEquals(capacity, buffer.length(), "Buffer length must stay at the expected capacity after overflow");
    }

    /**
     * Supplies the different key strings required by the above test.
     */
    private static Stream<Arguments> keyProvider() {
        return Stream.of(// empty string
        Arguments.of(""), // whitespace only
        Arguments.of("   "), Arguments.of("veryLongKey_abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"));
    }

    /**
     * Verify that when the tracker is used with its default configuration,
     * the buffer created by {@code buildComponent} has the default size
     * (256). The test adds exactly {@code DEFAULT_BUFFER_SIZE} elements and
     * checks that the length matches. Adding one more element must *not*
     * increase the length, proving that the buffer size is respected.
     */
    @Test
    void buildComponent_usesDefaultBufferSize() {
        // GIVEN – a tracker with the default buffer size (256)
        final int defaultSize = CyclicBufferTracker.DEFAULT_BUFFER_SIZE;
        // WHEN – we build a component
        CyclicBuffer<Object> buffer = tracker.buildComponent("defaultKey");
        // THEN – the buffer length must never exceed the default size
        for (int i = 0; i < defaultSize; i++) {
            buffer.add(new Object());
        }
        assertEquals(defaultSize, buffer.length(), "Buffer length should equal the default size after filling it");
        // Adding one more element must not increase the length
        buffer.add(new Object());
        assertEquals(defaultSize, buffer.length(), "Buffer length must stay at the default size after overflow");
    }

    /**
     * Verify that a custom buffer size set via {@code setBufferSize} is
     * honoured by {@code buildComponent}. The same behavioural checks as
     * in the default‑size test are performed.
     */
    @Test
    void buildComponent_respectsCustomBufferSize() {
        // GIVEN – a tracker with a custom buffer size
        final int customSize = 42;
        tracker.setBufferSize(customSize);
        assertEquals(customSize, tracker.getBufferSize(), "Tracker should report the custom buffer size that was set");
        // WHEN – we build a component
        CyclicBuffer<Object> buffer = tracker.buildComponent("customKey");
        // THEN – the buffer must respect the custom size
        for (int i = 0; i < customSize; i++) {
            buffer.add(new Object());
        }
        assertEquals(customSize, buffer.length(), "Buffer length should equal the custom size after filling it");
        // Adding one more element must not increase the length
        buffer.add(new Object());
        assertEquals(customSize, buffer.length(), "Buffer length must stay at the custom size after overflow");
    }

    /**
     * When {@code buildComponent} is called with a {@code null} key, it must
     * still create a buffer of the default size and must not throw an
     * exception.
     */
    @Test
    void buildComponent_nullKey_usesDefaultSize() {
        final int defaultSize = CyclicBufferTracker.DEFAULT_BUFFER_SIZE;
        CyclicBuffer<Object> buffer = tracker.buildComponent(null);
        fillBufferAndAssertCapacity(buffer, defaultSize);
    }

    /**
     * Parameterized test that checks the tracker respects a custom buffer
     * size set via {@code setBufferSize}. Two distinct values are exercised:
     * a relatively large size (512) and the minimal positive size (1).
     */
    @ParameterizedTest(name = "custom bufferSize = {0}")
    @ValueSource(ints = { 512, 1 })
    void buildComponent_usesCustomBufferSize(int customSize) {
        tracker.setBufferSize(customSize);
        assertEquals(customSize, tracker.getBufferSize(), "Tracker should report the custom buffer size that was set");
        CyclicBuffer<Object> buffer = tracker.buildComponent("anyKey");
        fillBufferAndAssertCapacity(buffer, customSize);
    }

    /**
     * Parameterized test that verifies an {@link IllegalArgumentException}
     * is propagated when the tracker is configured with a non‑positive
     * buffer size (0 or negative). The exception originates from the
     * {@link CyclicBuffer} constructor.
     */
    @ParameterizedTest(name = "invalid bufferSize = {0}")
    @ValueSource(ints = { 0, -10 })
    void buildComponent_throwsWhenBufferSizeNonPositive(int invalidSize) {
        tracker.setBufferSize(invalidSize);
        assertEquals(invalidSize, tracker.getBufferSize(), "Tracker should report the (invalid) buffer size that was set");
        assertThrows(IllegalArgumentException.class, () -> tracker.buildComponent("anyKey"), "Building a component with a non‑positive buffer size must throw IllegalArgumentException");
    }

    /**
     * Verify that two successive calls to {@code buildComponent} with the
     * same key produce two distinct {@link CyclicBuffer} instances.
     */
    @Test
    void buildComponent_sameKey_returnsDistinctInstances() {
        CyclicBuffer<Object> first = tracker.buildComponent("repeatKey");
        CyclicBuffer<Object> second = tracker.buildComponent("repeatKey");
        assertNotSame(first, second, "Two calls with the same key must return distinct CyclicBuffer instances");
        // Both must respect the current (default) buffer size
        fillBufferAndAssertCapacity(first, CyclicBufferTracker.DEFAULT_BUFFER_SIZE);
        fillBufferAndAssertCapacity(second, CyclicBufferTracker.DEFAULT_BUFFER_SIZE);
    }

    /**
     * Parameterized test that ensures various key values (empty string,
     * whitespace only, very long string) do not affect the created buffer's
     * capacity. The default buffer size is expected unless the test changes
     * it beforehand.
     */
    @ParameterizedTest(name = "key = \"{0}\"")
    @MethodSource("keyProvider")
    void buildComponent_variousKeys_useCurrentBufferSize(String key) {
        final int expectedSize = CyclicBufferTracker.DEFAULT_BUFFER_SIZE;
        CyclicBuffer<Object> buffer = tracker.buildComponent(key);
        fillBufferAndAssertCapacity(buffer, expectedSize);
    }
}