package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class DependencyDefinition_getDepender_2_SBTest {

    @Test
    public void testGetDepender() {
        // Arrange: create a mock Model and a DependencyDefinition instance using the required constructor
        Model mockModel = Mockito.mock(Model.class);
        DependencyDefinition dd = new DependencyDefinition(mockModel, "dummy");

        // Act: retrieve the depender via the getter
        Model actual = dd.getDepender();

        // Assert: the getter should return the exact instance we passed to the constructor
        assertSame("The returned depender should be the same instance that was set", mockModel, actual);
    }
}
