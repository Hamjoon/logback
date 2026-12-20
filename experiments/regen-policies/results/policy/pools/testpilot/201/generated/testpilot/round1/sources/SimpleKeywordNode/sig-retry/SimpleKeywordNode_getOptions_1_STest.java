package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Tests for {@link SimpleKeywordNode#getOptions()}.
 */
public class SimpleKeywordNode_getOptions_1_STest {

    @Test
    public void testGetOptions() throws Exception {
        // Prepare a mutable list of options
        List<String> expectedOptions = new ArrayList<>(Arrays.asList("optA", "optB", "optC"));

        // SimpleKeywordNode does not expose a public constructor that takes the options list directly.
        // It only has a (int type, String keyword) constructor; the options are set later via the
        // package‑private setOptions(List<String>) method.  Both the constructor and the setter are
        // accessed via reflection.
        Constructor<SimpleKeywordNode> ctor =
                SimpleKeywordNode.class.getDeclaredConstructor(int.class, String.class);
        ctor.setAccessible(true);

        // Use the Node.SIMPLE_KEYWORD constant as the node type (any int would work for this test)
        SimpleKeywordNode node = ctor.newInstance(Node.SIMPLE_KEYWORD, "testKeyword");

        // Set the options list using the package‑private setOptions method.
        Method setOptions = SimpleKeywordNode.class.getDeclaredMethod("setOptions", List.class);
        setOptions.setAccessible(true);
        setOptions.invoke(node, expectedOptions);

        // Verify that getOptions returns the same list instance (or at least an equal list)
        List<String> actualOptions = node.getOptions();

        // The contract of SimpleKeywordNode#getOptions is to return the list supplied at construction.
        // Therefore we check both identity and content.
        assertSame(
                "The returned options list should be the same instance supplied at construction",
                expectedOptions, actualOptions);
        assertEquals(
                "The returned options list should contain the expected elements in order",
                expectedOptions, actualOptions);
    }
}
