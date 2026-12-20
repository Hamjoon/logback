package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests for {@link ModelInterpretationContext#isNamedDependeeStarted(String)}.
 */
public class ModelInterpretationContext_isNamedDependeeStarted_25_STest {

    @Test
    public void testIsNamedDependeeStarted() throws Exception {
        // Create a fresh context instance using the required Context constructor.
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Locate a Set<String> field inside ModelInterpretationContext that holds the
        // started named dependents. The exact field name is an implementation detail,
        // so we search for the first Set field we can find.
        Field startedSetField = null;
        for (Field f : ModelInterpretationContext.class.getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())) {
                startedSetField = f;
                break;
            }
        }
        assertNotNull("Unable to locate a Set field in ModelInterpretationContext", startedSetField);

        // Prepare a Set with a known name and inject it into the context.
        Set<String> startedNames = new HashSet<>();
        startedNames.add("myDependee");
        startedSetField.setAccessible(true);
        startedSetField.set(mic, startedNames);

        // Positive case – the name we added should be reported as started.
        assertTrue("The named dependee that was added should be reported as started",
                mic.isNamedDependeeStarted("myDependee"));

        // Negative case – a name that was never added must be reported as not started.
        assertFalse("A name that was never added must be reported as not started",
                mic.isNamedDependeeStarted("unknownDependee"));
    }
}
