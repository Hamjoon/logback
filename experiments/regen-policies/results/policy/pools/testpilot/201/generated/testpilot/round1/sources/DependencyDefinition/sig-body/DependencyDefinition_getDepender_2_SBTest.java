package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DependencyDefinition#getDepender()}.
 */
public class DependencyDefinition_getDepender_2_SBTest {

    @Test
    public void testGetDepender() {
        // Arrange: create mock Model instances for depender and dependent
        Model mockDepender = Mockito.mock(Model.class);
        Model mockDependent = Mockito.mock(Model.class);

        // Act: construct a DependencyDefinition with the mocks
        DependencyDefinition definition = new DependencyDefinition(mockDepender, mockDependent);

        // Assert: getDepender() must return the same instance that was supplied to the constructor
        assertSame("The returned depender should be the same instance passed to the constructor",
                mockDepender, definition.getDepender());

        // Additional sanity check: ensure it is not null and not the dependent
        assertNotNull("Depender should not be null", definition.getDepender());
        assertNotSame("Depender should not be the same as dependent", mockDependent, definition.getDepender());
    }
}
