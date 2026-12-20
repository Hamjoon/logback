package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link DependencyDefinition#getDepender()}.
 */
public class DependencyDefinition_getDepender_2_STest {

    @Test
    public void testGetDepender() throws Exception {
        // Arrange: create a mock Model and a DependencyDefinition instance using the
        // required constructor (Model, String). The actual dependent name is irrelevant
        // for this test, so we use a dummy value.
        Model mockModel = Mockito.mock(Model.class);
        DependencyDefinition dependencyDefinition = new DependencyDefinition(mockModel, "dummyDependent");

        // Use reflection to replace the private 'depender' field with a fresh mock.
        // This allows us to verify that the getter returns exactly the value stored
        // in the field, independent of the constructor's behaviour.
        Field dependerField = DependencyDefinition.class.getDeclaredField("depender");
        dependerField.setAccessible(true);

        Model anotherMockModel = Mockito.mock(Model.class);
        dependerField.set(dependencyDefinition, anotherMockModel);

        // Act & Assert: the getter should return the mock that we injected via reflection.
        assertSame(
                "The getter should return the model that was set via reflection",
                anotherMockModel,
                dependencyDefinition.getDepender()
        );

        // Now set the field to null and verify the getter returns null.
        dependerField.set(dependencyDefinition, null);
        assertNull(
                "The getter should return null when the depender field is null",
                dependencyDefinition.getDepender()
        );
    }
}
