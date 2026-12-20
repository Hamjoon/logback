// Use this package and copy the imports your test needs.
package ch.qos.logback.core.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.model.ComponentModel
// protected ComponentModel makeNewInstance()
// @Override
//     protected ComponentModel makeNewInstance() {
//         return new ComponentModel();
//     }
public class ComponentModel_makeNewInstance_1_SBTest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method for testing.
     */
    private static class TestableComponentModel extends ComponentModel {
        public ComponentModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a testable instance
        TestableComponentModel model = new TestableComponentModel();

        // Act: invoke the protected method via the public wrapper
        ComponentModel newInstance = model.invokeMakeNewInstance();

        // Assert: verify the contract of makeNewInstance()
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertNotSame("makeNewInstance should return a new instance, not the same object", model, newInstance);
        assertTrue("Returned object should be an instance of ComponentModel", newInstance instanceof ComponentModel);
        assertEquals("Returned instance should be exactly of type ComponentModel",
                ComponentModel.class, newInstance.getClass());
    }
}
