package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_isNamedDependeeStarted_27_STest {

    @Test
    public void testIsNamedDependeeStarted() throws Exception {
        // Create a minimal Context required by the ModelInterpretationContext constructor
        Context context = new ContextBase();

        // Initialise the ModelInterpretationContext with the created Context
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Use reflection to reach the internal map that stores the started state.
        // The field name in the current Logback source is "namedDependeeStarted".
        Field mapField = ModelInterpretationContext.class.getDeclaredField("namedDependeeStarted");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Boolean> startedMap = (Map<String, Boolean>) mapField.get(mic);

        // Populate the map with a started and a not‑started entry
        startedMap.put("startedDep", Boolean.TRUE);
        startedMap.put("notStartedDep", Boolean.FALSE);

        // Verify that the method reports the correct state
        assertTrue("Dependee that was marked started should return true",
                mic.isNamedDependeeStarted("startedDep"));
        assertFalse("Dependee that was marked not started should return false",
                mic.isNamedDependeeStarted("notStartedDep"));
        assertFalse("Unknown dependees should be reported as not started",
                mic.isNamedDependeeStarted("unknownDep"));
    }
}
