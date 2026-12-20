package ch.qos.logback.core.pattern.parser;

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
        // The list we expect the node to return.
        List<String> expectedOptions = Arrays.asList("opt1", "opt2", "opt3");

        // -----------------------------------------------------------------
        // Find a constructor that accepts a List (the options) – the exact
        // signature of SimpleKeywordNode has changed across Logback versions.
        // We therefore create a generic argument array that supplies sensible
        // default values for the other parameters (int → 0, String → "kw",
        // any other reference type → null).
        // -----------------------------------------------------------------
        SimpleKeywordNode node = null;
        for (Constructor<?> ctor : SimpleKeywordNode.class.getDeclaredConstructors()) {
            Class<?>[] paramTypes = ctor.getParameterTypes();

            // Look for a List parameter (the options list).
            int listIdx = -1;
            for (int i = 0; i < paramTypes.length; i++) {
                if (List.class.isAssignableFrom(paramTypes[i])) {
                    listIdx = i;
                    break;
                }
            }
            if (listIdx == -1) {
                continue;               // this ctor does not accept a List – skip
            }

            // Build the argument array.
            Object[] args = new Object[paramTypes.length];
            for (int i = 0; i < paramTypes.length; i++) {
                Class<?> p = paramTypes[i];
                if (i == listIdx) {
                    args[i] = expectedOptions;                     // the options list
                } else if (p == int.class || p == Integer.class) {
                    args[i] = 0;                                   // dummy int
                } else if (p == long.class || p == Long.class) {
                    args[i] = 0L;                                  // dummy long
                } else if (p == boolean.class || p == Boolean.class) {
                    args[i] = false;                               // dummy boolean
                } else if (p == String.class) {
                    args[i] = "dummyKeyword";                      // dummy string
                } else {
                    args[i] = null;                                // fallback
                }
            }

            // Try to instantiate.
            ctor.setAccessible(true);
            Object instance = ctor.newInstance(args);
            if (instance instanceof SimpleKeywordNode) {
                node = (SimpleKeywordNode) instance;
                break;
            }
        }

        // -----------------------------------------------------------------
        // Verify that we managed to create an instance.
        // -----------------------------------------------------------------
        assertNotNull("Failed to instantiate SimpleKeywordNode via reflection", node);

        // -----------------------------------------------------------------
        // Exercise the method under test.
        // -----------------------------------------------------------------
        List<String> actualOptions = node.getOptions();

        // -----------------------------------------------------------------
        // Assert that the returned list is exactly the one supplied at
        // construction time.
        // -----------------------------------------------------------------
        assertEquals("The options returned by getOptions() differ from the expected list",
                     expectedOptions, actualOptions);
    }
}
