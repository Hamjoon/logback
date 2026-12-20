package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ElementPath}.
 */
public class ElementPathTest {

    /*--------------------------------------------------------------------
     *  Public constructors
     *--------------------------------------------------------------------*/

    @Test
    public void testDefaultConstructorCreatesEmptyPath() {
        ElementPath p = new ElementPath();
        assertEquals(0, p.size());
        assertNull(p.peekLast());
    }

    @Test
    public void testConstructorFromListCopiesElements() {
        List<String> src = Arrays.asList("a", "b", "c");
        ElementPath p = new ElementPath(src);
        assertEquals(3, p.size());
        assertEquals("a", p.get(0));
        assertEquals("b", p.get(1));
        assertEquals("c", p.get(2));

        // ensure it is a copy – modifying src does not affect p
        ((ArrayList<String>) src).add("d");
        assertEquals(3, p.size());
    }

    @Test
    public void testConstructorFromStringBasicParsing() {
        ElementPath p = new ElementPath("one/two/three");
        assertEquals(3, p.size());
        assertEquals("one", p.get(0));
        assertEquals("two", p.get(1));
        assertEquals("three", p.get(2));
    }

    @Test
    public void testConstructorFromStringHandlesLeadingAndTrailingSlashes() {
        ElementPath p = new ElementPath("/alpha/beta/gamma/");
        // leading and trailing empty parts are ignored
        assertEquals(3, p.size());
        assertEquals("alpha", p.get(0));
        assertEquals("beta", p.get(1));
        assertEquals("gamma", p.get(2));
    }

    @Test
    public void testConstructorFromStringIgnoresMultipleConsecutiveSlashes() {
        ElementPath p = new ElementPath("x//y///z");
        assertEquals(3, p.size());
        assertEquals("x", p.get(0));
        assertEquals("y", p.get(1));
        assertEquals("z", p.get(2));
    }

    @Test
    public void testConstructorFromStringNullInput() {
        ElementPath p = new ElementPath((String) null);
        // null should result in an empty path, not a NullPointerException
        assertEquals(0, p.size());
    }

    /*--------------------------------------------------------------------
     *  duplicate()
     *--------------------------------------------------------------------*/

    @Test
    public void testDuplicateCreatesIndependentCopy() {
        ElementPath original = new ElementPath("a/b");
        ElementPath copy = original.duplicate();

        assertNotSame(original, copy);
        assertEquals(original, copy);
        assertEquals(original.size(), copy.size());

        // modify copy and ensure original is untouched
        copy.push("c");
        assertEquals(2, original.size());
        assertEquals(3, copy.size());
        assertFalse(original.equals(copy));
    }

    /*--------------------------------------------------------------------
     *  equals(Object)
     *--------------------------------------------------------------------*/

    @Test
    public void testEqualsSameInstance() {
        ElementPath p = new ElementPath("x/y");
        assertTrue(p.equals(p));
    }

    @Test
    public void testEqualsDifferentInstanceSamePartsDifferentCase() {
        ElementPath p1 = new ElementPath("Node/Child");
        ElementPath p2 = new ElementPath("node/child");
        assertTrue(p1.equals(p2));
    }

    @Test
    public void testEqualsDifferentSize() {
        ElementPath p1 = new ElementPath("a/b");
        ElementPath p2 = new ElementPath("a/b/c");
        assertFalse(p1.equals(p2));
    }

    @Test
    public void testEqualsNullAndOtherClass() {
        ElementPath p = new ElementPath("test");
        assertFalse(p.equals(null));
        assertFalse(p.equals("some string"));
    }

    /*--------------------------------------------------------------------
     *  getCopyOfPartList()
     *--------------------------------------------------------------------*/

    @Test
    public void testGetCopyOfPartListIsIndependent() {
        ElementPath p = new ElementPath("one/two");
        List<String> copy = p.getCopyOfPartList();

        assertEquals(Arrays.asList("one", "two"), copy);
        // modify the returned list – it must not affect the internal state
        copy.add("three");
        assertEquals(2, p.size());
    }

    /*--------------------------------------------------------------------
     *  push(String)
     *--------------------------------------------------------------------*/

    @Test
    public void testPushAddsElementAtEnd() {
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
    }

    /*--------------------------------------------------------------------
     *  get(int)
     *--------------------------------------------------------------------*/

    @Test
    public void testGetValidIndex() {
        ElementPath p = new ElementPath("a/b/c");
        assertEquals("a", p.get(0));
        assertEquals("b", p.get(1));
        assertEquals("c", p.get(2));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndexThrowsException() {
        ElementPath p = new ElementPath("a");
        p.get(5); // should raise IndexOutOfBoundsException
    }

    /*--------------------------------------------------------------------
     *  pop()
     *--------------------------------------------------------------------*/

    @Test
    public void testPopRemovesLastElement() {
        ElementPath p = new ElementPath("x/y/z");
        assertEquals("z", p.peekLast());
        p.pop();
        assertEquals(2, p.size());
        assertEquals("y", p.peekLast());

        p.pop();
        assertEquals(1, p.size());
        assertEquals("x", p.peekLast());
    }

    @Test
    public void testPopOnEmptyDoesNothing() {
        ElementPath p = new ElementPath();
        p.pop(); // should not throw
        assertEquals(0, p.size());
        assertNull(p.peekLast());
    }

    /*--------------------------------------------------------------------
     *  peekLast()
     *--------------------------------------------------------------------*/

    @Test
    public void testPeekLastReturnsLastOrNull() {
        ElementPath p = new ElementPath();
        assertNull(p.peekLast());

        p.push("alpha");
        assertEquals("alpha", p.peekLast());

        p.push("beta");
        assertEquals("beta", p.peekLast());
    }

    /*--------------------------------------------------------------------
     *  size()
     *--------------------------------------------------------------------*/

    @Test
    public void testSizeReflectsNumberOfParts() {
        ElementPath p = new ElementPath();
        assertEquals(0, p.size());

        p.push("one");
        assertEquals(1, p.size());

        p.push("two");
        assertEquals(2, p.size());

        p.pop();
        assertEquals(1, p.size());
    }

    /*--------------------------------------------------------------------
     *  toString() / toStableString()
     *--------------------------------------------------------------------*/

    @Test
    public void testToStringProducesStableString() {
        ElementPath p = new ElementPath("first/second");
        String expected = "[first][second]";
        assertEquals(expected, p.toString());
    }

    @Test
    public void testToStringEmptyPath() {
        ElementPath p = new ElementPath();
        assertEquals("", p.toString());
    }
}
