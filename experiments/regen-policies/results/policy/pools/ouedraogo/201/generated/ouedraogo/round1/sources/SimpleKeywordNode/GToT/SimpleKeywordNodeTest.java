package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public class SimpleKeywordNodeTest {

    /* Helper to create a node with a given value and optional FormatInfo */
    private SimpleKeywordNode createNode(Object value, FormatInfo formatInfo) {
        SimpleKeywordNode node = new SimpleKeywordNode(value);
        if (formatInfo != null) {
            node.setFormatInfo(formatInfo);
        }
        return node;
    }

    /* ---------------------------------------------------------------------- */
    /*  getOptions / setOptions                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetAndGetOptions_NonNullList() {
        SimpleKeywordNode node = new SimpleKeywordNode("test");
        List<String> opts = new ArrayList<>();
        opts.add("opt1");
        opts.add("opt2");
        node.setOptions(opts);

        // getOptions should return the same instance (not a copy)
        assertSame("Returned list should be the same instance that was set", opts, node.getOptions());
    }

    @Test
    public void testSetAndGetOptions_Null() {
        SimpleKeywordNode node = new SimpleKeywordNode("test");
        node.setOptions(null);
        assertNull("Options should be null after setting null", node.getOptions());
    }

    @Test
    public void testSetOptions_EmptyAndWithNullElements() {
        SimpleKeywordNode node = new SimpleKeywordNode("test");
        List<String> empty = Collections.emptyList();
        node.setOptions(empty);
        assertEquals("Empty list should be stored correctly", empty, node.getOptions());

        List<String> withNull = new ArrayList<>();
        withNull.add(null);
        node.setOptions(withNull);
        assertEquals("List containing null should be stored unchanged", withNull, node.getOptions());
    }

    /* ---------------------------------------------------------------------- */
    /*  equals                                                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEquals_SameObject() {
        SimpleKeywordNode node = new SimpleKeywordNode("value");
        assertTrue("Object must be equal to itself", node.equals(node));
    }

    @Test
    public void testEquals_Null() {
        SimpleKeywordNode node = new SimpleKeywordNode("value");
        assertFalse("Node must not be equal to null", node.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        SimpleKeywordNode node = new SimpleKeywordNode("value");
        assertFalse("Node must not be equal to an object of another class", node.equals("some string"));
    }

    @Test
    public void testEquals_DifferentValue() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("value1");
        SimpleKeywordNode n2 = new SimpleKeywordNode("value2");
        assertFalse("Nodes with different values should not be equal", n1.equals(n2));
    }

    @Test
    public void testEquals_DifferentFormatInfo() {
        FormatInfo fmt1 = new FormatInfo(); // assume default ctor exists
        FormatInfo fmt2 = new FormatInfo();
        fmt2.setMinLength(5); // any difference

        SimpleKeywordNode n1 = createNode("value", fmt1);
        SimpleKeywordNode n2 = createNode("value", fmt2);

        assertFalse("Nodes with different FormatInfo should not be equal", n1.equals(n2));
    }

    @Test
    public void testEquals_OptionsNullVsEmpty() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("value");
        SimpleKeywordNode n2 = new SimpleKeywordNode("value");
        n2.setOptions(Collections.emptyList());

        // According to equals implementation, null != empty list
        assertFalse("null options list should not be equal to empty list", n1.equals(n2));
    }

    @Test
    public void testEquals_SameOptions() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("value");
        SimpleKeywordNode n2 = new SimpleKeywordNode("value");

        List<String> opts = new ArrayList<>();
        opts.add("a");
        opts.add("b");

        n1.setOptions(opts);
        n2.setOptions(new ArrayList<>(opts)); // a different list instance but same content

        assertTrue("Nodes with identical option contents must be equal", n1.equals(n2));
    }

    @Test
    public void testEquals_DifferentOptions() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("value");
        SimpleKeywordNode n2 = new SimpleKeywordNode("value");

        n1.setOptions(Collections.singletonList("a"));
        n2.setOptions(Collections.singletonList("b"));

        assertFalse("Nodes with different option contents must not be equal", n1.equals(n2));
    }

    /* ---------------------------------------------------------------------- */
    /*  hashCode                                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testHashCode_ConsistentWithEquals() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("value");
        SimpleKeywordNode n2 = new SimpleKeywordNode("value");

        List<String> opts = new ArrayList<>();
        opts.add("opt");
        n1.setOptions(opts);
        n2.setOptions(new ArrayList<>(opts));

        assertTrue("Equal objects must have same hashCode", n1.equals(n2));
        assertEquals("HashCodes must be equal for equal objects", n1.hashCode(), n2.hashCode());
    }

    /* ---------------------------------------------------------------------- */
    /*  toString                                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToString_NoOptions() {
        SimpleKeywordNode node = new SimpleKeywordNode("myKey");
        node.setFormatInfo(new FormatInfo()); // default formatInfo
        String result = node.toString();

        assertTrue("String must contain the keyword value", result.contains("myKey"));
        assertTrue("String must contain formatInfo (its toString) ", result.contains(node.getFormatInfo().toString()));
        assertFalse("String must NOT contain a trailing comma before ')'", result.matches(".*," + "\\)"));
        assertTrue("String must start with KeyWord(", result.startsWith("KeyWord("));
    }

    @Test
    public void testToString_WithOptions() {
        SimpleKeywordNode node = new SimpleKeywordNode("myKey");
        node.setFormatInfo(new FormatInfo());
        List<String> opts = new ArrayList<>();
        opts.add("opt1");
        opts.add("opt2");
        node.setOptions(opts);

        String result = node.toString();

        assertTrue("Result must contain the keyword value", result.contains("myKey"));
        assertTrue("Result must contain the option list", result.contains(opts.toString()));
        // Ensure the formatInfo is also present
        assertTrue("Result must contain formatInfo", result.contains(node.getFormatInfo().toString()));
    }

    @Test
    public void testToString_WithEmptyOptions() {
        SimpleKeywordNode node = new SimpleKeywordNode("emptyOpts");
        node.setFormatInfo(new FormatInfo());
        node.setOptions(Collections.emptyList());

        String result = node.toString();

        // Empty list should be printed as [] and still be part of the string
        assertTrue("Result must contain empty option list []", result.contains("[]"));
    }

    @Test
    public void testToString_WithNextNode() {
        SimpleKeywordNode first = new SimpleKeywordNode("first");
        SimpleKeywordNode second = new SimpleKeywordNode("second");
        first.setNext(second); // Node.setNext is public in superclass

        String result = first.toString();

        // The toString of the first node should contain the toString of the next node
        assertTrue("Result should contain the string representation of the next node", result.contains(second.toString()));
    }
}
