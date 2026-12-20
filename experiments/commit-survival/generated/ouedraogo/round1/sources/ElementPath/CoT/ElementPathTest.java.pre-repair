package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ElementPathTest {

    /* -----------------------------------------------------------
     *  Public constructors
     * ----------------------------------------------------------- */
    // ElementPath()
    // ElementPath(List<String> list)
    // ElementPath(String pathStr)

    /* -----------------------------------------------------------
     *  Public methods
     * ----------------------------------------------------------- */
    // ElementPath duplicate()
    // boolean equals(Object o)
    // List<String> getCopyOfPartList()
    // void push(String s)
    // String get(int i)
    // void pop()
    // String peekLast()
    // int size()
    // String toString()

    /* -----------------------------------------------------------
     *  Basic functionality tests
     * ----------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyPath() {
        ElementPath p = new ElementPath();
        assertEquals(0, p.size());
        assertNull(p.peekLast());
        assertEquals("", p.toString());
    }

    @Test
    public void testConstructorWithListCopiesElements() {
        List<String> src = Arrays.asList("a", "b", "c");
        ElementPath p = new ElementPath(src);
        assertEquals(3, p.size());
        assertEquals("a", p.get(0));
        assertEquals("b", p.get(1));
        assertEquals("c", p.get(2));

        // ensure internal list is a copy (modifying src does not affect p)
        src.set(0, "z");
        assertEquals("a", p.get(0));
    }

    @Test
    public void testConstructorWithStringParsesCorrectly() {
        ElementPath p = new ElementPath("/x/y/z/");
        assertEquals(3, p.size());
        assertEquals("x", p.get(0));
        assertEquals("y", p.get(1));
        assertEquals("z", p.get(2));

        // equivalent strings
        ElementPath p2 = new ElementPath("x/y/z");
        assertEquals(p, p2);
    }

    @Test
    public void testConstructorWithStringMultipleSlashesAndEmptyParts() {
        ElementPath p = new ElementPath("///a//b///c//");
        assertEquals(3, p.size());
        assertEquals("a", p.get(0));
        assertEquals("b", p.get(1));
        assertEquals("c", p.get(2));
    }

    @Test
    public void testConstructorWithNullStringResultsEmpty() {
        ElementPath p = new ElementPath((String) null);
        assertEquals(0, p.size());
        assertEquals("", p.toString());
    }

    @Test
    public void testDuplicateCreatesIndependentCopy() {
        ElementPath original = new ElementPath("one/two");
        ElementPath copy = original.duplicate();

        assertEquals(original, copy);
        assertNotSame(original, copy);

        // modify original and ensure copy does not change
        original.push("three");
        assertEquals(2, copy.size());
        assertEquals(3, original.size());
        assertFalse(original.equals(copy));
    }

    @Test
    public void testEqualsVariousScenarios() {
        ElementPath p1 = new ElementPath("A/B");
        ElementPath p2 = new ElementPath("a/b"); // case-insensitive
        ElementPath p3 = new ElementPath("a/b/c");
        ElementPath p4 = new ElementPath("a/c");

        // same content, different case
        assertTrue(p1.equals(p2));
        // different size
        assertFalse(p1.equals(p3));
        // different element
        assertFalse(p1.equals(p4));
        // null
        assertFalse(p1.equals(null));
        // different class
        assertFalse(p1.equals("some string"));
        // reflexive
        assertTrue(p1.equals(p1));
    }

    @Test
    public void testPushGetAndSize() {
        ElementPath p = new ElementPath();
        p.push("first");
        p.push("second");
        assertEquals(2, p.size());
        assertEquals("first", p.get(0));
        assertEquals("second", p.get(1));
    }

    @Test
    public void testPopRemovesLastElement() {
        ElementPath p = new ElementPath("alpha/beta/gamma");
        assertEquals(3, p.size());
        p.pop();
        assertEquals(2, p.size());
        assertEquals("beta", p.peekLast());
        p.pop();
        assertEquals(1, p.size());
        assertEquals("alpha", p.peekLast());
    }

    @Test
    public void testPopOnEmptyDoesNothing() {
        ElementPath p = new ElementPath();
        // should not throw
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
    public void testToStringProducesStableRepresentation() {
        ElementPath p = new ElementPath("x/y");
        // Expected format: [x][y]
        assertEquals("[x][y]", p.toString());
    }

    @Test
    public void testGetCopyOfPartListIsIndependent() {
        ElementPath p = new ElementPath("a/b");
        List<String> copy = p.getCopyOfPartList();
        assertEquals(Arrays.asList("a", "b"), copy);
        // modify copy should not affect original
        copy.add("c");
        assertEquals(2, p.size());
    }

    /* -----------------------------------------------------------
     *  Edge‑case & exception tests
     * ----------------------------------------------------------- */

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetWithNegativeIndexThrowsException() {
        ElementPath p = new ElementPath("one/two");
        p.get(-1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetWithIndexEqualToSizeThrowsException() {
        ElementPath p = new ElementPath("one/two");
        p.get(p.size()); // out of range
    }

    @Test
    public void testPushNullAddsNullElement() {
        ElementPath p = new ElementPath();
        p.push(null);
        assertEquals(1, p.size());
        assertNull(p.get(0));
        // peekLast should also return null (the stored element)
        assertNull(p.peekLast());
    }

    @Test
    public void testEqualityCheckIsCaseInsensitive() {
        ElementPath p1 = new ElementPath("Node/Child");
        ElementPath p2 = new ElementPath("node/child");
        assertTrue(p1.equals(p2));
    }

    @Test
    public void testDuplicateWhenOriginalIsEmpty() {
        ElementPath empty = new ElementPath();
        ElementPath dup = empty.duplicate();
        assertEquals(0, dup.size());
        assertTrue(empty.equals(dup));
    }
}
