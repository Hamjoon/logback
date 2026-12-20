package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class SimpleKeywordNodeTest {

    /**
     * Helper to create a SimpleKeywordNode with a given value.
     */
    private SimpleKeywordNode createNode(Object value) {
        return new SimpleKeywordNode(value);
    }

    @Test
    public void testGetSetOptions() {
        SimpleKeywordNode node = createNode("keyword");

        // initially null
        assertNull("Options should be null initially", node.getOptions());

        // set empty list
        List<String> empty = Collections.emptyList();
        node.setOptions(empty);
        assertSame("Options reference should be the same as set list", empty, node.getOptions());

        // set a non‑empty list
        List<String> opts = new ArrayList<>();
        opts.add("opt1");
        opts.add("opt2");
        node.setOptions(opts);
        assertEquals("Options should contain the two entries", opts, node.getOptions());

        // modifying the original list should reflect in the node (no defensive copy)
        opts.add("opt3");
        assertEquals("Options should reflect external modifications", 3, node.getOptions().size());
    }

    @Test
    public void testEqualsSameObject() {
        SimpleKeywordNode node = createNode("same");
        assertTrue("Object should be equal to itself", node.equals(node));
    }

    @Test
    public void testEqualsDifferentValue() {
        SimpleKeywordNode node1 = createNode("value1");
        SimpleKeywordNode node2 = createNode("value2");
        assertFalse("Nodes with different values should not be equal", node1.equals(node2));
    }

    @Test
    public void testEqualsNullOptionsBothNull() {
        SimpleKeywordNode node1 = createNode("kw");
        SimpleKeywordNode node2 = createNode("kw");
        // both have null optionList
        assertTrue("Both nodes have null options and same value, should be equal", node1.equals(node2));
    }

    @Test
    public void testEqualsBothWithEqualOptions() {
        SimpleKeywordNode node1 = createNode("kw");
        SimpleKeywordNode node2 = createNode("kw");

        List<String> opts = new ArrayList<>();
        opts.add("a");
        opts.add("b");

        node1.setOptions(new ArrayList<>(opts));
        node2.setOptions(new ArrayList<>(opts));

        assertTrue("Nodes with equal option lists should be equal", node1.equals(node2));
    }

    @Test
    public void testEqualsDifferentOptions() {
        SimpleKeywordNode node1 = createNode("kw");
        SimpleKeywordNode node2 = createNode("kw");

        node1.setOptions(Collections.singletonList("only"));
        node2.setOptions(Collections.singletonList("different"));

        assertFalse("Nodes with different option lists should not be equal", node1.equals(node2));
    }

    @Test
    public void testEqualsOptionListNullVsNonNull() {
        SimpleKeywordNode node1 = createNode("kw");
        SimpleKeywordNode node2 = createNode("kw");

        node2.setOptions(Collections.singletonList("opt"));

        assertFalse("One node with null options and one with non‑null should not be equal", node1.equals(node2));
    }

    @Test
    public void testEqualsDifferentClass() {
        SimpleKeywordNode node = createNode("kw");
        Object other = new Object();
        assertFalse("Equality with an unrelated class should be false", node.equals(other));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        SimpleKeywordNode node1 = createNode("hash");
        SimpleKeywordNode node2 = createNode("hash");

        // no options
        assertEquals("Equal objects must have same hashCode (no options)", node1.hashCode(), node2.hashCode());

        // with options
        List<String> opts = Collections.singletonList("opt");
        node1.setOptions(opts);
        node2.setOptions(new ArrayList<>(opts));
        assertEquals("Equal objects must have same hashCode (with options)", node1.hashCode(), node2.hashCode());
    }

    @Test
    public void testToStringWithoutOptions() {
        SimpleKeywordNode node = createNode("testValue");
        // formatInfo is null by default, options null
        String expected = "KeyWord(testValue,null)";
        assertEquals("toString without options should match expected format", expected, node.toString());
    }

    @Test
    public void testToStringWithOptions() {
        SimpleKeywordNode node = createNode("testValue");
        List<String> opts = new ArrayList<>();
        opts.add("opt1");
        opts.add("opt2");
        node.setOptions(opts);

        // formatInfo remains null
        String expected = "KeyWord(testValue, null,[opt1, opt2])";
        assertEquals("toString with options should include the option list", expected, node.toString());
    }

    @Test
    public void testToStringWithNextNodeAppended() {
        SimpleKeywordNode node = createNode("first");
        SimpleKeywordNode next = createNode("second");
        node.setNext(next); // Node.setNext is available via inheritance

        // The printNext() implementation (in Node) appends the string representation of the next node.
        // Since we cannot control its exact format without the source, we assert that the result
        // contains both node's own representation and the next node's representation.
        String result = node.toString();

        assertThat("Result should contain representation of the current node",
                result, Matchers.containsString("KeyWord(first,null)"));
        assertThat("Result should contain representation of the next node",
                result, Matchers.containsString("KeyWord(second,null)"));
    }

    @Test
    public void testSetFormatInfoAffectsToString() {
        SimpleKeywordNode node = createNode("val");
        FormatInfo fmt = new FormatInfo(); // assuming a public no‑arg constructor exists
        node.setFormatInfo(fmt);
        String result = node.toString();

        // The exact toString of FormatInfo is unknown; we only verify that its string appears.
        assertThat("Result should contain the formatInfo's toString()", result, Matchers.containsString(fmt.toString()));
    }
}
