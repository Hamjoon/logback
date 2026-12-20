package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link ElementSelector}.
 * All public behaviour (constructors, matching logic, equality and hash code)
 * is exercised, including edge‑cases such as null arguments and case‑insensitivity.
 */
public class ElementSelectorTest {

    /* --------------------------------------------------------------------- */
    /*  Constructor behaviour                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructorFromStringSplitsCorrectly() {
        ElementSelector selector = new ElementSelector("/alpha/beta/gamma/");
        // Expected parts: ["alpha","beta","gamma"]
        assertEquals(3, selector.size());
        assertEquals("alpha", selector.get(0));
        assertEquals("beta", selector.get(1));
        assertEquals("gamma", selector.get(2));
    }

    @Test
    public void constructorFromListKeepsOrderAndSize() {
        List<String> parts = Arrays.asList("ONE", "Two", "three");
        ElementSelector selector = new ElementSelector(parts);
        assertEquals(3, selector.size());
        assertEquals("ONE", selector.get(0));
        assertEquals("Two", selector.get(1));
        assertEquals("three", selector.get(2));
    }

    @Test
    public void defaultConstructorCreatesEmptySelector() {
        ElementSelector selector = new ElementSelector();
        assertEquals(0, selector.size());
    }

    /* --------------------------------------------------------------------- */
    /*  fullPathMatch                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void fullPathMatchReturnsTrueWhenAllComponentsEqualIgnoreCase() {
        ElementSelector selector = new ElementSelector("a/B/c");
        ElementPath path = new ElementPath("A/b/C"); // different case only
        assertTrue(selector.fullPathMatch(path));
    }

    @Test
    public void fullPathMatchReturnsFalseWhenSizeDiffers() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath longer = new ElementPath("a/b/c");
        assertFalse(selector.fullPathMatch(longer));
    }

    @Test
    public void fullPathMatchReturnsFalseWhenAnyComponentDiffers() {
        ElementSelector selector = new ElementSelector("x/y/z");
        ElementPath path = new ElementPath("x/Y/w"); // last component different
        assertFalse(selector.fullPathMatch(path));
    }

    /* --------------------------------------------------------------------- */
    /*  getTailMatchLength                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void getTailMatchLengthHandlesNullArgument() {
        ElementSelector selector = new ElementSelector("a/b");
        assertEquals(0, selector.getTailMatchLength(null));
    }

    @Test
    public void getTailMatchLengthReturnsZeroForEmptySelectors() {
        ElementSelector empty = new ElementSelector();
        ElementPath other = new ElementPath("x");
        assertEquals(0, empty.getTailMatchLength(other));
        assertEquals(0, new ElementSelector("x").getTailMatchLength(empty));
    }

    @Test
    public void getTailMatchLengthCountsMatchingTailComponents() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("x/b/c");
        // Tail "b/c" matches -> length 2
        assertEquals(2, selector.getTailMatchLength(path));
    }

    @Test
    public void getTailMatchLengthStopsAtFirstMismatchFromEnd() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("a/b/x");
        // Compare from end: c vs x (mismatch) -> 0
        assertEquals(0, selector.getTailMatchLength(path));
    }

    @Test
    public void getTailMatchLengthWorksWhenRightSideShorter() {
        ElementSelector selector = new ElementSelector("a/b/c/d");
        ElementPath path = new ElementPath("c/d");
        // Tail "c/d" matches -> length 2 (limited by shorter list)
        assertEquals(2, selector.getTailMatchLength(path));
    }

    /* --------------------------------------------------------------------- */
    /*  getPrefixMatchLength                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void getPrefixMatchLengthHandlesNullArgument() {
        ElementSelector selector = new ElementSelector("a/b");
        assertEquals(0, selector.getPrefixMatchLength(null));
    }

    @Test
    public void getPrefixMatchLengthCountsMatchingPrefixComponents() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("a/b/x");
        // Prefix "a/b" matches -> length 2
        assertEquals(2, selector.getPrefixMatchLength(path));
    }

    @Test
    public void getPrefixMatchLengthStopsAtFirstMismatchFromStart() {
        ElementSelector selector = new ElementSelector("x/y/z");
        ElementPath path = new ElementPath("a/y/z");
        // First component mismatches -> 0
        assertEquals(0, selector.getPrefixMatchLength(path));
    }

    @Test
    public void getPrefixMatchLengthWorksWhenRightSideShorter() {
        ElementSelector selector = new ElementSelector("a/b/c/d");
        ElementPath path = new ElementPath("a/b");
        // Prefix limited by shorter list -> length 2
        assertEquals(2, selector.getPrefixMatchLength(path));
    }

    /* --------------------------------------------------------------------- */
    /*  isContainedIn                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void isContainedInDetectsSubstringInStableString() {
        ElementSelector small = new ElementSelector("b/c");
        ElementPath big = new ElementPath("a/b/c/d");
        assertTrue(small.isContainedIn(big));
    }

    @Test
    public void isContainedInReturnsFalseWhenNotContained() {
        ElementSelector small = new ElementSelector("x/y");
        ElementPath big = new ElementPath("a/b/c");
        assertFalse(small.isContainedIn(big));
    }

    @Test
    public void isContainedInReturnsFalseWhenArgumentIsNull() {
        ElementSelector selector = new ElementSelector("a");
        assertFalse(selector.isContainedIn(null));
    }

    /* --------------------------------------------------------------------- */
    /*  equals & hashCode                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void equalsIsCaseInsensitiveAndConsidersAllComponents() {
        ElementSelector s1 = new ElementSelector("Alpha/Beta");
        ElementSelector s2 = new ElementSelector("alpha/beta");
        ElementSelector s3 = new ElementSelector("alpha/beta/gamma");
        ElementSelector s4 = new ElementSelector("alpha/Delta");

        assertTrue(s1.equals(s2));
        assertTrue(s2.equals(s1)); // symmetry
        assertFalse(s1.equals(s3)); // different size
        assertFalse(s1.equals(s4)); // different component
        assertFalse(s1.equals(null));
        assertFalse(s1.equals("not a selector"));
    }

    @Test
    public void hashCodeIsConsistentWithEqualsAndCaseInsensitive() {
        ElementSelector s1 = new ElementSelector("One/Two/Three");
        ElementSelector s2 = new ElementSelector("one/two/three");
        ElementSelector s3 = new ElementSelector("ONE/TWO");

        assertEquals(s1.hashCode(), s2.hashCode());
        assertNotEquals(s1.hashCode(), s3.hashCode());
    }

    @Test
    public void hashCodeUsesLowerCaseOfEachComponent() {
        ElementSelector upper = new ElementSelector("ABC/Def");
        ElementSelector mixed = new ElementSelector("aBc/deF");
        // Directly compare the hash codes – they must be identical because
        // each component is lower‑cased before hashing.
        assertEquals(upper.hashCode(), mixed.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity checks using inherited ElementPath behaviour      */
    /* --------------------------------------------------------------------- */

    @Test
    public void pushAndPopAffectSizeAndContent() {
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
    public void duplicateCreatesEqualButIndependentInstance() {
        ElementSelector original = new ElementSelector("x/y");
        ElementPath copy = original.duplicate();
        assertEquals(original, copy);
        // Mutate the copy and verify original stays unchanged
        copy.push("z");
        assertEquals(2, original.size());
        assertEquals(3, copy.size());
    }
}
