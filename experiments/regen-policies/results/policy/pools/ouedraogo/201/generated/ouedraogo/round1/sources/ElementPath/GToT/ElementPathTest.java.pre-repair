package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Comprehensive JUnit 4 test suite for {@link ElementPath}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public constructors</li>
 *   <li>Basic functionality of each public method</li>
 *   <li>Edge‑case handling (null inputs, empty strings, unusual delimiters)</li>
 *   <li>Exception scenarios (invalid index access)</li>
 *   <li>Equality semantics (case‑insensitivity, null, different types)</li>
 * </ul>
 */
public class ElementPathTest {

    /* --------------------------------------------------------------------- */
    /*  Public constructors                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyPath() {
        ElementPath p = new ElementPath();
        assertEquals("Default constructor should yield size 0", 0, p.size());
        assertNull("peekLast() on empty path should return null", p.peekLast());
    }

    @Test
    public void testListConstructorCopiesElements() {
        List<String> src = Arrays.asList("a", "b", "c");
        ElementPath p = new ElementPath(src);
        assertEquals(3, p.size());
        assertEquals("a", p.get(0));
        assertEquals("b", p.get(1));
        assertEquals("c", p.get(2));

        // Ensure internal list is a copy, not the original reference
        src.set(0, "changed");
        assertEquals("original list modification must not affect ElementPath", "a", p.get(0));
    }

    @Test
    public void testStringConstructorSimplePath() {
        ElementPath p = new ElementPath("alpha/beta/gamma");
        assertEquals(3, p.size());
        assertEquals("alpha", p.get(0));
        assertEquals("beta", p.get(1));
        assertEquals("gamma", p.get(2));
    }

    @Test
    public void testStringConstructorHandlesLeadingAndTrailingSlashes() {
        ElementPath p = new ElementPath("/x/y/z/");
        assertEquals(3, p.size());
        assertEquals("x", p.get(0));
        assertEquals("y", p.get(1));
        assertEquals("z", p.get(2));
    }

    @Test
    public void testStringConstructorIgnoresEmptySegments() {
        ElementPath p = new ElementPath("///a///b//c///");
        assertEquals(3, p.size());
        assertEquals("a", p.get(0));
        assertEquals("b", p.get(1));
        assertEquals("c", p.get(2));
    }

    @Test
    public void testStringConstructorNullInput() {
        ElementPath p = new ElementPath((String) null);
        assertEquals("Null path string should result in empty ElementPath", 0, p.size());
    }

    /* --------------------------------------------------------------------- */
    /*  duplicate()                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ElementPath original = new ElementPath("one/two");
        ElementPath copy = original.duplicate();

        // Equality should hold
        assertEquals("Duplicate must be equal to original", original, copy);

        // They must be distinct objects
        assertNotSame("Duplicate must be a different instance", original, copy);

        // Modifying the copy must not affect the original
        copy.push("three");
        assertEquals("Original size must stay unchanged after modifying duplicate", 2, original.size());
        assertEquals("Duplicate size must reflect the push", 3, copy.size());
    }

    /* --------------------------------------------------------------------- */
    /*  equals(Object)                                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsReflexiveAndSymmetric() {
        ElementPath p1 = new ElementPath("a/b");
        ElementPath p2 = new ElementPath("a/b");
        assertTrue(p1.equals(p1)); // reflexive
        assertTrue(p1.equals(p2) && p2.equals(p1)); // symmetric
    }

    @Test
    public void testEqualsCaseInsensitive() {
        ElementPath lower = new ElementPath("alpha/Beta");
        ElementPath upper = new ElementPath("ALPHA/beta");
        assertTrue("Equality must ignore case", lower.equals(upper));
    }

    @Test
    public void testEqualsDifferentLengths() {
        ElementPath p1 = new ElementPath("a/b");
        ElementPath p2 = new ElementPath("a/b/c");
        assertFalse(p1.equals(p2));
    }

    @Test
    public void testEqualsWithNullAndDifferentType() {
        ElementPath p = new ElementPath("x");
        assertFalse("Equals should return false for null", p.equals(null));
        assertFalse("Equals should return false for non‑ElementPath object", p.equals("not an ElementPath"));
    }

    /* --------------------------------------------------------------------- */
    /*  push(String) / get(int) / pop() / peekLast() / size()                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPushAndGetWorks() {
        ElementPath p = new ElementPath();
        p.push("first");
        p.push("second");
        assertEquals(2, p.size());
        assertEquals("first", p.get(0));
        assertEquals("second", p.get(1));
    }

    @Test
    public void testPopRemovesLastElement() {
        ElementPath p = new ElementPath("a/b/c");
        assertEquals(3, p.size());
        p.pop();
        assertEquals(2, p.size());
        assertEquals("b", p.peekLast());
    }

    @Test
    public void testPopOnEmptyDoesNotThrow() {
        ElementPath p = new ElementPath();
        // Should be a no‑op and certainly not throw an exception
        p.pop();
        assertEquals(0, p.size());
    }

    @Test
    public void testPeekLastReturnsLastOrNull() {
        ElementPath p = new ElementPath();
        assertNull(p.peekLast());

        p.push("only");
        assertEquals("only", p.peekLast());

        p.push("second");
        assertEquals("second", p.peekLast());
    }

    @Test
    public void testSizeReflectsCurrentNumberOfParts() {
        ElementPath p = new ElementPath();
        assertEquals(0, p.size());
        p.push("x");
        assertEquals(1, p.size());
        p.push("y");
        assertEquals(2, p.size());
        p.pop();
        assertEquals(1, p.size());
    }

    /* --------------------------------------------------------------------- */
    /*  getCopyOfPartList()                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetCopyOfPartListIsIndependent() {
        ElementPath p = new ElementPath("one/two");
        List<String> copy = p.getCopyOfPartList();
        assertEquals(Arrays.asList("one", "two"), copy);

        // Mutating the returned list must not affect the original ElementPath
        copy.add("three");
        assertEquals(2, p.size());
        assertEquals(3, copy.size());
    }

    /* --------------------------------------------------------------------- */
    /*  toString() (via protected toStableString)                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToStringProducesStableBracketedFormat() {
        ElementPath p = new ElementPath("a/b");
        assertEquals("[a][b]", p.toString());

        p.push("C");
        assertEquals("[a][b][C]", p.toString());
    }

    /* --------------------------------------------------------------------- */
    /*  get(int) – exception scenario                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetInvalidIndexThrowsIndexOutOfBoundsException() {
        ElementPath p = new ElementPath("only");
        try {
            p.get(5);
            fail("Expected IndexOutOfBoundsException for out‑of‑range index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            p.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    /* --------------------------------------------------------------------- */
    /*  push(null) – behaviour check (ArrayList permits null)                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testPushNullIsAllowedAndHandledByEquals() {
        ElementPath p = new ElementPath();
        p.push(null);
        assertEquals(1, p.size());
        assertNull(p.get(0));

        // Equality must treat two paths with null in the same position as equal
        ElementPath q = new ElementPath();
        q.push(null);
        assertTrue(p.equals(q));

        // Equality with a non‑null element at same position must be false
        ElementPath r = new ElementPath();
        r.push("notNull");
        assertFalse(p.equals(r));
    }
}
