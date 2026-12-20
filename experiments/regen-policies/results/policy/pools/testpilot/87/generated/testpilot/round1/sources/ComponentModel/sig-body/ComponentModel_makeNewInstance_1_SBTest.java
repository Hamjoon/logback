package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_makeNewInstance_1_SBTest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method.
     */
    private static class TestComponentModel extends ComponentModel {
        ComponentModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        TestComponentModel model = new TestComponentModel();

        ComponentModel newInstance = model.invokeMakeNewInstance();

        // The method should never return null.
        assertNotNull("makeNewInstance() returned null", newInstance);
        // It must be an instance of ComponentModel.
        assertTrue("Returned object is not a ComponentModel", newInstance instanceof ComponentModel);
        // It must be a distinct object (a new instance).
        assertNotSame("Returned instance should not be the same as the caller", model, newInstance);
        // The concrete class should be exactly ComponentModel.
        assertEquals("Returned instance should be of type ComponentModel",
                ComponentModel.class, newInstance.getClass());
    }
}
