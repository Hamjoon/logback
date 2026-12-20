package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ElementPathTest {

    /* -------------------------------------------------
     * Constructor tests
     * ------------------------------------------------- */

    @Test
    public void defaultConstructorCreatesEmptyPath() {
        ElementPath p = new ElementPath();
        assertEquals(0, p.size());
    }

    @Test
    public void listConstructorCopiesElements() {
        List<String> src = Arrays.asList("alpha", "beta", "gamma");
        ElementPath p = new ElementPath(src);
        assertEquals(src.size(), p.size());
        for (int i = 0; i < src.size(); i++) {
            assertEquals(src.get(i), p.get(i));
        }
    }

    @Test
    public void stringConstructorParsesSimplePath() {
        ElementPath p = new ElementPath("a/b/c");
        assertEquals(3, p.size());
        assertEquals("a", p.get(0));
        assertEquals("b", p.get(1));
        assertEquals("c", p.get(2));
    }

    @Test
    public void stringConstructorHandlesNull() {
        ElementPath p = new ElementPath((String) null);
        assertEquals(0, p.size());
    }

    @Test
    public void stringConstructorHandlesEmptyString() {
        ElementPath p = new ElementPath("");
        assertEquals(0, p.size());
    }

    @Test
    public void stringConstructorIgnoresLeadingAndTrailingSlashes() {
        ElementPath p = new ElementPath("/x/y/");
        assertEquals(2, p.size());
        assertEquals("x", p.get(0));
        assertEquals("y", p.get(1));
    }

    @Test
    public void stringConstructorCollapsesMultipleSlashes() {
        ElementPath p = new ElementPath("a//b///c");
        assertEquals(3, p.size());
        assertEquals("a", p.get(0));
        assertEquals("b", p.get(1));
        assertEquals("c", p.get(2));
    }

    /* -------------------------------------------------
     * push / get / pop / peekLast / size
     * ------------------------------------------------- */

    @Test
    public void pushAddsElementAndGetRetrievesIt() {
        ElementPath p = new ElementPath();
        p.push("first");
        assertEquals(1, p.size());
        assertEquals("first", p.get(0));
    }

    @Test
    public void pushAcceptsNullValue() {
        ElementPath p = new ElementPath();
        p.push(null);
        assertEquals(1, p.size());
        assertNull(p.get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void getWithNegativeIndexThrows() {
        ElementPath p = new ElementPath("a");
        p.get(-1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void getBeyondSizeThrows() {
        ElementPath p = new ElementPath("a");
        p.get(1); // size is 1, valid index is 0
    }

    @Test
    public void popRemovesLastElement() {
        ElementPath p = new ElementPath("one/two");
        assertEquals(2, p.size());
        p.pop();
        assertEquals(1, p.size());
        assertEquals("one", p.get(0));
    }

    @Test
    public void popOnEmptyPathIsNoOp() {
        ElementPath p = new ElementPath();
        p.pop(); // should not throw
        assertEquals(0, p.size());
    }

    @Test
    public void peekLastReturnsLastElementOrNullWhenEmpty() {
        ElementPath empty = new ElementPath();
        assertNull(empty.peekLast());

        ElementPath p = new ElementPath("alpha/beta");
        assertEquals("beta", p.peekLast());
        p.pop();
        assertEquals("alpha", p.peekLast());
    }

    @Test
    public void sizeReflectsNumberOfParts() {
        ElementPath p = new ElementPath();
        assertEquals(0, p.size());
        p.push("a");
        assertEquals(1, p.size());
        p.push("b");
        assertEquals(2, p.size());
        p.pop();
        assertEquals(1, p.size());
    }

    /* -------------------------------------------------
     * duplicate()
     * ------------------------------------------------- */

    @Test
    public void duplicateCreatesIndependentCopy() {
        ElementPath original = new ElementPath("x/y");
        ElementPath copy = original.duplicate();

        // They are equal initially
        assertEquals(original, copy);
        // Modify original – copy must stay unchanged
        original.pop();
        assertEquals(2, copy.size());
        assertEquals(1, original.size());
        assertNotEquals(original, copy);
    }

    /* -------------------------------------------------
     * getCopyOfPartList()
     * ------------------------------------------------- */

    @Test
    public void getCopyOfPartListIsDefensiveCopy() {
        ElementPath p = new ElementPath("a/b");
        List<String> copy = p.getCopyOfPartList();

        // The copy initially matches
        assertEquals(2, copy.size());
        assertEquals("a", copy.get(0));
        assertEquals("b", copy.get(1));

        // Mutating the returned list does NOT affect the original ElementPath
        copy.clear();
        assertEquals(2, p.size());
    }

    /* -------------------------------------------------
     * equals(Object) – normal and edge cases
     * ------------------------------------------------- */

    @Test
    public void equalsIsReflexive() {
        ElementPath p = new ElementPath("same/path");
        assertTrue(p.equals(p));
    }

    @Test
    public void equalsIsSymmetricAndCaseInsensitive() {
        ElementPath a = new ElementPath("A/B");
        ElementPath b = new ElementPath("a/b");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void equalsReturnsFalseForDifferentSizes() {
        ElementPath a = new ElementPath("a/b");
        ElementPath b = new ElementPath("a/b/c");
        assertFalse(a.equals(b));
    }

    @Test
    public void equalsReturnsFalseWhenComparedWithNull() {
        ElementPath p = new ElementPath("x");
        assertFalse(p.equals(null));
    }

    @Test
    public void equalsReturnsFalseWhenComparedWithDifferentClass() {
        ElementPath p = new ElementPath("x");
        assertFalse(p.equals("x"));
    }

    /* -------------------------------------------------
     * toString() (via toStableString)
     * ------------------------------------------------- */

    @Test
    public void toStringProducesStableRepresentation() {
        ElementPath p = new ElementPath("first/second");
        assertEquals("[first][second]", p.toString());
    }

    @Test
    public void toStringOnEmptyPathIsEmptyString() {
        ElementPath p = new ElementPath();
        assertEquals("", p.toString());
    }
}
