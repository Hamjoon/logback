package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * JUnit 4 test cases for {@link SimpleKeywordNode}.
 */
public class SimpleKeywordNodeTest {

    /*** Helper to create a node with a given value and optional type ***/
    private SimpleKeywordNode createNode(Object value) {
        return new SimpleKeywordNode(value);
    }

    private SimpleKeywordNode createNode(int type, Object value) {
        return new SimpleKeywordNode(type, value);
    }

    // -------------------------------------------------------------------------
    //  Public method signatures (extracted from SimpleKeywordNode)
    // -------------------------------------------------------------------------
    // public List<String> getOptions()
    // public void setOptions(List<String> optionList)
    // public boolean equals(Object o)
    // public int hashCode()
    // public String toString()
    // -------------------------------------------------------------------------

    // -------------------------- Basic functionality tests ---------------------

    @Test
    public void testGetSetOptions() {
        SimpleKeywordNode node = createNode("testKeyword");
        assertNull("Options should be null initially", node.getOptions());

        List<String> opts = new ArrayList<>();
        opts.add("opt1");
        opts.add("opt2");
        node.setOptions(opts);
        assertEquals("Options should be the same instance that was set", opts, node.getOptions());

        // modify the original list and ensure the node reflects the change (no defensive copy)
        opts.add("opt3");
        assertEquals("Node should reflect modifications to the original list", opts, node.getOptions());
    }

    @Test
    public void testEqualsSameInstance() {
        SimpleKeywordNode node = createNode("same");
        assertTrue("Node must be equal to itself", node.equals(node));
    }

    @Test
    public void testEqualsNull() {
        SimpleKeywordNode node = createNode("nullTest");
        assertFalse("Node must not be equal to null", node.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        SimpleKeywordNode node = createNode("diffClass");
        assertFalse("Node must not be equal to an object of another class", node.equals("someString"));
    }

    @Test
    public void testEqualsSameValueNoOptions() {
        SimpleKeywordNode n1 = createNode("val");
        SimpleKeywordNode n2 = createNode("val");
        assertTrue("Nodes with same value and null options should be equal", n1.equals(n2));
    }

    @Test
    public void testEqualsSameValueWithIdenticalOptions() {
        List<String> opts = Collections.singletonList("opt");
        SimpleKeywordNode n1 = createNode("val");
        SimpleKeywordNode n2 = createNode("val");
        n1.setOptions(opts);
        n2.setOptions(new ArrayList<>(opts)); // separate list but equal content
        assertTrue("Nodes with same value and equal option lists should be equal", n1.equals(n2));
    }

    @Test
    public void testEqualsDifferentOptions() {
        SimpleKeywordNode n1 = createNode("val");
        SimpleKeywordNode n2 = createNode("val");
        n1.setOptions(Collections.singletonList("opt1"));
        n2.setOptions(Collections.singletonList("opt2"));
        assertFalse("Nodes with different option lists must not be equal", n1.equals(n2));
    }

    @Test
    public void testEqualsDifferentValue() {
        SimpleKeywordNode n1 = createNode("val1");
        SimpleKeywordNode n2 = createNode("val2");
        assertFalse("Nodes with different values must not be equal", n1.equals(n2));
    }

    @Test
    public void testEqualsDifferentType() {
        // The protected constructor allows us to set a custom type.
        SimpleKeywordNode n1 = createNode(Node.SIMPLE_KEYWORD, "val");
        SimpleKeywordNode n2 = createNode(Node.SIMPLE_KEYWORD + 1, "val");
        // super.equals checks the node type, therefore they must be unequal.
        assertFalse("Nodes with different internal types must not be equal", n1.equals(n2));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        SimpleKeywordNode n1 = createNode("hash");
        SimpleKeywordNode n2 = createNode("hash");
        assertTrue("Equal nodes must have equal hashCodes", n1.equals(n2));
        assertEquals("Hash codes must be equal for equal nodes", n1.hashCode(), n2.hashCode());
    }

    // -------------------------- toString edge cases -------------------------

    @Test
    public void testToStringWithoutOptions() {
        SimpleKeywordNode node = createNode("kw");
        // No options set, formatInfo is null by default.
        String result = node.toString();
        assertThat("toString should contain keyword value", result, containsString("kw"));
        assertThat("toString should contain 'null' for formatInfo when not set", result, containsString("null"));
        assertThat("toString should not contain a trailing comma before ')'", result, not(containsString(",)")));
        assertThat("toString should start with 'KeyWord('", result, startsWith("KeyWord("));
    }

    @Test
    public void testToStringWithOptions() {
        SimpleKeywordNode node = createNode("kw");
        List<String> opts = new ArrayList<>();
        opts.add("optA");
        opts.add("optB");
        node.setOptions(opts);
        String result = node.toString();

        assertThat("toString must contain the keyword value", result, containsString("kw"));
        assertThat("toString must contain the options list", result, containsString("[optA, optB]"));
        assertThat("toString must contain a comma before the options list", result, containsString(", [optA, optB]"));
    }

    @Test
    public void testToStringWithEmptyOptionList() {
        SimpleKeywordNode node = createNode("emptyOpts");
        node.setOptions(Collections.emptyList());
        String result = node.toString();

        assertThat("toString must contain empty list representation", result, containsString("[]"));
    }

    // -------------------------- Additional edge scenarios --------------------

    @Test
    public void testSetOptionsAcceptsNull() {
        SimpleKeywordNode node = createNode("nullOpt");
        node.setOptions(null);
        assertNull("Options should be null after setting null", node.getOptions());
    }

    @Test
    public void testEqualsWhenBothOptionsNull() {
        SimpleKeywordNode n1 = createNode("bothNull");
        SimpleKeywordNode n2 = createNode("bothNull");
        n1.setOptions(null);
        n2.setOptions(null);
        assertTrue("Both nodes have null options and same value => equal", n1.equals(n2));
    }

    @Test
    public void testEqualsWhenOneOptionNull() {
        SimpleKeywordNode n1 = createNode("oneNull");
        SimpleKeywordNode n2 = createNode("oneNull");
        n1.setOptions(null);
        n2.setOptions(Collections.singletonList("opt"));
        assertFalse("One node with null options and one with non‑null must not be equal", n1.equals(n2));
    }
}
