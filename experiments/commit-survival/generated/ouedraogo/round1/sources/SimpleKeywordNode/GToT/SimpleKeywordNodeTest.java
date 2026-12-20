package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleKeywordNodeTest {

    // -----------------------------------------------------------------
    // Helper to create a SimpleKeywordNode with a given value and optional formatInfo
    // -----------------------------------------------------------------
    private SimpleKeywordNode createNode(Object value) {
        SimpleKeywordNode node = new SimpleKeywordNode(value);
        // Most tests do not need a specific FormatInfo; we use the default (null) or a simple one.
        // If FormatInfo has a no‑arg constructor we can set it, otherwise we leave it null.
        try {
            FormatInfo fi = new FormatInfo();          // assume default ctor exists
            node.setFormatInfo(fi);
        } catch (Throwable ignore) {
            // If FormatInfo has no public no‑arg ctor the test still works because formatInfo may stay null.
        }
        return node;
    }

    // -----------------------------------------------------------------
    // 1. getOptions / setOptions
    // -----------------------------------------------------------------
    @Test
    public void testSetAndGetOptions() {
        SimpleKeywordNode node = createNode("keyword");
        List<String> opts = new ArrayList<>();
        opts.add("opt1");
        opts.add("opt2");

        node.setOptions(opts);
        assertSame("Returned list should be the same instance that was set", opts, node.getOptions());

        // set null and verify
        node.setOptions(null);
        assertNull("Option list should be null after setting null", node.getOptions());
    }

    @Test
    public void testSetOptionsEmptyList() {
        SimpleKeywordNode node = createNode("empty");
        List<String> empty = Collections.emptyList();
        node.setOptions(empty);
        assertEquals("Empty list should be returned unchanged", empty, node.getOptions());
    }

    // -----------------------------------------------------------------
    // 2. equals(Object)
    // -----------------------------------------------------------------
    @Test
    public void testEqualsReflexive() {
        SimpleKeywordNode node = createNode("same");
        assertTrue("Object must be equal to itself", node.equals(node));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        SimpleKeywordNode n1 = createNode("val");
        SimpleKeywordNode n2 = createNode("val");
        // same options
        List<String> opts = new ArrayList<>();
        opts.add("a");
        n1.setOptions(opts);
        n2.setOptions(new ArrayList<>(opts));

        assertTrue("Nodes with same value and same options must be equal", n1.equals(n2));
        assertTrue("Symmetry", n2.equals(n1));
        // transitivity via a third equal node
        SimpleKeywordNode n3 = createNode("val");
        n3.setOptions(new ArrayList<>(opts));
        assertTrue(n2.equals(n3));
        assertTrue(n1.equals(n3));
    }

    @Test
    public void testEqualsWithNull() {
        SimpleKeywordNode node = createNode("x");
        assertFalse("Equality with null must be false", node.equals(null));
    }

    @Test
    public void testEqualsWithDifferentClass() {
        SimpleKeywordNode node = createNode("x");
        Node other = new Node(Node.SIMPLE_KEYWORD, "x"); // plain Node, not SimpleKeywordNode
        assertFalse("SimpleKeywordNode must not be equal to a plain Node", node.equals(other));
    }

    @Test
    public void testEqualsDifferentOptions() {
        SimpleKeywordNode n1 = createNode("v");
        SimpleKeywordNode n2 = createNode("v");
        n1.setOptions(Collections.singletonList("opt1"));
        n2.setOptions(Collections.singletonList("opt2"));
        assertFalse("Nodes with different option lists must not be equal", n1.equals(n2));
    }

    @Test
    public void testEqualsBothNullOptions() {
        SimpleKeywordNode n1 = createNode("v");
        SimpleKeywordNode n2 = createNode("v");
        // both optionList remain null
        assertTrue("Nodes with null option lists and same value must be equal", n1.equals(n2));
    }

    // -----------------------------------------------------------------
    // 3. hashCode()
    // -----------------------------------------------------------------
    @Test
    public void testHashCodeConsistencyWithEquals() {
        SimpleKeywordNode n1 = createNode("hash");
        SimpleKeywordNode n2 = createNode("hash");
        n1.setOptions(Collections.singletonList("opt"));
        n2.setOptions(Collections.singletonList("opt"));

        assertTrue("Pre‑condition: nodes must be equal", n1.equals(n2));
        assertEquals("Equal objects must have identical hash codes", n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testHashCodeAfterOptionChange() {
        SimpleKeywordNode node = createNode("mutable");
        int hash1 = node.hashCode();
        node.setOptions(Collections.singletonList("first"));
        int hash2 = node.hashCode();
        // Hash code may change after mutable state change; we only verify that no exception occurs.
        assertNotEquals("Hash code should change after options are modified (if superclass includes them)", hash1, hash2);
    }

    // -----------------------------------------------------------------
    // 4. toString()
    // -----------------------------------------------------------------
    @Test
    public void testToStringWhenOptionsNull() {
        SimpleKeywordNode node = createNode("kw");
        // ensure optionList is null
        node.setOptions(null);
        String s = node.toString();
        assertTrue("String must contain keyword and value when options are null", s.contains("KeyWord(kw"));
        assertFalse("String must not contain a '[' character when options are null", s.contains("["));
    }

    @Test
    public void testToStringWithOptions() {
        SimpleKeywordNode node = createNode("kw");
        List<String> opts = new ArrayList<>();
        opts.add("optA");
        opts.add("optB");
        node.setOptions(opts);
        String s = node.toString();

        assertTrue("String must contain the options list representation", s.contains("[optA, optB]"));
        assertTrue("String must contain keyword and value", s.contains("KeyWord(kw"));
    }

    @Test
    public void testToStringWithEmptyOptions() {
        SimpleKeywordNode node = createNode("kw");
        node.setOptions(Collections.emptyList());
        String s = node.toString();

        assertTrue("Empty options list should be shown as []", s.contains("[]"));
    }

    @Test
    public void testToStringAppendsNextNode() {
        // Build a simple chain: node -> nextNode
        SimpleKeywordNode node = createNode("first");
        SimpleKeywordNode next = createNode("second");
        node.setNext(next); // Node#setNext is public in the superclass

        String s = node.toString();
        // The string of the first node must end with the string of the next node
        assertTrue("toString should contain representation of next node", s.contains(next.toString()));
    }

    // -----------------------------------------------------------------
    // Helper: verify that super.equals influences SimpleKeywordNode.equals
    // -----------------------------------------------------------------
    @Test
    public void testEqualsRespectsSuperEquality() {
        // Two nodes with same value but different type (use protected ctor)
        SimpleKeywordNode n1 = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "val");
        SimpleKeywordNode n2 = new SimpleKeywordNode(Node.SIMPLE_KEYWORD + 1, "val"); // different type

        // Even if option lists are both null, super.equals should be false because type differs
        assertFalse("Equality must fail when super (Node) fields differ", n1.equals(n2));
    }
}
