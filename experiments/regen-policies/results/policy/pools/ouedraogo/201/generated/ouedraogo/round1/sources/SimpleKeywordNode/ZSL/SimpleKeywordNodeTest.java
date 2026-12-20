package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SimpleKeywordNodeTest {

    /** Helper to create a SimpleKeywordNode with a given value. */
    private SimpleKeywordNode createNode(Object value) {
        return new SimpleKeywordNode(value);
    }

    @Test
    public void testGetAndSetOptions() {
        SimpleKeywordNode node = createNode("TEST");
        assertNull("Options should be null initially", node.getOptions());

        List<String> opts = Arrays.asList("opt1", "opt2");
        node.setOptions(opts);
        assertSame("Getter should return the same list that was set", opts, node.getOptions());

        // Changing the original list should be reflected (no defensive copy is performed)
        opts.add("opt3");
        assertEquals("Modified list should be reflected in the node", opts, node.getOptions());
    }

    @Test
    public void testEquals_SameInstance() {
        SimpleKeywordNode node = createNode("same");
        assertTrue("Node should be equal to itself", node.equals(node));
    }

    @Test
    public void testEquals_DifferentClass() {
        SimpleKeywordNode node = createNode("value");
        Node other = new Node(Node.SIMPLE_KEYWORD, "value"); // direct Node instance
        assertFalse("Node should not be equal to an object of another class", node.equals(other));
    }

    @Test
    public void testEquals_DifferentValue() {
        SimpleKeywordNode node1 = createNode("value1");
        SimpleKeywordNode node2 = createNode("value2");
        assertFalse("Nodes with different values should not be equal", node1.equals(node2));
    }

    @Test
    public void testEquals_SameValueDifferentOptions() {
        SimpleKeywordNode node1 = createNode("keyword");
        SimpleKeywordNode node2 = createNode("keyword");

        node1.setOptions(Collections.singletonList("optA"));
        // node2 leaves options null
        assertFalse("Nodes with same value but different option lists should not be equal", node1.equals(node2));

        // make them equal by setting the same option list
        node2.setOptions(Collections.singletonList("optA"));
        assertTrue("Nodes with same value and same option list should be equal", node1.equals(node2));
        assertEquals("Hash codes must be equal for equal objects", node1.hashCode(), node2.hashCode());
    }

    @Test
    public void testEquals_WithNextNode() {
        SimpleKeywordNode node1 = createNode("first");
        SimpleKeywordNode node2 = createNode("first");

        // attach a next node to node1 only
        Node next = new SimpleKeywordNode("next");
        node1.setNext(next);

        assertFalse("Nodes differing in their 'next' reference should not be equal", node1.equals(node2));

        // make node2's next identical
        node2.setNext(next);
        assertTrue("Nodes with identical 'next' reference should be equal", node1.equals(node2));
    }

    @Test
    public void testToString_NoOptions() {
        SimpleKeywordNode node = createNode("myKey");
        // Ensure formatInfo has a predictable string representation
        FormatInfo fmt = new FormatInfo(); // default constructor assumed
        node.setFormatInfo(fmt);

        String str = node.toString();
        // Expected pattern: KeyWord(value,formatInfo)
        assertThat(str, startsWith("KeyWord(myKey,"));
        assertThat(str, containsString(fmt.toString()));
        // No options part should be present
        assertThat(str, not(containsString("[")));
        // No next node representation
        assertThat(str, not(containsString("->")));
    }

    @Test
    public void testToString_WithOptions() {
        SimpleKeywordNode node = createNode("myKey");
        FormatInfo fmt = new FormatInfo(); // default instance
        node.setFormatInfo(fmt);
        List<String> opts = Arrays.asList("opt1", "opt2");
        node.setOptions(opts);

        String str = node.toString();
        // Expected pattern: KeyWord(value, formatInfo, [opt1, opt2])
        assertThat(str, startsWith("KeyWord(myKey,"));
        assertThat(str, containsString(fmt.toString()));
        assertThat(str, containsString(opts.toString()));
    }

    @Test
    public void testToString_WithNextNode() {
        SimpleKeywordNode first = createNode("first");
        SimpleKeywordNode second = createNode("second");
        first.setNext(second); // link nodes

        String str = first.toString();
        // The printNext() method should append the string representation of the next node.
        // Since we do not know the exact format, we assert that the second node's value appears.
        assertThat(str, containsString("second"));
    }

    @Test
    public void testHashCode_Consistency() {
        SimpleKeywordNode node = createNode("hashTest");
        int firstHash = node.hashCode();
        int secondHash = node.hashCode();
        assertEquals("hashCode should be consistent across multiple invocations", firstHash, secondHash);
    }

    @Test
    public void testEquals_NullComparison() {
        SimpleKeywordNode node = createNode("nonNull");
        assertFalse("Node should not be equal to null", node.equals(null));
    }

    @Test
    public void testEquals_SameValueSameFormatInfoDifferentOptionOrder() {
        SimpleKeywordNode node1 = createNode("order");
        SimpleKeywordNode node2 = createNode("order");

        List<String> opts1 = Arrays.asList("a", "b");
        List<String> opts2 = Arrays.asList("b", "a"); // different order

        node1.setOptions(opts1);
        node2.setOptions(opts2);

        // Order matters for List.equals, therefore nodes should not be equal
        assertFalse("Option list order should affect equality", node1.equals(node2));
    }
}
