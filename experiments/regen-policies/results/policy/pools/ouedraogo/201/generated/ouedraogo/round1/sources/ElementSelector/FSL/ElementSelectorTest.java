package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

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
 *   <li>Case‑insensitivity of matching logic</li>
 *   <li>Behaviour with {@code null} and empty {@link ElementPath}</li>
 * </ul>
 */
public class ElementSelectorTest {

    /* ---------------------------------------------------------------------- */
    /*  Constructors                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void ctor_defaultCreatesEmptyPath() {
        ElementSelector es = new ElementSelector();
        assertEquals(0, es.size());
    }

    @Test
    public void ctor_listCreatesPathInGivenOrder() {
        List<String> parts = Arrays.asList("a", "B", "c");
        ElementSelector es = new ElementSelector(parts);
        assertEquals(3, es.size());
        assertEquals("a", es.get(0));
        assertEquals("B", es.get(1));
        assertEquals("c", es.get(2));
    }

    @Test
    public void ctor_stringParsesSlashSeparatedComponents() {
        ElementSelector es = new ElementSelector("/foo/bar/baz/");
        // leading/trailing slashes are ignored – three components expected
        assertEquals(3, es.size());
        assertEquals("foo", es.get(0));
        assertEquals("bar", es.get(1));
        assertEquals("baz", es.get(2));
    }

    @Test
    public void ctor_stringHandlesSingleComponentWithoutSlash() {
        ElementSelector es = new ElementSelector("single");
        assertEquals(1, es.size());
        assertEquals("single", es.get(0));
    }

    /* ---------------------------------------------------------------------- */
    /*  fullPathMatch                                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void fullPathMatch_exactSamePath_returnsTrue() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("a/b/c");
        assertTrue(selector.fullPathMatch(path));
    }

    @Test
    public void fullPathMatch_differentCase_isCaseInsensitive() {
        ElementSelector selector = new ElementSelector("A/B/c");
        ElementPath path = new ElementPath("a/b/C");
        assertTrue(selector.fullPathMatch(path));
    }

    @Test
    public void fullPathMatch_differentLengths_returnsFalse() {
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath path = new ElementPath("a/b/c");
        assertFalse(selector.fullPathMatch(path));
    }

    @Test
    public void fullPathMatch_mismatchAtMiddle_returnsFalse() {
        ElementSelector selector = new ElementSelector("a/x/c");
        ElementPath path = new ElementPath("a/b/c");
        assertFalse(selector.fullPathMatch(path));
    }

    /* ---------------------------------------------------------------------- */
    /*  getTailMatchLength                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void tailMatchLength_nullArgument_returnsZero() {
        ElementSelector selector = new ElementSelector("a/b");
        assertEquals(0, selector.getTailMatchLength(null));
    }

    @Test
    public void tailMatchLength_oneCommonTailComponent() {
        ElementSelector selector = new ElementSelector("x/y/z");
        ElementPath other = new ElementPath("a/b/z");
        assertEquals(1, selector.getTailMatchLength(other));
    }

    @Test
    public void tailMatchLength_allComponentsMatch() {
        ElementSelector selector = new ElementSelector("p/q/r");
        ElementPath other = new ElementPath("p/q/r");
        assertEquals(3, selector.getTailMatchLength(other));
    }

    @Test
    public void tailMatchLength_noCommonTail_returnsZero() {
        ElementSelector selector = new ElementSelector("one/two");
        ElementPath other = new ElementPath("three/four");
        assertEquals(0, selector.getTailMatchLength(other));
    }

    @Test
    public void tailMatchLength_caseInsensitiveMatching() {
        ElementSelector selector = new ElementSelector("A/B/C");
        ElementPath other = new ElementPath("x/y/c");
        assertEquals(1, selector.getTailMatchLength(other));
    }

    @Test
    public void tailMatchLength_shorterRightSide() {
        ElementSelector selector = new ElementSelector("a/b/c/d");
        ElementPath other = new ElementPath("c/d");
        // only the last two components can match
        assertEquals(2, selector.getTailMatchLength(other));
    }

    /* ---------------------------------------------------------------------- */
    /*  getPrefixMatchLength                                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void prefixMatchLength_nullArgument_returnsZero() {
        ElementSelector selector = new ElementSelector("a/b");
        assertEquals(0, selector.getPrefixMatchLength(null));
    }

    @Test
    public void prefixMatchLength_allComponentsMatch() {
        ElementSelector selector = new ElementSelector("alpha/beta/gamma");
        ElementPath other = new ElementPath("alpha/beta/gamma/delta");
        assertEquals(3, selector.getPrefixMatchLength(other));
    }

    @Test
    public void prefixMatchLength_partialMatch() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath other = new ElementPath("a/b/x");
        assertEquals(2, selector.getPrefixMatchLength(other));
    }

    @Test
    public void prefixMatchLength_noMatch_returnsZero() {
        ElementSelector selector = new ElementSelector("x/y");
        ElementPath other = new ElementPath("a/b");
        assertEquals(0, selector.getPrefixMatchLength(other));
    }

    @Test
    public void prefixMatchLength_caseInsensitive() {
        ElementSelector selector = new ElementSelector("Foo/Bar");
        ElementPath other = new ElementPath("foo/bar/baz");
        assertEquals(2, selector.getPrefixMatchLength(other));
    }

    /* ---------------------------------------------------------------------- */
    /*  isContainedIn                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void isContainedIn_nullArgument_returnsFalse() {
        ElementSelector selector = new ElementSelector("a/b");
        assertFalse(selector.isContainedIn(null));
    }

    @Test
    public void isContainedIn_exactMatch_returnsTrue() {
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath container = new ElementPath("a/b/c");
        assertTrue(selector.isContainedIn(container));
    }

    @Test
    public void isContainedIn_subPathIsContained() {
        ElementSelector selector = new ElementSelector("b/c");
        ElementPath container = new ElementPath("a/b/c/d");
        // toStableString renders components separated by '/'
        assertTrue(selector.isContainedIn(container));
    }

    @Test
    public void isContainedIn_notContained_returnsFalse() {
        ElementSelector selector = new ElementSelector("x/y");
        ElementPath container = new ElementPath("a/b/c");
        assertFalse(selector.isContainedIn(container));
    }

    /* ---------------------------------------------------------------------- */
    /*  equals & hashCode                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void equals_reflexive() {
        ElementSelector selector = new ElementSelector("one/two");
        assertTrue(selector.equals(selector));
    }

    @Test
    public void equals_symmetryAndCaseInsensitivity() {
        ElementSelector a = new ElementSelector("A/B/C");
        ElementSelector b = new ElementSelector("a/b/c");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void equals_differentSize_returnsFalse() {
        ElementSelector a = new ElementSelector("a/b");
        ElementSelector b = new ElementSelector("a/b/c");
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_differentContent_returnsFalse() {
        ElementSelector a = new ElementSelector("a/b/c");
        ElementSelector b = new ElementSelector("a/x/c");
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_nullAndOtherTypes_returnFalse() {
        ElementSelector selector = new ElementSelector("a");
        assertFalse(selector.equals(null));
        assertFalse(selector.equals("a"));
    }

    @Test
    public void hashCode_consistentWithEquals() {
        ElementSelector a = new ElementSelector("X/Y/Z");
        ElementSelector b = new ElementSelector("x/y/z");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCode_differentContentYieldDifferentHashCodes() {
        ElementSelector a = new ElementSelector("a/b");
        ElementSelector b = new ElementSelector("a/c");
        // Not a strict requirement, but extremely likely they differ
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /* ---------------------------------------------------------------------- */
    /*  Interaction with inherited mutators (push / pop) for extra safety      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void pushAndPop_modifyPathAndAffectMatching() {
        ElementSelector selector = new ElementSelector();
        selector.push("first");
        selector.push("second");
        assertEquals(2, selector.size());

        ElementPath path = new ElementPath("first/second");
        assertTrue(selector.fullPathMatch(path));

        // remove last component – now only "first" remains
        selector.pop();
        assertEquals(1, selector.size());
        assertEquals("first", selector.peekLast());

        ElementPath shorterPath = new ElementPath("first");
        assertTrue(selector.fullPathMatch(shorterPath));
    }

    @Test
    public void duplicateCreatesIndependentCopy() {
        ElementSelector original = new ElementSelector("alpha/beta");
        ElementPath copy = original.duplicate();

        // Mutate original – copy must stay unchanged
        original.pop();
        assertEquals(2, copy.size()); // copy still has both components
        assertEquals("beta", copy.get(1));
    }
}
