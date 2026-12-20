package ch.qos.logback.core.util;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.lang.reflect.Field;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link COWArrayList#addIfAbsent(Object)}.
 */
@ExtendWith(MockitoExtension.class)
class COWArrayList_addIfAbsent_Test {

    private COWArrayList<Integer> cowaList;

    /**
     * Simple holder for test‑case data.
     */
    private static class TestCase {

        // element to add (null allowed)
        final Integer input;

        // expected size after operation
        final int expectedSize;

        // expected array snapshot
        final Integer[] expectedArray;

        // expected fresh flag value after call
        final boolean expectedFresh;

        // description for display
        final String description;

        TestCase(String inputStr, int expectedSize, Integer[] expectedArray,
                 boolean expectedFresh, String description) {
            // Map any non‑null placeholder string to a deterministic integer (42).
            this.input = (inputStr == null) ? null : 42;
            this.expectedSize = expectedSize;
            this.expectedArray = expectedArray;
            this.expectedFresh = expectedFresh;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh list before each test
        cowaList = new COWArrayList<>(new Integer[0]);
    }

    @AfterEach
    void teardownAfterEach() {
        cowaList = null;
    }

    /**
     * Helper to obtain a private field via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the {@link Field} instance (accessible)
     */
    private static Field getDeclaredField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(
                    "Field '" + fieldName + "' not found in " + target.getClass(), e);
        }
    }

    /**
     * Parameter source for the basic functionality tests.
     */
    private static Stream<TestCase> addIfAbsentCases() {
        return Stream.of(
                new TestCase("firstElement", 1,
                        new Integer[]{42}, false,
                        "Adding a non‑null element that is not already present should add it and mark stale."),
                new TestCase("duplicateElement", 1,
                        new Integer[]{42}, false,
                        "Adding an element that already exists must not change size but still mark stale."),
                new TestCase(null, 0,
                        new Integer[]{}, true,
                        "Adding null must propagate NullPointerException and keep the fresh flag unchanged.")
        );
    }

    @Test
    void addIfAbsentAddsWhenElementIsMissing() {
        Integer element = 42;
        cowaList.addIfAbsent(element);
        assertEquals(1, cowaList.size(),
                "List should contain exactly one element");
        assertArrayEquals(new Integer[]{42},
                cowaList.toArray(new Integer[0]),
                "Array representation must contain the added element");
    }

    @Test
    void addIfAbsentDoesNotAddDuplicate() {
        Integer element = 7;
        cowaList.addIfAbsent(element);
        cowaList.addIfAbsent(element);
        assertEquals(1, cowaList.size(),
                "Duplicate element must not increase size");
        assertArrayEquals(new Integer[]{7},
                cowaList.toArray(new Integer[0]),
                "Array should still contain only the original element");
    }

    @Test
    void addIfAbsentRejectsNull() {
        assertThrows(NullPointerException.class,
                () -> cowaList.addIfAbsent(null),
                "Adding null should throw NullPointerException as delegated to CopyOnWriteArrayList");
    }

    /**
     * Parameterized test covering the three scenarios described above.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("addIfAbsentCases")
    void addIfAbsent_behaviour(TestCase tc) throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Replace the real underlying list with a Mockito spy so we can verify
        // interaction without changing the production behaviour.
        CopyOnWriteArrayList<Integer> realList = new CopyOnWriteArrayList<>();
        CopyOnWriteArrayList<Integer> spyList = spy(realList);
        Field underlyingField = getDeclaredField(cowaList, "underlyingList");
        underlyingField.set(cowaList, spyList);

        // Force the fresh flag to a known state (true) before invocation.
        Field freshField = getDeclaredField(cowaList, "fresh");
        AtomicBoolean fresh = (AtomicBoolean) freshField.get(cowaList);
        fresh.set(true);

        // Pre‑populate the list for the duplicate‑element scenario.
        if (tc.description.contains("duplicate")) {
            cowaList.addIfAbsent(42);
            fresh.set(true); // reset for the second call
        }

        // -----------------------------------------------------------------
        // Act & Assert
        // -----------------------------------------------------------------
        if (tc.input == null) {
            // Expect NullPointerException and verify that fresh stays true.
            assertThrows(NullPointerException.class,
                    () -> cowaList.addIfAbsent(null),
                    "Adding null should throw NullPointerException");
            assertTrue(fresh.get(),
                    "Fresh flag must remain true after exception");
            // Underlying list should stay unchanged.
            assertEquals(0, spyList.size(),
                    "Underlying list must stay empty after NPE");
        } else {
            // Normal execution path.
            cowaList.addIfAbsent(tc.input);
            // Verify delegation to underlying list.
            verify(spyList, times(1)).addIfAbsent(tc.input);
            // Size and content checks.
            assertEquals(tc.expectedSize, cowaList.size(),
                    "Size after addIfAbsent should match expectation");
            assertArrayEquals(tc.expectedArray,
                    cowaList.toArray(new Integer[0]),
                    "Array representation must match expected content");
            // Fresh flag must be false (stale) after the call.
            assertEquals(tc.expectedFresh, fresh.get(),
                    "Fresh flag should be " + (tc.expectedFresh ? "true (fresh)" : "false (stale)"));
        }
    }
}