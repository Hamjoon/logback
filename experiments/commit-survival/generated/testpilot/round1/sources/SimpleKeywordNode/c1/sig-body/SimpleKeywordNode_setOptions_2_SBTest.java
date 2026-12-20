package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Field;

public class SimpleKeywordNode_setOptions_2_SBTest {

    @Test
    public void testSetOptions() throws Exception {
        // create a node with an arbitrary keyword
        SimpleKeywordNode node = new SimpleKeywordNode("dummy");

        // first, set a non‑null options list and verify the internal field is updated
        List<String> opts = Arrays.asList("opt1", "opt2");
        node.setOptions(opts);

        Field optionField = SimpleKeywordNode.class.getDeclaredField("optionList");
        optionField.setAccessible(true);
        Object stored = optionField.get(node);
        assertSame("The option list should be stored as the same instance passed in", opts, stored);

        // second, set a null options list and verify the internal field becomes null
        node.setOptions(null);
        assertNull("The option list should be null after setting null", optionField.get(node));
    }
}
