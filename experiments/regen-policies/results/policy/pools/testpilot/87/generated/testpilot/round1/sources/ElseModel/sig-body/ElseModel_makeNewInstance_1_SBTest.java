package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElseModel_makeNewInstance_1_SBTest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method as a public method
     * so it can be invoked from the test.
     */
    private static class TestableElseModel extends ElseModel {
        public ElseModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance of the testable subclass
        TestableElseModel original = new TestableElseModel();

        // Act: invoke the protected method via the public wrapper
        ElseModel newInstance = original.callMakeNewInstance();

        // Assert: the returned object is a non‑null ElseModel, distinct from the original,
        // and its concrete class is exactly ElseModel (not a subclass).
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertTrue("Returned object should be an instance of ElseModel", newInstance instanceof ElseModel);
        assertNotSame("Returned instance should be a new object, not the same as the caller", original, newInstance);
        assertEquals("Returned instance should be of concrete type ElseModel", ElseModel.class, newInstance.getClass());
    }
}
