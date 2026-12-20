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
 * The tests are grouped by the public API of {@code ElementSelector}:
 *
 * <ul>
 *   <li>Constructors</li>
 *   <li>{@code fullPathMatch}</li>
 *   <li>{@code getTailMatchLength}</li>
 *   <li>{@code getPrefixMatchLength}</li>
 *   <li>{@code isContainedIn}</li>
 *   <li>{@code equals} / {@code hashCode}</li>
 * </ul>
 *
 * Each group contains a basic “happy‑path” test and one or more edge‑case tests
 * (null arguments, empty paths, case‑insensitivity, etc.).
 */
public class ElementSelectorTest {

    /* ---------------------------------------------------------------------- */
    /*  Constructors                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constructor_NoArgCreatesEmptySelector() {
        ElementSelector selector = new ElementSelector();
        assertEquals(0, selector.size());
    }

    @Test
    public void constructor_ListCreatesSelectorWithGivenParts() {
        List<String> parts = Arrays.asList("a", "b", "c");
        ElementSelector selector = new ElementSelector(parts);
        assertEquals(3, selector.size());
        assertEquals("a", selector.get(0));
        assertEquals("b", selector.get(1));
        assertEquals("c", selector.get(2));
    }

    @Test
    public void constructor_StringHandlesLeadingAndTrailingSlashes() {
        ElementSelector selector = new ElementSelector("/x/y/z/");
        // The underlying ElementPath splits on '/' and ignores empty tokens.
        assertEquals(3, selector.size());
        assertEquals("x", selector.get(0));
        assertEquals("y", selector.get(1));
        assertEquals("z", selector.get(2));
    }

    /* ---------------------------------------------------------------------- */
    /*  fullPathMatch                                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void fullPathMatch_ExactSamePathReturnsTrue() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("a/b/c");
        assertTrue(selector.fullPathMatch(path));
    }

    @Test
    public void fullPathMatch_DifferentSizeReturnsFalse() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath path = new ElementPath("a/b/c");
        assertFalse(selector.fullPathMatch(path));
    }

    @Test
    public void fullPathMatch_CaseInsensitiveMatching() {
        ElementSelector selector = new ElementSelector("A/B/C");
        ElementPath path = new ElementPath("a/b/c");
        assertTrue(selector.fullPathMatch(path));
    }

    @Test
    public void fullPathMatch_MismatchInMiddleComponentReturnsFalse() {
        ElementSelector selector = new ElementSelector("a/x/c");
        ElementPath path = new ElementPath("a/b/c");
        assertFalse(selector.fullPathMatch(path));
    }

    /* ---------------------------------------------------------------------- */
    /*  getTailMatchLength                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getTailMatchLength_IdenticalPathsReturnsFullLength() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath other = new ElementPath("a/b/c");
        assertEquals(3, selector.getTailMatchLength(other));
    }

    @Test
    public void getTailMatchLength_PartialTailMatch() {
        ElementSelector selector = new ElementSelector("x/y/c");
        ElementPath other = new ElementPath("a/b/c");
        // only the last component matches
        assertEquals(1, selector.getTailMatchLength(other));
    }

    @Test
    public void getTailMatchLength_NoMatchReturnsZero() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath other = new ElementPath("x/y/z");
        assertEquals(0, selector.getTailMatchLength(other));
    }

    @Test
    public void getTailMatchLength_NullArgumentReturnsZero() {
        ElementSelector selector = new ElementSelector("a/b");
        assertEquals(0, selector.getTailMatchLength(null));
    }

    @Test
    public void getTailMatchLength_OneEmptyPathReturnsZero() {
        ElementSelector selector = new ElementSelector("");
        ElementPath other = new ElementPath("a");
        assertEquals(0, selector.getTailMatchLength(other));
        assertEquals(0, new ElementSelector("a").getTailMatchLength(new ElementPath("")));
    }

    @Test
    public void getTailMatchLength_CaseInsensitive() {
        ElementSelector selector = new ElementSelector("A/B/C");
        ElementPath other = new ElementPath("a/b/c");
        assertEquals(3, selector.getTailMatchLength(other));
    }

    /* ---------------------------------------------------------------------- */
    /*  getPrefixMatchLength                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getPrefixMatchLength_IdenticalPathsReturnsFullLength() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath other = new ElementPath("a/b/c");
        assertEquals(3, selector.getPrefixMatchLength(other));
    }

    @Test
    public void getPrefixMatchLength_PartialPrefixMatch() {
        ElementSelector selector = new ElementSelector("a/b/x");
        ElementPath other = new ElementPath("a/b/c");
        // first two components match
        assertEquals(2, selector.getPrefixMatchLength(other));
    }

    @Test
    public void getPrefixMatchLength_NoMatchReturnsZero() {
        ElementSelector selector = new ElementSelector("x/y/z");
        ElementPath other = new ElementPath("a/b/c");
        assertEquals(0, selector.getPrefixMatchLength(other));
    }

    @Test
    public void getPrefixMatchLength_NullArgumentReturnsZero() {
        ElementSelector selector = new ElementSelector("a/b");
        assertEquals(0, selector.getPrefixMatchLength(null));
    }

    @Test
    public void getPrefixMatchLength_EmptySelectorReturnsZero() {
        ElementSelector selector = new ElementSelector("");
        ElementPath other = new ElementPath("a/b");
        assertEquals(0, selector.getPrefixMatchLength(other));
    }

    @Test
    public void getPrefixMatchLength_CaseInsensitive() {
        ElementSelector selector = new ElementSelector("A/B/C");
        ElementPath other = new ElementPath("a/b/c");
        assertEquals(3, selector.getPrefixMatchLength(other));
    }

    /* ---------------------------------------------------------------------- */
    /*  isContainedIn                                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void isContainedIn_TrueWhenStableStringContainsSelector() {
        ElementSelector selector = new ElementSelector("b/c");
        ElementPath container = new ElementPath("a/b/c/d");
        assertTrue(selector.isContainedIn(container));
    }

    @Test
    public void isContainedIn_FalseWhenNotContained() {
        ElementSelector selector = new ElementSelector("x/y");
        ElementPath container = new ElementPath("a/b/c");
        assertFalse(selector.isContainedIn(container));
    }

    @Test
    public void isContainedIn_NullArgumentReturnsFalse() {
        ElementSelector selector = new ElementSelector("a");
        assertFalse(selector.isContainedIn(null));
    }

    @Test
    public void isContainedIn_ExactMatchReturnsTrue() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath container = new ElementPath("a/b");
        assertTrue(selector.isContainedIn(container));
    }

    /* ---------------------------------------------------------------------- */
    /*  equals / hashCode                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void equals_Reflexive() {
        ElementSelector selector = new ElementSelector("a/b");
        assertTrue(selector.equals(selector));
    }

    @Test
    public void equals_SymmetricCaseInsensitive() {
        ElementSelector s1 = new ElementSelector("A/B");
        ElementSelector s2 = new ElementSelector("a/b");
        assertTrue(s1.equals(s2));
        assertTrue(s2.equals(s1));
    }

    @Test
    public void equals_DifferentSizeReturnsFalse() {
        ElementSelector s1 = new ElementSelector("a/b");
        ElementSelector s2 = new ElementSelector("a/b/c");
        assertFalse(s1.equals(s2));
    }

    @Test
    public void equals_NullOrDifferentClassReturnsFalse() {
        ElementSelector selector = new ElementSelector("a");
        assertFalse(selector.equals(null));
        assertFalse(selector.equals("a"));
    }

    @Test
    public void hashCode_ConsistentWithEquals() {
        ElementSelector s1 = new ElementSelector("A/B/C");
        ElementSelector s2 = new ElementSelector("a/b/c");
        assertTrue(s1.equals(s2));
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void hashCode_DifferentSelectorsProduceDifferentHashCodes() {
        ElementSelector s1 = new ElementSelector("a/b");
        ElementSelector s2 = new ElementSelector("a/c");
        // Not guaranteed by contract, but highly probable; we assert they are not equal
        assertNotEquals(s1, s2);
        // The hash codes may still collide, but the test guards against the most common case
        assertThat(s1.hashCode(), not(equalTo(s2.hashCode())));
    }

    /* ---------------------------------------------------------------------- */
    /*  Helper: create selector from list (used in a few tests)                */
    /* ---------------------------------------------------------------------- */

    private ElementSelector selectorFromList(String... parts) {
        return new ElementSelector(Arrays.asList(parts));
    }
}
