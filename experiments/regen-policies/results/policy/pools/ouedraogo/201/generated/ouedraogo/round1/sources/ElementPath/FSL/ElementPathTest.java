package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Comprehensive unit tests for {@link ElementPath}.
 */
public class ElementPathTest {

    // -------------------------------------------------------------------------
    // Constructor tests
    // -------------------------------------------------------------------------

    @Test
    public void testDefaultConstructorCreatesEmptyPath() {
        ElementPath p = new ElementPath();
        assertEquals(0, p.size());
        assertNull(p.peekLast());
    }

    @Test
    public void testListConstructorCopiesElements() {
        List<String> src = Arrays.asList("alpha", "beta", "gamma");
        ElementPath p = new ElementPath(src);
        assertEquals(3, p.size());
        assertEquals("alpha", p.get(0));
        assertEquals("beta", p.get(1));
        assertEquals("gamma", p.get(2));

        // Ensure the internal list is a copy, not the original list reference
        src.set(0, "changed");
        assertEquals("alpha", p.get(0));
    }

    @Test
    public void testStringConstructorHandlesNullAndEmpty() {
        ElementPath nullPath = new ElementPath((String) null);
        assertEquals(0, nullPath.size());

        ElementPath emptyPath = new ElementPath("");
        assertEquals(0, emptyPath.size());

        ElementPath slashOnly = new ElementPath("/");
        assertEquals(0, slashOnly.size());
    }

    @Test
    public void testStringConstructorSplitsCorrectly() {
        ElementPath p1 = new ElementPath("a/b/c");
        assertEquals(3, p1.size());
        assertEquals("a", p1.get(0));
        assertEquals("b", p1.get(1));
        assertEquals("c", p1.get(2));

        ElementPath p2 = new ElementPath("/a/b/");
        assertEquals(2, p2.size());
        assertEquals("a", p2.get(0));
        assertEquals("b", p2.get(1));

        ElementPath p3 = new ElementPath("///a//b///c");
        assertEquals(3, p3.size());
        assertEquals("a", p3.get(0));
        assertEquals("b", p3.get(1));
        assertEquals("c", p3.get(2));
    }

    // -------------------------------------------------------------------------
    // Equality tests
    // -------------------------------------------------------------------------

    @Test
    public void testEqualsSameObject() {
        ElementPath p = new ElementPath("x/y");
        assertTrue(p.equals(p));
    }

    @Test
    public void testEqualsDifferentObjectSameContentCaseInsensitive() {
        ElementPath p1 = new ElementPath("A/B/C");
        ElementPath p2 = new ElementPath("a/b/c");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));
    }

    @Test
    public void testEqualsDifferentSize() {
        ElementPath p1 = new ElementPath("a/b");
        ElementPath p2 = new ElementPath("a/b/c");
        assertFalse(p1.equals(p2));
    }

    @Test
    public void testEqualsDifferentContent() {
        ElementPath p1 = new ElementPath("a/b/c");
        ElementPath p2 = new ElementPath("a/b/d");
        assertFalse(p1.equals(p2));
    }

    @Test
    public void testEqualsWithNullAndOtherTypes() {
        ElementPath p = new ElementPath("x");
        assertFalse(p.equals(null));
        assertFalse(p.equals("some string"));
        assertFalse(p.equals(new Object()));
    }

    // -------------------------------------------------------------------------
    // Duplicate tests
    // -------------------------------------------------------------------------

    @Test
    public void testDuplicateCreatesEqualButIndependentInstance() {
        ElementPath original = new ElementPath("one/two");
        ElementPath copy = original.duplicate();

        // They should be equal in content
        assertEquals(original, copy);
        // But they must not be the same instance
        assertNotSame(original, copy);

        // Modifying the original must not affect the duplicate
        original.push("three");
        assertEquals(2, copy.size());
        assertEquals(3, original.size());
        assertFalse(original.equals(copy));
    }

    // -------------------------------------------------------------------------
    // Part list copy tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetCopyOfPartListIsIndependent() {
        ElementPath p = new ElementPath("alpha/beta");
        List<String> copy = p.getCopyOfPartList();

        // Verify content
        assertEquals(Arrays.asList("alpha", "beta"), copy);

        // Modify the returned list and ensure original is unchanged
        copy.add("gamma");
        assertEquals(2, p.size());
        assertEquals(3, copy.size());
    }

    // -------------------------------------------------------------------------
    // Stack‑like operations (push, pop, peekLast, size)
    // -------------------------------------------------------------------------

    @Test
    public void testPushAndSizeAndPeekLast() {
        ElementPath p = new ElementPath();
        assertEquals(0, p.size());
        assertNull(p.peekLast());

        p.push("first");
        assertEquals(1, p.size());
        assertEquals("first", p.peekLast());

        p.push("second");
        assertEquals(2, p.size());
        assertEquals("second", p.peekLast());
    }

    @Test
    public void testPopReducesSizeAndUpdatesPeekLast() {
        ElementPath p = new ElementPath();
        p.push("a");
        p.push("b");
        p.push("c");

        assertEquals(3, p.size());
        assertEquals("c", p.peekLast());

        p.pop();
        assertEquals(2, p.size());
        assertEquals("b", p.peekLast());

        p.pop();
        p.pop();
        assertEquals(0, p.size());
        assertNull(p.peekLast());

        // Popping an empty path should be a no‑op and not throw
        p.pop();
        assertEquals(0, p.size());
    }

    // -------------------------------------------------------------------------
    // toStableString / toString tests
    // -------------------------------------------------------------------------

    @Test
    public void testToStableStringFormatsCorrectly() {
        ElementPath p = new ElementPath();
        assertEquals("", p.toStableString());

        p.push("node");
        assertEquals("[node]", p.toStableString());

        p.push("child");
        assertEquals("[node][child]", p.toStableString());
    }

    @Test
    public void testToStringDelegatesToToStableString() {
        ElementPath p = new ElementPath("x/y");
        assertEquals(p.toStableString(), p.toString());
    }

    // -------------------------------------------------------------------------
    // Additional edge cases
    // -------------------------------------------------------------------------

    @Test
    public void testEqualityCheckIsCaseInsensitiveAndHandlesSpecialChars() {
        ElementPath p1 = new ElementPath("A-1/B_2");
        ElementPath p2 = new ElementPath("a-1/b_2");
        assertTrue(p1.equals(p2));
    }

    @Test
    public void testStringConstructorIgnoresEmptySegmentsBetweenSlashes() {
        ElementPath p = new ElementPath("a//b///c/");
        assertEquals(3, p.size());
        assertEquals("a", p.get(0));
        assertEquals("b", p.get(1));
        assertEquals("c", p.get(2));
    }
}
