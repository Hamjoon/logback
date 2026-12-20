package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DependencyDefinition#getDepender()}.
 */
public class DependencyDefinition_getDepender_2_STest {

    @Test
    public void testGetDepender() {
        // Arrange: create a mock Model instance for the depender
        Model mockDepender = Mockito.mock(Model.class);
        // The dependent argument of the constructor is a String (according to the API)
        String dependentName = "someDependent";

        // Act: construct the DependencyDefinition with the mock and a dummy dependent name
        DependencyDefinition dependencyDefinition = new DependencyDefinition(mockDepender, dependentName);

        // Assert: getDepender should return the exact same instance that was supplied
        assertSame(
                "The depender returned by getDepender() should be the same instance passed to the constructor",
                mockDepender,
                dependencyDefinition.getDepender()
        );

        // Additional sanity check: ensure it is not null
        assertNotNull("Depender should never be null", dependencyDefinition.getDepender());
    }
}
