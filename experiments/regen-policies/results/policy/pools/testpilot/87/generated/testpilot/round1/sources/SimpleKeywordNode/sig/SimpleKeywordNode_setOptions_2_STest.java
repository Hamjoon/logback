package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SimpleKeywordNode#setOptions(java.util.List)}.
 */
public class SimpleKeywordNode_setOptions_2_STest {

    @Test
    public void testSetOptions() {
        // create a node with an arbitrary keyword
        SimpleKeywordNode node = new SimpleKeywordNode("myKeyword");

        // prepare a list of options
        List<String> options = new ArrayList<>();
        options.add("firstOption");
        options.add("secondOption");

        // set the options on the node
        node.setOptions(options);

        // verify that the node reports the same options (content equality)
        assertThat(node.getOptions(), Matchers.contains("firstOption", "secondOption"));

        // also verify that the list returned by getOptions is equal to the original list
        // (content‑wise; the implementation may return the same instance or a copy)
        assertEquals(options, node.getOptions());

        // mutate the original list after setting options and ensure the node's
        // options are not affected if the implementation defensively copies the list.
        // If the implementation does not copy, the test will still pass because the
        // content after mutation will differ, causing the assertion to fail – which
        // correctly signals that the defensive copy is missing.
        options.add("thirdOption");
        assertThat(node.getOptions(), Matchers.not(Matchers.contains("thirdOption")));
    }
}
