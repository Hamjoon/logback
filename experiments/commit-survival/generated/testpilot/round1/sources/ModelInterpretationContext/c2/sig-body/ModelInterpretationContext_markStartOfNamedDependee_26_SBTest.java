package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collection;

import static org.junit.Assert.*;

public class ModelInterpretationContext_markStartOfNamedDependee_26_SBTest {

    @Test
    public void testMarkStartOfNamedDependee() throws Exception {
        // Arrange: create a minimal ModelInterpretationContext instance
        Context context = new ContextBase();
        Model model = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(context, model);

        // Use reflection to obtain the private collection that stores started dependees
        Field startedDependeesField = ModelInterpretationContext.class.getDeclaredField("startedDependees");
        startedDependeesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<String> startedDependees = (Collection<String>) startedDependeesField.get(mic);

        // Pre‑condition: the collection should be empty
        assertTrue("startedDependees should be empty before the call", startedDependees.isEmpty());

        // Act: invoke the method under test
        String dependeeName = "myDependee";
        mic.markStartOfNamedDependee(dependeeName);

        // Assert: the name must now be present in the collection
        assertTrue("startedDependees should contain the name after markStartOfNamedDependee",
                startedDependees.contains(dependeeName));
    }
}
