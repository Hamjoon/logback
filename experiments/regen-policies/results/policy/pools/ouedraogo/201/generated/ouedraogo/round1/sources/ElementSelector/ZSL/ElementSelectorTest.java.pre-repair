package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Unit tests for {@link ElementSelector}.
 *
 * The tests cover:
 * <ul>
 *   <li>All constructors</li>
 *   <li>fullPathMatch()</li>
 *   <li>getTailMatchLength()</li>
 *   <li>getPrefixMatchLength()</li>
 *   <li>isContainedIn()</li>
 *   <li>equals() and hashCode()</li>
 * </ul>
 *
 * The test class resides in the same package as the class under test, which
 * allows access to the protected {@code toStableString()} method used by
 * {@code isContainedIn()}.
 */
public class ElementSelectorTest {

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Creates an {@link ElementSelector} from a slash‑separated string.
     * The underlying {@link ElementPath} implementation treats leading or
     * trailing slashes as optional, so "a/b", "/a/b", "a/b/" are equivalent.
     */
    private ElementSelector selector(String path) {
        return new ElementSelector(path);
    }

    /**
     * Creates an {@link ElementPath} (the superclass) from a slash‑separated
     * string.  Used mainly for comparison / containment tests.
     */
    private ElementPath path(String path) {
        return new ElementPath(path);
    }

