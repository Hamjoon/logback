package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ElementSelector}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public constructors</li>
 *   <li>{@link ElementSelector#fullPathMatch(ElementPath)}</li>
 *   <li>{@link ElementSelector#getTailMatchLength(ElementPath)}</li>
 *   <li>{@link ElementSelector#getPrefixMatchLength(ElementPath)}</li>
 *   <li>{@link ElementSelector#isContainedIn(ElementPath)}</li>
 *   <li>{@link ElementSelector#equals(Object)} and {@link ElementSelector#hashCode()}</li>
 *   <li>Edge cases such as null arguments, empty selectors and case‑insensitivity</li>
 * </ul>
 */
public class ElementSelectorTest {

    /* --------------------------------------------------------------------- *
     *  Constructor tests
     * --------------------------------------------------------------------- */

    @Test
    public void testStringConstructorHandlesLeadingAndTrailingSlashes() {
        ElementSelector s1 = new ElementSelector("/a/b");
        ElementSelector s2 = new ElementSelector("a/b");
        ElementSelector s3 = new ElementSelector("a/b/");

        assertEquals(2, s1.size());
        assertEquals(2, s2.size());
        assertEquals(2, s3.size());

        assertEquals("a", s1.get(0));
        assertEquals("b", s1.get(1));

        // All three selectors should be equal (case‑insensitive, slash‑agnostic)
        assertTrue(s1.equals(s2));
        assertTrue(s2.equals(s3));
        assertTrue(s1.equals(s3));
    }

    @Test
    public void testListConstructorCreatesExactCopy() {
        List<String> parts = Arrays.asList("first", "second", "third");
        ElementSelector selector = new ElementSelector(parts);

        assertEquals(3, selector.size());
        for (int i = 0; i < parts.size(); i++) {
            assertEquals(parts.get(i), selector.get(i));
        }
    }

    @Test
    public void testDefaultConstructorCreatesEmptySelector() {
        ElementSelector selector = new ElementSelector();
        assertEquals(0, selector.size());
    }

    /* --------------------------------------------------------------------- *
     *  fullPathMatch tests
     * --------------------------------------------------------------------- */

    @Test
    public void testFullPathMatchExact() {
        ElementSelector selector = new ElementSelector("x/y/z");
        ElementPath path = new ElementPath("x/y/z");

        assertTrue(selector.fullPathMatch(path));
    }

    @Test
    public void testFullPathMatchDifferentSize() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath path = new ElementPath("a/b/c");

        assertFalse(selector.fullPathMatch(path));
    }

    @Test
    public void testFullPathMatchCaseInsensitive() {
        ElementSelector selector = new ElementSelector("A/B/C");
        ElementPath path = new ElementPath("a/b/c");

        assertTrue(selector.fullPathMatch(path));
    }

    @Test
    public void testFullPathMatchMismatch() {
        ElementSelector selector = new ElementSelector("one/two/three");
        ElementPath path = new ElementPath("one/two/four");

        assertFalse(selector.fullPathMatch(path));
    }

    /* --------------------------------------------------------------------- *
     *  getTailMatchLength tests
     * --------------------------------------------------------------------- */

    @Test
    public void testGetTailMatchLengthFullTailMatch() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("x/y/a/b/c");

        assertEquals(3, selector.getTailMatchLength(path));
    }

    @Test
    public void testGetTailMatchLengthPartialTailMatch() {
        ElementSelector selector = new ElementSelector("b/c");
        ElementPath path = new ElementPath("a/b/d");

        // Only "b" matches from the end, then mismatch on "c" vs "d"
        assertEquals(1, selector.getTailMatchLength(path));
    }

    @Test
    public void testGetTailMatchLengthNoMatch() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath path = new ElementPath("c/d");

        assertEquals(0, selector.getTailMatchLength(path));
    }

    @Test
    public void testGetTailMatchLengthWithNull() {
        ElementSelector selector = new ElementSelector("any");
        assertEquals(0, selector.getTailMatchLength(null));
    }

    @Test
    public void testGetTailMatchLengthWithEmptyPaths() {
        ElementSelector selector = new ElementSelector();
        ElementPath emptyPath = new ElementPath();

        assertEquals(0, selector.getTailMatchLength(emptyPath));
        assertEquals(0, selector.getTailMatchLength(new ElementPath()));
    }

    /* --------------------------------------------------------------------- *
     *  getPrefixMatchLength tests
     * --------------------------------------------------------------------- */

    @Test
    public void testGetPrefixMatchLengthFullPrefixMatch() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath path = new ElementPath("a/b/c/d");

        assertEquals(2, selector.getPrefixMatchLength(path));
    }

    @Test
    public void testGetPrefixMatchLengthPartialPrefixMatch() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("a/b/x");

        // Only "a" and "b" match at the beginning
        assertEquals(2, selector.getPrefixMatchLength(path));
    }

    @Test
    public void testGetPrefixMatchLengthNoMatch() {
        ElementSelector selector = new ElementSelector("x/y");
        ElementPath path = new ElementPath("a/b");

        assertEquals(0, selector.getPrefixMatchLength(path));
    }

    @Test
    public void testGetPrefixMatchLengthWithNull() {
        ElementSelector selector = new ElementSelector("foo");
        assertEquals(0, selector.getPrefixMatchLength(null));
    }

    @Test
    public void testGetPrefixMatchLengthWithEmptyPaths() {
        ElementSelector selector = new ElementSelector();
        ElementPath emptyPath = new ElementPath();

        assertEquals(0, selector.getPrefixMatchLength(emptyPath));
    }

    /* --------------------------------------------------------------------- *
     *  isContainedIn tests
     * --------------------------------------------------------------------- */

    @Test
    public void testIsContainedInTrueWhenSelectorIsSubstring() {
        ElementSelector selector = new ElementSelector("b/c");
        ElementPath path = new ElementPath("a/b/c/d");

        assertTrue(selector.isContainedIn(path));
    }

    @Test
    public void testIsContainedInFalseWhenNotContained() {
        ElementSelector selector = new ElementSelector("x/y");
        ElementPath path = new ElementPath("a/b/c");

        assertFalse(selector.isContainedIn(path));
    }

    @Test
    public void testIsContainedInWithNull() {
        ElementSelector selector = new ElementSelector("anything");
        assertFalse(selector.isContainedIn(null));
    }

    @Test
    public void testIsContainedInEmptySelectorIsAlwaysContained() {
        ElementSelector emptySelector = new ElementSelector();
        ElementPath anyPath = new ElementPath("something");

        // toStableString of an empty selector is empty string, which is contained in any string
        assertTrue(emptySelector.isContainedIn(anyPath));
    }

    /* --------------------------------------------------------------------- *
     *  equals & hashCode tests
     * --------------------------------------------------------------------- */

    @Test
    public void testEqualsSameObject() {
        ElementSelector selector = new ElementSelector("a/b");
        assertTrue(selector.equals(selector));
    }

    @Test
    public void testEqualsIdenticalContentCaseInsensitive() {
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
    public void testEqualsNull() {
        ElementSelector selector = new ElementSelector("any");
        assertFalse(selector.equals(null));
    }

    @Test
    public void testEqualsOtherClass() {
        ElementSelector selector = new ElementSelector("a");
        ElementPath path = new ElementPath("a");
        assertFalse(selector.equals(path));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        ElementSelector s1 = new ElementSelector("X/Y/Z");
        ElementSelector s2 = new ElementSelector("x/y/z");

        assertTrue(s1.equals(s2));
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void testHashCodeDifferentContentProduceDifferentHashCodes() {
        ElementSelector s1 = new ElementSelector("a/b");
        ElementSelector s2 = new ElementSelector("a/c");

        // Not guaranteed to be different, but highly likely; we assert inequality to catch obvious issues.
        assertNotEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void testHashCodeIsCaseInsensitive() {
        ElementSelector upper = new ElementSelector("A/B");
        ElementSelector lower = new ElementSelector("a/b");

        assertEquals(upper.hashCode(), lower.hashCode());
    }

    /* --------------------------------------------------------------------- *
     *  Additional sanity checks using ElementPath API
     * --------------------------------------------------------------------- */

    @Test
    public void testSelectorWorksWithElementPathPushPop() {
        ElementSelector selector = new ElementSelector();
        selector.push("first");
        selector.push("second");

        assertEquals(2, selector.size());
        assertEquals("second", selector.peekLast());

        selector.pop();
        assertEquals(1, selector.size());
        assertEquals("first", selector.peekLast());
    }

    @Test
    public void testToStringReflectsInternalStructure() {
        ElementSelector selector = new ElementSelector("one/two");
        // The exact format is not part of the contract, but it must contain the parts in order.
        String str = selector.toString();
        assertThat(str, containsString("one"));
        assertThat(str, containsString("two"));
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ElementSelector original = new ElementSelector("dup/me");
        ElementPath duplicate = original.duplicate();

        assertTrue(original.equals(duplicate));
        assertNotSame(original, duplicate);
    }
}
