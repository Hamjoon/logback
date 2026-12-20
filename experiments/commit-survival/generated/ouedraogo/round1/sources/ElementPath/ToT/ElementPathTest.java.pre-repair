package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Comprehensive JUnit 4 test suite for {@link ElementPath}.
 *
 * The tests cover:
 * <ul>
 *   <li>All constructors (default, List‑based, String‑based) including edge cases.</li>
 *   <li>Behaviour of {@code duplicate()}, {@code equals(Object)} and case‑insensitivity.</li>
 *   <li>Mutating operations {@code push}, {@code pop}, {@code peekLast} and size handling.</li>
 *   <li>Correctness of {@code getCopyOfPartList()}, {@code get(int)} and stable string representations.</li>
 * </ul>
 *
 * No external mocking frameworks are used – the class is exercised with real instances only,
 * as required by the prompt.
 */
public class ElementPathTest {

    // -------------------------------------------------------------------------
    // Constructor tests
    // -------------------------------------------------------------------------

    @Test
    public void defaultConstructorCreatesEmptyPath() {
        ElementPath path = new ElementPath();
        assertEquals(0, path.size());
        assertEquals("", path.toString());
    }

    @Test
    public void listConstructorCopiesElementsInOrder() {
        List<String> src = Arrays.asList("a", "b", "c");
        ElementPath path = new ElementPath(src);
        assertEquals(3, path.size());
        assertEquals("[a][b][c]", path.toString());
        // Ensure internal list is a copy, not the original reference
        src.set(0, "changed");
        assertEquals("a", path.get(0));
    }

    @Test
    public void stringConstructorHandlesNullGracefully() {
        ElementPath path = new ElementPath((String) null);
        assertEquals(0, path.size());
    }

    @Test
    public void stringConstructorIgnoresEmptySegmentsAndLeadingSlash() {
        ElementPath path = new ElementPath("/x");
        assertEquals(1, path.size());
        assertEquals("x", path.get(0));
        assertEquals("[x]", path.toString());
    }

    @Test
    public void stringConstructorTreatsTrailingSlashSameAsNoSlash() {
        ElementPath path = new ElementPath("x/");
        assertEquals(1, path.size());
        assertEquals("x", path.get(0));
    }

    @Test
    public void stringConstructorHandlesMultipleSegmentsAndRedundantSlashes() {
        ElementPath path = new ElementPath("/a//b/c/");
        assertEquals(3, path.size());
        assertEquals("[a][b][c]", path.toString());
    }

    @Test
    public void stringConstructorPreservesCaseForStorage() {
        ElementPath path = new ElementPath("AbC/DeF");
        assertEquals("AbC", path.get(0));
        assertEquals("DeF", path.get(1));
    }

    // -------------------------------------------------------------------------
    // Duplicate tests
    // -------------------------------------------------------------------------

    @Test
    public void duplicateCreatesIndependentCopy() {
        ElementPath original = new ElementPath("x/y");
        ElementPath copy = original.duplicate();

        // Verify structural equality
        assertEquals(original, copy);
        assertNotSame(original, copy);

        // Mutate copy and ensure original is unaffected
        copy.push("z");
        assertEquals(2, original.size());
        assertEquals(3, copy.size());
        assertFalse(original.equals(copy));
    }

    // -------------------------------------------------------------------------
    // Equality tests
    // -------------------------------------------------------------------------

