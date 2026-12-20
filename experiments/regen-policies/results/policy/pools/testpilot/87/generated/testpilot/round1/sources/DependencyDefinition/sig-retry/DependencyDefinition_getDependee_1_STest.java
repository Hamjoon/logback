package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link DependencyDefinition#getDependee()}.
 */
public class DependencyDefinition_getDependee_1_STest {

    @Test
    public void testGetDependee() {
        // Arrange: create a mock Model (the actual Model implementation is not needed for this test)
        Model mockModel = Mockito.mock(Model.class);

        // The expected dependee value
        final String expectedDependee = "myDependee";

        // Act: instantiate DependencyDefinition with the required constructor arguments
        DependencyDefinition dependencyDefinition = new DependencyDefinition(mockModel, "someDependent");

        // Set the dependee (the class provides a setter for this purpose)
        dependencyDefinition.setDependee(expectedDependee);

        // Assert: getDependee should return the exact string supplied via the setter
        assertEquals(
                "The dependee returned by getDependee() does not match the expected value.",
                expectedDependee,
                dependencyDefinition.getDependee()
        );

        // Additionally verify that the returned reference is the same (not a copy)
        assertSame(
                "The dependee reference should be the same as the one passed to setDependee().",
                expectedDependee,
                dependencyDefinition.getDependee()
        );
    }
}
