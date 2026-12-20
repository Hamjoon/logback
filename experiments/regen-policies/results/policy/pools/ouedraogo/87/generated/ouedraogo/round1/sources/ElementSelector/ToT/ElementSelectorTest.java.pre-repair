package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ElementSelector}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction from {@code String} and {@code List}</li>
 *   <li>{@code fullPathMatch}</li>
 *   <li>{@code getTailMatchLength}</li>
 *   <li>{@code getPrefixMatchLength}</li>
 *   <li>{@code isContainedIn}</li>
 *   <li>{@code equals} and {@code hashCode}</li>
 *   <li>Edge cases such as {@code null} arguments, empty paths and case‑insensitivity</li>
 * </ul>
 */
public class ElementSelectorTest {

    /* ----------------------------------------------------------------------
     * Helper utilities
     * ---------------------------------------------------------------------- */

    /** Convenience factory that builds a selector from a slash‑separated string. */
    private ElementSelector selector(String path) {
        return new ElementSelector(path);
    }

    /** Convenience factory that builds a selector from a list of components. */
    private ElementSelector selector(List<String> parts) {
        return new ElementSelector(parts);
    }

    /* ----------------------------------------------------------------------
     * Constructor tests
     * ---------------------------------------------------------------------- */

    @Test
    public void constructorFromStringHandlesLeadingAndTrailingSlashes() {
        ElementSelector s1 = selector("/a/b/c/");
        ElementSelector s2 = selector("a/b/c");
        assertEquals(s1, s2);
        assertEquals(3, s1.size());
        assertEquals("a", s1.get(0));
        assertEquals("b", s1.get(1));
        assertEquals("c", s1.get(2));
    }

    @Test
    public void constructorFromListPreservesOrderAndCase() {
        List<String> parts = Arrays.asList("X", "Y", "Z");
        ElementSelector sel = selector(parts);
        assertEquals(3, sel.size());
        assertEquals("X", sel.get(0));
        assertEquals("Y", sel.get(1));
        assertEquals("Z", sel.get(2));
    }

    /* ----------------------------------------------------------------------
     * fullPathMatch
     * ---------------------------------------------------------------------- */

    @Test
    public void fullPathMatchReturnsTrueForIdenticalPathsIgnoringCase() {
        ElementSelector a = selector("Alpha/Beta/Gamma");
        ElementSelector b = selector("alpha/beta/gamma");
        assertTrue(a.fullPathMatch(b));
        assertTrue(b.fullPathMatch(a));
    }

    @Test
    public void fullPathMatchReturnsFalseWhenLengthsDiffer() {
        ElementSelector shortSel = selector("a/b");
        ElementSelector longSel = selector("a/b/c");
        assertFalse(shortSel.fullPathMatch(longSel));
        assertFalse(longSel.fullPathMatch(shortSel));
    }

    @Test
    public void fullPathMatchReturnsFalseWhenAnyComponentDiffers() {
        ElementSelector a = selector("a/b/c");
        ElementSelector b = selector("a/X/c");
        assertFalse(a.fullPathMatch(b));
    }

    /* ----------------------------------------------------------------------
     * getTailMatchLength
     * ---------------------------------------------------------------------- */

    @Test
    public void getTailMatchLengthCountsMatchingTailComponents() {
        ElementSelector pattern = selector("x/y/z");
        ElementSelector candidate = selector("a/b/x/y/z");
        assertEquals(3, pattern.getTailMatchLength(candidate));
    }

    @Test
    public void getTailMatchLengthStopsAtFirstMismatchFromEnd() {
        ElementSelector pattern = selector("x/y/z");
        ElementSelector candidate = selector("a/b/x/Y/w");
        // only "x" matches at the tail, then mismatch (z vs w)
        assertEquals(1, pattern.getTailMatchLength(candidate));
    }

    @Test
    public void getTailMatchLengthHandlesEmptyOrNullArguments() {
        ElementSelector sel = selector("a/b");
        assertEquals(0, sel.getTailMatchLength(null));

        ElementSelector empty = selector("");
        assertEquals(0, empty.getTailMatchLength(sel));
        assertEquals(0, sel.getTailMatchLength(empty));
    }

