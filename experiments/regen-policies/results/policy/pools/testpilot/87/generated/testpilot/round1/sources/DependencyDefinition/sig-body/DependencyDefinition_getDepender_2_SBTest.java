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

        // Act: construct the DependencyDefinition with the mocks
        DependencyDefinition dd = new DependencyDefinition(mockDepender, mockDependent);

        // Assert: getDepender should return the same instance that was passed to the constructor
        assertSame("The returned depender should be the same instance supplied to the constructor",
                mockDepender, dd.getDepender());
    }
}
