package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link DependencyDefinition#getDepender()}.
 */
public class DependencyDefinition_getDepender_2_STest {

    @Test
    public void testGetDepender() {
        // Prepare a mock Model to act as the depender
        Model mockModel = Mockito.mock(Model.class);
        String dependent = "someDependent";

        // Create the object under test using the required constructor
        DependencyDefinition dd = new DependencyDefinition(mockModel, dependent);

        // Verify that getDepender returns the instance we passed to the constructor
        assertSame("getDepender should return the instance that was set via constructor",
                mockModel, dd.getDepender());
    }
}
