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
 * The tests are organised as follows:
 *
 * 1. **Public API extraction** – a comment block lists every public constructor /
 *    method together with its signature.
 *
 * 2. **Basic functionality tests** – one test per public method that verifies the
 *    normal (non‑edge) behaviour.
 *
 * 3. **Edge‑case & exception tests** – tests that exercise null arguments,
 *    empty selectors, case‑insensitivity and mismatching sizes.
 *
 * 4. **Equality & hash‑code contract** – tests that confirm {@code equals} and
 *    {@code hashCode} are consistent and case‑insensitive.
 *
 * No mocking framework is required; all objects are instantiated directly via the
 * public constructors defined in {@link ElementSelector} and its superclass
 * {@link ElementPath}.
 */
public class ElementSelectorTest {

    /* -------------------------------------------------------------
     * 1. PUBLIC API of ElementSelector (extracted from source)
     * -------------------------------------------------------------
     *
     * Constructors
     *  - ElementSelector()
     *  - ElementSelector(List<String> list)
     *  - ElementSelector(String p)
     *
     * Instance methods
     *  - boolean fullPathMatch(ElementPath path)
     *  - int getTailMatchLength(ElementPath p)
     *  - boolean isContainedIn(ElementPath p)
     *  - int getPrefixMatchLength(ElementPath p)
     *  - boolean equals(Object o)          // overrides Object
     *  - int hashCode()                    // overrides Object
     *
     * (Inherited public methods from ElementPath such as push/pop, size, etc.
     *  are not the focus of this test suite.)
     */

    /* -------------------------------------------------------------
     * Helper utilities
     * ------------------------------------------------------------- */
    private ElementSelector selector(String... parts) {
        // Build a selector from var‑args using the List‑constructor.
        List<String> list = Arrays.asList(parts);
        return new ElementSelector(list);
    }

    private ElementSelector selectorFromPathString(String path) {
        return new ElementSelector(path);
    }

