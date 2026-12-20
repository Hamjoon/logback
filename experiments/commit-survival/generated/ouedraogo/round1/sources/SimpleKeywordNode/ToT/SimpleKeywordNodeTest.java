package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link SimpleKeywordNode}.
 *
 * The tests cover:
 *   • getters / setters for the {@code optionList}
 *   • {@code equals(Object)} with all relevant branches
 *   • {@code hashCode()} consistency with {@code equals}
 *   • {@code toString()} for both “no‑options” and “with‑options” states
 *
 * Only the public API that is visible in the supplied source files is used.
 * No external mocking frameworks or subclassing of library classes are employed.
 */
public class SimpleKeywordNodeTest {

    /** Helper to create a node with a given value and a {@code null} {@link FormatInfo}. */
    private SimpleKeywordNode createNode(Object value) {
        SimpleKeywordNode node = new SimpleKeywordNode(value);
        // Force the inherited {@code formatInfo} field to {@code null} so that
        // the string representation is deterministic and does not depend on
        // Logback's internal {@code FormatInfo#toString()} implementation.
        node.setFormatInfo(null);
        return node;
    }

    /* --------------------------------------------------------------------- */
    /*  getOptions / setOptions                                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSetOptions() {
        SimpleKeywordNode node = createNode("keyword");

        // initially the option list must be {@code null}
        assertNull("Option list should be null after construction", node.getOptions());

        // set a non‑empty list and verify getter returns the same instance
        List<String> opts = Arrays.asList("opt1", "opt2");
        node.setOptions(opts);
        assertSame("Getter should return the same list instance set via setter",
                opts, node.getOptions());

        // replace with an empty list
        List<String> empty = Collections.emptyList();
        node.setOptions(empty);
        assertEquals("Getter should return the empty list after replacement",
                empty, node.getOptions());

        // finally reset to {@code null}
        node.setOptions(null);
        assertNull("Option list should be null after resetting", node.getOptions());
    }

    /* --------------------------------------------------------------------- */
    /*  equals(Object) – exhaustive branch coverage                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEquals_SameInstance() {
        SimpleKeywordNode node = createNode("same");
        assertTrue("An object must be equal to itself", node.equals(node));
    }

    @Test
    public void testEquals_Null() {
        SimpleKeywordNode node = createNode("null");
        assertFalse("A node must not be equal to null", node.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        SimpleKeywordNode node = createNode("diffClass");
        Node other = new Node(Node.SIMPLE_KEYWORD, "diffClass") { };
        // The anonymous subclass of Node mimics a different type; equals must be false.
        assertFalse("SimpleKeywordNode must not be equal to a plain Node", node.equals(other));
    }

    @Test
    public void testEquals_DifferentValue() {
        SimpleKeywordNode node1 = createNode("value1");
        SimpleKeywordNode node2 = createNode("value2");
        assertFalse("Nodes with different values must not be equal", node1.equals(node2));
    }

    @Test
    public void testEquals_SameValue_DifferentOptions() {
        SimpleKeywordNode node1 = createNode("key");
        SimpleKeywordNode node2 = createNode("key");

        node1.setOptions(Arrays.asList("optA"));
        node2.setOptions(Arrays.asList("optB"));
        assertFalse("Nodes with same value but different options must not be equal",
                node1.equals(node2));
    }

    @Test
    public void testEquals_SameValue_SameOptions() {
        SimpleKeywordNode node1 = createNode("key");
        SimpleKeywordNode node2 = createNode("key");

        List<String> opts = Arrays.asList("opt1", "opt2");
        node1.setOptions(opts);
        node2.setOptions(opts);
        assertTrue("Nodes with identical value and identical option list must be equal",
                node1.equals(node2));
    }

    @Test
    public void testEquals_SameValue_BothOptionsNull() {
        SimpleKeywordNode node1 = createNode("key");
        SimpleKeywordNode node2 = createNode("key");
        // both option lists are left as {@code null}
        assertTrue("Nodes with same value and both option lists null must be equal",
                node1.equals(node2));
    }

    @Test
    public void testEquals_SameValue_OneOptionNull() {
        SimpleKeywordNode node1 = createNode("key");
        SimpleKeywordNode node2 = createNode("key");
        node2.setOptions(Collections.singletonList("opt"));
        assertFalse("If only one node has a non‑null option list, equality must be false",
                node1.equals(node2));
    }

    /* --------------------------------------------------------------------- */
    /*  hashCode – must be consistent with equals                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHashCode_ConsistencyWithEquals() {
        SimpleKeywordNode a = createNode("hash");
        SimpleKeywordNode b = createNode("hash");
        assertTrue("Objects that are equal must have equal hash codes", a.equals(b));
        assertEquals("Hash codes must match for equal objects", a.hashCode(), b.hashCode());

        // change a mutable property (options) and verify contract still holds
        a.setOptions(Arrays.asList("opt"));
        b.setOptions(Arrays.asList("opt"));
        assertTrue("After mutating to identical state, objects must remain equal", a.equals(b));
        assertEquals("Hash codes must still match after mutation", a.hashCode(), b.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /*  toString – both branches (options null / non‑null)                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToString_NoOptions() {
        SimpleKeywordNode node = createNode("myKeyword");
        // No options set → optionList == null
        String expected = "KeyWord(myKeyword,null)";
        assertEquals("toString without options must match expected format",
                expected, node.toString());
    }

    @Test
    public void testToString_WithOptions() {
        SimpleKeywordNode node = createNode("myKeyword");
        List<String> opts = Arrays.asList("first", "second");
        node.setOptions(opts);

        // Expected format: KeyWord(value, formatInfo, [opt1, opt2])
        // Since we forced formatInfo to {@code null}, its textual representation is "null".
        String expected = "KeyWord(myKeyword, null," + opts.toString() + ")";
        assertEquals("toString with options must include the option list",
                expected, node.toString());
    }

    @Test
    public void testToString_WithNextNode() {
        // Build a small chain: node -> nextNode
        SimpleKeywordNode node = createNode("first");
        SimpleKeywordNode next = createNode("second");
        node.setNext(next); // inherited from Node

        // The underlying {@code printNext()} method concatenates the next node's
        // {@code toString()} representation. For a chain of two nodes the result
        // should be the first node's string followed directly by the second's.
        String expectedFirst = "KeyWord(first,null)";
        String expectedSecond = "KeyWord(second,null)";
        String expected = expectedFirst + expectedSecond;

        assertEquals("toString must include the string representation of the next node",
                expected, node.toString());
    }
}
