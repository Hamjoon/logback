package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code makeNewInstance()} method of {@link ImportModel}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class ImportModel_makeNewInstance_1_STest {

    /**
     * Simple concrete subclass that makes the protected {@code makeNewInstance()}
     * method accessible for testing.
     */
    private static class TestableImportModel extends ImportModel {
        /**
         * Calls the protected {@code makeNewInstance()} method of the superclass.
         *
         * @return a new {@link ImportModel} instance created by the superclass implementation
         */
        public ImportModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance of the testable subclass
        TestableImportModel original = new TestableImportModel();

        // Act: invoke the protected method via the public wrapper
        ImportModel newInstance = original.callMakeNewInstance();

        // Assert: the returned object must be non‑null
        assertNotNull("makeNewInstance() should not return null", newInstance);

        // Assert: the returned object must be a distinct instance (not the same reference)
        assertNotSame("makeNewInstance() should return a new instance", original, newInstance);

        // Assert: the returned object must be of type ImportModel (or a subclass thereof)
        assertThat("Returned object should be an ImportModel", newInstance,
                Matchers.instanceOf(ImportModel.class));

        // Additional sanity check – calling makeNewInstance() again on a fresh
        // TestableImportModel should also yield a fresh object, confirming consistent behaviour.
        ImportModel secondInstance = new TestableImportModel().callMakeNewInstance();
        assertNotNull("Second call to makeNewInstance() should not return null", secondInstance);
        assertNotSame("Second call should return a different instance", newInstance, secondInstance);
    }
}
