package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collection;

import static org.junit.Assert.*;

public class ModelInterpretationContext_isNamedDependeeStarted_27_SBTest {

    @Test
    public void testIsNamedDependeeStarted() throws Exception {
        // Arrange: create a ModelInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Use reflection to obtain the private field that holds started dependees.
        // The actual type may be a Set, List or any other Collection, so we treat it as a generic Collection.
        Field startedDependeesField = ModelInterpretationContext.class.getDeclaredField("startedDependees");
        startedDependeesField.setAccessible(true);
        Object rawFieldValue = startedDependeesField.get(mic);

        @SuppressWarnings("unchecked")
        Collection<String> startedDependees = (Collection<String>) rawFieldValue;

        // Act: add a known dependee name to the collection
        String knownDep = "myDependee";
        startedDependees.add(knownDep);

        // Assert: the method should return true for the known name and false for an unknown one
        assertTrue("Expected known dependee to be reported as started", mic.isNamedDependeeStarted(knownDep));
        assertFalse("Expected unknown dependee to be reported as not started", mic.isNamedDependeeStarted("unknownDep"));
    }
}