    /* ----------------------------------------------------------------------
     * getPrefixMatchLength
     * ---------------------------------------------------------------------- */

    @Test
    public void getPrefixMatchLengthCountsMatchingPrefixComponents() {
        ElementSelector pattern = selector("a/b/c");
        ElementSelector candidate = selector("a/b/c/d/e");
        assertEquals(3, pattern.getPrefixMatchLength(candidate));
    }

    @Test
    public void getPrefixMatchLengthStopsAtFirstMismatchFromStart() {
        ElementSelector pattern = selector("a/b/c");
        ElementSelector candidate = selector("a/X/c/d");
        // only "a" matches at the start
        assertEquals(1, pattern.getPrefixMatchLength(candidate));
    }

    @Test
    public void getPrefixMatchLengthHandlesEmptyOrNullArguments() {
        ElementSelector sel = selector("a/b");
        assertEquals(0, sel.getPrefixMatchLength(null));

        ElementSelector empty = selector("");
        assertEquals(0, empty.getPrefixMatchLength(sel));
        assertEquals(0, sel.getPrefixMatchLength(empty));
    }

    /* ----------------------------------------------------------------------
     * isContainedIn
     * ---------------------------------------------------------------------- */

    @Test
    public void isContainedInDetectsExactContainment() {
        ElementSelector inner = selector("b/c");
        ElementSelector outer = selector("a/b/c/d");
        // toStableString() of outer contains that of inner
        assertTrue(inner.isContainedIn(outer));
    }

    @Test
    public void isContainedInIsFalseWhenNotContained() {
        ElementSelector inner = selector("x/y");
        ElementSelector outer = selector("a/b/c");
        assertFalse(inner.isContainedIn(outer));
    }

    @Test
    public void isContainedInHandlesNullGracefully() {
        ElementSelector sel = selector("a");
        assertFalse(sel.isContainedIn(null));
    }

    /* ----------------------------------------------------------------------
     * equals and hashCode
     * ---------------------------------------------------------------------- */

    @Test
    public void equalsIsCaseInsensitiveAndConsidersAllComponents() {
        ElementSelector a = selector("One/Two/Three");
        ElementSelector b = selector("one/two/three");
        assertEquals(a, b);
        assertEquals(b, a);
    }

    @Test
    public void equalsReturnsFalseForDifferentLengthsOrComponents() {
        ElementSelector a = selector("a/b");
        ElementSelector b = selector("a/b/c");
        ElementSelector c = selector("a/X");
        assertNotEquals(a, b);
        assertNotEquals(a, c);
    }

    @Test
    public void equalsReturnsFalseWhenOtherObjectIsNotElementSelector() {
        ElementSelector sel = selector("a/b");
        assertNotEquals(sel, "a/b");
        assertNotEquals(sel, null);
    }

    @Test
    public void hashCodeIsConsistentWithEquals() {
        ElementSelector a = selector("Alpha/Beta");
        ElementSelector b = selector("alpha/beta");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        ElementSelector c = selector("Alpha/Beta/Gamma");
        assertNotEquals(a, c);
        // hash codes may collide by chance, but a difference is expected here
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    @Test
    public void hashCodeIsInsensitiveToComponentCase() {
        ElementSelector upper = selector("A/B/C");
        ElementSelector lower = selector("a/b/c");
        assertEquals(upper.hashCode(), lower.hashCode());
    }

    /* ----------------------------------------------------------------------
     * Wildcard literal handling (the class does not treat '*' specially)
     * ---------------------------------------------------------------------- */

    @Test
    public void wildcardAsteriskIsTreatedAsLiteralString() {
        ElementSelector pattern = selector("*");
        ElementSelector candidate = selector("*");
        assertTrue(pattern.fullPathMatch(candidate));
        assertEquals(1, pattern.getPrefixMatchLength(candidate));
        assertEquals(1, pattern.getTailMatchLength(candidate));
    }

    @Test
    public void wildcardDoesNotMatchDifferentLiteral() {
        ElementSelector pattern = selector("*");
        ElementSelector candidate = selector("any");
        assertFalse(pattern.fullPathMatch(candidate));
    }
}
