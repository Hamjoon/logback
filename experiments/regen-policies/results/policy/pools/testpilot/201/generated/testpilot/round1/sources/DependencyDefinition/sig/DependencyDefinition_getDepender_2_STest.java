package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DependencyDefinition_getDepender_2_STest {

    @Test
    public void testGetDepender() {
        // Arrange: create a DependencyDefinition and a mock Model
        DependencyDefinition dependencyDefinition = new DependencyDefinition();
        Model mockModel = Mockito.mock(Model.class);

        // Use reflection to inject the mock Model into the private 'depender' field
        try {
            Field dependerField = DependencyDefinition.class.getDeclaredField("depender");
            dependerField.setAccessible(true);
            dependerField.set(dependencyDefinition, mockModel);
        } catch (NoSuchFieldException e) {
            fail("The field 'depender' does not exist in DependencyDefinition: " + e);
        } catch (IllegalAccessException e) {
            fail("Unable to set the 'depender' field via reflection: " + e);
        }

        // Act: retrieve the depender via the getter
        Model returnedModel = dependencyDefinition.getDepender();

        // Assert: the getter should return the same mock instance that was injected
        assertSame("getDepender() should return the Model that was set", mockModel, returnedModel);
        assertNotNull("Returned Model should not be null", returnedModel);
    }
}
