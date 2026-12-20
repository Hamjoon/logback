package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link DependencyDefinition#getDependee()}.
 *
 * The {@link DependencyDefinition} constructor currently accepts only a {@link Model}
 * and a {@code dependent} name. The {@code dependee} value must therefore be set
 * via the {@code setDependee(String)} method before it can be retrieved.
 *
 * This test creates a {@link DependencyDefinition} instance, sets a known
 * {@code dependee} value, and verifies that {@code getDependee()} returns the
 * same value.
 */
public class DependencyDefinition_getDependee_1_STest {

    @Test
    public void testGetDependee() {
        // Arrange: create a mock Model (the actual Model implementation is not needed for this test)
        Model mockModel = Mockito.mock(Model.class);

        // Define test data
        String expectedDependee = "myDependee";
        String dependent = "myDependent";

        // Act: instantiate DependencyDefinition with the test data (constructor takes only Model and dependent)
        DependencyDefinition definition = new DependencyDefinition(mockModel, dependent);

        // Set the dependee value using the appropriate setter
        definition.setDependee(expectedDependee);

        // Assert: getDependee should return the value supplied via the setter
        String actualDependee = definition.getDependee();
        assertNotNull("Dependee should not be null", actualDependee);
        assertEquals("Dependee should match the value provided to setDependee()", expectedDependee, actualDependee);
    }
}
