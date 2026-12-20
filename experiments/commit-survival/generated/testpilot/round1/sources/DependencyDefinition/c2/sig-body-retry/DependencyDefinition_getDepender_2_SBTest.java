package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link DependencyDefinition#getDepender()}.
 */
public class DependencyDefinition_getDepender_2_SBTest {

    @Test
    public void testGetDepender() {
        // Arrange: create a mock Model that will act as the depender.
        Model mockDepender = Mockito.mock(Model.class);

        // DependencyDefinition requires a Model and a String in its constructor.
        // The second argument (the name) is not relevant for this test, so we can use any placeholder.
        DependencyDefinition dependencyDefinition = new DependencyDefinition(mockDepender, "placeholderName");

        // Act: retrieve the depender via the public getter.
        Model returnedDepender = dependencyDefinition.getDepender();

        // Assert: the returned instance must be the same mock we supplied to the constructor.
        assertSame("getDepender should return the instance that was set as depender",
                mockDepender, returnedDepender);
    }
}
