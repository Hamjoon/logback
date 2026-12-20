package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * JUnit‑4 test suite for {@link ElementSelector}.
 *
 * The test class follows the requested steps:
 * <ol>
 *   <li>List all public methods (including constructors) of {@code ElementSelector}.</li>
 *   <li>Provide a basic test for each method that checks the normal behaviour.</li>
 *   <li>Identify edge‑cases and exception scenarios.</li>
 *   <li>Write dedicated tests for those edge‑cases.</li>
 *   <li>Combine everything into a single test file.</li>
 * </ol>
 *
 * All tests use only the public API of {@code ElementSelector} and its superclass
 * {@link ElementPath}. No mocking or subclassing is performed.
 */
public class ElementSelectorTest {

    /* ---------------------------------------------------------------------- */
    /*  1. Public API of ElementSelector (including constructors)               */
    /* ---------------------------------------------------------------------- */
    // Constructors
    //   ElementSelector()
    //   ElementSelector(List<String> list)
    //   ElementSelector(String p)
    //
    // Public instance methods
    //   boolean fullPathMatch(ElementPath path)
    //   int getTailMatchLength(ElementPath p)
    //   boolean isContainedIn(ElementPath p)
    //   int getPrefixMatchLength(ElementPath p)
    //   boolean equals(Object o)
    //   int hashCode()
    //
    // (Inherited public methods from ElementPath are not part of this test plan.)

    /* ---------------------------------------------------------------------- */
    /*  Helper methods                                                       */
    /* ---------------------------------------------------------------------- */

    /** Creates an {@link ElementSelector} from a slash‑separated string. */
    private ElementSelector selector(String path) {
        return new ElementSelector(path);
    }

    /** Creates an {@link ElementPath} from a slash‑separated string. */
    private ElementPath path(String path) {
        return new ElementPath(path);
    }

    /** Creates an {@link ElementSelector} from an explicit list of parts. */
    private ElementSelector selectorFromList(String... parts) {
        List<String> list = Arrays.asList(parts);
        return new ElementSelector(list);
    }

    /* ---------------------------------------------------------------------- */
    /*  2. Basic functionality tests                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void basicFullPathMatch_trueWhenIdentical() {
        ElementSelector sel = selector("a/b/c");
        ElementPath p   = path("a/b/c");
        assertTrue(sel.fullPathMatch(p));
    }

    @Test
    public void basicFullPathMatch_falseWhenDifferentSize() {
        ElementSelector sel = selector("a/b");
        ElementPath p   = path("a/b/c");
        assertFalse(sel.fullPathMatch(p));
    }

    @Test
    public void basicFullPathMatch_isCaseInsensitive() {
        ElementSelector sel = selector("A/B/C");
        ElementPath p   = path("a/b/c");
        assertTrue(sel.fullPathMatch(p));
    }

    @Test
    public void basicGetTailMatchLength_fullTailMatch() {
        ElementSelector sel = selector("x/y/z");
        ElementPath p   = path("a/b/x/y/z");
        assertEquals(3, sel.getTailMatchLength(p));
    }

    @Test
    public void basicGetTailMatchLength_partialTailMatch() {
        ElementSelector sel = selector("y/z");
        ElementPath p   = path("a/b/x/y/z");
        assertEquals(2, sel.getTailMatchLength(p));
    }

    @Test
    public void basicGetTailMatchLength_noMatch() {
        ElementSelector sel = selector("u/v");
        ElementPath p   = path("a/b/x/y/z");
        assertEquals(0, sel.getTailMatchLength(p));
    }

    @Test
    public void basicIsContainedIn_trueWhenSubstring() {
        ElementSelector sel = selector("b/c");
        ElementPath p   = path("a/b/c/d");
        assertTrue(sel.isContainedIn(p));
    }

    @Test
    public void basicIsContainedIn_falseWhenNotContained() {
        ElementSelector sel = selector("x/y");
        ElementPath p   = path("a/b/c");
        assertFalse(sel.isContainedIn(p));
    }

    @Test
    public void basicGetPrefixMatchLength_fullPrefixMatch() {
        ElementSelector sel = selector("a/b");
        ElementPath p   = path("a/b/c/d");
        assertEquals(2, sel.getPrefixMatchLength(p));
    }

    @Test
    public void basicGetPrefixMatchLength_partialPrefixMatch() {
        ElementSelector sel = selector("a/b/c");
        ElementPath p   = path("a/b/x");
        assertEquals(2, sel.getPrefixMatchLength(p));
    }

    @Test
    public void basicEquals_trueWhenSameContentDifferentCase() {
        ElementSelector sel1 = selector("A/B/C");
        ElementSelector sel2 = selector("a/b/c");
        assertTrue(sel1.equals(sel2));
        assertTrue(sel2.equals(sel1));
    }

    @Test
    public void basicHashCode_isCaseInsensitive() {
        ElementSelector sel1 = selector("A/B/C");
        ElementSelector sel2 = selector("a/b/c");
        assertEquals(sel1.hashCode(), sel2.hashCode());
    }

    /* ---------------------------------------------------------------------- */
    /*  3. Edge‑case & exception scenarios                                    */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void fullPathMatch_nullArgument_throwsNPE() {
        ElementSelector sel = selector("a/b");
        sel.fullPathMatch(null);
    }