    /* -------------------------------------------------------------
     * 2. BASIC FUNCTIONALITY TESTS
     * ------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptySelector() {
        ElementSelector es = new ElementSelector();
        assertEquals("Default constructor should yield size 0", 0, es.size());
    }

    @Test
    public void testListConstructorPopulatesParts() {
        ElementSelector es = new ElementSelector(Arrays.asList("a", "b", "c"));
        assertEquals(3, es.size());
        assertEquals("a", es.get(0));
        assertEquals("b", es.get(1));
        assertEquals("c", es.get(2));
    }

    @Test
    public void testStringConstructorParsesPathCorrectly() {
        // According to ElementPath contract, leading/trailing '/' are ignored.
        ElementSelector es = new ElementSelector("/x/y/z/");
        assertEquals(3, es.size());
        assertEquals("x", es.get(0));
        assertEquals("y", es.get(1));
        assertEquals("z", es.get(2));
    }

    @Test
    public void testFullPathMatchExactMatch() {
        ElementSelector a = selector("one", "Two", "THREE");
        ElementSelector b = selector("ONE", "two", "three"); // different case only
        assertTrue(a.fullPathMatch(b));
    }

    @Test
    public void testFullPathMatchDifferentSize() {
        ElementSelector a = selector("a", "b");
        ElementSelector b = selector("a", "b", "c");
        assertFalse(a.fullPathMatch(b));
    }

    @Test
    public void testFullPathMatchMismatchComponent() {
        ElementSelector a = selector("a", "b", "c");
        ElementSelector b = selector("a", "x", "c");
        assertFalse(a.fullPathMatch(b));
    }

    @Test
    public void testGetTailMatchLengthVariousScenarios() {
        ElementSelector pattern = selector("root", "mid", "leaf");
        ElementSelector same   = selector("root", "mid", "leaf");
        ElementSelector extra  = selector("root", "mid", "leaf", "extra");
        ElementSelector differentTail = selector("root", "mid", "other");

        assertEquals(3, pattern.getTailMatchLength(same));
        assertEquals(3, pattern.getTailMatchLength(extra)); // tail of pattern matches
        assertEquals(0, pattern.getTailMatchLength(differentTail));
        assertEquals(0, pattern.getTailMatchLength(new ElementSelector())); // empty
    }

    @Test
    public void testGetPrefixMatchLengthVariousScenarios() {
        ElementSelector pattern = selector("a", "b", "c", "d");
        ElementSelector same   = selector("a", "b", "c", "d");
        ElementSelector longer = selector("a", "b", "c", "d", "e");
        ElementSelector mismatch = selector("a", "x", "c");

        assertEquals(4, pattern.getPrefixMatchLength(same));
        assertEquals(4, pattern.getPrefixMatchLength(longer));
        assertEquals(1, pattern.getPrefixMatchLength(mismatch));
        assertEquals(0, pattern.getPrefixMatchLength(new ElementSelector())); // empty
    }

    @Test
    public void testIsContainedInPositiveAndNegative() {
        ElementSelector outer = selector("a", "b", "c", "d");
        ElementSelector inner = selector("b", "c");
        ElementSelector notContained = selector("x", "y");

        // The stable string of 'outer' contains the stable string of 'inner'
        assertTrue(inner.isContainedIn(outer));
        assertFalse(notContained.isContainedIn(outer));
    }

    @Test
    public void testEqualsAndHashCodeCaseInsensitivity() {
        ElementSelector upper = selector("ONE", "Two", "THREE");
        ElementSelector lower = selector("one", "two", "three");

        // equals must be true despite case differences
        assertTrue(upper.equals(lower));
        assertTrue(lower.equals(upper));

        // hashCode must be identical for case‑insensitive equal objects
        assertEquals(upper.hashCode(), lower.hashCode());
    }

    @Test
    public void testEqualsWithDifferentSizesAndContent() {
        ElementSelector a = selector("a", "b");
        ElementSelector b = selector("a", "b", "c");
        ElementSelector c = selector("a", "x");

        assertFalse(a.equals(b));
        assertFalse(a.equals(c));
        assertFalse(a.equals(null));
        assertFalse(a.equals("not an ElementSelector"));
    }

    /* -------------------------------------------------------------
     * 3. EDGE‑CASE & EXCEPTION TESTS
     * ------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testFullPathMatchThrowsOnNullArgument() {
        ElementSelector es = selector("x");
        es.fullPathMatch(null); // should NPE because size() is invoked on null
    }

    @Test
    public void testGetTailMatchLengthReturnsZeroWhenArgumentIsNull() {
        ElementSelector es = selector("a", "b");
        assertEquals(0, es.getTailMatchLength(null));
    }

    @Test
    public void testIsContainedInReturnsFalseWhenArgumentIsNull() {
        ElementSelector es = selector("a");
        assertFalse(es.isContainedIn(null));
    }

    @Test
    public void testGetPrefixMatchLengthReturnsZeroWhenArgumentIsNull() {
        ElementSelector es = selector("a", "b");
        assertEquals(0, es.getPrefixMatchLength(null));
    }

    @Test
    public void testEmptySelectorsMatchCorrectly() {
        ElementSelector empty1 = new ElementSelector();
        ElementSelector empty2 = selectorFromPathString("");
        assertEquals(0, empty1.size());
        assertEquals(0, empty2.size());

        // fullPathMatch on two empty selectors must be true
        assertTrue(empty1.fullPathMatch(empty2));

        // tail / prefix match length must be 0 (there are no components)
        assertEquals(0, empty1.getTailMatchLength(empty2));
        assertEquals(0, empty1.getPrefixMatchLength(empty2));

        // containment: empty string is trivially contained
        assertTrue(empty1.isContainedIn(empty2));
    }

    @Test
    public void testPathStringWithRedundantSlashesIsNormalized() {
        // ElementPath treats "/a//b/" as ["a", "b"]
        ElementSelector es = new ElementSelector("//a///b//");
        assertEquals(2, es.size());
        assertEquals("a", es.get(0));
        assertEquals("b", es.get(1));
    }

    @Test
    public void testEqualityCheckIsCaseInsensitiveEvenWithMixedCaseParts() {
        ElementSelector mixed = selector("AbC", "dEf");
        ElementSelector lower = selector("abc", "def");
        assertTrue(mixed.equals(lower));
        assertEquals(mixed.hashCode(), lower.hashCode());
    }

    /* -------------------------------------------------------------
     * 4. ADDITIONAL VERIFICATION OF TO_STRING/STABLE_STRING BEHAVIOUR
     * (Not strictly required but useful for debugging)
     * ------------------------------------------------------------- */
    @Test
    public void testToStableStringConsistency() {
        ElementSelector es = selector("x", "y", "z");
        String stable = es.toStableString();
        assertThat(stable, containsString("x"));
        assertThat(stable, containsString("y"));
        assertThat(stable, containsString("z"));
    }
}
