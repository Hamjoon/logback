package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ModelInterpretationContext_isNamedDependeeStarted_27_SBTest {

    @Test
    public void testIsNamedDependeeStarted() throws Exception {
        // Arrange: create a ModelInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Use reflection to obtain the private Set that holds started dependees
        Field startedDependeesField = ModelInterpretationContext.class.getDeclaredField("startedDependees");
        startedDependeesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> startedDependees = (Set<String>) startedDependeesField.get(mic);

        // Act: add a known dependee name to the set
        String knownDep = "myDependee";
        startedDependees.add(knownDep);

        // Assert: the method should return true for the known name and false for an unknown one
        assertTrue("Expected known dependee to be reported as started", mic.isNamedDependeeStarted(knownDep));
        assertFalse("Expected unknown dependee to be reported as not started", mic.isNamedDependeeStarted("unknownDep"));
    }
}
