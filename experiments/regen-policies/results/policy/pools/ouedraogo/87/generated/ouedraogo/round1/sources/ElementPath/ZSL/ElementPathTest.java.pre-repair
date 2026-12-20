package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

/**
 * Comprehensive JUnit4 test suite for {@link ElementPath}.
 */
public class ElementPathTest {

    // -------------------------------------------------------------------------
    // Constructor tests
    // -------------------------------------------------------------------------

    @Test
    public void testDefaultConstructorCreatesEmptyPath() {
        ElementPath ep = new ElementPath();
        assertEquals("Default constructor should create empty path", 0, ep.size());
    }

    @Test
    public void testListConstructorCopiesElements() {
        List<String> src = Arrays.asList("a", "b", "c");
        ElementPath ep = new ElementPath(src);
        assertEquals(3, ep.size());
        assertEquals("a", ep.get(0));
        assertEquals("b", ep.get(1));
        assertEquals("c", ep.get(2));

        // Ensure internal list is a copy, not the original reference
        src.set(0, "changed");
        assertEquals("a", ep.get(0));
    }

    @Test
    public void testStringConstructorSimplePath() {
        ElementPath ep = new ElementPath("root/child/grand");
        assertEquals(3, ep.size());
        assertEquals("root", ep.get(0));
        assertEquals("child", ep.get(1));
        assertEquals("grand", ep.get(2));
    }

    @Test
    public void testStringConstructorHandlesLeadingAndTrailingSlashes() {
        ElementPath ep = new ElementPath("/root/child/");
        assertEquals(2, ep.size());
        assertEquals("root", ep.get(0));
        assertEquals("child", ep.get(1));
    }

    @Test
    public void testStringConstructorIgnoresEmptySegments() {
        ElementPath ep = new ElementPath("///a///b//");
        assertEquals(2, ep.size());
        assertEquals("a", ep.get(0));
        assertEquals("b", ep.get(1));
    }

    @Test
    public void testStringConstructorWithNullInput() {
        ElementPath ep = new ElementPath((String) null);
        assertEquals(0, ep.size());
    }

    @Test
    public void testStringConstructorWithEmptyString() {
        ElementPath ep = new ElementPath("");
        assertEquals(0, ep.size());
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

        // Mutate copy and ensure original is unchanged
        copy.push("three");
        assertEquals(2, original.size());
        assertEquals(3, copy.size());
        assertFalse(original.equals(copy));
    }

    // -------------------------------------------------------------------------
    // Equality tests
    // -------------------------------------------------------------------------

    @Test
    public void testEqualsReflexive() {
        ElementPath ep = new ElementPath("a/b");
        assertTrue(ep.equals(ep));
    }

    @Test
    public void testEqualsSymmetric() {
        ElementPath a = new ElementPath("x/Y");
        ElementPath b = new ElementPath("X/y");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsTransitive() {
        ElementPath a = new ElementPath("A/B");
        ElementPath b = new ElementPath("a/b");
        ElementPath c = new ElementPath("a/B");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsDifferentSizes() {
        ElementPath a = new ElementPath("a/b");
        ElementPath b = new ElementPath("a");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsCaseInsensitive() {
        ElementPath lower = new ElementPath("node");
        ElementPath upper = new ElementPath("NODE");
        assertTrue(lower.equals(upper));
    }

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        ElementPath ep = new ElementPath("test");
        assertFalse(ep.equals(null));
        assertFalse(ep.equals("test"));
    }

    // -------------------------------------------------------------------------
    // Basic list operations tests
    // -------------------------------------------------------------------------

    @Test
    public void testPushAndGet() {
        ElementPath ep = new ElementPath();
        ep.push("first");
        ep.push("second");
        assertEquals(2, ep.size());
        assertEquals("first", ep.get(0));
        assertEquals("second", ep.get(1));
    }

    @Test
    public void testPopRemovesLastElement() {
        ElementPath ep = new ElementPath("a/b/c");
        assertEquals(3, ep.size());
        ep.pop();
        assertEquals(2, ep.size());
        assertEquals("b", ep.peekLast());
        ep.pop();
        assertEquals(1, ep.size());
        assertEquals("a", ep.peekLast());
    }

    @Test
    public void testPopOnEmptyDoesNothing() {
        ElementPath ep = new ElementPath();
        ep.pop(); // should not throw
        assertEquals(0, ep.size());
    }

    @Test
    public void testPeekLastReturnsLastOrNull() {
        ElementPath ep = new ElementPath();
        assertNull(ep.peekLast());

        ep.push("only");
        assertEquals("only", ep.peekLast());

        ep.push("second");
        assertEquals("second", ep.peekLast());
    }

    // -------------------------------------------------------------------------
    // Copy of part list tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetCopyOfPartListIsIndependentCopy() {
        ElementPath ep = new ElementPath("x/y");
        List<String> copy = ep.getCopyOfPartList();

        // Verify contents
        assertEquals(2, copy.size());
        assertEquals("x", copy.get(0));
        assertEquals("y", copy.get(1));

        // Mutate the copy and ensure original is unaffected
        copy.add("z");
        assertEquals(2, ep.size());
        assertEquals(3, copy.size());
    }

    // -------------------------------------------------------------------------
    // toString / toStableString tests
    // -------------------------------------------------------------------------

    @Test
    public void testToStableStringFormatsCorrectly() {
        ElementPath ep = new ElementPath("a/b");
        String expected = "[a][b]";
        assertEquals(expected, ep.toString());
        // Direct call to protected method via reflection to ensure consistency
        try {
            java.lang.reflect.Method m = ElementPath.class.getDeclaredMethod("toStableString");
            m.setAccessible(true);
            String reflected = (String) m.invoke(ep);
            assertEquals(expected, reflected);
        } catch (Exception e) {
            fail("Reflection on toStableString failed: " + e);
        }
    }

    @Test
    public void testToStringOnEmptyPathReturnsEmptyString() {
        ElementPath ep = new ElementPath();
        assertEquals("", ep.toString());
    }

    // -------------------------------------------------------------------------
    // Size consistency tests
    // -------------------------------------------------------------------------

    @Test
    public void testSizeReflectsPushPopOperations() {
        ElementPath ep = new ElementPath();
        assertEquals(0, ep.size());

        ep.push("one");
        assertEquals(1, ep.size());

        ep.push("two");
        assertEquals(2, ep.size());

        ep.pop();
        assertEquals(1, ep.size());

        ep.pop();
        assertEquals(0, ep.size());
    }
}
