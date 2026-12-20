package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ElementSelector_fullPathMatch_Test {

    /**
     * Supplies selector / path pairs that are expected to match completely.
     */
    private static Stream<Arguments> samePathProvider() {
        return Stream.of(// ["logger","appender","encoder"]
        Arguments.of("logger/appender/encoder", Arrays.asList("logger", "appender", "encoder"), true, "Selector and argument have identical element sequences; fullPathMatch should return true."), // ["root"]
        Arguments.of("root", Collections.singletonList("root"), true, "Both selector and argument consist of a single identical element; should match."), // [] (empty)
        // empty string creates an empty selector via the constructor
        Arguments.// empty string creates an empty selector via the constructor
        of(// empty string creates an empty selector via the constructor
        "", Collections.emptyList(), true, "Both selector and argument are empty (size 0); an empty path fully matches another empty path."));
    }

    /**
     * Uses reflection to replace the internal {@code List<String>} that {@link ElementPath}
     * (and therefore {@link ElementSelector}) stores its elements in.
     *
     * <p>The exact field name is not part of the public API, so we locate the first
     * field of type {@code List} in the class hierarchy and set it accessible.
     *
     * @param target the {@code ElementPath} or subclass instance to modify
     * @param elements the list of elements to inject (may contain {@code null})
     * @throws Exception if reflection fails
     */
    private static void setPathElements(Object target, List<String> elements) throws Exception {
        Class<?> clazz = target.getClass();
        Field listField = null;
        // Walk up the class hierarchy until we find a List field.
        while (clazz != null && listField == null) {
            for (Field f : clazz.getDeclaredFields()) {
                if (List.class.isAssignableFrom(f.getType())) {
                    listField = f;
                    break;
                }
            }
            clazz = clazz.getSuperclass();
        }
        if (listField == null) {
            throw new IllegalStateException("Unable to locate internal List field in " + target.getClass());
        }
        listField.setAccessible(true);
        listField.set(target, new ArrayList<>(elements));
    }

    @Test
    void fullPathMatch_exactMatch_returnsTrue() {
        // selector and path have the same elements in the same order
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("a/b/c");
        assertTrue(selector.fullPathMatch(path), "fullPathMatch should return true when both selector and path are identical");
    }

    @Test
    void fullPathMatch_sizeMismatch_returnsFalse() {
        // selector has fewer elements than the path
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath path = new ElementPath("a/b/c");
        assertFalse(selector.fullPathMatch(path), "fullPathMatch should return false when the sizes differ");
    }

    @Test
    void fullPathMatch_differentElement_returnsFalse() {
        // same size but one element differs
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("a/x/c");
        assertFalse(selector.fullPathMatch(path), "fullPathMatch should return false when any element differs");
    }

    @Test
    void fullPathMatch_emptyPaths_returnTrue() {
        // both selector and path are empty – size 0
        ElementSelector selector = new ElementSelector();
        ElementPath path = new ElementPath();
        assertTrue(selector.fullPathMatch(path), "fullPathMatch should return true for two empty paths");
    }

    @Test
    void fullPathMatch_singleElementMatch_returnsTrue() {
        // single‑element selector and matching path
        ElementSelector selector = new ElementSelector("root");
        ElementPath path = new ElementPath("root");
        assertTrue(selector.fullPathMatch(path), "fullPathMatch should return true for matching single‑element paths");
    }

    @Test
    void fullPathMatch_singleElementMismatch_returnsFalse() {
        // single‑element selector but different path element
        ElementSelector selector = new ElementSelector("root");
        ElementPath path = new ElementPath("leaf");
        assertFalse(selector.fullPathMatch(path), "fullPathMatch should return false when single elements differ");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("samePathProvider")
    void fullPathMatch_samePath_variants(String selectorString, List<String> pathElements, boolean expected, String description) throws Exception {
        // Build selector using the public constructor that accepts a '/'‑separated string.
        ElementSelector selector = selectorString.isEmpty() ? new ElementSelector() : new ElementSelector(selectorString);
        // Build a plain ElementPath using the public constructor that accepts a '/'‑separated string.
        // When the expected list is empty we can use the no‑arg constructor.
        ElementPath path = pathElements.isEmpty() ? new ElementPath() : new ElementPath(String.join("/", pathElements));
        // Verify the contract.
        assertEquals(expected, selector.fullPathMatch(path), description);
    }

    @Test
    void fullPathMatch_nullPath_throwsNullPointerException() {
        ElementSelector selector = new ElementSelector("a/b/c");
        // Passing null should cause a NPE when selector tries to call path.size()
        assertThrows(NullPointerException.class, () -> selector.fullPathMatch(null), "Calling fullPathMatch with a null argument should throw NullPointerException");
    }

    @Test
    void fullPathMatch_nullElementInSelector_throwsNullPointerException() throws Exception {
        // Create a selector whose internal list contains a null at index 0.
        // start with empty selector
        ElementSelector selector = new ElementSelector();
        setPathElements(selector, Arrays.asList(null, "appender", "encoder"));
        // Path with non‑null elements – size must match selector size (3)
        ElementPath path = new ElementPath("appender/encoder/xyz");
        // The private equalityCheck will receive a null 'x' and is expected to throw NPE.
        assertThrows(NullPointerException.class, () -> selector.fullPathMatch(path), "A null element inside the selector should cause NullPointerException");
    }

    @Test
    void fullPathMatch_nullElementInArgument_throwsNullPointerException() throws Exception {
        // Normal selector (non‑null elements)
        ElementSelector selector = new ElementSelector("appender/encoder");
        // Build a path whose internal list contains a null at index 0.
        // empty path first
        ElementPath path = new ElementPath();
        setPathElements(path, Arrays.asList(null, "encoder"));
        // The private equalityCheck will receive a null 'y' and is expected to throw NPE.
        assertThrows(NullPointerException.class, () -> selector.fullPathMatch(path), "A null element inside the argument path should cause NullPointerException");
    }
}