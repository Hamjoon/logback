package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit 4 test suite for {@link ElementPath}.
 */
public class ElementPathTest {

    // -------------------------------------------------------------------------
    // Constructor tests
    // -------------------------------------------------------------------------

    @Test
    public void defaultConstructorCreatesEmptyPath() {
        ElementPath ep = new ElementPath();
        assertEquals("Default constructor should result in size 0", 0, ep.size());
        assertNull("peekLast on empty path should be null", ep.peekLast());
    }

    @Test
    public void listConstructorCopiesElementsInOrder() {
        List<String> parts = Arrays.asList("a", "b", "c");
        ElementPath ep = new ElementPath(parts);
        assertEquals(3, ep.size());
        assertEquals("a", ep.get(0));
        assertEquals("b", ep.get(1));
        assertEquals("c", ep.get(2));
        // Ensure internal list is a copy, not the original reference
        List<String> copy = ep.getCopyOfPartList();
        assertNotSame(parts, copy);
        assertEquals(parts, copy);
    }

    @Test
    public void stringConstructorHandlesNullGracefully() {
        ElementPath ep = new ElementPath((String) null);
        assertEquals(0, ep.size());
    }

    @Test
    public void stringConstructorIgnoresEmptyAndSlashOnlyStrings() {
        ElementPath ep = new ElementPath("");
        assertEquals(0, ep.size());

        ep = new ElementPath("/");
        assertEquals(0, ep.size());

        ep = new ElementPath("///");
        assertEquals(0, ep.size());
    }

    @Test
    public void stringConstructorParsesSimplePath() {
        ElementPath ep = new ElementPath("a/b/c");
        assertEquals(3, ep.size());
        assertEquals("a", ep.get(0));
        assertEquals("b", ep.get(1));
        assertEquals("c", ep.get(2));
    }

    @Test
    public void stringConstructorTreatsLeadingAndTrailingSlashesEquivalently() {
        ElementPath ep1 = new ElementPath("/x");
        ElementPath ep2 = new ElementPath("x");
        ElementPath ep3 = new ElementPath("x/");
        ElementPath ep4 = new ElementPath("/x/");

        assertEquals(1, ep1.size());
        assertEquals(1, ep2.size());
        assertEquals(1, ep3.size());
        assertEquals(1, ep4.size());

        assertEquals("x", ep1.get(0));
        assertEquals("x", ep2.get(0));
        assertEquals("x", ep3.get(0));
        assertEquals("x", ep4.get(0));

        assertTrue(ep1.equals(ep2));
        assertTrue(ep2.equals(ep3));
        assertTrue(ep3.equals(ep4));
    }

    @Test
    public void stringConstructorHandlesMultipleConsecutiveSlashes() {
        ElementPath ep = new ElementPath("a//b///c");
        assertEquals(3, ep.size());
        assertEquals("a", ep.get(0));
        assertEquals("b", ep.get(1));
        assertEquals("c", ep.get(2));
    }

    // -------------------------------------------------------------------------
    // Duplicate tests
    // -------------------------------------------------------------------------

    @Test
    public void duplicateCreatesEqualButIndependentCopy() {
        ElementPath original = new ElementPath("root/child");
        ElementPath copy = original.duplicate();

        // Equality check (case-insensitive)
        assertTrue(original.equals(copy));
        assertTrue(copy.equals(original));

        // Ensure they are not the same instance
        assertNotSame(original, copy);

        // Modifying original should not affect copy
        original.push("new");
        assertEquals(3, original.size());
        assertEquals(2, copy.size());
        assertFalse(original.equals(copy));

        // Modifying copy should not affect original
        copy.pop();
        assertEquals(2, copy.size());
        assertEquals("root", copy.get(0));
    }

    // -------------------------------------------------------------------------
    // Equality tests
    // -------------------------------------------------------------------------

    @Test
    public void equalsIsCaseInsensitive() {
        ElementPath ep1 = new ElementPath("A/B/C");
        ElementPath ep2 = new ElementPath("a/b/c");
        assertTrue(ep1.equals(ep2));
        assertTrue(ep2.equals(ep1));
    }

    @Test
    public void equalsReturnsFalseForDifferentLengths() {
        ElementPath ep1 = new ElementPath("a/b");
        ElementPath ep2 = new ElementPath("a/b/c");
        assertFalse(ep1.equals(ep2));
        assertFalse(ep2.equals(ep1));
    }

