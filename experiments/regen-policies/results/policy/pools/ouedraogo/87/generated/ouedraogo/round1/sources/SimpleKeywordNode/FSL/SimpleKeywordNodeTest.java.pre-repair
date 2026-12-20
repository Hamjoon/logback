package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class SimpleKeywordNodeTest {

    /** Helper to create a SimpleKeywordNode with a given value and optional FormatInfo. */
    private SimpleKeywordNode node(Object value, FormatInfo fmt) {
        SimpleKeywordNode n = new SimpleKeywordNode(value);
        if (fmt != null) {
            n.setFormatInfo(fmt);
        }
        return n;
    }

    @Test
    public void testGetAndSetOptions() {
        SimpleKeywordNode node = new SimpleKeywordNode("test");

        // initially null
        assertNull("options should be null initially", node.getOptions());

        List<String> opts = Arrays.asList("opt1", "opt2");
        node.setOptions(opts);
        assertEquals("options should be the list we set", opts, node.getOptions());

        // modify the original list to ensure node holds reference (no defensive copy)
        opts.set(0, "changed");
        assertEquals("node should reflect changes to the underlying list", opts, node.getOptions());
    }

    @Test
    public void testEqualsAndHashCode_SameValues_NoOptions() {
        FormatInfo fmt = new FormatInfo(); // assume default ctor exists
        SimpleKeywordNode n1 = node("keyword", fmt);
        SimpleKeywordNode n2 = node("keyword", fmt);

        // both have null optionList
        assertTrue("nodes with same value, formatInfo and null options must be equal", n1.equals(n2));
        assertTrue("symmetry", n2.equals(n1));
        assertEquals("equal objects must have same hashCode", n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testEqualsAndHashCode_DifferentOptionLists() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("kw");
        SimpleKeywordNode n2 = new SimpleKeywordNode("kw");

        n1.setOptions(Collections.singletonList("opt"));
        // n2 keeps optionList null

        assertFalse("nodes with different option lists must not be equal", n1.equals(n2));
        assertFalse("symmetry", n2.equals(n1));
    }

    @Test
    public void testEqualsAndHashCode_SameOptionLists() {
        SimpleKeywordNode n1 = new SimpleKeywordNode("kw");
        SimpleKeywordNode n2 = new SimpleKeywordNode("kw");

        List<String> opts = Collections.singletonList("opt");
        n1.setOptions(opts);
        n2.setOptions(opts); // same reference, same content

        assertTrue("nodes with identical option lists must be equal", n1.equals(n2));
        assertEquals("hashCodes must match for equal objects", n1.hashCode(), n2.hashCode());

        // change the list content – both nodes see the change because they share the list
        opts.set(0, "opt-modified");
        assertTrue("equality should still hold after mutating shared list", n1.equals(n2));
    }

    @Test
    public void testEquals_WithDifferentTypesAndNull() {
        SimpleKeywordNode node = new SimpleKeywordNode("kw");
        assertFalse("node should not be equal to null", node.equals(null));
        assertFalse("node should not be equal to a different class", node.equals("some string"));
    }

    @Test
    public void testToString_NoOptions() {
        SimpleKeywordNode node = new SimpleKeywordNode("myKey");
        // leave formatInfo as null (default)
        String expected = "KeyWord(myKey,null)";
        assertEquals("toString without options should match expected format", expected, node.toString());
    }

    @Test
    public void testToString_WithOptions() {
        SimpleKeywordNode node = new SimpleKeywordNode("myKey");
        node.setOptions(Arrays.asList("optA", "optB"));
        // formatInfo remains null
        String expected = "KeyWord(myKey, null,[optA, optB])";
        assertEquals("toString with options should include the option list", expected, node.toString());
    }

    @Test
    public void testToString_WithFormatInfoAndNextNode() {
        // Create a node that will be the 'next' node in the chain
        SimpleKeywordNode next = new SimpleKeywordNode("nextKey");
        next.setOptions(Collections.singletonList("nextOpt"));

        // Main node
        SimpleKeywordNode node = new SimpleKeywordNode("mainKey");
        node.setOptions(Collections.singletonList("mainOpt"));
        node.setFormatInfo(new FormatInfo()); // default formatInfo
        node.setNext(next); // set the next node

        // Expected string:
        //  - main node part: "KeyWord(mainKey, FormatInfo..., [mainOpt])"
        //  - printNext() will invoke next.toString()
        // Because we don't know the exact toString of FormatInfo, we rely on its default `toString()`
        // which for a freshly constructed object is typically something like "FormatInfo@<hash>"
        // Therefore we compare using contains rather than exact equality.

        String result = node.toString();
        assertThat("Result should contain main node representation",
                result, org.hamcrest.Matchers.containsString("KeyWord(mainKey,"));
        assertThat("Result should contain main options",
                result, org.hamcrest.Matchers.containsString("[mainOpt]"));
        assertThat("Result should contain the string representation of the next node",
                result, org.hamcrest.Matchers.containsString("KeyWord(nextKey,"));
        assertThat("Result should contain the next node's options",
                result, org.hamcrest.Matchers.containsString("[nextOpt]"));
    }
}