    @Test
    public void getTailMatchLength_nullArgument_returnsZero() {
        ElementSelector sel = selector("a/b");
        assertEquals(0, sel.getTailMatchLength(null));
    }

    @Test
    public void getTailMatchLength_emptySelector_returnsZero() {
        ElementSelector emptySel = selector("");
        ElementPath p = path("a/b");
        assertEquals(0, emptySel.getTailMatchLength(p));
    }

    @Test
    public void getTailMatchLength_emptyOther_returnsZero() {
        ElementSelector sel = selector("a/b");
        ElementPath emptyPath = path("");
        assertEquals(0, sel.getTailMatchLength(emptyPath));
    }

    @Test
    public void getPrefixMatchLength_nullArgument_returnsZero() {
        ElementSelector sel = selector("a/b");
        assertEquals(0, sel.getPrefixMatchLength(null));
    }

    @Test
    public void getPrefixMatchLength_emptySelector_returnsZero() {
        ElementSelector emptySel = selector("");
        ElementPath p = path("a/b");
        assertEquals(0, emptySel.getPrefixMatchLength(p));
    }

    @Test
    public void getPrefixMatchLength_emptyOther_returnsZero() {
        ElementSelector sel = selector("a/b");
        ElementPath emptyPath = path("");
        assertEquals(0, sel.getPrefixMatchLength(emptyPath));
    }

    @Test
    public void isContainedIn_nullArgument_returnsFalse() {
        ElementSelector sel = selector("a/b");
        assertFalse(sel.isContainedIn(null));
    }

    @Test
    public void equals_nullArgument_returnsFalse() {
        ElementSelector sel = selector("a/b");
        assertFalse(sel.equals(null));
    }

    @Test
    public void equals_differentClass_returnsFalse() {
        ElementSelector sel = selector("a/b");
        ElementPath other = path("a/b");
        assertFalse(sel.equals(other));
    }

    @Test
    public void equals_differentSize_returnsFalse() {
        ElementSelector sel1 = selector("a/b");
        ElementSelector sel2 = selector("a/b/c");
        assertFalse(sel1.equals(sel2));
    }

    @Test
    public void constructors_workWithVariousInputs() {
        // No‑arg constructor
        ElementSelector empty = new ElementSelector();
        assertEquals(0, empty.size());

        // List constructor
        ElementSelector fromList = new ElementSelector(Arrays.asList("x", "y"));
        assertEquals(2, fromList.size());
        assertEquals("x", fromList.get(0));
        assertEquals("y", fromList.get(1));

        // String constructor – leading/trailing slashes are ignored
        ElementSelector fromString = new ElementSelector("/a/b/");
        assertEquals(2, fromString.size());
        assertEquals("a", fromString.get(0));
        assertEquals("b", fromString.get(1));
    }

    @Test
    public void equalityCheck_isCaseInsensitiveAndHandlesWildcardLiteral() {
        // The class does not treat '*' as a special wildcard; it is just a string.
        ElementSelector selStar = selector("*");
        ElementPath pStar   = path("*");
        assertTrue(selStar.fullPathMatch(pStar));

        // Different case but same literal
        ElementSelector selUpper = selector("STAR");
        ElementPath pLower   = path("star");
        assertTrue(selUpper.fullPathMatch(pLower));
    }

    /* ---------------------------------------------------------------------- */
    /*  4. Combined comprehensive tests (optional sanity check)              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void combinedScenario_allMatchLengths() {
        ElementSelector sel = selector("a/b/c");
        ElementPath p   = path("x/a/b/c/d");

        assertEquals(3, sel.getTailMatchLength(p));      // tail "a/b/c"
        assertEquals(0, sel.getPrefixMatchLength(p));   // prefix differs at first element
        assertFalse(sel.fullPathMatch(p));              // size differs
        assertFalse(sel.isContainedIn(p));              // "a/b/c" is not a substring of the stable string of p
    }
}
