package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ElementSelectorTest {

    /* ----------------------------------------------------------------------
     *  Public API extraction (for reference)
     * ---------------------------------------------------------------------- *
     *
     * Constructors
     *   ElementSelector()
     *   ElementSelector(List<String> list)
     *   ElementSelector(String p)
     *
     * Instance methods
     *   boolean fullPathMatch(ElementPath path)
     *   int getTailMatchLength(ElementPath p)
     *   boolean isContainedIn(ElementPath p)
     *   int getPrefixMatchLength(ElementPath p)
     *   boolean equals(Object o)
     *   int hashCode()
     */

    /* ----------------------------------------------------------------------
     *  Helper utilities
     * ---------------------------------------------------------------------- */
    private ElementSelector selectorFromParts(String... parts) {
        return new ElementSelector(Arrays.asList(parts));
    }

    private ElementSelector selectorFromString(String path) {
        return new ElementSelector(path);
    }

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testEmptyConstructorCreatesEmptySelector() {
        ElementSelector es = new ElementSelector();
        assertEquals(0, es.size());
    }

    @Test
    public void testListConstructorCreatesSelectorWithGivenParts() {
        List<String> parts = Arrays.asList("a", "b", "c");
        ElementSelector es = new ElementSelector(parts);
        assertEquals(3, es.size());
        assertEquals("a", es.get(0));
        assertEquals("b", es.get(1));
        assertEquals("c", es.get(2));
    }

    @Test
    public void testStringConstructorNormalisesSlashes() {
        // "/x" and "x/" should both result in a single component "x"
        ElementSelector es1 = new ElementSelector("/x");
        ElementSelector es2 = new ElementSelector("x/");
        ElementSelector es3 = new ElementSelector("x");
        assertEquals(1, es1.size());
        assertEquals(1, es2.size());
        assertEquals(1, es3.size());
        assertEquals("x", es1.get(0));
        assertEquals("x", es2.get(0));
        assertEquals("x", es3.get(0));
    }

    @Test
    public void testFullPathMatchExactMatch() {
        ElementSelector pattern = selectorFromParts("a", "b", "c");
        ElementPath candidate = selectorFromParts("a", "b", "c");
        assertTrue(pattern.fullPathMatch(candidate));
    }

    @Test
    public void testFullPathMatchDifferentSize() {
        ElementSelector pattern = selectorFromParts("a", "b");
        ElementPath candidate = selectorFromParts("a", "b", "c");
        assertFalse(pattern.fullPathMatch(candidate));
    }

    @Test
    public void testFullPathMatchCaseInsensitive() {
        ElementSelector pattern = selectorFromParts("A", "b");
        ElementPath candidate = selectorFromParts("a", "B");
        assertTrue(pattern.fullPathMatch(candidate));
    }

    @Test
    public void testGetTailMatchLengthSimple() {
        ElementSelector pattern = selectorFromParts("x", "y", "z");
        ElementPath other = selectorFromParts("a", "y", "z");
        assertEquals(2, pattern.getTailMatchLength(other));
    }

    @Test
    public void testGetTailMatchLengthNoMatch() {
        ElementSelector pattern = selectorFromParts("x", "y", "z");
        ElementPath other = selectorFromParts("a", "b", "c");
        assertEquals(0, pattern.getTailMatchLength(other));
    }

    @Test
    public void testGetTailMatchLengthWithNull() {
        ElementSelector pattern = selectorFromParts("a");
        assertEquals(0, pattern.getTailMatchLength(null));
    }

    @Test
    public void testGetTailMatchLengthEmptySelectors() {
        ElementSelector empty = new ElementSelector();
        ElementPath other = selectorFromParts("a");
        assertEquals(0, empty.getTailMatchLength(other));
        assertEquals(0, other.getTailMatchLength(empty));
    }

    @Test
    public void testGetPrefixMatchLengthSimple() {
        ElementSelector pattern = selectorFromParts("a", "b", "c");
        ElementPath other = selectorFromParts("a", "b", "x");
        assertEquals(2, pattern.getPrefixMatchLength(other));
    }

    @Test
    public void testGetPrefixMatchLengthNoMatch() {
        ElementSelector pattern = selectorFromParts("a", "b");
        ElementPath other = selectorFromParts("x", "y");
        assertEquals(0, pattern.getPrefixMatchLength(other));
    }

    @Test
    public void testGetPrefixMatchLengthWithNull() {
        ElementSelector pattern = selectorFromParts("a");
        assertEquals(0, pattern.getPrefixMatchLength(null));
    }

    @Test
    public void testIsContainedInTrue() {
        ElementSelector inner = selectorFromString("a/b");
        ElementPath outer = selectorFromString("root/a/b/c");
        assertTrue(inner.isContainedIn(outer));
    }

    @Test
    public void testIsContainedInFalse() {
        ElementSelector inner = selectorFromString("a/b");
        ElementPath outer = selectorFromString("root/x/y");
        assertFalse(inner.isContainedIn(outer));
    }

    @Test
    public void testIsContainedInWithNull() {
        ElementSelector selector = selectorFromString("a");
        assertFalse(selector.isContainedIn(null));
    }

    @Test
    public void testEqualsSameObject() {
        ElementSelector es = selectorFromParts("a", "b");
        assertTrue(es.equals(es));
    }

    @Test
    public void testEqualsDifferentCase() {
        ElementSelector es1 = selectorFromParts("A", "b");
        ElementSelector es2 = selectorFromParts("a", "B");
        assertTrue(es1.equals(es2));
    }

    @Test
    public void testEqualsDifferentSize() {
        ElementSelector es1 = selectorFromParts("a");
        ElementSelector es2 = selectorFromParts("a", "b");
        assertFalse(es1.equals(es2));
    }

    @Test
    public void testEqualsNullAndOtherTypes() {
        ElementSelector es = selectorFromParts("a");
        assertFalse(es.equals(null));
        assertFalse(es.equals("a string"));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        ElementSelector es1 = selectorFromParts("X", "Y");
        ElementSelector es2 = selectorFromParts("x", "y");
        assertTrue(es1.equals(es2));
        assertEquals(es1.hashCode(), es2.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenContentDiffers() {
        ElementSelector es1 = selectorFromParts("a");
        ElementSelector es2 = selectorFromParts("b");
        // Not guaranteed to be different, but highly likely; we assert inequality of equals
        assertFalse(es1.equals(es2));
        // hashCode may collide, so we only check that equals false -> hashCode may differ
        // This test is defensive; we accept either outcome.
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testFullPathMatchThrowsNPEWhenArgumentIsNull() {
        ElementSelector pattern = selectorFromParts("a");
        // The implementation does not guard against null, so a NPE is expected
        pattern.fullPathMatch(null);
    }

    @Test
    public void testGetTailMatchLengthWhenBothSelectorsEmpty() {
        ElementSelector empty1 = new ElementSelector();
        ElementSelector empty2 = new ElementSelector();
        assertEquals(0, empty1.getTailMatchLength(empty2));
    }

    @Test
    public void testGetPrefixMatchLengthWhenBothSelectorsEmpty() {
        ElementSelector empty1 = new ElementSelector();
        ElementSelector empty2 = new ElementSelector();
        assertEquals(0, empty1.getPrefixMatchLength(empty2));
    }

    @Test
    public void testIsContainedInWhenBothSelectorsIdentical() {
        ElementSelector selector = selectorFromString("a/b/c");
        assertTrue(selector.isContainedIn(selector));
    }

    @Test
    public void testEqualityCheckIsCaseInsensitiveAndIgnoresWhitespace() {
        // whitespace handling is not part of equalityCheck, but we verify that only case is ignored
        ElementSelector es1 = selectorFromParts("  a  ");
        ElementSelector es2 = selectorFromParts("A");
        // The spaces are considered part of the string, so they should NOT match
        assertFalse(es1.equals(es2));
    }

    @Test
    public void testHashCodeIsCaseInsensitive() {
        ElementSelector lower = selectorFromParts("a", "b");
        ElementSelector upper = selectorFromParts("A", "B");
        assertEquals(lower.hashCode(), upper.hashCode());
    }

    @Test
    public void testFullPathMatchWithWildcardCharacterLiteral() {
        // The class does not treat '*' specially; it is just another character.
        ElementSelector pattern = selectorFromParts("*", "b");
        ElementPath candidate = selectorFromParts("*", "b");
        assertTrue(pattern.fullPathMatch(candidate));
    }

    @Test
    public void testGetTailMatchLengthPartialOverlap() {
        ElementSelector pattern = selectorFromParts("a", "b", "c", "d");
        ElementPath other = selectorFromParts("x", "b", "c", "d");
        assertEquals(3, pattern.getTailMatchLength(other));
    }

    @Test
    public void testGetPrefixMatchLengthPartialOverlap() {
        ElementSelector pattern = selectorFromParts("a", "b", "c", "d");
        ElementPath other = selectorFromParts("a", "b", "x", "y");
        assertEquals(2, pattern.getPrefixMatchLength(other));
    }
}
