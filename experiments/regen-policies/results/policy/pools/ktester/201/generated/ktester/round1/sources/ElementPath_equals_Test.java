package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

// kept from the template; no mocks are used
@ExtendWith(MockitoExtension.class)
class ElementPath_equals_Test {

    static Stream<Arguments> sizeMismatchProvider() {
        return Stream.of(// first path empty, second has one element
        Arguments.of(new ElementPath(), new ElementPath("a"), "Empty path vs path with 1 element should not be equal"), // first path empty, second has two elements
        Arguments.of(new ElementPath(), new ElementPath("a/b"), "Empty path vs path with 2 elements should not be equal"));
    }

    static Stream<Arguments> elementMismatchProvider() {
        return Stream.of(// first element differs
        Arguments.of(new ElementPath("one/two"), new ElementPath("alpha/two"), "First element differs – should return false"), // second element differs
        Arguments.of(new ElementPath("one/two"), new ElementPath("one/gamma"), "Second element differs – should return false"));
    }

    static Stream<Arguments> successfulEqualityProvider() {
        return Stream.of(// self‑reference
        Arguments.of(new ElementPath("alpha/beta"), new ElementPath("alpha/beta"), "Self reference – should be true"), // distinct objects with identical content
        Arguments.of(new ElementPath("one/two/three"), new ElementPath("one/two/three"), "Distinct objects with same elements – should be true"), // two empty paths
        Arguments.of(new ElementPath(), new ElementPath(), "Two empty paths – should be true"));
    }

    /**
     * Utility that creates an {@link ElementPath} with a null element at the requested index.
     * Some constructors may internally reject nulls, so we fallback to reflection.
     */
    private ElementPath createPathWithNullAt(int index, List<String> base) throws Exception {
        ElementPath path = new ElementPath(base);
        // Ensure the internal list is mutable and replace the element at the given index with null
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ArrayList<String> internal = (ArrayList<String>) partListField.get(path);
        internal.set(index, null);
        return path;
    }

    @Test
    void equals_nullObject_returnsFalse() {
        // given
        ElementPath path = new ElementPath("a/b/c");
        // when
        boolean result = path.equals(null);
        // then
        assertFalse(result, "equals(null) should return false");
    }

    @Test
    void equals_nonElementPathObject_returnsFalse() {
        // given
        ElementPath path = new ElementPath("a/b");
        String notAnElementPath = "some string";
        // when
        boolean result = path.equals(notAnElementPath);
        // then
        assertFalse(result, "equals(Object) with a non‑ElementPath should return false");
    }

    @Test
    void equals_differentSize_returnsFalse() {
        // given
        ElementPath path1 = new ElementPath("a/b/c");
        ElementPath path2 = new ElementPath("a/b");
        // when
        boolean result = path1.equals(path2);
        // then
        assertFalse(result, "Paths with different sizes must not be equal");
    }

    @Test
    void equals_sameSizeDifferentElements_returnsFalse() {
        // given
        ElementPath path1 = new ElementPath("a/b/c");
        // second element differs
        ElementPath path2 = new ElementPath("a/x/c");
        // when
        boolean result = path1.equals(path2);
        // then
        assertFalse(result, "Paths with same size but different elements must not be equal");
    }

    @Test
    void equals_identicalContent_returnsTrue() {
        // given
        ElementPath path1 = new ElementPath("a/b/c");
        ElementPath path2 = new ElementPath("a/b/c");
        // when
        boolean result = path1.equals(path2);
        // then
        assertTrue(result, "Paths built from the same string should be equal");
    }

    @Test
    void equals_sameInstance_returnsTrue() {
        // given
        ElementPath path = new ElementPath("x/y");
        // when
        // reflexive property
        boolean result = path.equals(path);
        // then
        assertTrue(result, "An object must be equal to itself");
    }

    @Test
    void equals_symmetricProperty_holds() {
        // given
        ElementPath pathA = new ElementPath("p/q/r");
        ElementPath pathB = new ElementPath("p/q/r");
        // when
        boolean aEqualsB = pathA.equals(pathB);
        boolean bEqualsA = pathB.equals(pathA);
        // then
        assertTrue(aEqualsB, "pathA should equal pathB");
        assertTrue(bEqualsA, "pathB should equal pathA (symmetry)");
    }

    @Test
    void equals_usingListConstructor_returnsTrue() {
        // given
        List<String> parts = Arrays.asList("one", "two", "three");
        ElementPath fromList = new ElementPath(parts);
        ElementPath fromString = new ElementPath("one/two/three");
        // when
        boolean result = fromList.equals(fromString);
        // then
        assertTrue(result, "Path created from a List must equal an equivalent path created from a String");
    }

    @Test
    void equals_emptyPaths_areEqual() {
        // given
        // default ctor → empty list
        ElementPath empty1 = new ElementPath();
        // string ctor with empty string → empty list
        ElementPath empty2 = new ElementPath("");
        // when
        boolean result = empty1.equals(empty2);
        // then
        assertTrue(result, "Two empty ElementPath instances should be equal");
    }

    @ParameterizedTest(name = "[{index}] size mismatch: {0}")
    @MethodSource("sizeMismatchProvider")
    void equals_sizeMismatch_returnsFalse(ElementPath left, ElementPath right, String description) {
        // when
        boolean result = left.equals(right);
        // then
        assertFalse(result, description);
    }

    @ParameterizedTest(name = "[{index}] element mismatch: {0}")
    @MethodSource("elementMismatchProvider")
    void equals_elementMismatch_returnsFalse(ElementPath left, ElementPath right, String description) {
        // when
        boolean result = left.equals(right);
        // then
        assertFalse(result, description);
    }

    @ParameterizedTest(name = "[{index}] successful equality: {2}")
    @MethodSource("successfulEqualityProvider")
    void equals_successfulEquality_returnsTrue(ElementPath left, ElementPath right, String description) {
        // when
        boolean result = left.equals(right);
        // then
        assertTrue(result, description);
    }

    @Test
    void equals_internalNullElement_secondElementNull_throwsNPE() {
        // given: both paths contain a null as the second element
        ElementPath left = new ElementPath(Arrays.asList("alpha", null));
        ElementPath right = new ElementPath(Arrays.asList("alpha", null));
        // when / then
        assertThrows(NullPointerException.class, () -> left.equals(right), "Equality check should propagate NullPointerException when both paths contain a null element");
    }

    @Test
    void equals_internalNullElement_firstElementNull_throwsNPE() {
        // given: both paths contain a null as the first element
        ElementPath left = new ElementPath(Arrays.asList(null, "beta"));
        ElementPath right = new ElementPath(Arrays.asList(null, "beta"));
        // when / then
        assertThrows(NullPointerException.class, () -> left.equals(right), "Equality check should propagate NullPointerException when a null element is present at index 0");
    }

    @Test
    void equals_internalNullElement_viaReflection_throwsNPE() throws Exception {
        // given: create a path where the second element is null using reflection
        ElementPath left = createPathWithNullAt(1, Arrays.asList("alpha", "beta"));
        ElementPath right = createPathWithNullAt(1, Arrays.asList("alpha", "beta"));
        // when / then
        assertThrows(NullPointerException.class, () -> left.equals(right), "Reflection‑injected null should cause NullPointerException during equalityCheck");
    }
}