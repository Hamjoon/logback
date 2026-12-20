package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ComponentModel_makeNewInstance_1_SBTest {

    // Subclass that exposes the protected makeNewInstance() method
    private static class TestableComponentModel extends ComponentModel {
        public ComponentModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        TestableComponentModel model = new TestableComponentModel();
        ComponentModel newInstance = model.invokeMakeNewInstance();

        // The method should never return null
        assertNotNull("makeNewInstance should not return null", newInstance);
        // The returned object must be a ComponentModel
        assertTrue("Returned object should be an instance of ComponentModel",
                newInstance instanceof ComponentModel);
        // It must be a distinct object, not the same as the caller
        assertNotSame("Returned instance should be a different object", model, newInstance);
        // The concrete class should be exactly ComponentModel
        assertEquals("Returned instance should be of exact class ComponentModel",
                ComponentModel.class, newInstance.getClass());
    }
}
