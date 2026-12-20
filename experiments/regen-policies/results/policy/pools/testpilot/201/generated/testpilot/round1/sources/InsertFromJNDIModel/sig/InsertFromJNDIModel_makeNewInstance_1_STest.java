package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for the protected {@code makeNewInstance()} method of {@link InsertFromJNDIModel}.
 * The method is accessed via a small public wrapper subclass.
 */
public class InsertFromJNDIModel_makeNewInstance_1_STest {

    /**
     * Simple public subclass that exposes the protected {@code makeNewInstance()} method.
     */
    private static class TestableInsertFromJNDIModel extends InsertFromJNDIModel {
        public InsertFromJNDIModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance of the testable subclass
        TestableInsertFromJNDIModel original = new TestableInsertFromJNDIModel();

        // Act: invoke the protected method via the public wrapper
        InsertFromJNDIModel newInstance = original.invokeMakeNewInstance();

        // Assert: the returned instance should be non‑null
        assertNotNull("makeNewInstance() must not return null", newInstance);
        // Assert: the returned instance should be of the same concrete type
        assertEquals("Returned instance should be of type InsertFromJNDIModel",
                InsertFromJNDIModel.class, newInstance.getClass());
        // Assert: the returned instance should not be the same object as the original
        assertNotSame("makeNewInstance() should return a new object", original, newInstance);
    }
}
