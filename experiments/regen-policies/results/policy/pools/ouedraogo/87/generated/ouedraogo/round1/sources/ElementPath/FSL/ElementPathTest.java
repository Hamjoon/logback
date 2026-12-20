package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ElementPathTest {

    @Test
    public void defaultConstructorAndPushPopBehaviour() {
        ElementPath ep = new ElementPath();
        assertEquals("New path should be empty", 0, ep.size());
        assertNull("peekLast on empty path should return null", ep.peekLast());

        ep.push("node");
        assertEquals(1, ep.size());
        assertEquals("node", ep.get(0));
        assertEquals("node", ep.peekLast());

        ep.pop();
        assertEquals(0, ep.size());
        assertNull(ep.peekLast());
    }

    @Test
    public void listConstructorCreatesCopy() {
        List<String> source = new ArrayList<>(Arrays.asList("first", "second"));
        ElementPath ep = new ElementPath(source);

        assertEquals(2, ep.size());
        assertEquals("first", ep.get(0));
        assertEquals("second", ep.get(1));

        // modify source list after construction – should not affect ElementPath
        source.add("third");
        assertEquals("ElementPath size should remain unchanged after source list modification",
                2, ep.size());
        assertFalse(ep.getCopyOfPartList().contains("third"));
    }

    @Test
    public void stringConstructorHandlesNullAndEmpty() {
        ElementPath nullPath = new ElementPath(null);
        assertEquals(0, nullPath.size());

        ElementPath emptyPath = new ElementPath("");
        assertEquals(0, emptyPath.size());

        ElementPath slashOnly = new ElementPath("/");
        assertEquals(0, slashOnly.size());

        ElementPath multipleSlash = new ElementPath("///");
        assertEquals(0, multipleSlash.size());
    }

    @Test
    public void stringConstructorParsesValidPaths() {
        ElementPath ep = new ElementPath("/a/b/");
        assertEquals(2, ep.size());
        assertEquals("a", ep.get(0));
        assertEquals("b", ep.get(1));

        ElementPath ep2 = new ElementPath("a//b");
        assertEquals(2, ep2.size());
        assertEquals("a", ep2.get(0));
        assertEquals("b", ep2.get(1));

        ElementPath ep3 = new ElementPath("x/y/z");
        assertEquals(3, ep3.size());
        assertEquals("x", ep3.get(0));
        assertEquals("y", ep3.get(1));
        assertEquals("z", ep3.get(2));
    }

    @Test
    public void duplicateCreatesIndependentCopy() {
        ElementPath original = new ElementPath();
        original.push("one");
        original.push("two");

        ElementPath copy = original.duplicate();

        // they should be equal initially
        assertEquals(original, copy);
        assertEquals(original.size(), copy.size());

        // modify original and ensure copy does not change
        original.push("three");
        assertEquals(3, original.size());
        assertEquals(2, copy.size());

        // equality should now be false
        assertNotEquals(original, copy);
    }

    @Test
    public void equalsIsCaseInsensitiveAndSizeSensitive() {
        ElementPath lower = new ElementPath("alpha/beta");
        ElementPath upper = new ElementPath("ALPHA/BETA");
        ElementPath mixed = new ElementPath("Alpha/Beta");
        ElementPath different = new ElementPath("alpha/gamma");
        ElementPath shorter = new ElementPath("alpha");

        assertTrue(lower.equals(upper));
        assertTrue(lower.equals(mixed));
        assertFalse(lower.equals(different));
        assertFalse(lower.equals(shorter));
    }

    @Test
    public void equalsHandlesNullAndDifferentTypes() {
        ElementPath ep = new ElementPath("a/b");
        assertFalse(ep.equals(null));
        assertFalse(ep.equals("some string"));
    }

    @Test
    public void getCopyOfPartListIsDefensive() {
        ElementPath ep = new ElementPath("one/two");
        List<String> copy = ep.getCopyOfPartList();

        assertEquals(2, copy.size());
        assertThat(copy, contains("one", "two"));

        // modify the returned list
        copy.add("three");
        // original should stay unchanged
        assertEquals(2, ep.size());
        assertFalse(ep.getCopyOfPartList().contains("three"));
    }

    @Test
    public void toStringProducesStableRepresentation() {
        ElementPath ep = new ElementPath();
        assertEquals("", ep.toString());

        ep.push("root");
        ep.push("child");
        assertEquals("[root][child]", ep.toString());

        // also verify that toStableString (via toString) matches expected format after pop
        ep.pop();
        assertEquals("[root]", ep.toString());
    }

    @Test
    public void peekLastReturnsNullWhenEmptyAndCorrectValueOtherwise() {
        ElementPath ep = new ElementPath();
        assertNull(ep.peekLast());

        ep.push("first");
        assertEquals("first", ep.peekLast());

        ep.push("second");
        assertEquals("second", ep.peekLast());

        ep.pop();
        assertEquals("first", ep.peekLast());

        ep.pop();
        assertNull(ep.peekLast());
    }
}
