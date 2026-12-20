package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive unit tests for {@link ElementSelector}.
 */
public class ElementSelectorTest {

    /** Helper to create a selector from a var‑args array of parts. */
    private ElementSelector selector(String... parts) {
        return new ElementSelector(Arrays.asList(parts));
    }

    /** Helper to create a selector from a slash‑separated path string. */
    private ElementSelector selectorFromPath(String path) {
        return new ElementSelector(path);
    }

    /* --------------------------------------------------------------------- */
    /* Constructor behaviour                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructorFromString_normalisesSlashes() {
        ElementSelector s1 = selectorFromPath("/a/b/");
        ElementSelector s2 = selectorFromPath("a/b");
        ElementSelector s3 = selectorFromPath("a/b/");

        // All three should have identical internal representation
        assertEquals(2, s1.size());
        assertEquals(2, s2.size());
        assertEquals(2, s3.size());

        assertEquals("a", s1.get(0));
        assertEquals("b", s1.get(1));

        assertEquals(s1, s2);
        assertEquals(s2, s3);
    }

    @Test
    public void constructorFromEmptyString_resultsInEmptySelector() {
        ElementSelector empty = selectorFromPath("");
        assertEquals(0, empty.size());
        assertEquals("", empty.toStableString());
    }

    @Test
    public void constructorFromList_preservesOrder() {
        List<String> list = Arrays.asList("first", "second", "third");
        ElementSelector sel = new ElementSelector(list);
        assertEquals(3, sel.size());
        assertEquals("first", sel.get(0));
        assertEquals("second", sel.get(1));
        assertEquals("third", sel.get(2));
    }

    /* --------------------------------------------------------------------- */
    /* fullPathMatch                                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void fullPathMatch_exactMatch_returnsTrue() {
        ElementSelector sel = selector("a", "B", "c");
        ElementPath path = selector("A", "b", "C"); // different case
        assertTrue(sel.fullPathMatch(path));
    }

    @Test
    public void fullPathMatch_differentSize_returnsFalse() {
        ElementSelector sel = selector("a", "b");
        ElementPath path = selector("a", "b", "c");
        assertFalse(sel.fullPathMatch(path));
    }

    @Test
    public void fullPathMatch_mismatchInMiddle_returnsFalse() {
        ElementSelector sel = selector("a", "x", "c");
        ElementPath path = selector("a", "b", "c");
        assertFalse(sel.fullPathMatch(path));
    }

    /* --------------------------------------------------------------------- */
    /* getTailMatchLength                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void getTailMatchLength_nullArgument_returnsZero() {
        ElementSelector sel = selector("a", "b");
        assertEquals(0, sel.getTailMatchLength(null));
    }

    @Test
    public void getTailMatchLength_oneEmpty_returnsZero() {
        ElementSelector empty = selector();
        ElementSelector nonEmpty = selector("x");
        assertEquals(0, empty.getTailMatchLength(nonEmpty));
        assertEquals(0, nonEmpty.getTailMatchLength(empty));
    }

    @Test
    public void getTailMatchLength_partialTailMatch() {
        ElementSelector sel = selector("a", "b", "c", "d");
        ElementPath path = selector("x", "b", "c", "d");
        assertEquals(3, sel.getTailMatchLength(path)); // b,c,d match
    }

    @Test
    public void getTailMatchLength_fullMatch() {
        ElementSelector sel = selector("one", "two");
        ElementPath path = selector("ONE", "TWO"); // case‑insensitive
        assertEquals(2, sel.getTailMatchLength(path));
    }

    @Test
    public void getTailMatchLength_noMatch() {
        ElementSelector sel = selector("a", "b");
        ElementPath path = selector("c", "d");
        assertEquals(0, sel.getTailMatchLength(path));
    }

    /* --------------------------------------------------------------------- */
    /* getPrefixMatchLength                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void getPrefixMatchLength_nullArgument_returnsZero() {
        ElementSelector sel = selector("a");
        assertEquals(0, sel.getPrefixMatchLength(null));
    }

    @Test
    public void getPrefixMatchLength_partialPrefixMatch() {
        ElementSelector sel = selector("a", "b", "c");
        ElementPath path = selector("a", "b", "x", "y");
        assertEquals(2, sel.getPrefixMatchLength(path)); // a,b match
    }

    @Test
    public void getPrefixMatchLength_fullMatch_caseInsensitive() {
        ElementSelector sel = selector("X", "Y");
        ElementPath path = selector("x", "y", "z");
        assertEquals(2, sel.getPrefixMatchLength(path));
    }

    @Test
    public void getPrefixMatchLength_noMatch() {
        ElementSelector sel = selector("a", "b");
        ElementPath path = selector("c", "d");
        assertEquals(0, sel.getPrefixMatchLength(path));
    }

    /* --------------------------------------------------------------------- */
    /* isContainedIn                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void isContainedIn_trueWhenStableStringContainsOther() {
        ElementSelector inner = selector("b", "c");
        ElementSelector outer = selector("a", "b", "c", "d");
        assertTrue(inner.isContainedIn(outer));
    }

    @Test
    public void isContainedIn_falseWhenNotContained() {
        ElementSelector inner = selector("x", "y");
        ElementSelector outer = selector("a", "b", "c");
        assertFalse(inner.isContainedIn(outer));
    }

    @Test
    public void isContainedIn_nullArgument_returnsFalse() {
        ElementSelector sel = selector("a");
        assertFalse(sel.isContainedIn(null));
    }

    /* --------------------------------------------------------------------- */
    /* equals & hashCode                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void equals_reflexiveAndSymmetric_caseInsensitive() {
        ElementSelector s1 = selector("One", "Two");
        ElementSelector s2 = selector("one", "two");
        assertTrue(s1.equals(s2));
        assertTrue(s2.equals(s1));
        assertTrue(s1.equals(s1));
    }

    @Test
    public void equals_differentSize_returnsFalse() {
        ElementSelector s1 = selector("a");
        ElementSelector s2 = selector("a", "b");
        assertFalse(s1.equals(s2));
    }

    @Test
    public void equals_differentContent_returnsFalse() {
        ElementSelector s1 = selector("a", "b");
        ElementSelector s2 = selector("a", "c");
        assertFalse(s1.equals(s2));
    }

    @Test
    public void equals_nullOrOtherClass_returnsFalse() {
        ElementSelector sel = selector("a");
        assertFalse(sel.equals(null));
        assertFalse(sel.equals("a string"));
    }

    @Test
    public void hashCode_consistentWithEquals() {
        ElementSelector s1 = selector("Alpha", "Beta");
        ElementSelector s2 = selector("alpha", "beta");
        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void hashCode_changesWhenContentChanges() {
        ElementSelector s1 = selector("x", "y");
        ElementSelector s2 = selector("x", "z");
        assertNotEquals(s1.hashCode(), s2.hashCode());
    }

    @Test
    public void hashCode_isCaseInsensitive() {
        ElementSelector lower = selector("a", "b");
        ElementSelector upper = selector("A", "B");
        assertEquals(lower.hashCode(), upper.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /* Integration tests that combine several behaviours                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void complexScenario_combinationOfMethods() {
        // selector: "/app/*/service"
        ElementSelector selector = selectorFromPath("/app/*/service");
        // path: "app/xyz/service"
        ElementPath path = selectorFromPath("app/xyz/service");

        // fullPathMatch should be true because '*' is treated as a literal token
        // (the implementation does not expand wildcards)
        assertTrue(selector.fullPathMatch(path));

        // prefix match length should be 2 ("app" and "*")
        assertEquals(2, selector.getPrefixMatchLength(path));

        // tail match length should be 2 ("*" and "service")
        assertEquals(2, selector.getTailMatchLength(path));

        // containment: selector string should be contained in the larger path string
        ElementSelector larger = selectorFromPath("root/app/xyz/service/extra");
        assertTrue(selector.isContainedIn(larger));
    }
}
