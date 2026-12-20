package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNodeTest {

    /* ----------------------------------------------------------------------
     *  Public methods of SimpleKeywordNode (extracted)
     * ----------------------------------------------------------------------
     *  List<String> getOptions()
     *  void setOptions(List<String> optionList)
     *  boolean equals(Object o)
     *  int hashCode()
     *  String toString()
     * ---------------------------------------------------------------------- */

    /** Helper to create a SimpleKeywordNode with a given value. */
    private SimpleKeywordNode createNode(Object value) {
        // Constructor is package‑private, therefore accessible from the test class.
        return new SimpleKeywordNode(value);
    }

    /** Helper to create a SimpleKeywordNode with a given value and a custom FormatInfo. */
    private SimpleKeywordNode createNodeWithFormatInfo(Object value, FormatInfo formatInfo) {
        SimpleKeywordNode node = new SimpleKeywordNode(value);
        node.setFormatInfo(formatInfo);
        return node;
    }

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetSetOptions() {
        SimpleKeywordNode node = createNode("keyword");
        assertNull("Options should be null before being set", node.getOptions());

        List<String> opts = new ArrayList<>(Arrays.asList("opt1", "opt2"));
        node.setOptions(opts);
        assertSame("Getter should return the exact list that was set", opts, node.getOptions());
    }

    @Test
    public void testEqualsReflexive() {
        SimpleKeywordNode node = createNode("same");
        assertTrue("Object must be equal to itself", node.equals(node));
    }

    @Test
    public void testEqualsWithNull() {
        SimpleKeywordNode node = createNode("test");
        assertFalse("Object must not be equal to null", node.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        SimpleKeywordNode node = createNode("test");
        Node other = new Node(Node.SIMPLE_KEYWORD, "test"); // plain Node, not SimpleKeywordNode
        assertFalse("SimpleKeywordNode must not be equal to a different class", node.equals(other));
    }

    @Test
    public void testEqualsBothOptionListsNull() {
        SimpleKeywordNode a = createNode("val");
        SimpleKeywordNode b = createNode("val");
        // both have null optionList
        assertTrue("Both option lists null and same value/type -> equal", a.equals(b));
    }

    @Test
    public void testEqualsOneOptionListNull() {
        SimpleKeywordNode a = createNode("val");
        SimpleKeywordNode b = createNode("val");
        b.setOptions(Collections.singletonList("opt"));
        assertFalse("One option list null, the other not -> not equal", a.equals(b));
        assertFalse("Symmetric check", b.equals(a));
    }

    @Test
    public void testEqualsSameOptionListContent() {
        List<String> opts = Arrays.asList("opt1", "opt2");
        SimpleKeywordNode a = createNode("val");
        SimpleKeywordNode b = createNode("val");
        a.setOptions(new ArrayList<>(opts));
        b.setOptions(new ArrayList<>(opts)); // separate list instance but same content
        assertTrue("Same option list content -> equal", a.equals(b));
    }

    @Test
    public void testEqualsDifferentOptionListContent() {
        SimpleKeywordNode a = createNode("val");
        SimpleKeywordNode b = createNode("val");
        a.setOptions(Collections.singletonList("optA"));
        b.setOptions(Collections.singletonList("optB"));
        assertFalse("Different option list content -> not equal", a.equals(b));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        SimpleKeywordNode a = createNode("hash");
        SimpleKeywordNode b = createNode("hash");
        assertTrue("Objects must be equal", a.equals(b));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    /* ----------------------------------------------------------------------
     *  toString() edge‑case tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToStringWithoutOptions() {
        FormatInfo fmt = new FormatInfo(); // default format info
        SimpleKeywordNode node = createNodeWithFormatInfo("kw", fmt);
        String s = node.toString();

        assertTrue("String must contain keyword value", s.contains("kw"));
        assertTrue("String must contain formatInfo (its toString representation)", s.contains(fmt.toString()));
        assertTrue("When optionList is null, representation must not contain a '[' character", !s.contains("["));
        assertTrue("String must start with the expected prefix", s.startsWith("KeyWord("));
    }

    @Test
    public void testToStringWithEmptyOptionList() {
        SimpleKeywordNode node = createNode("emptyOpts");
        node.setOptions(Collections.emptyList());
        String s = node.toString();

        assertTrue("String must contain keyword value", s.contains("emptyOpts"));
        assertTrue("String must contain empty list representation []", s.contains("[]"));
    }

    @Test
    public void testToStringWithNonEmptyOptionList() {
        List<String> opts = Arrays.asList("one", "two");
        SimpleKeywordNode node = createNode("withOpts");
        node.setOptions(new ArrayList<>(opts));
        String s = node.toString();

        assertTrue("String must contain keyword value", s.contains("withOpts"));
        assertTrue("String must contain the option list", s.contains(opts.toString()));
    }

    @Test
    public void testToStringWithNullElementsInOptionList() {
        // Although the class does not forbid null entries, we verify that toString()
        // tolerates them (the list's toString will render a null entry as "null").
        List<String> opts = new ArrayList<>();
        opts.add(null);
        opts.add("valid");
        SimpleKeywordNode node = createNode("nullElem");
        node.setOptions(opts);
        String s = node.toString();

        assertTrue("String must contain the literal \"null\" for the null element", s.contains("null"));
        assertTrue("String must contain the valid element", s.contains("valid"));
    }

    /* ----------------------------------------------------------------------
     *  Additional sanity checks (linked‑list behaviour inherited from Node)
     * ---------------------------------------------------------------------- */

    @Test
    public void testPrintNextIsAppended() {
        SimpleKeywordNode first = createNode("first");
        SimpleKeywordNode second = createNode("second");
        first.setNext(second); // Node#setNext is public
        String s = first.toString();

        // The exact format of printNext() is defined in Node, but we know it will be
        // appended to the string returned by SimpleKeywordNode.toString().
        assertTrue("Result should contain representation of the next node", s.contains(second.toString()));
    }
}
