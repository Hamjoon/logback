package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ElementPath_equals_Test {

    // Reusable test fixtures
    private ElementPath emptyPath;

    private ElementPath singlePartPath;

    private ElementPath multiPartPath;

    private ElementPath sameAsMultiPartPath;

    private ElementPath differentSizePath;

    private ElementPath differentContentPath;

    /**
     * Size‑mismatch scenarios: base path has 2 parts ["a","b"].
     */
    @Nested
    class SizeMismatchTests {

        private ElementPath basePath;

        @BeforeEach
        void init() {
            basePath = new ElementPath("a/b");
        }

        @Test
        void otherHasFewerParts() {
            ElementPath other = new ElementPath("a");
            assertFalse(basePath.equals(other), "Base has 2 parts, other has 1 – should be false");
        }

        @Test
        void otherHasMoreParts() {
            ElementPath other = new ElementPath("a/b/c");
            assertFalse(basePath.equals(other), "Base has 2 parts, other has 3 – should be false");
        }
    }

    /**
     * Element‑mismatch scenarios where sizes match but at least one element differs.
     */
    @Nested
    class ElementMismatchTests {

        private ElementPath basePath;

        @BeforeEach
        void init() {
            basePath = new ElementPath("a/b");
        }

        @Test
        void secondElementDiffers() {
            ElementPath other = new ElementPath("a/c");
            assertFalse(basePath.equals(other), "Second element differs – should be false");
        }

        @Test
        void firstElementDiffers() {
            ElementPath other = new ElementPath("x/b");
            assertFalse(basePath.equals(other), "First element differs – should be false");
        }
    }

    /**
     * All elements match – both identical content and self‑comparison.
     */
    @Nested
    class AllElementsMatchTests {

        private ElementPath basePath;

        @BeforeEach
        void init() {
            basePath = new ElementPath("a/b");
        }

        @Test
        void otherHasSameContent() {
            ElementPath other = new ElementPath("a/b");
            assertTrue(basePath.equals(other), "Identical content – should be true");
        }

        @Test
        void selfComparison() {
            assertTrue(basePath.equals(basePath), "Self comparison – should be true");
        }
    }

    /**
     * Empty‑path scenarios.
     */
    @Nested
    class EmptyPathTests {

        @Test
        void twoEmptyPathsAreEqual() {
            ElementPath p1 = new ElementPath();
            ElementPath p2 = new ElementPath();
            assertTrue(p1.equals(p2), "Both empty – should be true");
        }

        @Test
        void emptyVsNonEmptyIsFalse() {
            ElementPath empty = new ElementPath();
            ElementPath nonEmpty = new ElementPath("x");
            assertFalse(empty.equals(nonEmpty), "Empty vs non‑empty – should be false");
        }
    }

    /**
     * Paths that contain {@code null} as an element.
     */
    @Nested
    class NullElementsInPartsTests {

        private ElementPath basePath;

        @BeforeEach
        void init() {
            basePath = new ElementPath("a/b");
        }

        @Test
        void otherHasNullSecondElement() {
            ElementPath other = new ElementPath("a");
            // now ["a", null]
            other.push(null);
            assertFalse(basePath.equals(other), "Other contains null at index 1 – equalityCheck should fail");
        }

        @Test
        void otherHasNullFirstElement() {
            ElementPath other = new ElementPath();
            // ["null"]
            other.push(null);
            // ["null","b"]
            other.push("b");
            assertFalse(basePath.equals(other), "Other contains null at index 0 – equalityCheck should fail");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Empty path using the no‑arg constructor
        emptyPath = new ElementPath();
        // Path with a single element using the String constructor
        singlePartPath = new ElementPath("root");
        // Path with multiple elements using the String constructor
        multiPartPath = new ElementPath("root/child/grandchild");
        // Another instance that should be equal to multiPartPath
        sameAsMultiPartPath = new ElementPath("root/child/grandchild");
        // Path with a different size (only two parts)
        differentSizePath = new ElementPath("root/child");
        // Path with same size as multiPartPath but different content
        differentContentPath = new ElementPath("root/child/other");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references (helpful for GC in larger suites)
        emptyPath = null;
        singlePartPath = null;
        multiPartPath = null;
        sameAsMultiPartPath = null;
        differentSizePath = null;
        differentContentPath = null;
    }

    static Stream<Arguments> nullAndTypeProvider() {
        return Stream.of(arguments(null, false, "null argument must return false"), arguments(new Object(), false, "different class must return false"));
    }

    @Test
    void equalsShouldReturnFalseWhenOtherIsNull() {
        assertFalse(multiPartPath.equals(null), "equals(null) must return false");
    }

    @Test
    void equalsShouldReturnFalseWhenOtherIsDifferentClass() {
        assertFalse(multiPartPath.equals("some string"), "equals(Object of different type) must return false");
    }

    @Test
    void equalsShouldReturnTrueForIdenticalObject() {
        assertTrue(multiPartPath.equals(multiPartPath), "An object must be equal to itself");
    }

    @Test
    void equalsShouldReturnTrueForDifferentInstancesWithSameContent() {
        assertTrue(multiPartPath.equals(sameAsMultiPartPath), "Two distinct ElementPath instances with identical parts must be equal");
    }

    @Test
    void equalsShouldReturnFalseWhenSizeDiffers() {
        assertFalse(multiPartPath.equals(differentSizePath), "ElementPath objects with different sizes must not be equal");
    }

    @Test
    void equalsShouldReturnFalseWhenContentDiffersEvenIfSizeIsSame() {
        assertFalse(multiPartPath.equals(differentContentPath), "ElementPath objects with same size but different elements must not be equal");
    }

    @Test
    void equalsShouldReturnTrueForTwoEmptyPaths() {
        ElementPath anotherEmpty = new ElementPath();
        assertTrue(emptyPath.equals(anotherEmpty), "Two empty ElementPath instances must be equal");
    }

    @Test
    void equalsShouldReturnFalseWhenComparingEmptyWithNonEmpty() {
        assertFalse(emptyPath.equals(singlePartPath), "Empty path must not be equal to a non‑empty path");
    }

    @Test
    void sizeReflectsNumberOfParts() {
        assertEquals(0, emptyPath.size());
        assertEquals(1, singlePartPath.size());
        assertEquals(3, multiPartPath.size());
    }

    @Test
    void getShouldReturnCorrectElements() {
        List<String> expected = Arrays.asList("root", "child", "grandchild");
        for (int i = 0; i < expected.size(); i++) {
            assertEquals(expected.get(i), multiPartPath.get(i));
        }
    }

    /**
     * Verify that {@code duplicate()} returns an equal but distinct instance.
     */
    @Test
    void duplicatePathEquality() {
        ElementPath original = new ElementPath("a/b/c");
        ElementPath copy = original.duplicate();
        assertNotSame(original, copy, "duplicate() must return a new instance");
        assertTrue(original.equals(copy), "duplicate() should be equal to the original");
        // also check symmetry
        assertTrue(copy.equals(original), "Equality must be symmetric");
    }

    /**
     * Equality must be case‑sensitive.
     */
    @Test
    void caseSensitivity() {
        ElementPath lower = new ElementPath("a/b");
        ElementPath mixed = new ElementPath("A/b");
        assertFalse(lower.equals(mixed), "Case difference should make equals return false");
    }

    /**
     * Symmetry test: a.equals(b) && b.equals(a) for identical content.
     */
    @Test
    void symmetryOfEquality() {
        ElementPath a = new ElementPath("a/b");
        ElementPath b = new ElementPath("a/b");
        assertTrue(a.equals(b), "a.equals(b) should be true");
        assertTrue(b.equals(a), "b.equals(a) should be true (symmetry)");
    }

    /**
     * Self‑equality after a temporary mutation (push + pop).
     */
    @Test
    void selfEqualityAfterMutation() {
        ElementPath path = new ElementPath("a/b");
        // mutate
        path.push("temp");
        // back to original state
        path.pop();
        assertTrue(path.equals(path), "After push/pop the instance must still equal itself");
    }

    /**
     * Simulate a corrupted internal state where {@code partList} is {@code null}.
     * The method should throw a {@link NullPointerException}.
     */
    @Test
    void nullInternalPartListThrowsNPE() throws Exception {
        ElementPath corrupted = new ElementPath("x/y");
        // Force the private field `partList` to null via reflection
        Field field = ElementPath.class.getDeclaredField("partList");
        field.setAccessible(true);
        field.set(corrupted, null);
        ElementPath other = new ElementPath("x/y");
        assertThrows(NullPointerException.class, () -> corrupted.equals(other), "When internal partList is null, equals should throw NPE");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: equals({1}) => {2}")
    @MethodSource("nullAndTypeProvider")
    void nullAndTypeGuardTests(Object other, boolean expected, String description) {
        boolean result = multiPartPath.equals(other);
        assertEquals(expected, result, description);
    }
}
