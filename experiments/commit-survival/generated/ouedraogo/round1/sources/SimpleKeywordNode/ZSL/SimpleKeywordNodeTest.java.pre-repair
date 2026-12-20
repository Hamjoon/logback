package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SimpleKeywordNodeTest {

    /**
     * Helper method to create a SimpleKeywordNode with a given value.
     * The constructor is package‑private, therefore we can call it directly
     * from the test class because it lives in the same package.
     */
    private SimpleKeywordNode createNode(Object value) {
        return new SimpleKeywordNode(value);
    }

    @Test
    public void testGetAndSetOptions() {
        SimpleKeywordNode node = createNode("TEST");
        assertNull("Options should be null initially", node.getOptions());

        List<String> opts = Arrays.asList("opt1", "opt2");
        node.setOptions(opts);
        assertSame("Options reference should be the one we set", opts, node.getOptions());

        // modify the original list and verify that the node reflects the change
        opts.set(0, "changed");
        assertEquals("changed", node.getOptions().get(0));
    }

    @Test
    public void testEqualsSameObject() {
        SimpleKeywordNode node = createNode("value");
        assertTrue("Object must be equal to itself", node.equals(node));
    }

    @Test
    public void testEqualsDifferentClass() {
        SimpleKeywordNode node = createNode("value");
        Object other = new Object();
        assertFalse("Different class should not be equal", node.equals(other));
    }

    @Test
    public void testEqualsDifferentSuperState() {
        // Different value => super.equals should be false
        SimpleKeywordNode node1 = createNode("value1");
        SimpleKeywordNode node2 = createNode("value2");
        assertFalse("Nodes with different values must not be equal", node1.equals(node2));
    }

    @Test
    public void testEqualsSameSuperStateDifferentOptions() {
        SimpleKeywordNode node1 = createNode("value");
        SimpleKeywordNode node2 = createNode("value");

        // Both have null options – they should be equal
        assertTrue("Both nodes have null options, should be equal", node1.equals(node2));

        // Set options on one node only
        node1.setOptions(Collections.singletonList("opt"));
        assertFalse("One node has options, the other does not – should be unequal", node1.equals(node2));

        // Set identical options on the second node
        node2.setOptions(Collections.singletonList("opt"));
        assertTrue("Both nodes now have identical options – should be equal", node1.equals(node2));

        // Change order of options – list equality should detect difference
        node2.setOptions(Arrays.asList("opt", "another"));
        assertFalse("Different option lists – should be unequal", node1.equals(node2));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        SimpleKeywordNode node1 = createNode("hash");
        SimpleKeywordNode node2 = createNode("hash");

        // No options set – super state is identical, hashCodes must match
        assertEquals("Hash codes must be equal for equal objects", node1.hashCode(), node2.hashCode());

        // Add identical options – hashCode does not consider options (delegates to super)
        List<String> opts = Collections.singletonList("opt");
        node1.setOptions(opts);
        node2.setOptions(opts);
        assertEquals("Hash codes must remain equal even after setting identical options", node1.hashCode(), node2.hashCode());

        // Different options – still same hashCode because SimpleKeywordNode overrides hashCode to use super only
        node2.setOptions(Collections.singletonList("different"));
        assertEquals("Hash codes stay equal despite different options (as per implementation)", node1.hashCode(), node2.hashCode());
    }

    @Test
    public void testToStringWithoutOptions() {
        SimpleKeywordNode node = createNode("keyword");
        FormatInfo fmt = new FormatInfo(); // assume default ctor exists
        node.setFormatInfo(fmt);

        String result = node.toString();

        // Expected pattern: KeyWord(value,formatInfo) plus possibly empty next string
        assertThat(result, startsWith("KeyWord(keyword,"));
        assertThat(result, containsString(fmt.toString()));
        assertThat(result, not(containsString("["))); // options list should not appear
        assertThat(result, endsWith(")")); // no next node -> just closing parenthesis
    }

    @Test
    public void testToStringWithOptions() {
        SimpleKeywordNode node = createNode("keyword");
        FormatInfo fmt = new FormatInfo();
        node.setFormatInfo(fmt);
        List<String> opts = Arrays.asList("optA", "optB");
        node.setOptions(opts);

        String result = node.toString();

        // Expected pattern: KeyWord(value, formatInfo, [optA, optB])
        assertThat(result, startsWith("KeyWord(keyword,"));
        assertThat(result, containsString(fmt.toString()));
        assertThat(result, containsString(opts.toString()));
        assertThat(result, endsWith(")"));
    }

    @Test
    public void testToStringWithNextNodeAppended() {
        SimpleKeywordNode first = createNode("first");
        SimpleKeywordNode second = createNode("second");
        // link the nodes
        first.setNext(second);

        // No options, default formatInfo (null) – toString should append second's toString
        String firstStr = first.toString();
        String secondStr = second.toString();

        assertThat(firstStr, endsWith(secondStr));
    }

    @Test
    public void testSetAndGetNextNode() {
        SimpleKeywordNode parent = createNode("parent");
        SimpleKeywordNode child = createNode("child");
        parent.setNext(child);
        assertSame("Next node should be the one set", child, parent.getNext());
    }
}
