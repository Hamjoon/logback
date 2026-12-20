package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

class ElementSelector_getPrefixMatchLength_Test {

    @Test
    void whenArgumentIsNull_thenReturnZero() {
        ElementSelector selector = new ElementSelector("a/b");
        assertEquals(0, selector.getPrefixMatchLength(null));
    }

    @Test
    void whenSelectorIsEmpty_thenReturnZero() {
        // partList is empty
        ElementSelector emptySelector = new ElementSelector();
        ElementPath path = new ElementPath("a/b");
        assertEquals(0, emptySelector.getPrefixMatchLength(path));
    }

    @Test
    void whenPathIsEmpty_thenReturnZero() {
        ElementSelector selector = new ElementSelector("a/b");
        // partList is empty
        ElementPath emptyPath = new ElementPath();
        assertEquals(0, selector.getPrefixMatchLength(emptyPath));
    }

    @Test
    void whenBothAreExactlyTheSame_thenReturnFullLength() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("a/b/c");
        assertEquals(3, selector.getPrefixMatchLength(path));
    }

    @Test
    void whenSelectorIsLongerThanPath_thenReturnPathLengthIfPrefixMatches() {
        ElementSelector selector = new ElementSelector("a/b/c/d");
        ElementPath path = new ElementPath("a/b/c");
        assertEquals(3, selector.getPrefixMatchLength(path));
    }

    @Test
    void whenPathIsLongerThanSelector_thenReturnSelectorLengthIfPrefixMatches() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath path = new ElementPath("a/b/c/d");
        assertEquals(2, selector.getPrefixMatchLength(path));
    }

    @Test
    void whenPrefixMatchesOnlyPartially_thenReturnLengthOfMatchingPrefix() {
        ElementSelector selector = new ElementSelector("a/x/c");
        ElementPath path = new ElementPath("a/b/c");
        // only the first element matches
        assertEquals(1, selector.getPrefixMatchLength(path));
    }

    @Test
    void wildcardDoesNotIncreasePrefixLength() {
        // According to the existing test suite, a wildcard part does not count
        // as a matching prefix element.
        ElementSelector selector = new ElementSelector("/a/*");
        ElementPath path = new ElementPath("/a/b");
        assertEquals(1, selector.getPrefixMatchLength(path));
        // Even when the wildcard is the first part it contributes 0.
        ElementSelector selector2 = new ElementSelector("/*");
        ElementPath path2 = new ElementPath("/a/b");
        assertEquals(0, selector2.getPrefixMatchLength(path2));
    }

    @Test
    void caseInsensitiveMatching() {
        // The equality check is case‑insensitive.
        ElementSelector selector = new ElementSelector("/A/b");
        ElementPath path = new ElementPath("/a/B");
        // Both parts match ignoring case.
        assertEquals(2, selector.getPrefixMatchLength(path));
    }

    @Test
    void complexMixedScenario() {
        // Mix of exact parts, case differences and wildcards.
        ElementSelector selector = new ElementSelector("/X/*/C");
        ElementPath path = new ElementPath("/x/Y/c");
        // "/X" matches "/x" (case‑insensitive) → 1
        // "*" does NOT increase the prefix length → still 1
        // "C" matches "c" (case‑insensitive) but it is after a wildcard,
        // the loop stops at the first non‑matching equalityCheck, so result stays 1.
        assertEquals(1, selector.getPrefixMatchLength(path));
    }

    /**
     * Regression test for the scenario where the {@code partList} field of the
     * {@link ElementSelector} instance is {@code null}. The method accesses
     * {@code this.partList.size()}, which should throw a {@link NullPointerException}
     * in this corrupted state.
     *
     * The test uses reflection to set the inherited {@code partList} field to {@code null}
     * because it is not accessible through the public API.
     */
    @Test
    void whenSelfPartListIsNull_thenThrowNullPointerException() throws Exception {
        // Arrange: a normal selector with a valid path
        ElementSelector selector = new ElementSelector("a/b");
        // Use reflection to corrupt the internal state
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        partListField.set(selector, null);
        // A non‑null argument to ensure the NPE originates from the selector's own state
        ElementPath nonNullPath = new ElementPath("a/b");
        // Act & Assert: invoking the method must throw NullPointerException
        assertThrows(NullPointerException.class, () -> selector.getPrefixMatchLength(nonNullPath), "Expected NullPointerException when selector's partList is null");
    }
}
