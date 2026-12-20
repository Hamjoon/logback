package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElseModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Create an original ElseModel instance
        ElseModel original = new ElseModel();

        // Use a subclass that exposes the protected makeNewInstance() method
        TestableElseModel testable = new TestableElseModel();

        // Invoke the method under test
        ElseModel newInstance = testable.callMakeNewInstance();

        // Verify that a new instance is created
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different object", original, newInstance);
        assertTrue("Returned object should be an instance of ElseModel", newInstance instanceof ElseModel);
        assertEquals("Returned object's class should be exactly ElseModel", ElseModel.class, newInstance.getClass());
    }

    /**
     * Subclass that makes the protected makeNewInstance() method public for testing.
     */
    private static class TestableElseModel extends ElseModel {
        public ElseModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }
}
