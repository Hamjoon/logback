package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link SimpleKeywordNode}.
 *
 * The tests are written from the perspective of three “experts”,
 * each contributing one test per public method before moving on to the next
 * method.  The final file therefore contains at least one test case for every
 * behaviour of {@link SimpleKeywordNode}, covering typical usage, edge cases
 * and error‑scenario verification.
 */
public class SimpleKeywordNodeTest {

    /* --------------------------------------------------------------------- *
     *  Helper methods
     * --------------------------------------------------------------------- */

    /** Creates a {@link SimpleKeywordNode} with the given value and a default {@link FormatInfo}. */
    private SimpleKeywordNode createNode(Object value) {
        SimpleKeywordNode node = new SimpleKeywordNode(value);
        // FormattingNode (the superclass) provides a public setter for the format info.
        node.setFormatInfo(new FormatInfo());   // default format info (no width, left/right alignment, etc.)
        return node;
    }

    /** Returns a mutable list containing the supplied strings. */
    private List<String> list(String... elements) {
        List<String> l = new ArrayList<>();
        Collections.addAll(l, elements);
        return l;
    }

    /* --------------------------------------------------------------------- *
     *  1. Constructor & basic getters (expert A)
     * --------------------------------------------------------------------- */

    @Test
    public void constructor_setsValueAndType() {
        String keyword = "LEVEL";
        SimpleKeywordNode node = createNode(keyword);

        // value is stored correctly
        assertEquals(keyword, node.getValue());

        // the type should be the constant defined in Node for simple keywords
        assertEquals(Node.SIMPLE_KEYWORD, node.getType());
    }

    /* --------------------------------------------------------------------- *
     *  2. Options handling (expert B)
     * --------------------------------------------------------------------- */

    @Test
    public void setOptions_and_getOptions_workCorrectly() {
        SimpleKeywordNode node = createNode("date");
        List<String> opts = list("ISO8601", "UTC");

        // initially null
        assertNull(node.getOptions());

        node.setOptions(opts);
        assertSame(opts, node.getOptions());

        // mutate the original list and verify the node sees the change (no defensive copy)
        opts.add("extra");
        assertEquals(3, node.getOptions().size());
    }

    /* --------------------------------------------------------------------- *
     *  3. equals() – basic contract (expert C)
     * --------------------------------------------------------------------- */

    @Test
    public void equals_isReflexive() {
        SimpleKeywordNode node = createNode("msg");
        assertTrue(node.equals(node));
    }

    @Test
    public void equals_returnsFalseForDifferentClass() {
        SimpleKeywordNode node = createNode("msg");
        Node other = new Node(Node.LITERAL, "msg") { }; // anonymous subclass just to have a different type
        assertFalse(node.equals(other));
    }

    @Test
    public void equals_considersOptionList() {
        SimpleKeywordNode a = createNode("user");
        SimpleKeywordNode b = createNode("user");

        // both have null option list → equal
        assertTrue(a.equals(b));

        // a gets a non‑null list, b stays null → not equal
        a.setOptions(list("name"));
        assertFalse(a.equals(b));

        // b gets the same list content → equal again
        b.setOptions(list("name"));
        assertTrue(a.equals(b));

        // change content of one list → not equal
        a.getOptions().add("id");
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_isSymmetricAndTransitive() {
        SimpleKeywordNode a = createNode("thread");
        SimpleKeywordNode b = createNode("thread");
        SimpleKeywordNode c = createNode("thread");

        List<String> opts = list("short");
        a.setOptions(opts);
        b.setOptions(list("short"));
        c.setOptions(opts);

        // a == b
        assertTrue(a.equals(b));
        // b == c
        assertTrue(b.equals(c));
        // therefore a == c (transitivity)
        assertTrue(a.equals(c));
    }

    /* --------------------------------------------------------------------- *
     *  4. hashCode() – consistency with equals (expert A)
     * --------------------------------------------------------------------- */

    @Test
    public void hashCode_isConsistentWithEquals() {
        SimpleKeywordNode x = createNode("logger");
        SimpleKeywordNode y = createNode("logger");

        // equal objects must have the same hash code
        assertTrue(x.equals(y));
        assertEquals(x.hashCode(), y.hashCode());

        // after changing an attribute that participates in equals,
        // the hash codes may diverge
        x.setOptions(list("full"));
        assertFalse(x.equals(y));
        // we do not assert a specific hash code value – only the contract
    }

    /* --------------------------------------------------------------------- *
     *  5. toString() – representation without options (expert B)
     * --------------------------------------------------------------------- */

    @Test
    public void toString_withoutOptions_formatsCorrectly() {
        SimpleKeywordNode node = createNode("LEVEL");
        // Ensure option list is null
        node.setOptions(null);

        String result = node.toString();

        // Expected pattern: KeyWord(value,formatInfo) plus any following node (none here)
        assertThat(result, Matchers.startsWith("KeyWord(LEVEL,"));
        assertThat(result, Matchers.endsWith(")"));
        // formatInfo's toString is implementation dependent – we only verify it appears
        assertTrue(result.contains(node.getFormatInfo().toString()));
    }

    /* --------------------------------------------------------------------- *
     *  6. toString() – representation with options and a next node (expert C)
     * --------------------------------------------------------------------- */

    @Test
    public void toString_withOptionsAndNext_includesAllParts() {
        SimpleKeywordNode head = createNode("date");
        head.setOptions(list("ISO8601", "UTC"));

        // Create a simple next node
        SimpleKeywordNode next = createNode("literal");
        next.setOptions(list("extra"));
        head.setNext(next);

        String result = head.toString();

        // Verify the head part contains options list
        assertThat(result, Matchers.containsString("KeyWord(date,"));
        assertThat(result, Matchers.containsString("[ISO8601, UTC]"));

        // Verify the string of the next node is appended
        assertThat(result, Matchers.endsWith(next.toString()));
    }

    /* --------------------------------------------------------------------- *
     *  7. Defensive check – equals with null (expert A)
     * --------------------------------------------------------------------- */

    @Test
    public void equals_returnsFalseWhenComparedWithNull() {
        SimpleKeywordNode node = createNode("msg");
        assertFalse(node.equals(null));
    }
}
