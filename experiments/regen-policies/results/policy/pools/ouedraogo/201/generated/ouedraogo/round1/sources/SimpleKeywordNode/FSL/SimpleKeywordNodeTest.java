package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SimpleKeywordNodeTest {

    @Test
    public void testGetSetOptions() {
        SimpleKeywordNode node = new SimpleKeywordNode("test");
        // initially null
        assertNull(node.getOptions());

        List<String> opts = Arrays.asList("optA", "optB");
        node.setOptions(opts);
        assertSame(opts, node.getOptions());

        // change the list and verify getter reflects change
        List<String> newOpts = Collections.singletonList("onlyOne");
        node.setOptions(newOpts);
        assertEquals(newOpts, node.getOptions());
    }

    @Test
    public void testEqualsSelf() {
        SimpleKeywordNode node = new SimpleKeywordNode("self");
        assertTrue(node.equals(node));
    }

    @Test
    public void testEqualsWithSameValueAndOptions() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("val");
        SimpleKeywordNode n2 = new SimpleKeywordNode("val");

        List<String> opts = Arrays.asList("a", "b");
        n1.setOptions(opts);
        n2.setOptions(new ArrayList<>(opts)); // different list instance but equal content

        assertTrue(n1.equals(n2));
        assertTrue(n2.equals(n1));
    }

    @Test
    public void testEqualsDifferentOptions() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("val");
        SimpleKeywordNode n2 = new SimpleKeywordNode("val");

        n1.setOptions(Collections.singletonList("only"));
        n2.setOptions(Collections.singletonList("different"));

        assertFalse(n1.equals(n2));
    }

    @Test
    public void testEqualsBothOptionsNull() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("val");
        SimpleKeywordNode n2 = new SimpleKeywordNode("val");

        // both have null optionList
        assertTrue(n1.equals(n2));
    }

    @Test
    public void testEqualsDifferentValue() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("val1");
        SimpleKeywordNode n2 = new SimpleKeywordNode("val2");

        assertFalse(n1.equals(n2));
    }

    @Test
    public void testEqualsDifferentClass() {
        SimpleKeywordNode node = new SimpleKeywordNode("val");
        Node other = new Node(Node.SIMPLE_KEYWORD, "val") { };
        // Node's equals implementation (from the library) will consider class type,
        // but SimpleKeywordNode adds its own check, so they must not be equal.
        assertFalse(node.equals(other));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("hash");
        SimpleKeywordNode n2 = new SimpleKeywordNode("hash");

        // both have null option list, therefore equal
        assertTrue(n1.equals(n2));
        assertEquals(n1.hashCode(), n2.hashCode());

        // add identical options and test again
        List<String> opts = Arrays.asList("x", "y");
        n1.setOptions(opts);
        n2.setOptions(new ArrayList<>(opts));

        assertTrue(n1.equals(n2));
        assertEquals(n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testToStringWithoutOptionsAndNext() {
        SimpleKeywordNode node = new SimpleKeywordNode("myValue");
        // formatInfo is null by default
        String s = node.toString();

        // Expected pattern: KeyWord(value,formatInfo)
        assertTrue(s.startsWith("KeyWord("));
        assertTrue(s.contains("myValue"));
        assertTrue(s.contains("null)"));
        // No next node, so string ends with ')'
        assertTrue(s.endsWith(")"));
    }

    @Test
    public void testToStringWithOptionsAndNextNode() {
        SimpleKeywordNode node = new SimpleKeywordNode("base");
        List<String> opts = Arrays.asList("opt1", "opt2");
        node.setOptions(opts);

        // Create a next node to be linked
        SimpleKeywordNode next = new SimpleKeywordNode("next");
        node.setNext(next);

        String result = node.toString();

        // Verify the beginning contains the options list
        assertTrue(result.startsWith("KeyWord(base,"));
        assertTrue(result.contains(", " + opts.toString() + ")")); // options list representation

        // Verify the string of the next node is appended
        assertTrue(result.endsWith(next.toString()));
    }

    @Test
    public void testToStringWithNullOptionListAndNextNode() {
        SimpleKeywordNode node = new SimpleKeywordNode("alpha");
        SimpleKeywordNode next = new SimpleKeywordNode("beta");
        node.setNext(next);

        String result = node.toString();

        // No options, so there should be only two commas before the closing parenthesis
        assertTrue(result.startsWith("KeyWord(alpha,"));
        // Ensure the part before the next node does not contain a '[' character (which would indicate an options list)
        String beforeNext = result.substring(0, result.length() - next.toString().length());
        assertFalse(beforeNext.contains("["));

        // Next node's string must be appended
        assertTrue(result.endsWith(next.toString()));
    }
}
