package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_markStartOfNamedDependee_24_STest {

    @Test
    public void testMarkStartOfNamedDependee() throws Exception {
        // Arrange – create a fresh ModelInterpretationContext with a simple Context implementation
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act – mark the start of a named dependee for the first time
        mic.markStartOfNamedDependee("myDep");

        // Use reflection to obtain the internal map that tracks start counts
        Field mapField = ModelInterpretationContext.class.getDeclaredField("namedDependeeStack");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Integer> namedDependeeStack = (Map<String, Integer>) mapField.get(mic);

        // Assert – the map should contain the entry with a count of 1
        assertNotNull("namedDependeeStack should not be null", namedDependeeStack);
        assertEquals("Count for 'myDep' should be 1 after first markStart", Integer.valueOf(1), namedDependeeStack.get("myDep"));

        // Act – mark the start of the same named dependee a second time
        mic.markStartOfNamedDependee("myDep");

        // Assert – the count should have been incremented to 2
        assertEquals("Count for 'myDep' should be 2 after second markStart", Integer.valueOf(2), namedDependeeStack.get("myDep"));
    }
}
