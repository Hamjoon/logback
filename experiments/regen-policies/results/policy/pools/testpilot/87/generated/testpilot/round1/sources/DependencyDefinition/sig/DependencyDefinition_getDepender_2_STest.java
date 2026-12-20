package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link DependencyDefinition#getDepender()}.
 */
public class DependencyDefinition_getDepender_2_STest {

    @Test
    public void testGetDepender() {
        // Create the object under test
        DependencyDefinition dd = new DependencyDefinition();

        // By default the depender should be null
        assertNull("Depender should be null before any assignment", dd.getDepender());

        // Prepare a mock Model to act as the depender
        Model mockModel = Mockito.mock(Model.class);

        // Use reflection to inject the mock into the private field (covers both
        // cases where a setter exists or not)
        try {
            Field dependerField = DependencyDefinition.class.getDeclaredField("depender");
            dependerField.setAccessible(true);
            dependerField.set(dd, mockModel);
        } catch (NoSuchFieldException e) {
            fail("DependencyDefinition does not have a field named 'depender': " + e);
        } catch (IllegalAccessException e) {
            fail("Unable to access the 'depender' field: " + e);
        }

        // Verify that getDepender returns the exact instance we injected
        assertSame("getDepender should return the instance that was set", mockModel, dd.getDepender());
    }
}
