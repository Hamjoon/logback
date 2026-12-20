package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collection;

import static org.junit.Assert.*;

public class ModelInterpretationContext_markStartOfNamedDependee_24_SBTest {

    @Test
    public void testMarkStartOfNamedDependee() throws Exception {
        // Arrange: create a ModelInterpretationContext with a mocked Model (the parent is null)
        Model mockModel = Mockito.mock(Model.class);
        ModelInterpretationContext context = new ModelInterpretationContext(null, mockModel);

        // Act: invoke the method under test
        String dependeeName = "myDependee";
        context.markStartOfNamedDependee(dependeeName);

        // Assert: the internal startedDependees collection must contain the supplied name
        Field startedDependeesField = ModelInterpretationContext.class.getDeclaredField("startedDependees");
        startedDependeesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<String> startedDependees = (Collection<String>) startedDependeesField.get(context);

        assertNotNull("startedDependees collection should have been initialised", startedDependees);
        assertTrue("startedDependees should contain the name passed to markStartOfNamedDependee",
                startedDependees.contains(dependeeName));
    }
}
