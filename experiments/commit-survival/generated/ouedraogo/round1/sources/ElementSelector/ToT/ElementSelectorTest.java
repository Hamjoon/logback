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
 * The tests cover:
 * <ul>
 *   <li>All public constructors</li>
 *   <li>{@code fullPathMatch}</li>
 *   <li>{@code getTailMatchLength}</li>
 *   <li>{@code getPrefixMatchLength}</li>
 *   <li>{@code isContainedIn}</li>
 *   <li>{@code equals} and {@code hashCode}</li>
 * </ul>
 *
 * Only the API exposed by {@link ElementSelector} and its superclass
 * {@link ElementPath} is used – no mocks, no subclassing, no external
 * Logback APIs.
 */
public class ElementSelectorTest {

    /* --------------------------------------------------------------------- */
    /*  Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    /** Build an {@link ElementSelector} from a list of parts. */
    private ElementSelector selectorFromList(String... parts) {
        List<String> list = Arrays.asList(parts);
        return new ElementSelector(list);
    }

    /** Build an {@link ElementSelector} from a path string. */
    private ElementSelector selectorFromString(String path) {
        return new ElementSelector(path);
    }

    /* --------------------------------------------------------------------- */
    /*  Constructor tests                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_noArg_createsEmptySelector() {
        ElementSelector sel = new ElementSelector();
        assertEquals(0, sel.size());
        assertTrue(sel.getCopyOfPartList().isEmpty());
    }

    @Test
    public void constructor_fromList_populatesPartsInOrder() {
        ElementSelector sel = selectorFromList("a", "b", "c");
        assertEquals(3, sel.size());
        assertEquals("a", sel.get(0));
        assertEquals("b", sel.get(1));
        assertEquals("c", sel.get(2));
    }

    @Test
    public void constructor_fromString_handlesLeadingAndTrailingSlashes() {
        // "/x", "x", and "x/" should all result in a single part "x"
        ElementSelector s1 = selectorFromString("/x");
        ElementSelector s2 = selectorFromString("x");
        ElementSelector s3 = selectorFromString("x/");

        assertEquals(1, s1.size());
        assertEquals(1, s2.size());
        assertEquals(1, s3.size());

        assertEquals("x", s1.get(0));
        assertEquals("x", s2.get(0));
        assertEquals("x", s3.get(0));

        // also verify that the three selectors are equal (case‑insensitive)
        assertTrue(s1.equals(s2));
        assertTrue(s2.equals(s3));
    }

    @Test
    public void constructor_fromString_multipleSegments() {
        ElementSelector sel = selectorFromString("/a/b/c/");
        assertEquals(3, sel.size());
        assertThat(sel.getCopyOfPartList(), contains("a", "b", "c"));
    }

    /* --------------------------------------------------------------------- */
    /*  fullPathMatch tests                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void fullPathMatch_exactSameSelector_returnsTrue() {
        ElementSelector a = selectorFromString("a/b/c");
        ElementSelector b = selectorFromString("a/b/c");
        assertTrue(a.fullPathMatch(b));
    }

    @Test
    public void fullPathMatch_differentSize_returnsFalse() {
        ElementSelector a = selectorFromString("a/b");
        ElementSelector b = selectorFromString("a/b/c");
        assertFalse(a.fullPathMatch(b));
    }

    @Test
    public void fullPathMatch_caseInsensitiveMatch_returnsTrue() {
        ElementSelector a = selectorFromString("A/B/C");
        ElementSelector b = selectorFromString("a/b/c");
        assertTrue(a.fullPathMatch(b));
    }

    @Test
    public void fullPathMatch_mismatchAtMiddle_returnsFalse() {
        ElementSelector a = selectorFromString("a/x/c");
        ElementSelector b = selectorFromString("a/b/c");
        assertFalse(a.fullPathMatch(b));
    }

    /* --------------------------------------------------------------------- */
    /*  getTailMatchLength tests                                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void getTailMatchLength_nullArgument_returnsZero() {
        ElementSelector sel = selectorFromString("a/b/c");
        assertEquals(0, sel.getTailMatchLength(null));
    }

    @Test
    public void getTailMatchLength_oneEmptySelector_returnsZero() {
        ElementSelector empty = new ElementSelector();
        ElementSelector nonEmpty = selectorFromString("x/y");
        assertEquals(0, empty.getTailMatchLength(nonEmpty));
        assertEquals(0, nonEmpty.getTailMatchLength(empty));
    }

    @Test
    public void getTailMatchLength_fullTailMatch_returnsFullLength() {
        ElementSelector a = selectorFromString("a/b/c");
        ElementSelector b = selectorFromString("x/b/c");
        // tail "b/c" matches → length 2
        assertEquals(2, a.getTailMatchLength(b));
    }

    @Test
    public void getTailMatchLength_partialTailMatch_returnsCorrectCount() {
        ElementSelector a = selectorFromString("p/q/r/s");
        ElementSelector b = selectorFromString("x/y/r/s");
        // only "r/s" match → 2
        assertEquals(2, a.getTailMatchLength(b));
    }

    @Test
    public void getTailMatchLength_noTailMatch_returnsZero() {
        ElementSelector a = selectorFromString("a/b");
        ElementSelector b = selectorFromString("c/d");
        assertEquals(0, a.getTailMatchLength(b));
    }

    @Test
    public void getTailMatchLength_caseInsensitiveMatch() {
        ElementSelector a = selectorFromString("A/B/C");
        ElementSelector b = selectorFromString("a/b/c");
        assertEquals(3, a.getTailMatchLength(b));
    }

    /* --------------------------------------------------------------------- */
    /*  getPrefixMatchLength tests                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void getPrefixMatchLength_nullArgument_returnsZero() {
        ElementSelector sel = selectorFromString("a/b/c");
        assertEquals(0, sel.getPrefixMatchLength(null));
    }

    @Test
    public void getPrefixMatchLength_oneEmptySelector_returnsZero() {
        ElementSelector empty = new ElementSelector();
        ElementSelector nonEmpty = selectorFromString("x/y");
        assertEquals(0, empty.getPrefixMatchLength(nonEmpty));
        assertEquals(0, nonEmpty.getPrefixMatchLength(empty));
    }

    @Test
    public void getPrefixMatchLength_fullPrefixMatch_returnsFullLength() {
        ElementSelector a = selectorFromString("a/b/c");
        ElementSelector b = selectorFromString("a/b/x");
        // prefix "a/b" matches → length 2
        assertEquals(2, a.getPrefixMatchLength(b));
    }

    @Test
    public void getPrefixMatchLength_partialPrefixMatch_returnsCorrectCount() {
        ElementSelector a = selectorFromString("p/q/r/s");
        ElementSelector b = selectorFromString("p/q/x/y");
        // only "p/q" match → 2
        assertEquals(2, a.getPrefixMatchLength(b));
    }

    @Test
    public void getPrefixMatchLength_noPrefixMatch_returnsZero() {
        ElementSelector a = selectorFromString("a/b");
        ElementSelector b = selectorFromString("c/d");
        assertEquals(0, a.getPrefixMatchLength(b));
    }

    @Test
    public void getPrefixMatchLength_caseInsensitiveMatch() {
        ElementSelector a = selectorFromString("A/B");
        ElementSelector b = selectorFromString("a/b/c");
        assertEquals(2, a.getPrefixMatchLength(b));
    }

    /* --------------------------------------------------------------------- */
    /*  isContainedIn tests                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void isContainedIn_nullArgument_returnsFalse() {
        ElementSelector sel = selectorFromString("a/b");
        assertFalse(sel.isContainedIn(null));
    }

    @Test
    public void isContainedIn_selfContained_returnsTrue() {
        ElementSelector sel = selectorFromString("a/b/c");
        assertTrue(sel.isContainedIn(sel));
    }

    @Test
    public void isContainedIn_subPathContained_returnsTrue() {
        ElementSelector sub = selectorFromString("b/c");
        ElementSelector whole = selectorFromString("a/b/c");
        // whole.toStableString() contains sub.toStableString()
        assertTrue(sub.isContainedIn(whole));
    }

    @Test
    public void isContainedIn_notContained_returnsFalse() {
        ElementSelector a = selectorFromString("a/b");
        ElementSelector b = selectorFromString("c/d");
        assertFalse(a.isContainedIn(b));
    }

    @Test
    public void isContainedIn_caseInsensitiveContainment() {
        ElementSelector lower = selectorFromString("a/b");
        ElementSelector upper = selectorFromString("A/B/C");
        assertTrue(lower.isContainedIn(upper));
    }

    /* --------------------------------------------------------------------- */
    /*  equals & hashCode tests                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void equals_sameInstance_returnsTrue() {
        ElementSelector sel = selectorFromString("x/y");
        assertTrue(sel.equals(sel));
    }

    @Test
    public void equals_null_returnsFalse() {
        ElementSelector sel = selectorFromString("x/y");
        assertFalse(sel.equals(null));
    }

    @Test
    public void equals_differentClass_returnsFalse() {
        ElementSelector sel = selectorFromString("x/y");
        assertFalse(sel.equals("not an ElementSelector"));
    }

    @Test
    public void equals_differentSize_returnsFalse() {
        ElementSelector a = selectorFromString("a/b");
        ElementSelector b = selectorFromString("a/b/c");
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_caseInsensitiveMatch_returnsTrue() {
        ElementSelector a = selectorFromString("A/B/C");
        ElementSelector b = selectorFromString("a/b/c");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void equals_mismatchComponent_returnsFalse() {
        ElementSelector a = selectorFromString("a/b/c");
        ElementSelector b = selectorFromString("a/x/c");
        assertFalse(a.equals(b));
    }

    @Test
    public void hashCode_consistencyWithEquals_equalObjectsSameHash() {
        ElementSelector a = selectorFromString("A/B/C");
        ElementSelector b = selectorFromString("a/b/c");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCode_caseInsensitiveBehaviour() {
        ElementSelector lower = selectorFromString("a/b");
        ElementSelector upper = selectorFromString("A/B");
        assertEquals(lower.hashCode(), upper.hashCode());
    }

    @Test
    public void hashCode_differentContentProducesDifferentHash() {
        ElementSelector a = selectorFromString("a/b");
        ElementSelector b = selectorFromString("a/c");
        // Not guaranteed by contract, but extremely likely for distinct strings
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity checks (using inherited API)                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void toString_reflectsUnderlyingPath() {
        ElementSelector sel = selectorFromString("/foo/bar/");
        // The default toString from ElementPath returns the stable string
        // (implementation not shown) – we only assert that it contains the parts.
        String s = sel.toString();
        assertThat(s, containsString("foo"));
        assertThat(s, containsString("bar"));
    }

    @Test
    public void duplicate_createsEqualButDistinctInstance() {
        ElementSelector original = selectorFromString("x/y/z");
        ElementPath copy = original.duplicate();
        assertTrue(original.equals(copy));
        assertNotSame(original, copy);
    }
}
