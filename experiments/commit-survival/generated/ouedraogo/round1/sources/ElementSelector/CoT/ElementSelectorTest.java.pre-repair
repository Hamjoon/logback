package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * JUnit 4 test suite for {@link ElementSelector}.
 *
 * The test cases cover:
 * <ul>
 *   <li>All public constructors.</li>
 *   <li>Basic functionality of each public method.</li>
 *   <li>Edge‑cases such as {@code null} arguments, empty selectors and case‑insensitivity.</li>
 *   <li>Contract between {@code equals()} and {@code hashCode()}.</li>
 * </ul>
 */
public class ElementSelectorTest {

    /* --------------------------------------------------------------------- */
    /*  Helper methods                                                      */
    /* --------------------------------------------------------------------- */

    /** Creates an {@link ElementSelector} from a var‑args list of parts. */
    private ElementSelector selectorFromParts(String... parts) {
        List<String> list = Arrays.asList(parts);
        return new ElementSelector(list);
    }

    /** Creates an {@link ElementSelector} from a slash‑separated string. */
    private ElementSelector selectorFromString(String path) {
        return new ElementSelector(path);
    }

    /* --------------------------------------------------------------------- */
    /*  1. Constructors                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructorNoArgCreatesEmptySelector() {
        ElementSelector sel = new ElementSelector();
        assertEquals("Empty selector should have size 0", 0, sel.size());
    }

    @Test
    public void constructorListCreatesSelectorWithGivenParts() {
        ElementSelector sel = selectorFromParts("alpha", "beta", "gamma");
        assertEquals(3, sel.size());
        assertEquals("alpha", sel.get(0));
        assertEquals("beta",  sel.get(1));
        assertEquals("gamma", sel.get(2));
    }

    @Test
    public void constructorStringParsesSlashSeparatedPath() {
        ElementSelector sel = selectorFromString("one/two/three");
        assertEquals(3, sel.size());
        assertEquals("one",   sel.get(0));
        assertEquals("two",   sel.get(1));
        assertEquals("three", sel.get(2));
    }

    @Test
    public void constructorStringHandlesLeadingAndTrailingSlashes() {
        ElementSelector sel = selectorFromString("/lead/trail/");
        // Expected to ignore empty components caused by leading/trailing slashes
        assertEquals(2, sel.size());
        assertEquals("lead",  sel.get(0));
        assertEquals("trail", sel.get(1));
    }

    /* --------------------------------------------------------------------- */
    /*  2. fullPathMatch(ElementPath)                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void fullPathMatchReturnsTrueForIdenticalSelectors() {
        ElementSelector a = selectorFromString("a/b/c");
        ElementSelector b = selectorFromString("a/b/c");
        assertTrue(a.fullPathMatch(b));
    }

    @Test
    public void fullPathMatchIsCaseInsensitive() {
        ElementSelector a = selectorFromString("A/B/C");
        ElementSelector b = selectorFromString("a/b/c");
        assertTrue(a.fullPathMatch(b));
    }

    @Test
    public void fullPathMatchReturnsFalseWhenLengthsDiffer() {
        ElementSelector a = selectorFromString("a/b");
        ElementSelector b = selectorFromString("a/b/c");
        assertFalse(a.fullPathMatch(b));
    }

    @Test
    public void fullPathMatchReturnsFalseWhenAnyComponentDiffers() {
        ElementSelector a = selectorFromString("a/b/c");
        ElementSelector b = selectorFromString("a/x/c");
        assertFalse(a.fullPathMatch(b));
    }

    /* --------------------------------------------------------------------- */
    /*  3. getTailMatchLength(ElementPath)                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void getTailMatchLengthReturnsZeroForNullArgument() {
        ElementSelector sel = selectorFromString("x/y");
        assertEquals(0, sel.getTailMatchLength(null));
    }

    @Test
    public void getTailMatchLengthReturnsZeroWhenEitherSideIsEmpty() {
        ElementSelector empty = new ElementSelector();
        ElementSelector nonEmpty = selectorFromString("a/b");
        assertEquals(0, empty.getTailMatchLength(nonEmpty));
        assertEquals(0, nonEmpty.getTailMatchLength(empty));
    }

    @Test
    public void getTailMatchLengthCountsMatchingTailComponents() {
        ElementSelector a = selectorFromString("p/q/r");
        ElementSelector b = selectorFromString("x/q/r");
        // Tail "q/r" matches -> length 2
        assertEquals(2, a.getTailMatchLength(b));
    }

    @Test
    public void getTailMatchLengthStopsAtFirstMismatchFromEnd() {
        ElementSelector a = selectorFromString("a/b/c/d");
        ElementSelector b = selectorFromString("x/b/c/e");
        // Only "c" matches at the tail (position -2), then mismatch at -1
        assertEquals(1, a.getTailMatchLength(b));
    }

    @Test
    public void getTailMatchLengthWorksWhenOnePathIsShorter() {
        ElementSelector longer = selectorFromString("one/two/three");
        ElementSelector shorter = selectorFromString("two/three");
        // Both share "two/three" at the tail -> length 2
        assertEquals(2, longer.getTailMatchLength(shorter));
        assertEquals(2, shorter.getTailMatchLength(longer));
    }

    /* --------------------------------------------------------------------- */
    /*  4. isContainedIn(ElementPath)                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void isContainedInReturnsFalseForNullArgument() {
        ElementSelector sel = selectorFromString("a/b");
        assertFalse(sel.isContainedIn(null));
    }

    @Test
    public void isContainedInDetectsExactContainment() {
        ElementSelector inner = selectorFromString("b/c");
        ElementSelector outer = selectorFromString("a/b/c/d");
        // inner's stable string "b/c" is a substring of outer's stable string
        assertTrue(inner.isContainedIn(outer));
    }

    @Test
    public void isContainedInReturnsFalseWhenNotContained() {
        ElementSelector inner = selectorFromString("x/y");
        ElementSelector outer = selectorFromString("a/b/c");
        assertFalse(inner.isContainedIn(outer));
    }

    /* --------------------------------------------------------------------- */
    /*  5. getPrefixMatchLength(ElementPath)                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void getPrefixMatchLengthReturnsZeroForNullArgument() {
        ElementSelector sel = selectorFromString("a/b");
        assertEquals(0, sel.getPrefixMatchLength(null));
    }

    @Test
    public void getPrefixMatchLengthReturnsZeroWhenEitherSideIsEmpty() {
        ElementSelector empty = new ElementSelector();
        ElementSelector nonEmpty = selectorFromString("a/b");
        assertEquals(0, empty.getPrefixMatchLength(nonEmpty));
        assertEquals(0, nonEmpty.getPrefixMatchLength(empty));
    }

    @Test
    public void getPrefixMatchLengthCountsMatchingPrefixComponents() {
        ElementSelector a = selectorFromString("a/b/c");
        ElementSelector b = selectorFromString("a/b/x");
        // Prefix "a/b" matches -> length 2
        assertEquals(2, a.getPrefixMatchLength(b));
    }

    @Test
    public void getPrefixMatchLengthStopsAtFirstMismatchFromStart() {
        ElementSelector a = selectorFromString("x/y/z");
        ElementSelector b = selectorFromString("a/y/z");
        // First component mismatches, so length 0
        assertEquals(0, a.getPrefixMatchLength(b));
    }

    @Test
    public void getPrefixMatchLengthWorksWhenOnePathIsShorter() {
        ElementSelector longer = selectorFromString("a/b/c");
        ElementSelector shorter = selectorFromString("a/b");
        // Shared prefix is "a/b" -> length 2
        assertEquals(2, longer.getPrefixMatchLength(shorter));
        assertEquals(2, shorter.getPrefixMatchLength(longer));
    }

    /* --------------------------------------------------------------------- */
    /*  6. equals(Object) and hashCode()                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void equalsIsTrueForSameInstance() {
        ElementSelector sel = selectorFromString("same/path");
        assertTrue(sel.equals(sel));
    }

    @Test
    public void equalsIsTrueForDifferentInstancesWithSameContentIgnoringCase() {
        ElementSelector a = selectorFromString("Case/Insensitive");
        ElementSelector b = selectorFromString("case/insensitive");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void equalsIsFalseWhenOtherIsNullOrDifferentClass() {
        ElementSelector sel = selectorFromString("something");
        assertFalse(sel.equals(null));
        assertFalse(sel.equals("not an ElementSelector"));
    }

    @Test
    public void equalsIsFalseWhenContentDiffers() {
        ElementSelector a = selectorFromString("a/b/c");
        ElementSelector b = selectorFromString("a/b/x");
        assertFalse(a.equals(b));
    }

    @Test
    public void hashCodeIsConsistentWithEquals() {
        ElementSelector a = selectorFromString("Alpha/Beta");
        ElementSelector b = selectorFromString("alpha/beta");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCodeChangesWhenContentChanges() {
        ElementSelector a = selectorFromString("one/two");
        ElementSelector b = selectorFromString("one/three");
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /*  7. Additional sanity checks                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void toStringReflectsUnderlying Path() {
        ElementSelector sel = selectorFromString("foo/bar");
        String s = sel.toString();
        // The exact format of toString() is not specified, but it must contain the parts
        assertThat(s, Matchers.containsString("foo"));
        assertThat(s, Matchers.containsString("bar"));
    }
}
