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
        // Arrange: create a mock Model and a fresh DependencyDefinition instance
        Model mockModel = Mockito.mock(Model.class);
        DependencyDefinition dependencyDefinition = new DependencyDefinition();

        // Use reflection to inject the mock into the private 'depender' field
        Field dependerField = DependencyDefinition.class.getDeclaredField("depender");
        dependerField.setAccessible(true);
        dependerField.set(dependencyDefinition, mockModel);

        // Act & Assert: the getter should return the injected mock
        assertSame("The getter should return the model that was set via reflection",
                mockModel, dependencyDefinition.getDepender());

        // Now set the field to null and verify the getter returns null
        dependerField.set(dependencyDefinition, null);
        assertNull("The getter should return null when the depender field is null",
                dependencyDefinition.getDepender());
    }
}
