package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.List;

public class ElementPathTest {

    /* ---------- Constructor Tests ---------- */

    @Test
    public void defaultConstructorCreatesEmptyPath() {
        ElementPath p = new ElementPath();
        assertEquals("Default constructor should create empty path", 0, p.size());
    }

    @Test
    public void listConstructorCopiesElements() {
        List<String> src = new ArrayList<>();
        src.add("a");
        src.add("b");
        ElementPath p = new ElementPath(src);
        assertEquals(2, p.size());
        assertEquals("a", p.get(0));
        assertEquals("b", p.get(1));

        // ensure it is a copy, not a reference
        src.add("c");
        assertEquals("Original list modification should not affect ElementPath", 2, p.size());
    }

    @Test
    public void stringConstructorParsesSimplePath() {
        ElementPath p = new ElementPath("root/child/grand");
        assertEquals(3, p.size());
        assertEquals("root", p.get(0));
        assertEquals("child", p.get(1));
        assertEquals("grand", p.get(2));
    }

    @Test
    public void stringConstructorIgnoresLeadingAndTrailingSlashes() {
        ElementPath p = new ElementPath("/root/child/");
        assertEquals(2, p.size());
        assertEquals("root", p.get(0));
        assertEquals("child", p.get(1));
    }

    @Test
    public void stringConstructorHandlesConsecutiveSlashes() {
        ElementPath p = new ElementPath("a//b///c");
        assertEquals(3, p.size());
        assertEquals("a", p.get(0));
        assertEquals("b", p.get(1));
        assertEquals("c", p.get(2));
    }

    @Test
    public void stringConstructorWithNullReturnsEmptyPath() {
        ElementPath p = new ElementPath((String) null);
        assertEquals(0, p.size());
    }

    @Test
    public void stringConstructorWithEmptyStringReturnsEmptyPath() {
        ElementPath p = new ElementPath("");
        assertEquals(0, p.size());
    }

    /* ---------- duplicate() Tests ---------- */

    @Test
    public void duplicateCreatesEqualButDistinctObject() {
        ElementPath original = new ElementPath("x/y");
        ElementPath copy = original.duplicate();

        assertNotSame("duplicate should return a new instance", original, copy);
        assertEquals("duplicate should be equal to original", original, copy);
        assertEquals("duplicate should have same size", original.size(), copy.size());

        // Mutate copy and ensure original is unchanged
        copy.push("z");
        assertEquals("Original size should stay unchanged after modifying duplicate", 2, original.size());
        assertEquals("Duplicate size should reflect the push", 3, copy.size());
    }

    /* ---------- equals() Tests ---------- */

    @Test
    public void equalsIsReflexive() {
        ElementPath p = new ElementPath("a/b");
        assertTrue(p.equals(p));
    }

    @Test
    public void equalsIsSymmetric() {
        ElementPath p1 = new ElementPath("a/b");
        ElementPath p2 = new ElementPath("a/b");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));
    }

    @Test
    public void equalsIsTransitive() {
        ElementPath p1 = new ElementPath("a/b");
        ElementPath p2 = new ElementPath("a/b");
        ElementPath p3 = new ElementPath("a/b");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p3));
        assertTrue(p1.equals(p3));
    }

    @Test
    public void equalsHandlesCaseInsensitivity() {
        ElementPath lower = new ElementPath("a/b/c");
        ElementPath upper = new ElementPath("A/B/C");
        assertTrue(lower.equals(upper));
        assertTrue(upper.equals(lower));
    }

    @Test
    public void equalsReturnsFalseForDifferentLengths() {
        ElementPath p1 = new ElementPath("a/b");
        ElementPath p2 = new ElementPath("a/b/c");
        assertFalse(p1.equals(p2));
    }

    @Test
    public void equalsReturnsFalseWhenOtherIsNullOrWrongType() {
        ElementPath p = new ElementPath("x");
        assertFalse(p.equals(null));
        assertFalse(p.equals("not an ElementPath"));
    }

    @Test
    public void equalsReturnsFalseWhenAnySegmentDiffers() {
        ElementPath p1 = new ElementPath("a/b/c");
        ElementPath p2 = new ElementPath("a/b/d");
        assertFalse(p1.equals(p2));
    }

    /* ---------- getCopyOfPartList Tests ---------- */

    @Test
    public void getCopyOfPartListReturnsIndependentList() {
        ElementPath p = new ElementPath("one/two");
        List<String> copy = p.getCopyOfPartList();
        assertEquals(2, copy.size());
        assertThat(copy, contains("one", "two"));

        // Mutate the returned list and verify original is untouched
        copy.add("three");
        assertEquals("Original partList size must stay unchanged", 2, p.size());
    }

    /* ---------- push/pop/peekLast/size Tests ---------- */

    @Test
    public void pushAddsElementToEnd() {
        ElementPath p = new ElementPath();
        p.push("first");
        assertEquals(1, p.size());
        assertEquals("first", p.peekLast());
    }

    @Test
    public void popRemovesLastElementWhenNonEmpty() {
        ElementPath p = new ElementPath("a/b/c");
        assertEquals("c", p.peekLast());
        p.pop();
        assertEquals(2, p.size());
        assertEquals("b", p.peekLast());
    }

    @Test
    public void popOnEmptyDoesNothing() {
        ElementPath p = new ElementPath();
        p.pop(); // should not throw
        assertEquals(0, p.size());
    }

    @Test
    public void peekLastReturnsNullWhenEmpty() {
        ElementPath p = new ElementPath();
        assertNull(p.peekLast());
    }

    @Test
    public void sizeReflectsCurrentNumberOfSegments() {
        ElementPath p = new ElementPath();
        assertEquals(0, p.size());
        p.push("a");
        assertEquals(1, p.size());
        p.push("b");
        assertEquals(2, p.size());
        p.pop();
        assertEquals(1, p.size());
    }

    /* ---------- toStableString / toString Tests ---------- */

    @Test
    public void toStableStringFormatsCorrectly() {
        ElementPath p = new ElementPath("x/y");
        String expected = "[x][y]";
        assertEquals(expected, p.toStableString());
    }

    @Test
    public void toStringDelegatesToToStableString() {
        ElementPath p = new ElementPath("alpha/beta");
        assertEquals(p.toStableString(), p.toString());
    }

    @Test
    public void toStableStringHandlesEmptyPath() {
        ElementPath p = new ElementPath();
        assertEquals("", p.toStableString());
    }

    /* ---------- Integration Scenario ---------- */

    @Test
    public void complexScenarioCombinesAllOperations() {
        // Start from an empty path
        ElementPath p = new ElementPath();

        // Build path step by step
        p.push("root");
        p.push("level1");
        p.push("LEVEL2"); // mixed case
        assertEquals(3, p.size());
        assertEquals("[root][level1][LEVEL2]", p.toString());

        // Duplicate and modify duplicate
        ElementPath dup = p.duplicate();
        dup.pop(); // remove LEVEL2
        dup.push("level2"); // lower‑case version

        // Equality should be true because comparison is case‑insensitive
        assertTrue(p.equals(dup));

        // Original remains unchanged
        assertEquals("[root][level1][LEVEL2]", p.toString());
        assertEquals("[root][level1][level2]", dup.toString());

        // Verify peekLast after modifications
        assertEquals("LEVEL2", p.peekLast());
        assertEquals("level2", dup.peekLast());
    }
}
