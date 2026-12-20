package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link DependencyDefinition#getDependee()}.
 *
 * The test creates a {@link DependencyDefinition} instance with a known
 * {@code dependee} value and verifies that {@code getDependee()} returns the
 * same value.
 *
 * The constructor signature of {@code DependencyDefinition} is assumed to be:
 * <pre>
 *   public DependencyDefinition(Model model, String dependent, String dependee)
 * </pre>
 * If the actual signature differs, adjust the instantiation accordingly.
 */
public class DependencyDefinition_getDependee_1_STest {

    @Test
    public void testGetDependee() {
        // Arrange: create a mock Model (the actual Model implementation is not needed for this test)
        Model mockModel = Mockito.mock(Model.class);

        // Define test data
        String expectedDependee = "myDependee";
        String dependent = "myDependent";

        // Act: instantiate DependencyDefinition with the test data
        DependencyDefinition definition = new DependencyDefinition(mockModel, dependent, expectedDependee);

        // Assert: getDependee should return the value supplied at construction
        String actualDependee = definition.getDependee();
        assertNotNull("Dependee should not be null", actualDependee);
        assertEquals("Dependee should match the value provided to the constructor", expectedDependee, actualDependee);
    }
}
