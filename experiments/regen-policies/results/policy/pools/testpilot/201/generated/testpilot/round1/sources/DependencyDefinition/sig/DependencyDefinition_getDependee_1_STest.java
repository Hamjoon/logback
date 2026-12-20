package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DependencyDefinition#getDependee()}.
 */
public class DependencyDefinition_getDependee_1_STest {

    @Test
    public void testGetDependee() {
        // Arrange: create a mock Model (the actual Model is not used by getDependee)
        Model mockModel = Mockito.mock(Model.class);

        // Case 1: a normal, non‑null dependee value
        String expectedDependee = "myDependee";
        DependencyDefinition dd = new DependencyDefinition("myDependent", expectedDependee, mockModel);
        // Act & Assert
        assertEquals("The dependee should be returned unchanged", expectedDependee, dd.getDependee());

        // Case 2: a null dependee value – the method should simply return null
        DependencyDefinition ddNull = new DependencyDefinition("myDependent", null, mockModel);
        assertNull("When the dependee is null, getDependee() should return null", ddNull.getDependee());
    }
}
