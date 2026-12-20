package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ElementSelector}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public constructors</li>
 *   <li>Basic functionality of each public method</li>
 *   <li>Edge‑case handling (null arguments, empty selectors, case‑insensitivity)</li>
 *   <li>Contract between {@code equals} and {@code hashCode}</li>
 *   <li>Exception scenarios (e.g. NullPointerException when a required argument is null)</li>
 * </ul>
 */
public class ElementSelectorTest {

    /* -----------------------------------------------------------
     *  Helper methods
     * ----------------------------------------------------------- */

    /** Convenience factory that builds an {@link ElementSelector} from a slash‑separated string. */
    private ElementSelector selector(String path) {
        return new ElementSelector(path);
    }

    /** Convenience factory that builds an {@link ElementSelector} from a list of parts. */
    private ElementSelector selector(List<String> parts) {
        return new ElementSelector(parts);
    }

    /* -----------------------------------------------------------
     *  Constructor tests
     * ----------------------------------------------------------- */

    @Test
    public void constructor_noArg_createsEmptySelector() {
        ElementSelector es = new ElementSelector();
        assertEquals(0, es.size());
    }

    @Test
    public void constructor_list_createsSelectorWithGivenParts() {
        List<String> parts = Arrays.asList("a", "b", "c");
        ElementSelector es = new ElementSelector(parts);
        assertEquals(3, es.size());
        assertEquals("a", es.get(0));
        assertEquals("b", es.get(1));
        assertEquals("c", es.get(2));
    }

    @Test
    public void constructor_string_parsesSlashSeparatedPath() {
        ElementSelector es = new ElementSelector("a/b/c");
        assertEquals(3, es.size());
        assertEquals("a", es.get(0));
        assertEquals("b", es.get(1));
        assertEquals("c", es.get(2));
    }

    @Test
    public void constructor_string_handlesLeadingOrTrailingSlash() {
        ElementSelector es1 = new ElementSelector("/a/b/");
        ElementSelector es2 = new ElementSelector("a/b");
        assertEquals(es2, es1);
    }

    /* -----------------------------------------------------------
     *  fullPathMatch tests
     * ----------------------------------------------------------- */

    @Test
    public void fullPathMatch_exactMatch_returnsTrue() {
        ElementSelector pattern = selector("x/y/z");
        ElementPath candidate = selector("x/y/z");
        assertTrue(pattern.fullPathMatch(candidate));
    }

    @Test
    public void fullPathMatch_differentLength_returnsFalse() {
        ElementSelector pattern = selector("x/y");
        ElementPath candidate = selector("x/y/z");
        assertFalse(pattern.fullPathMatch(candidate));
    }

    @Test
    public void fullPathMatch_caseInsensitiveMatch_returnsTrue() {
        ElementSelector pattern = selector("A/B/C");
        ElementPath candidate = selector("a/b/c");
        assertTrue(pattern.fullPathMatch(candidate));
    }

    @Test(expected = NullPointerException.class)
    public void fullPathMatch_nullArgument_throwsNPE() {
        ElementSelector pattern = selector("a/b");
        pattern.fullPathMatch(null);
    }

    /* -----------------------------------------------------------
     *  getTailMatchLength tests
     * ----------------------------------------------------------- */

    @Test
    public void getTailMatchLength_nullArgument_returnsZero() {
        ElementSelector selector = selector("a/b/c");
        assertEquals(0, selector.getTailMatchLength(null));
    }

    @Test
    public void getTailMatchLength_noCommonTail_returnsZero() {
        ElementSelector left = selector("a/b/c");
        ElementPath right = selector("x/y/z");
        assertEquals(0, left.getTailMatchLength(right));
    }

    @Test
    public void getTailMatchLength_partialCommonTail_returnsCorrectCount() {
        ElementSelector left = selector("a/b/c/d");
        ElementPath right = selector("x/b/c/d");
        assertEquals(3, left.getTailMatchLength(right)); // b/c/d are common from the end
    }

    @Test
    public void getTailMatchLength_fullMatch_returnsMinLength() {
        ElementSelector left = selector("a/b");
        ElementPath right = selector("a/b");
        assertEquals(2, left.getTailMatchLength(right));
    }

    @Test
    public void getTailMatchLength_oneEmptySelector_returnsZero() {
        ElementSelector left = selector("");
        ElementPath right = selector("a");
        assertEquals(0, left.getTailMatchLength(right));
    }

    /* -----------------------------------------------------------
     *  getPrefixMatchLength tests
     * ----------------------------------------------------------- */

