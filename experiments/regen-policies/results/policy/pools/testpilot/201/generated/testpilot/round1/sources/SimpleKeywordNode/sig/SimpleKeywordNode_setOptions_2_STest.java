package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SimpleKeywordNode#setOptions(java.util.List)}.
 */
public class SimpleKeywordNode_setOptions_2_STest {

    @Test
    public void testSetOptions() {
        // create a node – the concrete type of the first argument (type) is not important for this test
        SimpleKeywordNode node = new SimpleKeywordNode(0, "myKeyword");

        // prepare a mutable list of options
        List<String> originalOptions = new ArrayList<>();
        originalOptions.add("first");
        originalOptions.add("second");

        // set the options on the node
        node.setOptions(originalOptions);

        // the node should expose the same list instance (no defensive copy)
        assertSame("The options list should be the same instance that was passed to setOptions",
                originalOptions, node.getOptions());

        // verify the content of the list is as expected
        assertEquals("The options list should contain exactly two elements", 2, node.getOptions().size());
        assertEquals("first", node.getOptions().get(0));
        assertEquals("second", node.getOptions().get(1));

        // mutate the original list after it has been set and ensure the node reflects the change
        originalOptions.add("third");
        assertEquals("After mutating the original list, the node's options should reflect the change",
                3, node.getOptions().size());
        assertEquals("third", node.getOptions().get(2));

        // finally, verify that setting a null list results in a null options reference
        node.setOptions(null);
        assertNull("Setting null should result in a null options list", node.getOptions());
    }
}
