package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SimpleKeywordNodeTest {

    /* ----------------------------------------------------------------------
     * Public methods of SimpleKeywordNode (extracted from source)
     * ----------------------------------------------------------------------
     * List<String> getOptions()
     * void setOptions(List<String> optionList)
     * boolean equals(Object o)
     * int hashCode()
     * String toString()
     * ---------------------------------------------------------------------- */

    /**
     * Helper to create a SimpleKeywordNode with a given value.
     */
    private SimpleKeywordNode createNode(Object value) {
        // package‑private constructor is accessible because the test is in the same package
        return new SimpleKeywordNode(value);
    }

    @Test
    public void testGetAndSetOptions() {
        SimpleKeywordNode node = createNode("keyword");
        assertNull("Options should be null before being set", node.getOptions());

        List<String> opts = new ArrayList<>();
        opts.add("opt1");
        opts.add("opt2");
        node.setOptions(opts);

        // getOptions should return the same reference (no defensive copy)
        assertSame("Returned options list should be the same instance that was set", opts, node.getOptions());

        // modifying the returned list should affect the node's internal state
        node.getOptions().add("opt3");
        assertEquals("Option list size should reflect external modifications", 3, node.getOptions().size());
    }

    @Test
    public void testSetOptionsWithEmptyAndNull() {
        SimpleKeywordNode node = createNode("emptyTest");

        // Empty list
        List<String> empty = Collections.emptyList();
        node.setOptions(empty);
        assertSame("Empty list should be stored as‑is", empty, node.getOptions());

        // Null list
        node.setOptions(null);
        assertNull("Options should be null after setting null", node.getOptions());
    }

    @Test
    public void testEqualsSameInstance() {
        SimpleKeywordNode node = createNode("same");
        assertTrue("Object should be equal to itself", node.equals(node));
    }

    @Test
    public void testEqualsNull() {
        SimpleKeywordNode node = createNode("nullTest");
        assertFalse("Node should not be equal to null", node.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        SimpleKeywordNode node = createNode("diffClass");
        Node other = new Node(Node.SIMPLE_KEYWORD, "diffClass"); // using the superclass constructor
        assertFalse("Node should not be equal to an instance of a different class", node.equals(other));
    }

    @Test
    public void testEqualsSameValuesNoOptions() {
        SimpleKeywordNode n1 = createNode("val");
        SimpleKeywordNode n2 = createNode("val");
        // both have null optionList
        assertTrue("Nodes with same value and null options should be equal", n1.equals(n2));
        assertTrue("Equality should be symmetric", n2.equals(n1));
    }

    @Test
    public void testEqualsSameValuesWithOptions() {
        SimpleKeywordNode n1 = createNode("val");
        SimpleKeywordNode n2 = createNode("val");

        List<String> opts = new ArrayList<>();
        opts.add("a");
        opts.add("b");
        n1.setOptions(opts);
        n2.setOptions(new ArrayList<>(opts)); // separate list but equal content

        assertTrue("Nodes with equal option lists should be equal", n1.equals(n2));
    }

    @Test
    public void testEqualsDifferentOptions() {
        SimpleKeywordNode n1 = createNode("val");
        SimpleKeywordNode n2 = createNode("val");

        n1.setOptions(Collections.singletonList("only"));
        n2.setOptions(Collections.singletonList("different"));

        assertFalse("Nodes with different option lists should not be equal", n1.equals(n2));
    }

    @Test
    public void testEqualsOptionListNullVsNonNull() {
        SimpleKeywordNode n1 = createNode("val");
        SimpleKeywordNode n2 = createNode("val");

        n1.setOptions(null);
        n2.setOptions(Collections.singletonList("x"));

        assertFalse("One node with null options and another with non‑null should not be equal", n1.equals(n2));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        SimpleKeywordNode n1 = createNode("hash");
        SimpleKeywordNode n2 = createNode("hash");

        // No options – both should be equal and thus have same hashCode (as per super implementation)
        assertEquals("Equal objects must have equal hashCodes", n1.hashCode(), n2.hashCode());

        // Add same options
        List<String> opts = Collections.singletonList("opt");
        n1.setOptions(opts);
        n2.setOptions(new ArrayList<>(opts));
        assertEquals("Equal objects with same options must have equal hashCodes", n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testToStringWithoutOptions() {
        SimpleKeywordNode node = createNode("myKey");
        // Ensure formatInfo is the default (likely null) – we only check that the string contains the value
        String s = node.toString();

        assertThat("toString should contain the keyword value", s, containsString("myKey"));
        assertThat("toString should not contain a '[' indicating an option list", s, not(containsString("[")));
        // The string should start with the expected prefix
        assertTrue("toString should start with 'KeyWord('", s.startsWith("KeyWord("));
    }

    @Test
    public void testToStringWithOptions() {
        SimpleKeywordNode node = createNode("myKey");
        List<String> opts = new ArrayList<>();
        opts.add("optA");
        opts.add("optB");
        node.setOptions(opts);

        String s = node.toString();

        assertThat("toString should contain the keyword value", s, containsString("myKey"));
        assertThat("toString should contain the option list representation", s, containsString("[optA, optB]"));
        // Verify the overall format roughly
        assertTrue("toString should start with 'KeyWord('", s.startsWith("KeyWord("));
    }

    @Test
    public void testToStringWithNextNodeAppended() {
        SimpleKeywordNode first = createNode("first");
        SimpleKeywordNode second = createNode("second");

        // Link the nodes via the superclass setNext method
        first.setNext(second);

        String result = first.toString();

        // The result should contain the representation of the first node and then the string of the second node
        assertThat("Result should contain first node's value", result, containsString("first"));
        assertThat("Result should contain second node's value due to printNext()", result, containsString("second"));
    }

    @Test
    public void testToStringWhenFormatInfoIsSet() {
        SimpleKeywordNode node = createNode("fmtKey");
        FormatInfo fmt = new FormatInfo(1, 2, true);
        node.setFormatInfo(fmt);

        String s = node.toString();

        assertThat("toString should contain the string representation of FormatInfo", s, containsString(fmt.toString()));
    }
}
