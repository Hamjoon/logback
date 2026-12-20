package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class ElementPath_duplicate_Test {

    private ElementPath original;

    /**
     * Simple data holder used by the parameterised test.
     */
    private static class DuplicateScenario {

        private final String description;

        private final String[] pushes;

        private final int expectedSize;

        private final String[] expectedElements;

        DuplicateScenario(String description, String[] pushes, int expectedSize, String[] expectedElements) {
            this.description = description;
            this.pushes = pushes;
            this.expectedSize = expectedSize;
            this.expectedElements = expectedElements;
        }

        String[] pushes() {
            return pushes;
        }

        int expectedSize() {
            return expectedSize;
        }

        String[] expectedElements() {
            return expectedElements;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ElementPath for each test.
        original = new ElementPath();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        original = null;
    }

    static Stream<DuplicateScenario> duplicateScenarios() {
        return Stream.of(// Empty path (already covered, but kept for completeness)
        new DuplicateScenario("Duplicate an ElementPath that has never been modified (empty part list).", new String[] {}, 0, new String[] {}), // Single element
        new DuplicateScenario("Duplicate after a single push operation to verify that the element is copied correctly.", new String[] { "alpha" }, 1, new String[] { "alpha" }), // Multiple elements
        new DuplicateScenario("Duplicate after multiple push operations to ensure order and all elements are copied.", new String[] { "first", "second", "third" }, 3, new String[] { "first", "second", "third" }));
    }

    @Test
    @DisplayName("duplicate() returns a new instance with identical parts")
    void testDuplicateCreatesNewInstanceWithSameContent() {
        // given
        original.push("configuration");
        original.push("appender");
        original.push("file");
        // when
        ElementPath duplicate = original.duplicate();
        // then
        assertNotNull(duplicate, "duplicate() should not return null");
        assertNotSame(original, duplicate, "duplicate() should return a different instance");
        assertEquals(original.size(), duplicate.size(), "duplicate should have same size as original");
        assertEquals(original.getCopyOfPartList(), duplicate.getCopyOfPartList(), "duplicate should contain the same parts as original");
    }

    @Test
    @DisplayName("modifying original after duplicate does not affect the duplicate")
    void testDuplicateIsIndependentFromOriginalAfterCreation() {
        // given
        original.push("root");
        original.push("child");
        ElementPath duplicate = original.duplicate();
        // when: modify the original
        original.push("newNode");
        // remove "newNode"
        original.pop();
        original.push("anotherNode");
        // then: duplicate remains unchanged
        List<String> originalCopy = original.getCopyOfPartList();
        List<String> duplicateCopy = duplicate.getCopyOfPartList();
        assertEquals(3, originalCopy.size(), "original should now have three parts");
        assertEquals(2, duplicateCopy.size(), "duplicate should still have two parts");
        assertEquals("root", duplicateCopy.get(0));
        assertEquals("child", duplicateCopy.get(1));
    }

    @Test
    @DisplayName("duplicate() works correctly for an empty ElementPath")
    void testDuplicateOnEmptyPath() {
        // given: original is freshly constructed and empty
        // when
        ElementPath duplicate = original.duplicate();
        // then
        assertNotNull(duplicate, "duplicate() should not return null for empty path");
        assertNotSame(original, duplicate, "duplicate should be a different instance");
        assertEquals(0, duplicate.size(), "duplicate of an empty path should also be empty");
        assertTrue(duplicate.getCopyOfPartList().isEmpty(), "copy of part list should be empty");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("duplicateScenarios")
    @DisplayName("duplicate() copies content correctly for various initial states")
    void testDuplicateCopiesContent(DuplicateScenario scenario) {
        // given: populate the original according to the scenario
        for (String s : scenario.pushes()) {
            original.push(s);
        }
        // when
        ElementPath duplicate = original.duplicate();
        // then
        assertNotNull(duplicate, "duplicate() must not return null");
        assertNotSame(original, duplicate, "duplicate must be a different instance");
        assertEquals(scenario.expectedSize(), duplicate.size(), "duplicate size should match expected size");
        assertEquals(List.of(scenario.expectedElements()), duplicate.getCopyOfPartList(), "duplicate parts must match expected order and values");
    }

    @Test
    @DisplayName("Adding to original after duplicate does not affect duplicate")
    void testOriginalModificationAfterDuplicateDoesNotAffectDuplicate() {
        // given
        original.push("first");
        original.push("second");
        original.push("third");
        ElementPath duplicate = original.duplicate();
        // when
        original.push("new");
        // then
        assertEquals(4, original.size(), "original should have four elements after push");
        assertEquals(3, duplicate.size(), "duplicate should remain at three elements");
        assertEquals("third", duplicate.peekLast(), "duplicate's last element should still be \"third\"");
    }

    @Test
    @DisplayName("Removing from duplicate after duplicate does not affect original")
    void testDuplicateModificationAfterDuplicateDoesNotAffectOriginal() {
        // given
        original.push("first");
        original.push("second");
        original.push("third");
        ElementPath duplicate = original.duplicate();
        // when
        // removes "third"
        duplicate.pop();
        // then
        assertEquals(3, original.size(), "original should still have three elements");
        assertEquals(2, duplicate.size(), "duplicate should have two elements after pop");
        assertEquals("second", duplicate.peekLast(), "duplicate's new last element should be \"second\"");
    }

    @Test
    @DisplayName("duplicate() throws NullPointerException when internal partList is null")
    void testDuplicateThrowsWhenPartListIsNull() throws Exception {
        // given: use reflection to set the package‑private field 'partList' to null
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        partListField.set(original, null);
        // when / then
        assertThrows(NullPointerException.class, () -> original.duplicate(), "duplicate() should throw NullPointerException when partList is null");
    }
}