    @Test
    public void equalsHandlesNullAndDifferentTypesGracefully() {
        ElementPath ep = new ElementPath("x");
        assertFalse(ep.equals(null));
        assertFalse(ep.equals("x")); // different type
    }

    // -------------------------------------------------------------------------
    // List manipulation tests (push, pop, peekLast, get, size)
    // -------------------------------------------------------------------------

    @Test
    public void pushAddsElementToEndAndSizeIncrements() {
        ElementPath ep = new ElementPath();
        ep.push("first");
        assertEquals(1, ep.size());
        assertEquals("first", ep.peekLast());

        ep.push("second");
        assertEquals(2, ep.size());
        assertEquals("second", ep.peekLast());
    }

    @Test
    public void popRemovesLastElementWhenNotEmpty() {
        ElementPath ep = new ElementPath("one/two/three");
        assertEquals(3, ep.size());
        assertEquals("three", ep.peekLast());

        ep.pop();
        assertEquals(2, ep.size());
        assertEquals("two", ep.peekLast());

        ep.pop();
        assertEquals(1, ep.size());
        assertEquals("one", ep.peekLast());

        ep.pop();
        assertEquals(0, ep.size());
        assertNull(ep.peekLast());

        // Popping on empty should not throw
        ep.pop();
        assertEquals(0, ep.size());
    }

    @Test
    public void getRetrievesCorrectElementByIndex() {
        ElementPath ep = new ElementPath("alpha/beta/gamma");
        assertEquals("alpha", ep.get(0));
        assertEquals("beta", ep.get(1));
        assertEquals("gamma", ep.get(2));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void getThrowsExceptionForInvalidIndex() {
        ElementPath ep = new ElementPath("only");
        ep.get(1); // out of bounds
    }

    @Test
    public void peekLastReturnsNullWhenPathIsEmpty() {
        ElementPath ep = new ElementPath();
        assertNull(ep.peekLast());
    }

    // -------------------------------------------------------------------------
    // getCopyOfPartList tests
    // -------------------------------------------------------------------------

    @Test
    public void getCopyOfPartListReturnsIndependentList() {
        ElementPath ep = new ElementPath("x/y");
        List<String> copy = ep.getCopyOfPartList();

        // Verify contents
        assertEquals(Arrays.asList("x", "y"), copy);

        // Modifying the returned list should not affect the ElementPath
        copy.add("z");
        assertEquals(2, ep.size());
        assertEquals("y", ep.peekLast());
    }

    // -------------------------------------------------------------------------
    // toStableString / toString tests
    // -------------------------------------------------------------------------

    @Test
    public void toStableStringFormatsCorrectly() {
        ElementPath ep = new ElementPath("a/b/c");
        String expected = "[a][b][c]";
        assertEquals(expected, ep.toStableString());
    }

    @Test
    public void toStringDelegatesToToStableString() {
        ElementPath ep = new ElementPath("node");
        assertEquals(ep.toStableString(), ep.toString());
    }

    @Test
    public void toStableStringHandlesEmptyPath() {
        ElementPath ep = new ElementPath();
        assertEquals("", ep.toStableString());
    }

    // -------------------------------------------------------------------------
    // Additional behavioural tests
    // -------------------------------------------------------------------------

    @Test
    public void complexSequenceOfOperationsMaintainsConsistency() {
        ElementPath ep = new ElementPath();
        assertEquals(0, ep.size());

        ep.push("level1");
        ep.push("level2");
        assertEquals(2, ep.size());
        assertEquals("[level1][level2]", ep.toString());

        ep.pop();
        assertEquals(1, ep.size());
        assertEquals("level1", ep.peekLast());

        ep.push("level3");
        ep.push("level4");
        assertEquals("[level1][level3][level4]", ep.toString());

        // Duplicate and compare
        ElementPath dup = ep.duplicate();
        assertTrue(ep.equals(dup));
        dup.pop();
        assertFalse(ep.equals(dup));
    }

    @Test
    public void equalsIsReflexiveSymmetricAndTransitive() {
        ElementPath a = new ElementPath("x/y");
        ElementPath b = new ElementPath("X/Y");
        ElementPath c = new ElementPath("x/Y");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitive
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }
}