    /* --------------------------------------------------------------------- */
    /* Constructor tests                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptySelector() {
        ElementSelector es = new ElementSelector();
        assertEquals("Default constructor should create an empty selector", 0, es.size());
    }

    @Test
    public void testListConstructorPopulatesPartsInOrder() {
        List<String> parts = Arrays.asList("first", "second", "third");
        ElementSelector es = new ElementSelector(parts);
        assertEquals(3, es.size());
        assertEquals("first", es.get(0));
        assertEquals("second", es.get(1));
        assertEquals("third", es.get(2));
    }

    @Test
    public void testStringConstructorSplitsOnSlashAndIgnoresEmptyTokens() {
        // leading and trailing slashes should be ignored
        ElementSelector es = selector("/alpha/beta/gamma/");
        assertEquals(3, es.size());
        assertEquals("alpha", es.get(0));
        assertEquals("beta", es.get(1));
        assertEquals("gamma", es.get(2));
    }

    @Test
    public void testStringConstructorHandlesSingleComponent() {
        ElementSelector es = selector("single");
        assertEquals(1, es.size());
        assertEquals("single", es.get(0));
    }

    /* --------------------------------------------------------------------- */
    /* fullPathMatch tests                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testFullPathMatchTrueWhenExactSameComponentsIgnoreCase() {
        ElementSelector a = selector("A/B/C");
        ElementPath b = path("a/b/c");
        assertTrue(a.fullPathMatch(b));
    }

    @Test
    public void testFullPathMatchFalseWhenDifferentLengths() {
        ElementSelector a = selector("a/b");
        ElementPath b = path("a/b/c");
        assertFalse(a.fullPathMatch(b));
    }

    @Test
    public void testFullPathMatchFalseWhenAnyComponentDiffers() {
        ElementSelector a = selector("x/y/z");
        ElementPath b = path("x/y/w"); // last component differs
        assertFalse(a.fullPathMatch(b));
    }

    /* --------------------------------------------------------------------- */
    /* getTailMatchLength tests                                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTailMatchLengthZeroWhenEitherSideEmpty() {
        ElementSelector a = selector("");
        ElementPath b = path("any");
        assertEquals(0, a.getTailMatchLength(b));

        ElementSelector c = selector("nonempty");
        ElementPath d = path("");
        assertEquals(0, c.getTailMatchLength(d));
    }

    @Test
    public void testTailMatchLengthFullWhenBothIdentical() {
        ElementSelector a = selector("one/two/three");
        ElementPath b = path("one/two/three");
        assertEquals(3, a.getTailMatchLength(b));
    }

    @Test
    public void testTailMatchLengthPartialFromEnd() {
        ElementSelector a = selector("a/b/c/d");
        ElementPath b = path("x/y/c/d");
        // common tail: "c", "d" -> length 2
        assertEquals(2, a.getTailMatchLength(b));
    }

    @Test
    public void testTailMatchLengthStopsAtFirstMismatchFromEnd() {
        ElementSelector a = selector("p/q/r/s");
        ElementPath b = path("p/q/x/s");
        // compare from end: s matches, r vs x mismatches -> length 1
        assertEquals(1, a.getTailMatchLength(b));
    }

    @Test
    public void testTailMatchLengthWithNullArgument() {
        ElementSelector a = selector("any");
        assertEquals(0, a.getTailMatchLength(null));
    }

    /* --------------------------------------------------------------------- */
    /* getPrefixMatchLength tests                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPrefixMatchLengthZeroWhenEitherSideEmpty() {
        ElementSelector a = selector("");
        ElementPath b = path("something");
        assertEquals(0, a.getPrefixMatchLength(b));

        ElementSelector c = selector("nonempty");
        ElementPath d = path("");
        assertEquals(0, c.getPrefixMatchLength(d));
    }

    @Test
    public void testPrefixMatchLengthFullWhenBothIdentical() {
        ElementSelector a = selector("alpha/beta/gamma");
        ElementPath b = path("alpha/beta/gamma");
        assertEquals(3, a.getPrefixMatchLength(b));
    }

    @Test
    public void testPrefixMatchLengthPartialFromStart() {
        ElementSelector a = selector("a/b/c/d");
        ElementPath b = path("a/b/x/y");
        // common prefix: "a", "b" -> length 2
        assertEquals(2, a.getPrefixMatchLength(b));
    }

    @Test
    public void testPrefixMatchLengthStopsAtFirstMismatchFromStart() {
        ElementSelector a = selector("x/y/z");
        ElementPath b = path("x/q/z");
        // only first component matches
        assertEquals(1, a.getPrefixMatchLength(b));
    }

    @Test
    public void testPrefixMatchLengthWithNullArgument() {
        ElementSelector a = selector("anything");
        assertEquals(0, a.getPrefixMatchLength(null));
    }

    /* --------------------------------------------------------------------- */
    /* isContainedIn tests                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsContainedInTrueWhenStableStringContainsOther() {
        ElementSelector sub = selector("b/c");
        ElementPath whole = path("a/b/c/d");
        assertTrue(sub.isContainedIn(whole));
    }

    @Test
    public void testIsContainedInFalseWhenNotContained() {
        ElementSelector sub = selector("x/y");
        ElementPath whole = path("a/b/c");
        assertFalse(sub.isContainedIn(whole));
    }

    @Test
    public void testIsContainedInFalseWhenArgumentIsNull() {
        ElementSelector a = selector("anything");
        assertFalse(a.isContainedIn(null));
    }

    /* --------------------------------------------------------------------- */
    /* equals and hashCode tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsTrueForSameComponentsIgnoreCase() {
        ElementSelector a = selector("One/Two/Three");
        ElementSelector b = selector("one/two/three");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsFalseWhenDifferentSize() {
        ElementSelector a = selector("a/b");
        ElementSelector b = selector("a/b/c");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsFalseWhenAnyComponentDiffers() {
        ElementSelector a = selector("alpha/beta/gamma");
        ElementSelector b = selector("alpha/beta/delta");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsFalseWhenOtherIsNullOrDifferentClass() {
        ElementSelector a = selector("test");
        assertFalse(a.equals(null));
        assertFalse(a.equals("test")); // different class
    }

    @Test
    public void testHashCodeConsistentWithEquals() {
        ElementSelector a = selector("Case/Insensitive");
        ElementSelector b = selector("case/insensitive");
        assertEquals(a, b);
        assertEquals("Hash codes must be equal for equal objects", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeChangesWhenComponentsChange() {
        ElementSelector a = selector("first/second");
        ElementSelector b = selector("first/third");
        assertNotEquals("Different selectors should ideally have different hash codes", a.hashCode(), b.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /* Additional behavioural checks                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPushAndPopAffectFullPathMatch() {
        ElementSelector selector = new ElementSelector();
        selector.push("root");
        selector.push("child");
        ElementPath path = path("root/child");
        assertTrue(selector.fullPathMatch(path));

        selector.pop(); // remove "child"
        assertFalse(selector.fullPathMatch(path));
    }

    @Test
    public void testPeekLastReflectsCurrentTail() {
        ElementSelector selector = selector("a/b/c");
        assertEquals("c", selector.peekLast());

        selector.pop();
        assertEquals("b", selector.peekLast());
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ElementSelector original = selector("dup/test");
        ElementSelector copy = (ElementSelector) original.duplicate();
        assertEquals(original, copy);
        assertNotSame(original, copy);
    }

    @Test
    public void testGetCopyOfPartListReturnsIndependentList() {
        ElementSelector selector = selector("one/two");
        List<String> copy = selector.getCopyOfPartList();
        assertEquals(Arrays.asList("one", "two"), copy);
        // Mutating the returned list must not affect the selector
        copy.add("three");
        assertEquals(2, selector.size());
    }
}
