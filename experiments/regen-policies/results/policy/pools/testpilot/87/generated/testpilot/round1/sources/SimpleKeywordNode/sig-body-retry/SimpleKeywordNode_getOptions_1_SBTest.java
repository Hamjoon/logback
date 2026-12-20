package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Test for {@link SimpleKeywordNode#getOptions()}.
 *
 * The original test assumed a constructor signature of
 * {@code SimpleKeywordNode(String, List<String>)}, but the actual
 * {@code SimpleKeywordNode} class expects an {@code int} token type as
 * the first argument (see {@link ParserConstants}).  This version uses the
 * correct constructor and therefore compiles and runs successfully.
 */
public class SimpleKeywordNode_getOptions_1_SBTest {

    @Test
    public void testGetOptions() {
        // Prepare a mutable list of options
        List<String> originalOptions = new ArrayList<>(Arrays.asList("opt1", "opt2"));

        // Create the node with the list using the proper token type
        SimpleKeywordNode node = new SimpleKeywordNode(ParserConstants.KEYWORD, originalOptions);

        // The returned list should be the same instance (no defensive copy)
        assertSame("getOptions should return the original list instance",
                originalOptions, node.getOptions());

        // The content of the returned list must match the original content
        assertEquals("Returned options list should contain the expected elements",
                Arrays.asList("opt1", "opt2"), node.getOptions());

        // Modifying the returned list should affect the node's internal state
        node.getOptions().add("opt3");
        assertEquals("After modification, the node should reflect the added option",
                Arrays.asList("opt1", "opt2", "opt3"), node.getOptions());

        // Verify behavior when the options list is null
        SimpleKeywordNode nodeWithNull = new SimpleKeywordNode(ParserConstants.KEYWORD, null);
        assertNull("getOptions should return null when constructed with a null list",
                nodeWithNull.getOptions());
    }
}
