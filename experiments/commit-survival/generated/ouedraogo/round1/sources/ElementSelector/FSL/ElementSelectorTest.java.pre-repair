package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ElementSelectorTest {

    /* -----------------------------------------------------------
     *  Constructor behaviour
     * ----------------------------------------------------------- */
    @Test
    public void testStringConstructorHandlesLeadingAndTrailingSlashes() {
        ElementSelector s1 = new ElementSelector("/a/b/");
        ElementSelector s2 = new ElementSelector("a/b");
        ElementSelector s3 = new ElementSelector("a/b/");

        // All three selectors should have the same parts
        assertEquals(2, s1.size());
        assertEquals(2, s2.size());
        assertEquals(2, s3.size());

        assertEquals("a", s1.get(0));
        assertEquals("b", s1.get(1));

        assertEquals(s1, s2);
        assertEquals(s2, s3);
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void testListConstructorCreatesExactPath() {
        List<String> parts = Arrays.asList("foo", "bar", "baz");
        ElementSelector selector = new ElementSelector(parts);
        assertEquals(3, selector.size());
        assertEquals("foo", selector.get(0));
        assertEquals("bar", selector.get(1));
        assertEquals("baz", selector.get(2));
    }

    /* -----------------------------------------------------------
     *  fullPathMatch
     * ----------------------------------------------------------- */
    @Test
    public void testFullPathMatchExactMatch() {
        ElementSelector pattern = new ElementSelector("a/b/c");
        ElementPath candidate = new ElementPath("a/b/c");
        assertTrue(pattern.fullPathMatch(candidate));
    }

    @Test
    public void testFullPathMatchCaseInsensitive() {
        ElementSelector pattern = new ElementSelector("A/B/C");
        ElementPath candidate = new ElementPath("a/b/c");
        assertTrue(pattern.fullPathMatch(candidate));
    }

    @Test
    public void testFullPathMatchDifferentSize() {
        ElementSelector pattern = new ElementSelector("a/b");
        ElementPath candidate = new ElementPath("a/b/c");
        assertFalse(pattern.fullPathMatch(candidate));
    }

    @Test
    public void testFullPathMatchDifferentElement() {
        ElementSelector pattern = new ElementSelector("a/x/c");
        ElementPath candidate = new ElementPath("a/b/c");
        assertFalse(pattern.fullPathMatch(candidate));
    }

    /* -----------------------------------------------------------
     *  getTailMatchLength
     * ----------------------------------------------------------- */
    @Test
    public void testTailMatchLengthFullMatch() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath other = new ElementPath("a/b/c");
        assertEquals(3, selector.getTailMatchLength(other));
    }

    @Test
    public void testTailMatchLengthPartialMatch() {
        ElementSelector selector = new ElementSelector("x/y/z");
        ElementPath other = new ElementPath("a/b/z");
        // only the last component matches
        assertEquals(1, selector.getTailMatchLength(other));
    }

    @Test
    public void testTailMatchLengthNoMatch() {
        ElementSelector selector = new ElementSelector("p/q");
        ElementPath other = new ElementPath("a/b");
        assertEquals(0, selector.getTailMatchLength(other));
    }

    @Test
    public void testTailMatchLengthWithNull() {
        ElementSelector selector = new ElementSelector("a/b");
        assertEquals(0, selector.getTailMatchLength(null));
    }

    @Test
    public void testTailMatchLengthWhenOneSideIsEmpty() {
        ElementSelector selector = new ElementSelector("");
        ElementPath other = new ElementPath("a");
        assertEquals(0, selector.getTailMatchLength(other));

        ElementSelector selector2 = new ElementSelector("a");
        ElementPath empty = new ElementPath("");
        assertEquals(0, selector2.getTailMatchLength(empty));
    }

    /* -----------------------------------------------------------
     *  getPrefixMatchLength
     * ----------------------------------------------------------- */
    @Test
    public void testPrefixMatchLengthFullMatch() {
        ElementSelector selector = new ElementSelector("x/y/z");
        ElementPath other = new ElementPath("x/y/z/w");
        assertEquals(3, selector.getPrefixMatchLength(other));
    }

    @Test
    public void testPrefixMatchLengthPartialMatch() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath other = new ElementPath("a/b/d/e");
        // first two components match
        assertEquals(2, selector.getPrefixMatchLength(other));
    }

    @Test
    public void testPrefixMatchLengthCaseInsensitive() {
        ElementSelector selector = new ElementSelector("A/B");
        ElementPath other = new ElementPath("a/b/c");
        assertEquals(2, selector.getPrefixMatchLength(other));
    }

    @Test
    public void testPrefixMatchLengthNoMatch() {
        ElementSelector selector = new ElementSelector("x/y");
        ElementPath other = new ElementPath("a/b");
        assertEquals(0, selector.getPrefixMatchLength(other));
    }

    @Test
    public void testPrefixMatchLengthWithNull() {
        ElementSelector selector = new ElementSelector("a/b");
        assertEquals(0, selector.getPrefixMatchLength(null));
    }

    @Test
    public void testPrefixMatchLengthWhenOneSideIsEmpty() {
        ElementSelector selector = new ElementSelector("");
        ElementPath other = new ElementPath("a/b");
        assertEquals(0, selector.getPrefixMatchLength(other));

        ElementSelector selector2 = new ElementSelector("a");
        ElementPath empty = new ElementPath("");
        assertEquals(0, selector2.getPrefixMatchLength(empty));
    }

    /* -----------------------------------------------------------
     *  isContainedIn
     * ----------------------------------------------------------- */
    @Test
    public void testIsContainedInTrueWhenPathContainsSelector() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath container = new ElementPath("x/a/b/c");
        assertTrue(selector.isContainedIn(container));
    }

    @Test
    public void testIsContainedInFalseWhenNotContained() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath container = new ElementPath("a/c/b");
        assertFalse(selector.isContainedIn(container));
    }

    @Test
    public void testIsContainedInWithExactMatch() {
        ElementSelector selector = new ElementSelector("foo/bar");
        ElementPath container = new ElementPath("foo/bar");
        assertTrue(selector.isContainedIn(container));
    }

    @Test
    public void testIsContainedInWithNullArgument() {
        ElementSelector selector = new ElementSelector("a");
        assertFalse(selector.isContainedIn(null));
    }

    /* -----------------------------------------------------------
     *  equals and hashCode
     * ----------------------------------------------------------- */
    @Test
    public void testEqualsSameObject() {
        ElementSelector selector = new ElementSelector("one/two");
        assertTrue(selector.equals(selector));
    }

    @Test
    public void testEqualsNull() {
        ElementSelector selector = new ElementSelector("one");
        assertFalse(selector.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        ElementSelector selector = new ElementSelector("one");
        assertFalse(selector.equals("one"));
    }

    @Test
    public void testEqualsCaseInsensitive() {
        ElementSelector s1 = new ElementSelector("A/B/C");
        ElementSelector s2 = new ElementSelector("a/b/c");
        assertTrue(s1.equals(s2));
        assertTrue(s2.equals(s1));
    }

    @Test
    public void testEqualsDifferentSize() {
        ElementSelector s1 = new ElementSelector("a/b");
        ElementSelector s2 = new ElementSelector("a/b/c");
        assertFalse(s1.equals(s2));
    }

    @Test
    public void testEqualsDifferentElements() {
        ElementSelector s1 = new ElementSelector("a/b/c");
        ElementSelector s2 = new ElementSelector("a/x/c");
        assertFalse(s1.equals(s2));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        ElementSelector s1 = new ElementSelector("X/Y/Z");
        ElementSelector s2 = new ElementSelector("x/y/z");
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenContentDiffers() {
        ElementSelector s1 = new ElementSelector("a/b");
        ElementSelector s2 = new ElementSelector("a/c");
        assertNotEquals(s1.hashCode(), s2.hashCode());
    }

    /* -----------------------------------------------------------
     *  Additional sanity checks using push/pop from ElementPath
     * ----------------------------------------------------------- */
    @Test
    public void testDynamicModificationAffectsMatching() {
        ElementSelector selector = new ElementSelector();
        selector.push("first");
        selector.push("second");

        ElementPath candidate = new ElementPath();
        candidate.push("FIRST");
        candidate.push("SECOND");

        assertTrue(selector.fullPathMatch(candidate));

        // modify selector
        selector.pop(); // now only "first"
        assertFalse(selector.fullPathMatch(candidate));

        // candidate also reduced
        candidate.pop();
        assertTrue(selector.fullPathMatch(candidate));
    }
}
