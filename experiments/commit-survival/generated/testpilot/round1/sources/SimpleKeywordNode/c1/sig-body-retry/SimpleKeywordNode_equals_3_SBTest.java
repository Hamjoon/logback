package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

/**
 * Fixed version of the generated test. The original test tried to use a
 * non‑existent constructor {@code SimpleKeywordNode(int, String, List<String>)}
 * which caused compilation errors.  The real {@code SimpleKeywordNode} class
 * only provides the constructors {@code SimpleKeywordNode(Object)} and
 * {@code SimpleKeywordNode(int, Object)}.  After constructing an instance with
 * the available constructor we inject the option list via reflection – the
 * field is named {@code optionList} in the Logback source code.
 *
 * The test now verifies the {@code equals} contract for:
 * <ul>
 *   <li>identical nodes (same type, keyword and option list)</li>
 *   <li>different option lists</li>
 *   <li>different token types (super‑class fields)</li>
 *   <li>null and unrelated object comparisons</li>
 * </ul>
 */
public class SimpleKeywordNode_equals_3_SBTest {

    /** Helper that injects the option list into a {@link SimpleKeywordNode} instance. */
    private static void setOptionList(SimpleKeywordNode node, List<String> options) {
        try {
            Field f = SimpleKeywordNode.class.getDeclaredField("optionList");
            f.setAccessible(true);
            f.set(node, options);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to set optionList on SimpleKeywordNode", e);
        }
    }

    @Test
    public void testEquals() {
        // option lists that are equal
        List<String> optsA = Arrays.asList("opt1", "opt2");
        List<String> optsB = Arrays.asList("opt1", "opt2");
        // option list that differs
        List<String> optsC = Arrays.asList("opt1", "different");

        // nodes with identical type, keyword and option list
        SimpleKeywordNode node1 = new SimpleKeywordNode(1, "keyword");
        SimpleKeywordNode node2 = new SimpleKeywordNode(1, "keyword");
        setOptionList(node1, optsA);
        setOptionList(node2, optsB);

        // node with a different option list
        SimpleKeywordNode node3 = new SimpleKeywordNode(1, "keyword");
        setOptionList(node3, optsC);

        // node with a different token type (super.equals should fail)
        SimpleKeywordNode node4 = new SimpleKeywordNode(2, "keyword");
        setOptionList(node4, optsA);

        // equal when all relevant fields match
        assertTrue(node1.equals(node2));

        // not equal when option lists differ
        assertFalse(node1.equals(node3));

        // not equal when the superclass fields differ (different type)
        assertFalse(node1.equals(node4));

        // not equal to null
        assertFalse(node1.equals(null));

        // not equal to an object of a different class
        assertFalse(node1.equals("some string"));
    }
}
