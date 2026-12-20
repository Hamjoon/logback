package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ElementPathTest {

    // -------------------------------------------------------------------------
    // Constructor tests
    // -------------------------------------------------------------------------

    @Test
    public void testDefaultConstructorCreatesEmptyPath() {
        ElementPath p = new ElementPath();
        assertEquals("Default constructor should create an empty path", 0, p.size());
    }

    @Test
    public void testListConstructorCopiesElements() {
        List<String> src = Arrays.asList("one", "two", "three");
        ElementPath p = new ElementPath(src);
        assertEquals(3, p.size());
        assertEquals("one", p.get(0));
        assertEquals("two", p.get(1));
        assertEquals("three", p.get(2));

        // Ensure a defensive copy was made
        src.set(0, "changed");
        assertEquals("one", p.get(0));
    }

    @Test
    public void testStringConstructorHandlesNull() {
        ElementPath p = new ElementPath((String) null);
        assertEquals(0, p.size());
    }

    @Test
    public void testStringConstructorHandlesEmptyString() {
        ElementPath p = new ElementPath("");
        assertEquals(0, p.size());
    }

    @Test
    public void testStringConstructorTrimsLeadingAndTrailingSlashes() {
        ElementPath p = new ElementPath("/x");
        assertEquals(1, p.size());
        assertEquals("x", p.get(0));

        ElementPath p2 = new ElementPath("x/");
        assertEquals(1, p2.size());
        assertEquals("x", p2.get(0));
    }

    @Test
    public void testStringConstructorSplitsMultipleSegments() {
        ElementPath p = new ElementPath("/a/b/c/");
        assertEquals(3, p.size());
        assertEquals("a", p.get(0));
        assertEquals("b", p.get(1));
        assertEquals("c", p.get(2));
    }

    @Test
    public void testStringConstructorIgnoresEmptySegments() {
        ElementPath p = new ElementPath("///a//b///c");
        assertEquals(3, p.size());
        assertEquals("a", p.get(0));
        assertEquals("b", p.get(1));
        assertEquals("c", p.get(2));
    }

    // -------------------------------------------------------------------------
    // Core behavior tests
    // -------------------------------------------------------------------------

    @Test
    public void testPushAndGet() {
        ElementPath p = new ElementPath();
        p.push("first");
        p.push("second");
        assertEquals(2, p.size());
        assertEquals("first", p.get(0));
        assertEquals("second", p.get(1));
    }

    @Test
    public void testPopRemovesLastElement() {
        ElementPath p = new ElementPath();
        p.push("one");
        p.push("two");
        p.pop();
        assertEquals(1, p.size());
        assertEquals("one", p.peekLast());
    }

    @Test
    public void testPopOnEmptyDoesNothing() {
        ElementPath p = new ElementPath();
        p.pop(); // should not throw
        assertEquals(0, p.size());
    }

    @Test
    public void testPeekLastReturnsNullWhenEmpty() {
        ElementPath p = new ElementPath();
        assertNull(p.peekLast());
    }

    @Test
    public void testPeekLastReturnsLastElement() {
        ElementPath p = new ElementPath();
        p.push("alpha");
        p.push("beta");
        assertEquals("beta", p.peekLast());
    }

    @Test
    public void testGetCopyOfPartListIsDefensive() {
        ElementPath p = new ElementPath();
        p.push("x");
        p.push("y");

        List<String> copy = p.getCopyOfPartList();
        assertEquals(Arrays.asList("x", "y"), copy);

        // Mutate the returned list
        copy.add("z");
        // Original should stay unchanged
        assertEquals(2, p.size());
        assertFalse(p.getCopyOfPartList().contains("z"));
    }

    // -------------------------------------------------------------------------
    // Equality tests
    // -------------------------------------------------------------------------

    @Test
    public void testEqualsSameInstance() {
        ElementPath p = new ElementPath("a/b");
        assertTrue(p.equals(p));
    }

    @Test
    public void testEqualsDifferentInstancesSameContent() {
        ElementPath p1 = new ElementPath("a/b");
        ElementPath p2 = new ElementPath("a/b");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));
    }

    @Test
    public void testEqualsIsCaseInsensitive() {
        ElementPath p1 = new ElementPath("A/B/C");
        ElementPath p2 = new ElementPath("a/b/c");
        assertTrue(p1.equals(p2));
    }

    @Test
    public void testEqualsDifferentLengths() {
        ElementPath p1 = new ElementPath("a/b");
        ElementPath p2 = new ElementPath("a/b/c");
        assertFalse(p1.equals(p2));
    }

    @Test
    public void testEqualsDifferentContent() {
        ElementPath p1 = new ElementPath("a/b");
        ElementPath p2 = new ElementPath("a/c");
        assertFalse(p1.equals(p2));
    }

    @Test
    public void testEqualsAgainstNullOrOtherClass() {
        ElementPath p = new ElementPath("x");
        assertFalse(p.equals(null));
        assertFalse(p.equals("some string"));
    }

    // -------------------------------------------------------------------------
    // Duplicate tests
    // -------------------------------------------------------------------------

    @Test
    public void testDuplicateCreatesEqualButIndependentInstance() {
        ElementPath original = new ElementPath("one/two");
        ElementPath copy = original.duplicate();

        // Equality check
        assertEquals(original, copy);
        assertNotSame(original, copy);

        // Mutate copy and ensure original does not change
        copy.pop(); // removes "two"
        assertEquals(2, original.size());
        assertEquals(1, copy.size());
        assertEquals("two", original.peekLast());
        assertEquals("one", copy.peekLast());
    }

    // -------------------------------------------------------------------------
    // toString / toStableString tests
    // -------------------------------------------------------------------------

    @Test
    public void testToStableStringFormatsCorrectly() {
        ElementPath p = new ElementPath();
        p.push("alpha");
        p.push("beta");
        p.push("gamma");
        String expected = "[alpha][beta][gamma]";
        assertEquals(expected, p.toString());
    }

    @Test
    public void testToStringEmptyPath() {
        ElementPath p = new ElementPath();
        assertEquals("", p.toString());
    }

    // -------------------------------------------------------------------------
    // Additional edge cases
    // -------------------------------------------------------------------------

    @Test
    public void testComplexPathConstructionAndManipulation() {
        ElementPath p = new ElementPath("/root/level1/level2/");
        assertEquals(3, p.size());
        assertEquals("root", p.get(0));
        assertEquals("level1", p.get(1));
        assertEquals("level2", p.get(2));

        // Push a new element and verify
        p.push("leaf");
        assertEquals(4, p.size());
        assertEquals("leaf", p.peekLast());

        // Pop twice and verify state
        p.pop();
        p.pop();
        assertEquals(2, p.size());
        assertEquals("level1", p.peekLast());
    }
}
