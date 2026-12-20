package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_markStartOfNamedDependee_26_STest {

    @Test
    public void testMarkStartOfNamedDependee() throws Exception {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: mark the start of a named dependee
        String dependeeName = "myDependee";
        mic.markStartOfNamedDependee(dependeeName);

        // Assert: the internal map that tracks named dependees now contains the key
        Field field = ModelInterpretationContext.class.getDeclaredField("namedDependees");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Model> namedDependees = (Map<String, Model>) field.get(mic);

        assertNotNull("The internal namedDependees map should be instantiated", namedDependees);
        assertTrue("namedDependees should contain the key after markStartOfNamedDependee",
                namedDependees.containsKey(dependeeName));
        // At this point the value is expected to be null (the actual Model will be set later)
        assertNull("The value associated with the named dependee should be null until resolved",
                namedDependees.get(dependeeName));
    }
}
