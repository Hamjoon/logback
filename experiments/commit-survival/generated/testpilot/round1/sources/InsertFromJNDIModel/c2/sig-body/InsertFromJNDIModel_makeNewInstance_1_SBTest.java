package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code makeNewInstance()} method of {@link InsertFromJNDIModel}.
 * The method is exercised via a concrete subclass that exposes it as a public method.
 */
public class InsertFromJNDIModel_makeNewInstance_1_SBTest {

    /**
     * Simple concrete subclass that makes the protected {@code makeNewInstance()}
     * method accessible for testing.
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

        // Assert: a new, distinct instance of the correct type is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertThat("Returned object should be an InsertFromJNDIModel",
                newInstance, Matchers.instanceOf(InsertFromJNDIModel.class));
        assertNotSame("Returned instance should be a different object", original, newInstance);
        assertEquals("Returned instance should be of the exact class InsertFromJNDIModel",
                InsertFromJNDIModel.class, newInstance.getClass());
    }
}
