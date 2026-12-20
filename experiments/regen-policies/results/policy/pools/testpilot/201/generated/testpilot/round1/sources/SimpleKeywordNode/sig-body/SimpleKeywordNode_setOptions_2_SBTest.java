package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

public class SimpleKeywordNode_setOptions_2_SBTest {

    @Test
    public void testSetOptions() {
        // create a node – the concrete constructor in Logback takes a type and a keyword
        SimpleKeywordNode node = new SimpleKeywordNode(0, "myKeyword");

        // first, set a non‑null list and verify the internal field is the same instance
        List<String> opts = new ArrayList<>();
        opts.add("opt1");
        opts.add("opt2");
        node.setOptions(opts);

        try {
            Field optionField = SimpleKeywordNode.class.getDeclaredField("optionList");
            optionField.setAccessible(true);
            Object stored = optionField.get(node);
            assertSame("The option list should be stored unchanged", opts, stored);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access optionList field via reflection: " + e);
        }

        // second, set null and verify the field becomes null
        node.setOptions(null);
        try {
            Field optionField = SimpleKeywordNode.class.getDeclaredField("optionList");
            optionField.setAccessible(true);
            assertNull("The option list should be null after setting null", optionField.get(node));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access optionList field via reflection: " + e);
        }
    }
}
