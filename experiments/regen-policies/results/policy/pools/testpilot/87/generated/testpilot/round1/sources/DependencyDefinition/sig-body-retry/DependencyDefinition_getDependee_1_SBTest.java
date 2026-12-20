package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link DependencyDefinition#getDependee()}.
 */
public class DependencyDefinition_getDependee_1_SBTest {

    @Test
    public void testGetDependee() throws Exception {
        // Arrange: create an instance using the required constructor and inject a known value
        // into the private 'dependee' field.
        DependencyDefinition dependencyDefinition = new DependencyDefinition(null, null);
        String expectedDependee = "myDependee";

        Field dependeeField = DependencyDefinition.class.getDeclaredField("dependee");
        dependeeField.setAccessible(true);
        dependeeField.set(dependencyDefinition, expectedDependee);

        // Act: retrieve the dependee via the public getter.
        String actualDependee = dependencyDefinition.getDependee();

        // Assert: the getter should return the value we injected.
        assertEquals(
                "The getDependee() method should return the value set in the 'dependee' field.",
                expectedDependee,
                actualDependee
        );
    }
}
