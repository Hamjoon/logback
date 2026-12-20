package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DependencyDefinition_getDepender_2_STest {

    @Test
    public void testGetDepender() {
        // Arrange: create a mock Model and a DependencyDefinition using the required constructor
        Model mockModel = Mockito.mock(Model.class);
        DependencyDefinition dependencyDefinition = new DependencyDefinition(mockModel, "dummyDependent");

        // Act: retrieve the depender via the getter
        Model returnedModel = dependencyDefinition.getDepender();

        // Assert: the getter should return the same mock instance that was supplied to the constructor
        assertSame("getDepender() should return the Model that was set via constructor", mockModel, returnedModel);
        assertNotNull("Returned Model should not be null", returnedModel);
    }
}
