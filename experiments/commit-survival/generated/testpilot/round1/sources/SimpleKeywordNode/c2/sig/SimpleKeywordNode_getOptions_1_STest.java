package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link SimpleKeywordNode#getOptions()}.
 */
public class SimpleKeywordNode_getOptions_1_STest {

    @Test
    public void testGetOptions() throws Exception {
        // Prepare a list of options that we expect to be returned.
        List<String> expectedOptions = Arrays.asList("opt1", "opt2", "opt3");

        // Try to locate a suitable constructor via reflection.
        SimpleKeywordNode node = null;
        for (Constructor<?> ctor : SimpleKeywordNode.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();

            // Constructors in Logback vary between versions:
            //  - (String keyword, List<String> options)
            //  - (int type, String keyword, List<String> options)
            if (params.length == 2 && List.class.isAssignableFrom(params[1])) {
                ctor.setAccessible(true);
                node = (SimpleKeywordNode) ctor.newInstance("dummyKeyword", expectedOptions);
                break;
            } else if (params.length == 3 && List.class.isAssignableFrom(params[2])) {
                ctor.setAccessible(true);
                node = (SimpleKeywordNode) ctor.newInstance(0, "dummyKeyword", expectedOptions);
                break;
            }
        }

        // Ensure we managed to create an instance.
        assertNotNull("Failed to instantiate SimpleKeywordNode via reflection", node);

        // Invoke the method under test.
        List<String> actualOptions = node.getOptions();

        // Verify that the returned list matches the one supplied at construction.
        assertEquals("The options returned by getOptions() differ from the expected list",
                     expectedOptions, actualOptions);
    }
}
