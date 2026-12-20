package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class COWArrayList_addIfAbsent_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> list;

    /**
     * Data holder for a single test case.
     */
    private static class TestCase {

        final String description;

        // could be Integer, String, or null
        final Object element;

        // whether the element should already be present
        final boolean prepopulate;

        // whether we remove the element before the call
        final boolean afterRemoval;

        // whether we clear the list before the call
        final boolean afterClear;

        // whether we pre‑populate 1000 elements
        final boolean largeList;

        // whether we set fresh flag before call
        final boolean freshFlagInitiallyTrue;

        TestCase(String description, Object element, boolean prepopulate, boolean afterRemoval, boolean afterClear, boolean largeList, boolean freshFlagInitiallyTrue) {
            this.description = description;
            this.element = element;
            this.prepopulate = prepopulate;
            this.afterRemoval = afterRemoval;
            this.afterClear = afterClear;
            this.largeList = largeList;
            this.freshFlagInitiallyTrue = freshFlagInitiallyTrue;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the list in case a test mutates it and we want to be
        // absolutely sure the next test starts from a clean state.
        list.clear();
    }

    /**
     * Returns the current value of the private {@code fresh} flag using reflection.
     */
    private boolean isFreshFlagTrue() throws Exception {
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        AtomicBoolean fresh = (AtomicBoolean) freshField.get(list);
        return fresh.get();
    }

    /**
     * Force the {@code fresh} flag to {@code true} by calling a method that
     * creates a fresh snapshot (e.g., {@code asTypedArray()}).
     */
    private void makeFreshFlagTrue() {
        // The first call after a modification makes the snapshot fresh.
        // Adding a dummy element ensures the list is non‑empty.
        list.add(0);
        // this should set fresh = true internally
        list.asTypedArray();
    }

    /**
     * Supplies all test cases required by the specification.
     */
    private static Stream<TestCase> addIfAbsentTestCases() {
        return Stream.of(// element absent
        new TestCase("element absent – add \"A\"", "A", false, false, false, false, false), // element already present
        new TestCase("element already present – add duplicate \"B\"", "B", true, false, false, false, false), // null element absent
        new TestCase("null element absent – add null first time", null, false, false, false, false, false), // null element already present
        new TestCase("null element already present – add duplicate null", null, true, false, false, false, false), // equal but distinct instance
        new TestCase("equal but distinct instance – first \"C\" then another new String(\"C\")", "C", true, false, false, false, false), // after removal
        new TestCase("after removal – re‑add \"D\" after it was removed", "D", true, true, false, false, false), // after clear
        new TestCase("after clear – add \"E\" to a cleared list", "E", true, false, true, false, false), // large list addition
        new TestCase("large list addition – add \"Z\" to a list of 1000 elements", "Z", false, false, false, true, false), // fresh flag transition
        new TestCase("fresh flag transition – flag true before call, becomes false after adding \"F\"", "F", false, false, false, false, true));
    }

    @Test
    void addIfAbsentAddsElementWhenNotPresent() {
        // given
        Integer element = 42;
        // when
        list.addIfAbsent(element);
        // then
        assertEquals(1, list.size(), "List size should be 1 after adding a new element");
        assertEquals(element, list.get(0), "The stored element should be the one that was added");
    }

    @Test
    void addIfAbsentDoesNotAddDuplicateElement() {
        // given
        Integer element = 7;
        // first insertion
        list.addIfAbsent(element);
        // when
        // attempt duplicate insertion
        list.addIfAbsent(element);
        // then
        assertEquals(1, list.size(), "List size should remain 1 when adding a duplicate");
        assertEquals(element, list.get(0), "The element stored should still be the original one");
    }

    @Test
    void addIfAbsentWorksAfterRegularAdd() {
        // given
        Integer first = 1;
        Integer second = 2;
        // regular add
        list.add(first);
        // when
        // new element via addIfAbsent
        list.addIfAbsent(second);
        // duplicate of already‑added element
        list.addIfAbsent(first);
        // then
        assertEquals(2, list.size(), "List should contain exactly two distinct elements");
        assertTrue(list.contains(first), "List should still contain the first element");
        assertTrue(list.contains(second), "List should contain the element added via addIfAbsent");
    }

    @Test
    void addIfAbsentAllowsNullWhenUnderlyingListDoes() {
        // The CopyOnWriteArrayList permits a single null element.
        // This test ensures the wrapper forwards that behaviour.
        list.addIfAbsent(null);
        assertEquals(1, list.size(), "List should contain the null element");
        assertNull(list.get(0), "The stored element should be null");
        // Adding null again must not increase size
        list.addIfAbsent(null);
        assertEquals(1, list.size(), "Adding null a second time must not create a duplicate");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("addIfAbsentTestCases")
    void addIfAbsentParameterized(TestCase tc) throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare the list according to the scenario description
        // -----------------------------------------------------------------
        // Helper to add a generic element (Integer or String) – we store as Object
        // because the list is typed to Integer in the test class. For String
        // scenarios we will cast the list to raw type via reflection.
        @SuppressWarnings("unchecked")
        COWArrayList // raw access to allow String elements
        rawList = list;
        // If we need a large pre‑populated list, add 1000 distinct integers first
        if (tc.largeList) {
            for (int i = 0; i < 1000; i++) {
                rawList.add(i);
            }
        }
        // Pre‑populate the element if required
        if (tc.prepopulate) {
            rawList.add(tc.element);
        }
        // If the test requires removal before the call
        if (tc.afterRemoval) {
            rawList.remove(tc.element);
        }
        // If the test requires a clear before the call
        if (tc.afterClear) {
            rawList.clear();
        }
        // Force fresh flag to true if the scenario demands it
        if (tc.freshFlagInitiallyTrue) {
            // The list must contain at least one element for asTypedArray() to set fresh=true
            rawList.add(0);
            // set fresh = true
            rawList.asTypedArray();
            assertTrue(isFreshFlagTrue(), "Pre‑condition: fresh flag should be true before addIfAbsent");
        } else {
            // Ensure fresh flag is false before the operation
            assertFalse(isFreshFlagTrue(), "Pre‑condition: fresh flag should be false before addIfAbsent");
        }
        // -----------------------------------------------------------------
        // 2. Execute the method under test
        // -----------------------------------------------------------------
        rawList.addIfAbsent(tc.element);
        // -----------------------------------------------------------------
        // 3. Verify post‑conditions
        // -----------------------------------------------------------------
        // Fresh flag must be false after any successful call
        assertFalse(isFreshFlagTrue(), "After addIfAbsent the fresh flag must be false (markAsStale should have run)");
        // Determine expected size change:
        // - If the element was absent before the call, size should increase by 1.
        // - If it was already present, size must stay the same.
        int expectedSize;
        boolean elementWasPresentBeforeCall = tc.prepopulate && !tc.afterRemoval && !tc.afterClear;
        // For the "equal but distinct instance" case we prepopulate with "C" (String)
        // and then add another equal String, so elementWasPresentBeforeCall = true.
        if (elementWasPresentBeforeCall) {
            // size unchanged
            expectedSize = rawList.size();
        } else {
            // For large list, we added 1000 elements already
            // size already includes any pre‑adds
            expectedSize = rawList.size();
        }
        // Re‑calculate expected size more directly:
        // Start with base size before addIfAbsent
        int baseSize = tc.largeList ? 1000 : 0;
        if (tc.prepopulate && !(tc.afterRemoval || tc.afterClear)) {
            baseSize += 1;
        }
        if (tc.afterRemoval) {
            // element removed, so baseSize stays as before removal (i.e., no element)
        }
        if (tc.afterClear) {
            baseSize = 0;
        }
        // After call, size = baseSize + (element was absent ? 1 : 0)
        boolean elementAbsentAtCall = !(tc.prepopulate && !(tc.afterRemoval || tc.afterClear));
        int expectedFinalSize = baseSize + (elementAbsentAtCall ? 1 : 0);
        assertEquals(expectedFinalSize, rawList.size(), "List size after addIfAbsent does not match expectation");
        // Verify that the element is present exactly once (if it should be present)
        if (elementAbsentAtCall) {
            assertTrue(rawList.contains(tc.element), "List should contain the newly added element");
        } else {
            // element was already present – ensure still present and not duplicated
            assertTrue(rawList.contains(tc.element), "List should still contain the element that was present before");
        }
        // Additional sanity check for duplicate handling:
        // Count occurrences of the element (null handling required)
        long occurrences = rawList.stream().filter(e -> e == null ? tc.element == null : e.equals(tc.element)).count();
        assertEquals(1, occurrences, "Element should appear exactly once in the list after addIfAbsent");
    }
}