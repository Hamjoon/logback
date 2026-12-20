package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ElementPath}.
 *
 * The test cases cover:
 * <ul>
 *   <li>All public constructors and methods (basic behaviour)</li>
 *   <li>Edge‑case handling (null arguments, empty inputs, case‑insensitivity, etc.)</li>
 *   <li>Exception scenarios (IndexOutOfBounds, wrong type in {@code equals})</li>
 *   <li>Independence of duplicated instances and defensive copies</li>
 * </ul>
 */
public class ElementPathTest {

    /* ---------------------------------------------------------------------- */
    /*  Constructors                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyPath() {
        ElementPath p = new ElementPath();
        assertEquals("Default constructor should create an empty path", 0, p.size());
        assertEquals("String representation of empty path should be empty", "", p.toString());
    }

    @Test
    public void testListConstructorCopiesElements() {
        List<String> src = new ArrayList<>();
        src.add("a");
        src.add("b");
        ElementPath p = new ElementPath(src);
        assertEquals(2, p.size());
        assertEquals("a", p.get(0));
        assertEquals("b", p.get(1));

        // modify original list – should NOT affect the ElementPath instance
        src.add("c");
        assertEquals("ElementPath should be independent from source list", 2, p.size());
    }

    @Test(expected = NullPointerException.class)
    public void testListConstructorWithNullThrowsNPE() {
        new ElementPath((List<String>) null);
    }

    @Test
    public void testStringConstructorWithNullCreatesEmptyPath() {
        ElementPath p = new ElementPath((String) null);
        assertEquals(0, p.size());
    }

    @Test
    public void testStringConstructorWithVariousInputs() {
        // simple case
        ElementPath p1 = new ElementPath("a/b/c");
        assertEquals(3, p1.size());
        assertEquals("a", p1.get(0));
        assertEquals("b", p1.get(1));
        assertEquals("c", p1.get(2));

        // leading slash
        ElementPath p2 = new ElementPath("/x");
        assertEquals(1, p2.size());
        assertEquals("x", p2.get(0));

        // trailing slash
        ElementPath p3 = new ElementPath("y/");
        assertEquals(1, p3.size());
        assertEquals("y", p3.get(0));

        // multiple consecutive slashes
        ElementPath p4 = new ElementPath("a//b///c");
        assertEquals(3, p4.size());
        assertEquals("a", p4.get(0));
        assertEquals("b", p4.get(1));
        assertEquals("c", p4.get(2));

        // empty string
        ElementPath p5 = new ElementPath("");
        assertEquals(0, p5.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  duplicate()                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesIndependentCopy() {
        ElementPath original = new ElementPath("one/two");
        ElementPath copy = original.duplicate();

        // they are equal initially
        assertEquals(original, copy);
        assertNotSame(original, copy);

        // modify original – copy must stay unchanged
        original.pop(); // removes "two"
        assertEquals(1, original.size());
        assertEquals(2, copy.size());
        assertNotEquals(original, copy);
    }

    /* ---------------------------------------------------------------------- */
    /*  equals(Object)                                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsSameInstance() {
        ElementPath p = new ElementPath("a/b");
        assertTrue(p.equals(p));
    }

    @Test
    public void testEqualsNullReturnsFalse() {
        ElementPath p = new ElementPath("a");
        assertFalse(p.equals(null));
    }

    @Test
    public void testEqualsDifferentClassReturnsFalse() {
        ElementPath p = new ElementPath("a");
        assertFalse(p.equals("a"));
    }

    @Test
    public void testEqualsCaseInsensitive() {
        ElementPath p1 = new ElementPath("A/B");
        ElementPath p2 = new ElementPath("a/b");
        assertTrue(p1.equals(p2));
    }

    @Test
    public void testEqualsDifferentSize() {
        ElementPath p1 = new ElementPath("a/b");
        ElementPath p2 = new ElementPath("a");
        assertFalse(p1.equals(p2));
    }

    @Test
    public void testEqualsDifferentElements() {
        ElementPath p1 = new ElementPath("a/b");
        ElementPath p2 = new ElementPath("a/c");
        assertFalse(p1.equals(p2));
    }

    /* ---------------------------------------------------------------------- */
    /*  getCopyOfPartList()                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetCopyOfPartListIsDefensiveCopy() {
        ElementPath p = new ElementPath("x/y");
        List<String> copy = p.getCopyOfPartList();

        // content must match
        assertEquals(2, copy.size());
        assertEquals("x", copy.get(0));
        assertEquals("y", copy.get(1));

        // modifying the returned list must NOT affect the original ElementPath
        copy.add("z");
        assertEquals("Original ElementPath size should stay unchanged", 2, p.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  push(String) / peekLast() / get(int) / pop() / size()                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPushAndPeekLast() {
        ElementPath p = new ElementPath();
        p.push("first");
        assertEquals(1, p.size());
        assertEquals("first", p.peekLast());

        p.push("second");
        assertEquals(2, p.size());
        assertEquals("second", p.peekLast());
    }

    @Test
    public void testPushNullElement() {
        ElementPath p = new ElementPath();
        p.push(null);
        assertEquals(1, p.size());
        assertNull(p.peekLast());
        assertNull(p.get(0));
    }

    @Test
    public void testGetValidIndex() {
        ElementPath p = new ElementPath("alpha/beta");
        assertEquals("alpha", p.get(0));
        assertEquals("beta", p.get(1));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndexThrowsException() {
        ElementPath p = new ElementPath("only");
        p.get(1); // out of bounds
    }

    @Test
    public void testPopRemovesLastElement() {
        ElementPath p = new ElementPath("one/two/three");
        assertEquals(3, p.size());
        p.pop();
        assertEquals(2, p.size());
        assertEquals("two", p.peekLast());
    }

    @Test
    public void testPopOnEmptyDoesNothing() {
        ElementPath p = new ElementPath();
        p.pop(); // should not throw
        assertEquals(0, p.size());
    }

    @Test
    public void testPeekLastOnEmptyReturnsNull() {
        ElementPath p = new ElementPath();
        assertNull(p.peekLast());
    }

    @Test
    public void testSizeReflectsNumberOfParts() {
        ElementPath p = new ElementPath();
        assertEquals(0, p.size());
        p.push("a");
        assertEquals(1, p.size());
        p.push("b");
        assertEquals(2, p.size());
        p.pop();
        assertEquals(1, p.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  toString() (which delegates to protected toStableString())              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToStringEmptyPath() {
        ElementPath p = new ElementPath();
        assertEquals("", p.toString());
    }

    @Test
    public void testToStringNonEmptyPath() {
        ElementPath p = new ElementPath("x/y/z");
        // Expected format: [x][y][z]
        assertEquals("[x][y][z]", p.toString());
    }

    @Test
    public void testToStringWithSpecialCharacters() {
        ElementPath p = new ElementPath("a*b/c$d");
        assertEquals("[a*b][c$d]", p.toString());
    }
}
