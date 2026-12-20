package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ElementSelector}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public methods of {@code ElementSelector}</li>
 *   <li>Typical use cases, edge cases and error scenarios</li>
 *   <li>Behaviour of {@code equals} and {@code hashCode} contracts</li>
 *   <li>Constructor handling of leading/trailing slashes</li>
 * </ul>
 */
public class ElementSelectorTest {

    /* ---------------------------------------------------------------------- */
    /* Helper utilities                                                       */
    /* ---------------------------------------------------------------------- */

    /** Create a selector from a var‑args list of parts. */
    private static ElementSelector selector(String... parts) {
        return new ElementSelector(Arrays.asList(parts));
    }

    /** Create a selector from a path string (may contain leading/trailing '/'). */
    private static ElementSelector selectorFromPath(String path) {
        return new ElementSelector(path);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for constructors                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constructor_String_ignoresLeadingAndTrailingSlashes() {
        ElementSelector s1 = selectorFromPath("/a/b/c/");
        ElementSelector s2 = selectorFromPath("a/b/c");
        ElementSelector s3 = selector("a", "b", "c");

        assertEquals(s3, s1);
        assertEquals(s3, s2);
        assertEquals(3, s1.size());
        assertEquals("a", s1.get(0));
        assertEquals("b", s1.get(1));
        assertEquals("c", s1.get(2));
    }

    @Test
    public void constructor_List_createsExactCopy() {
        List<String> parts = Arrays.asList("first", "second");
        ElementSelector sel = new ElementSelector(parts);
        assertEquals(2, sel.size());
        assertEquals("first", sel.get(0));
        assertEquals("second", sel.get(1));
    }

    /* ---------------------------------------------------------------------- */
    /* fullPathMatch                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void fullPathMatch_trueWhenExactlySameIgnoringCase() {
        ElementSelector a = selector("One", "Two", "Three");
        ElementSelector b = selector("one", "TWO", "three");
        assertTrue(a.fullPathMatch(b));
    }

    @Test
    public void fullPathMatch_falseWhenSizeDiffers() {
        ElementSelector a = selector("a", "b");
        ElementSelector b = selector("a", "b", "c");
        assertFalse(a.fullPathMatch(b));
    }

    @Test
    public void fullPathMatch_falseWhenAnyComponentDiffers() {
        ElementSelector a = selector("alpha", "beta", "gamma");
        ElementSelector b = selector("alpha", "beta", "delta");
        assertFalse(a.fullPathMatch(b));
    }

    /* ---------------------------------------------------------------------- */
    /* getTailMatchLength                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getTailMatchLength_nullArgument_returnsZero() {
        ElementSelector sel = selector("x", "y");
        assertEquals(0, sel.getTailMatchLength(null));
    }

    @Test
    public void getTailMatchLength_emptySelectors_returnZero() {
        ElementSelector empty1 = selector();
        ElementSelector empty2 = selector();
        assertEquals(0, empty1.getTailMatchLength(empty2));
    }

    @Test
    public void getTailMatchLength_fullTailMatch() {
        ElementSelector a = selector("a", "b", "c");
        ElementSelector b = selector("x", "b", "c");
        assertEquals(2, a.getTailMatchLength(b)); // "b","c" match
    }

    @Test
    public void getTailMatchLength_partialTailMatchStopsAtFirstMismatch() {
        ElementSelector a = selector("a", "b", "c", "d");
        ElementSelector b = selector("x", "y", "c", "z");
        // compare from end: d vs z (mismatch) → 0 matches
        assertEquals(0, a.getTailMatchLength(b));
    }

    @Test
    public void getTailMatchLength_caseInsensitiveMatch() {
        ElementSelector a = selector("A", "B", "C");
        ElementSelector b = selector("a", "b", "c");
        assertEquals(3, a.getTailMatchLength(b));
    }

    /* ---------------------------------------------------------------------- */
    /* getPrefixMatchLength                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getPrefixMatchLength_nullArgument_returnsZero() {
        ElementSelector sel = selector("p");
        assertEquals(0, sel.getPrefixMatchLength(null));
    }

    @Test
    public void getPrefixMatchLength_fullPrefixMatch() {
        ElementSelector a = selector("a", "b", "c");
        ElementSelector b = selector("a", "b", "x");
        assertEquals(2, a.getPrefixMatchLength(b)); // "a","b" match
    }

    @Test
    public void getPrefixMatchLength_stopsAtFirstMismatch() {
        ElementSelector a = selector("a", "b", "c");
        ElementSelector b = selector("a", "x", "c");
        assertEquals(1, a.getPrefixMatchLength(b)); // only "a" matches
    }

    @Test
    public void getPrefixMatchLength_caseInsensitiveMatch() {
        ElementSelector a = selector("Alpha", "Beta");
        ElementSelector b = selector("alpha", "beta");
        assertEquals(2, a.getPrefixMatchLength(b));
    }

    /* ---------------------------------------------------------------------- */
    /* isContainedIn                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void isContainedIn_nullArgument_returnsFalse() {
        ElementSelector sel = selector("any");
        assertFalse(sel.isContainedIn(null));
    }

    @Test
    public void isContainedIn_trueWhenSelectorStringIsSubstring() {
        ElementSelector sub = selector("inner");
        ElementSelector whole = selector("outer", "inner", "leaf");
        assertTrue(sub.isContainedIn(whole));
    }

    @Test
    public void isContainedIn_falseWhenNotContained() {
        ElementSelector sub = selector("missing");
        ElementSelector whole = selector("present", "also");
        assertFalse(sub.isContainedIn(whole));
    }

    @Test
    public void isContainedIn_caseInsensitiveCheck() {
        ElementSelector sub = selector("CASE");
        ElementSelector whole = selector("case", "test");
        assertTrue(sub.isContainedIn(whole));
    }

    /* ---------------------------------------------------------------------- */
    /* equals & hashCode                                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void equals_reflexive() {
        ElementSelector sel = selector("a", "b");
        assertTrue(sel.equals(sel));
    }

    @Test
    public void equals_nullReturnsFalse() {
        ElementSelector sel = selector("a");
        assertFalse(sel.equals(null));
    }

    @Test
    public void equals_differentClassReturnsFalse() {
        ElementSelector sel = selector("a");
        assertFalse(sel.equals("a"));
    }

    @Test
    public void equals_caseInsensitiveComponents() {
        ElementSelector a = selector("One", "Two");
        ElementSelector b = selector("one", "two");
        assertTrue(a.equals(b));
    }

    @Test
    public void equals_falseWhenDifferentSize() {
        ElementSelector a = selector("a", "b");
        ElementSelector b = selector("a");
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_falseWhenAnyComponentDiffers() {
        ElementSelector a = selector("x", "y");
        ElementSelector b = selector("x", "z");
        assertFalse(a.equals(b));
    }

    @Test
    public void hashCode_consistentWithEquals() {
        ElementSelector a = selector("Alpha", "Beta");
        ElementSelector b = selector("alpha", "beta");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCode_differentWhenComponentsDiffer() {
        ElementSelector a = selector("A", "B");
        ElementSelector b = selector("A", "C");
        assertFalse(a.equals(b));
        // Not required to be different, but highly likely; we just check inequality
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCode_isOrderSensitive() {
        ElementSelector a = selector("first", "second");
        ElementSelector b = selector("second", "first");
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /* ---------------------------------------------------------------------- */
    /* Additional sanity checks                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toStableString_usedBy_isContainedIn_behavesAsExpected() {
        ElementSelector a = selector("a", "b");
        ElementSelector b = selector("x", "a", "b", "y");
        // toStableString concatenates parts with '/' (implementation in ElementPath)
        // Ensure that containment works even when parts are not at the start.
        assertTrue(a.isContainedIn(b));
    }

    @Test
    public void emptySelector_behaviourAcrossMethods() {
        ElementSelector empty = selector();
        ElementSelector other = selector("anything");

        // fullPathMatch: both empty → true, otherwise false
        assertTrue(empty.fullPathMatch(new ElementSelector()));
        assertFalse(empty.fullPathMatch(other));

        // tail/prefix lengths with empty → 0
        assertEquals(0, empty.getTailMatchLength(other));
        assertEquals(0, empty.getPrefixMatchLength(other));

        // containment: empty string is contained in any stable string
        assertTrue(empty.isContainedIn(other));
    }
}
