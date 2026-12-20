package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link DependencyDefinition#getDepender()}.
 */
public class DependencyDefinition_getDepender_2_SBTest {

    @Test
    public void testGetDepender() throws Exception {
        // Arrange: create an instance of DependencyDefinition and inject a mock Model as the depender.
        DependencyDefinition dependencyDefinition = new DependencyDefinition();

        Model mockDepender = Mockito.mock(Model.class);

        // The field "depender" is package‑private or private; use reflection to set it.
        Field dependerField = DependencyDefinition.class.getDeclaredField("depender");
        dependerField.setAccessible(true);
        dependerField.set(dependencyDefinition, mockDepender);

        // Act: retrieve the depender via the public getter.
        Model returnedDepender = dependencyDefinition.getDepender();

        // Assert: the returned instance must be the same mock we injected.
        assertSame("getDepender should return the instance that was set as depender", mockDepender, returnedDepender);
    }
}
