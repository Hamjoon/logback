package ch.qos.logback.core.model.processor;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DependencyDefinition#getDepender()}.
 */
public class DependencyDefinition_getDepender_2_SBTest {

    @Test
    public void testGetDepender() {
        // Arrange: create simple String identifiers for depender and dependent
        String dependerId = "myDepender";
        String dependentId = "myDependent";

        // Act: construct a DependencyDefinition with the identifiers
        DependencyDefinition definition = new DependencyDefinition(dependerId, dependentId);

        // Assert: getDepender() must return the same identifier that was supplied to the constructor
        assertSame("The returned depender should be the same instance passed to the constructor",
                dependerId, definition.getDepender());

        // Additional sanity checks
        assertNotNull("Depender should not be null", definition.getDepender());
        assertNotSame("Depender should not be the same as dependent", dependentId, definition.getDepender());
    }
}
