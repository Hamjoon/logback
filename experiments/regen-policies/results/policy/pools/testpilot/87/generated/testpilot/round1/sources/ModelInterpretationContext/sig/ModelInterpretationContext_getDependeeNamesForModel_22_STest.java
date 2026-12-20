package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getDependeeNamesForModel_22_STest {

    @Test
    public void testGetDependeeNamesForModel() {
        // Arrange: create a fresh interpretation context and a mock Model
        ModelInterpretationContext mic = new ModelInterpretationContext();
        Model modelA = Mockito.mock(Model.class);
        Model modelB = Mockito.mock(Model.class);

        // Act: register a few dependee names for modelA
        mic.addDependeeNameForModel(modelA, "appender-1");
        mic.addDependeeNameForModel(modelA, "appender-2");

        // Also register a dependee for a different model to ensure isolation
        mic.addDependeeNameForModel(modelB, "logger-1");

        // Retrieve the lists
        List<String> dependeesForA = mic.getDependeeNamesForModel(modelA);
        List<String> dependeesForB = mic.getDependeeNamesForModel(modelB);
        List<String> dependeesForUnknown = mic.getDependeeNamesForModel(Mockito.mock(Model.class));

        // Assert: modelA should have exactly the two names we added, order is not guaranteed
        assertNotNull(dependeesForA);
        assertThat(dependeesForA, containsInAnyOrder("appender-1", "appender-2"));
        assertEquals(2, dependeesForA.size());

        // Assert: modelB should have only its own name
        assertNotNull(dependeesForB);
        assertThat(dependeesForB, contains("logger-1"));
        assertEquals(1, dependeesForB.size());

        // Assert: an unknown model (never registered) yields an empty list, not null
        assertNotNull(dependeesForUnknown);
        assertTrue(dependeesForUnknown.isEmpty());
    }
}