    @Test
    public void getPrefixMatchLength_nullArgument_returnsZero() {
        ElementSelector selector = selector("a/b");
        assertEquals(0, selector.getPrefixMatchLength(null));
    }

    @Test
    public void getPrefixMatchLength_noCommonPrefix_returnsZero() {
        ElementSelector left = selector("a/b/c");
        ElementPath right = selector("x/y/z");
        assertEquals(0, left.getPrefixMatchLength(right));
    }

    @Test
    public void getPrefixMatchLength_partialCommonPrefix_returnsCorrectCount() {
        ElementSelector left = selector("a/b/c/d");
        ElementPath right = selector("a/b/x/y");
        assertEquals(2, left.getPrefixMatchLength(right)); // a/b are common at the start
    }

    @Test
    public void getPrefixMatchLength_fullMatch_returnsMinLength() {
        ElementSelector left = selector("a/b");
        ElementPath right = selector("a/b/c");
        assertEquals(2, left.getPrefixMatchLength(right));
    }

    @Test
    public void getPrefixMatchLength_oneEmptySelector_returnsZero() {
        ElementSelector left = selector("");
        ElementPath right = selector("a");
        assertEquals(0, left.getPrefixMatchLength(right));
    }

    /* -----------------------------------------------------------
     *  isContainedIn tests
     * ----------------------------------------------------------- */

    @Test
    public void isContainedIn_nullArgument_returnsFalse() {
        ElementSelector selector = selector("a/b");
        assertFalse(selector.isContainedIn(null));
    }

    @Test
    public void isContainedIn_exactMatch_returnsTrue() {
        ElementSelector selector = selector("a/b");
        ElementPath container = selector("a/b");
        assertTrue(selector.isContainedIn(container));
    }

    @Test
    public void isContainedIn_substringMatch_returnsTrue() {
        ElementSelector selector = selector("b/c");
        ElementPath container = selector("a/b/c/d");
        assertTrue(selector.isContainedIn(container));
    }

    @Test
    public void isContainedIn_noMatch_returnsFalse() {
        ElementSelector selector = selector("x/y");
        ElementPath container = selector("a/b/c");
        assertFalse(selector.isContainedIn(container));
    }

    @Test
    public void isContainedIn_caseInsensitiveMatch_returnsTrue() {
        ElementSelector selector = selector("A/B");
        ElementPath container = selector("a/b/c");
        assertTrue(selector.isContainedIn(container));
    }

    /* -----------------------------------------------------------
     *  equals & hashCode contract tests
     * ----------------------------------------------------------- */

    @Test
    public void equals_sameObject_returnsTrue() {
        ElementSelector es = selector("a/b");
        assertTrue(es.equals(es));
    }

    @Test
    public void equals_null_returnsFalse() {
        ElementSelector es = selector("a/b");
        assertFalse(es.equals(null));
    }

    @Test
    public void equals_differentClass_returnsFalse() {
        ElementSelector es = selector("a/b");
        assertFalse(es.equals("a/b"));
    }

    @Test
    public void equals_sameContentDifferentCase_returnsTrue() {
        ElementSelector es1 = selector("A/B/C");
        ElementSelector es2 = selector("a/b/c");
        assertTrue(es1.equals(es2));
        assertTrue(es2.equals(es1));
    }

    @Test
    public void equals_differentContent_returnsFalse() {
        ElementSelector es1 = selector("a/b");
        ElementSelector es2 = selector("a/c");
        assertFalse(es1.equals(es2));
    }

    @Test
    public void hashCode_consistentWithEquals() {
        ElementSelector es1 = selector("X/Y/Z");
        ElementSelector es2 = selector("x/y/z");
        assertTrue(es1.equals(es2));
        assertEquals(es1.hashCode(), es2.hashCode());
    }

    @Test
    public void hashCode_differentContentProducesDifferentHashCodes() {
        ElementSelector es1 = selector("a/b");
        ElementSelector es2 = selector("a/c");
        // Not a strict requirement, but highly likely
        assertNotEquals(es1.hashCode(), es2.hashCode());
    }

    /* -----------------------------------------------------------
     *  Additional sanity checks (size & toString)
     * ----------------------------------------------------------- */

    @Test
    public void size_reflectsNumberOfParts() {
        ElementSelector es = selector("one/two/three");
        assertEquals(3, es.size());
    }

    @Test
    public void toString_containsAllParts() {
        ElementSelector es = selector("alpha/beta");
        String s = es.toString();
        assertThat(s, containsString("alpha"));
        assertThat(s, containsString("beta"));
    }
}
