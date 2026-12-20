package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ElementPathTest {

    /* --------------------------------------------------------------------- */
    /* 1. Constructors and basic size checks                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyPath() {
        ElementPath ep = new ElementPath();
        assertEquals("Newly created ElementPath should be empty", 0, ep.size());
        assertNull("peekLast on empty path should return null", ep.peekLast());
    }

    @Test
    public void testListConstructorCopiesElements() {
        List<String> src = new ArrayList<>();
        src.add("a");
        src.add("b");
        src.add("c");

        ElementPath ep = new ElementPath(src);
        assertEquals(3, ep.size());
        assertEquals("a", ep.get(0));
        assertEquals("b", ep.get(1));
        assertEquals("c", ep.get(2));

        // ensure defensive copy – modifying src does not affect ep
        src.add("d");
        assertEquals(3, ep.size());
    }

    @Test(expected = NullPointerException.class)
    public void testListConstructorNullThrowsNPE() {
        new ElementPath((List<String>) null);
    }

    @Test
    public void testStringConstructorNullReturnsEmptyPath() {
        ElementPath ep = new ElementPath((String) null);
        assertEquals(0, ep.size());
    }

    @Test
    public void testStringConstructorEmptyStringReturnsEmptyPath() {
        ElementPath ep = new ElementPath("");
        assertEquals(0, ep.size());
    }

    @Test
    public void testStringConstructorLeadingAndTrailingSlashes() {
        ElementPath ep = new ElementPath("/x/y/");
        assertEquals(2, ep.size());
        assertEquals("x", ep.get(0));
        assertEquals("y", ep.get(1));
    }

    @Test
    public void testStringConstructorMultipleConsecutiveSlashes() {
        ElementPath ep = new ElementPath("///a///b//c///");
        assertEquals(3, ep.size());
        assertEquals("a", ep.get(0));
        assertEquals("b", ep.get(1));
        assertEquals("c", ep.get(2));
    }

    /* --------------------------------------------------------------------- */
    /* 2. Push / Get / Peek / Pop                                            */
    /* --------------------------------------------------------------------- */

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
    public void testPopReducesSizeAndDoesNotThrowOnEmpty() {
        ElementPath ep = new ElementPath();
        // pop on empty – should be a no‑op
        ep.pop();
        assertEquals(0, ep.size());

        ep.push("one");
        ep.push("two");
        assertEquals(2, ep.size());

        ep.pop();
        assertEquals(1, ep.size());
        assertEquals("one", ep.peekLast());

        ep.pop();
        assertEquals(0, ep.size());
        assertNull(ep.peekLast());

        // second pop on empty – still safe
        ep.pop();
        assertEquals(0, ep.size());
    }

    @Test
    public void testPeekLastBehaviour() {
        ElementPath ep = new ElementPath();
        assertNull(ep.peekLast());

        ep.push("alpha");
        assertEquals("alpha", ep.peekLast());

        ep.push(null);
        // peekLast returns the actual stored element even if it is null
        assertNull(ep.peekLast());

        // after popping the null element, peekLast returns previous non‑null
        ep.pop();
        assertEquals("alpha", ep.peekLast());
    }

    /* --------------------------------------------------------------------- */
    /* 3. Duplicate – should produce a deep copy                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesIndependentCopy() {
        ElementPath original = new ElementPath();
        original.push("root");
        original.push("child");

        ElementPath copy = original.duplicate();
        assertEquals(original, copy);
        assertNotSame(original, copy);

        // mutate original – copy must stay unchanged
        original.pop();
        assertEquals(2, copy.size());
        assertEquals(1, original.size());
        assertEquals("child", copy.peekLast());
        assertEquals("root", original.peekLast());
    }

    /* --------------------------------------------------------------------- */
    /* 4. Equality – various scenarios                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsReflexiveAndSymmetric() {
        ElementPath p1 = new ElementPath("a/b");
        ElementPath p2 = new ElementPath("a/b");

        assertTrue(p1.equals(p1)); // reflexive
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1)); // symmetric
    }

    @Test
    public void testEqualsCaseInsensitive() {
        ElementPath upper = new ElementPath("A/B/C");
        ElementPath lower = new ElementPath("a/b/c");
        assertTrue(upper.equals(lower));
    }

    @Test
    public void testEqualsDifferentSize() {
        ElementPath shortPath = new ElementPath("a/b");
        ElementPath longPath  = new ElementPath("a/b/c");
        assertFalse(shortPath.equals(longPath));
    }

    @Test
    public void testEqualsWithNullAndOtherObject() {
        ElementPath ep = new ElementPath("x");
        assertFalse(ep.equals(null));
        assertFalse(ep.equals("not an ElementPath"));
    }

    @Test
    public void testEqualsDifferentElementsSameSize() {
        ElementPath p1 = new ElementPath("a/b");
        ElementPath p2 = new ElementPath("a/c");
        assertFalse(p1.equals(p2));
    }

    /* --------------------------------------------------------------------- */
    /* 5. toString / toStableString representation                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToStringProducesBracketedRepresentation() {
        ElementPath ep = new ElementPath();
        assertEquals("", ep.toString());

        ep.push("node1");
        ep.push("node2");
        ep.push("node3");
        String expected = "[node1][node2][node3]";
        assertEquals(expected, ep.toString());
    }

    /* --------------------------------------------------------------------- */
    /* 6. getCopyOfPartList returns a defensive copy                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetCopyOfPartListIsDefensive() {
        ElementPath ep = new ElementPath("a/b");
        List<String> copy = ep.getCopyOfPartList();

        // modify the returned list – should not affect the original ElementPath
        copy.add("c");
        assertEquals(2, ep.size());
        assertEquals(3, copy.size());
    }
}
