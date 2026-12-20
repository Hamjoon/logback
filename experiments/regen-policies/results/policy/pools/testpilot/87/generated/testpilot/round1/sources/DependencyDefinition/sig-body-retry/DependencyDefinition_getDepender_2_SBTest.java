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
        String depender = "myDepender";
        String dependent = "myDependent";

        // Act: construct the DependencyDefinition with the identifiers
        DependencyDefinition dd = new DependencyDefinition(depender, dependent);

        // Assert: getDepender should return the same instance that was passed to the constructor
        assertSame("The returned depender should be the same instance supplied to the constructor",
                depender, dd.getDepender());
    }
}
