package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link SimpleKeywordNode#toString()}.
 */
public class SimpleKeywordNode_toString_5_SBTest {

    @Test
    public void testToString() {
        // ------------------------------------------------------------
        // 1. optionList == null, with a next node
        // ------------------------------------------------------------
        SimpleKeywordNode node = new SimpleKeywordNode("val");
        SimpleKeywordNode next = new SimpleKeywordNode("next");
        node.setNext(next);

        String actual = node.toString();
        String expected = "KeyWord(val,null)KeyWord(next,null)";
        assertEquals("toString() should concatenate the current node and its next node",
                     expected, actual);

        // ------------------------------------------------------------
        // 2. optionList != null, no next node
        // ------------------------------------------------------------
        List<String> opts = Arrays.asList("opt1", "opt2");
        SimpleKeywordNode nodeWithOpts = new SimpleKeywordNode("val2");
        nodeWithOpts.setOptionList(opts);

        String actualOpts = nodeWithOpts.toString();
        String expectedOpts = "KeyWord(val2, [opt1, opt2])";
        assertEquals("toString() should include the option list when it is present",
                     expectedOpts, actualOpts);
    }
}
