package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_makeNewInstance_1_STest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method as a public one
     * so that it can be exercised from the test.
     */
    private static class TestableInsertFromJNDIModel extends InsertFromJNDIModel {
        public InsertFromJNDIModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance of the testable subclass
        TestableInsertFromJNDIModel original = new TestableInsertFromJNDIModel();

        // Act: invoke the protected method via the public wrapper
        InsertFromJNDIModel newInstance = original.invokeMakeNewInstance();

        // Assert: the returned object must be non‑null
        assertNotNull("makeNewInstance() should not return null", newInstance);
        // Assert: it must be a different object (i.e., a fresh instance)
        assertNotSame("makeNewInstance() should return a new instance", original, newInstance);
        // Assert: the type of the new instance should be the same as the original's concrete class
        assertEquals("The new instance should be of the same concrete type",
                original.getClass(), newInstance.getClass());
        // Additional sanity check: the new instance should also be an InsertFromJNDIModel
        assertTrue("The new instance should be an InsertFromJNDIModel",
                newInstance instanceof InsertFromJNDIModel);
    }
}