    @Test
    public void equalsIsCaseInsensitive() {
        ElementPath p1 = new ElementPath("a/B/c");
        ElementPath p2 = new ElementPath("A/b/C");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));
    }

    @Test
    public void equalsReturnsFalseForDifferentLengths() {
        ElementPath shortPath = new ElementPath("a/b");
        ElementPath longPath = new ElementPath("a/b/c");
        assertFalse(shortPath.equals(longPath));
    }

    @Test
    public void equalsHandlesNullAndDifferentTypesGracefully() {
        ElementPath path = new ElementPath("x");
        assertFalse(path.equals(null));
        assertFalse(path.equals("x"));
    }

    @Test
    public void equalsIsReflexiveAndSymmetric() {
        ElementPath p = new ElementPath("one/two");
        assertTrue(p.equals(p)); // reflexive
        ElementPath q = new ElementPath("one/two");
        assertTrue(p.equals(q));
        assertTrue(q.equals(p)); // symmetric
    }

    // -------------------------------------------------------------------------
    // Mutating operations tests
    // -------------------------------------------------------------------------

    @Test
    public void pushAddsElementToEnd() {
        ElementPath path = new ElementPath();
        path.push("first");
        assertEquals(1, path.size());
        assertEquals("first", path.peekLast());
        path.push("second");
        assertEquals(2, path.size());
        assertEquals("second", path.peekLast());
    }

    @Test
    public void popRemovesLastElementWhenNotEmpty() {
        ElementPath path = new ElementPath("a/b/c");
        assertEquals("c", path.peekLast());
        path.pop();
        assertEquals(2, path.size());
        assertEquals("b", path.peekLast());
        path.pop();
        path.pop();
        assertEquals(0, path.size());
        assertNull(path.peekLast());
    }

    @Test
    public void popDoesNothingWhenPathIsEmpty() {
        ElementPath path = new ElementPath();
        // should not throw
        path.pop();
        assertEquals(0, path.size());
    }

    @Test
    public void peekLastReturnsNullOnEmptyPath() {
        ElementPath path = new ElementPath();
        assertNull(path.peekLast());
    }

    // -------------------------------------------------------------------------
    // Accessor tests
    // -------------------------------------------------------------------------

    @Test
    public void getReturnsCorrectElementByIndex() {
        ElementPath path = new ElementPath("alpha/beta/gamma");
        assertEquals("alpha", path.get(0));
        assertEquals("beta", path.get(1));
        assertEquals("gamma", path.get(2));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void getThrowsWhenIndexOutOfRange() {
        ElementPath path = new ElementPath("only");
        path.get(1); // out of bounds
    }

    @Test
    public void getCopyOfPartListIsDefensiveCopy() {
        ElementPath path = new ElementPath("x/y");
        List<String> copy = path.getCopyOfPartList();

        // Mutate the returned list
        copy.add("z");
        // Original must stay unchanged
        assertEquals(2, path.size());
        assertEquals(3, copy.size());
    }

    // -------------------------------------------------------------------------
    // String representation tests
    // -------------------------------------------------------------------------

    @Test
    public void toStableStringProducesBracketedConcatenation() {
        ElementPath path = new ElementPath("one/two");
        assertEquals("[one][two]", path.toStableString());
    }

    @Test
    public void toStringDelegatesToToStableString() {
        ElementPath path = new ElementPath("a/b/c");
        assertEquals(path.toStableString(), path.toString());
    }

    @Test
    public void toStringOnEmptyPathReturnsEmptyString() {
        ElementPath path = new ElementPath();
        assertEquals("", path.toString());
    }

    // -------------------------------------------------------------------------
    // Combined scenario test – simulating typical usage
    // -------------------------------------------------------------------------

    @Test
    public void typicalUsageScenario() {
        // Build path via string constructor
        ElementPath path = new ElementPath("/root/branch/");
        assertEquals(2, path.size());
        assertEquals("[root][branch]", path.toString());

        // Push a new element
        path.push("leaf");
        assertEquals(3, path.size());
        assertEquals("leaf", path.peekLast());

        // Duplicate and modify duplicate
        ElementPath dup = path.duplicate();
        dup.pop(); // remove "leaf"
        dup.push("twig");
        assertEquals("[root][branch][twig]", dup.toString());

        // Original remains unchanged
        assertEquals("[root][branch][leaf]", path.toString());

        // Equality checks
        assertFalse(path.equals(dup));
        dup.pop(); // now dup matches original without leaf
        dup.push("leaf");
        assertTrue(path.equals(dup));
    }
}
