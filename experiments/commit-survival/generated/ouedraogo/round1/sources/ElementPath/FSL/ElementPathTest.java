package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ElementPathTest {

    /* -------------------- Constructor Tests -------------------- */

    @Test
    public void defaultConstructorCreatesEmptyPath() {
        ElementPath p = new ElementPath();
        assertEquals("Default constructor should create an empty path", 0, p.size());
        assertEquals("String representation of empty path should be empty", "", p.toString());
    }

    @Test
    public void listConstructorCopiesElements() {
        List<String> src = new ArrayList<>(Arrays.asList("first", "second"));
        ElementPath p = new ElementPath(src);
        assertEquals(2, p.size());
        assertEquals("first", p.get(0));
        assertEquals("second", p.get(1));

        // modify source list after construction – should NOT affect the ElementPath
        src.add("third");
        assertEquals("ElementPath should be independent of the source list", 2, p.size());
    }

    @Test
    public void stringConstructorHandlesNullAndEmpty() {
        ElementPath nullPath = new ElementPath(null);
        assertEquals(0, nullPath.size());

        ElementPath emptyPath = new ElementPath("");
        assertEquals(0, emptyPath.size());

        ElementPath slashOnly = new ElementPath("/");
        assertEquals(0, slashOnly.size());
    }

    @Test
    public void stringConstructorParsesVariousForms() {
        ElementPath simple = new ElementPath("x");
        assertEquals(1, simple.size());
        assertEquals("x", simple.get(0));

        ElementPath leadingSlash = new ElementPath("/x");
        assertEquals(1, leadingSlash.size());
        assertEquals("x", leadingSlash.get(0));

        ElementPath trailingSlash = new ElementPath("x/");
        assertEquals(1, trailingSlash.size());
        assertEquals("x", trailingSlash.get(0));

        ElementPath complex = new ElementPath("/a/b/c/");
        assertEquals(3, complex.size());
        assertEquals("a", complex.get(0));
        assertEquals("b", complex.get(1));
        assertEquals("c", complex.get(2));

        ElementPath withEmptySegments = new ElementPath("a//b");
        assertEquals(2, withEmptySegments.size());
        assertEquals("a", withEmptySegments.get(0));
        assertEquals("b", withEmptySegments.get(1));
    }

    /* -------------------- Duplicate Tests -------------------- */

    @Test
    public void duplicateCreatesEqualButIndependentPath() {
        ElementPath original = new ElementPath("a/b");
        ElementPath copy = original.duplicate();

        assertEquals("Duplicate should be equal to original", original, copy);
        assertNotSame("Duplicate should be a different instance", original, copy);

        // Mutate the duplicate and verify original stays unchanged
        copy.push("c");
        assertEquals("Original size should remain unchanged after modifying duplicate", 2, original.size());
        assertEquals("Duplicate size should reflect the push", 3, copy.size());
    }

    /* -------------------- Equality Tests -------------------- */

    @Test
    public void equalsIsCaseInsensitive() {
        ElementPath upper = new ElementPath("A/B/C");
        ElementPath lower = new ElementPath("a/b/c");
        assertTrue("Equality should ignore case", upper.equals(lower));
    }

    @Test
    public void equalsReturnsFalseForDifferentLengths() {
        ElementPath shortPath = new ElementPath("a/b");
        ElementPath longPath = new ElementPath("a/b/c");
        assertFalse("Paths of different lengths must not be equal", shortPath.equals(longPath));
    }

    @Test
    public void equalsHandlesNullAndDifferentTypesGracefully() {
        ElementPath p = new ElementPath("x");
        assertFalse("Equals should return false for null", p.equals(null));
        assertFalse("Equals should return false for unrelated type", p.equals("x"));
    }

    /* -------------------- Push / Pop / PeekLast Tests -------------------- */

    @Test
    public void pushAddsElementToEnd() {
        ElementPath p = new ElementPath();
        p.push("first");
        assertEquals(1, p.size());
        assertEquals("first", p.peekLast());

        p.push("second");
        assertEquals(2, p.size());
        assertEquals("second", p.peekLast());
    }

    @Test
    public void popRemovesLastElementAndHandlesEmptyGracefully() {
        ElementPath p = new ElementPath();
        p.push("one");
        p.push("two");
        assertEquals("two", p.peekLast());

        p.pop();
        assertEquals(1, p.size());
        assertEquals("one", p.peekLast());

        p.pop();
        assertEquals(0, p.size());
        assertNull("peekLast should return null after all elements are popped", p.peekLast());

        // popping an already empty path should not throw
        p.pop();
        assertEquals(0, p.size());
    }

    @Test
    public void peekLastReturnsNullWhenPathIsEmpty() {
        ElementPath p = new ElementPath();
        assertNull("peekLast on empty path must return null", p.peekLast());
    }

    @Test
    public void pushAllowsNullElements() {
        ElementPath p = new ElementPath();
        p.push(null);
        assertEquals(1, p.size());
        assertNull("peekLast should return the null element that was pushed", p.peekLast());
        // Ensure that get works with null
        assertNull(p.get(0));
    }

    /* -------------------- getCopyOfPartList Tests -------------------- */

    @Test
    public void getCopyOfPartListReturnsIndependentList() {
        ElementPath p = new ElementPath("alpha/beta");
        List<String> copy = p.getCopyOfPartList();

        assertEquals(2, copy.size());
        assertEquals("alpha", copy.get(0));
        assertEquals("beta", copy.get(1));

        // Modifying the returned list must not affect the original ElementPath
        copy.add("gamma");
        assertEquals("Original path size should stay unchanged", 2, p.size());
        assertEquals("Original last element should still be 'beta'", "beta", p.peekLast());
    }

    /* -------------------- toString / toStableString Tests -------------------- */

    @Test
    public void toStringProducesStableBracketedRepresentation() {
        ElementPath p = new ElementPath();
        p.push("node1");
        p.push("node2");
        p.push("node3");

        String expected = "[node1][node2][node3]";
        assertEquals("toString should match stable bracketed format", expected, p.toString());

        // Directly call the protected method (test class is in same package)
        assertEquals("Protected toStableString should produce same output", expected, p.toStableString());
    }

    @Test
    public void toStringHandlesEmptyPath() {
        ElementPath p = new ElementPath();
        assertEquals("Empty path should produce empty string", "", p.toString());
    }
}
