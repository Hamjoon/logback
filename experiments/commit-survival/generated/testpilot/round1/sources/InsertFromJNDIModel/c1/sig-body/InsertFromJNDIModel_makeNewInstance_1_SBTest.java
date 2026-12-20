package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class InsertFromJNDIModel_makeNewInstance_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code makeNewInstance}
     * method as a public one for testing purposes.
     */
    private static class TestableInsertFromJNDIModel extends InsertFromJNDIModel {
        public InsertFromJNDIModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a testable instance
        TestableInsertFromJNDIModel original = new TestableInsertFromJNDIModel();

        // Act: invoke the protected method via the public wrapper
        InsertFromJNDIModel newInstance = original.callMakeNewInstance();

        // Assert: the returned object is a fresh, non‑null instance of the correct type
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertThat(newInstance, instanceOf(InsertFromJNDIModel.class));
        assertNotSame("makeNewInstance should return a new instance, not the original",
                original, newInstance);
        // Additionally verify that the class of the new instance is exactly InsertFromJNDIModel
        assertEquals("Returned instance should be of type InsertFromJNDIModel",
                InsertFromJNDIModel.class, newInstance.getClass());
    }
}
