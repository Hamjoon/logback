package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link ImportModel#makeNewInstance()}.
 * The method is {@code protected}, therefore we expose it through a
 * concrete subclass that makes the call public.
 */
public class ImportModel_makeNewInstance_1_STest {

    /** Simple concrete subclass that exposes the protected method. */
    private static class ExposedImportModel extends ImportModel {
        /** Calls the protected {@code makeNewInstance()} method. */
        public ImportModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance of the concrete subclass.
        ExposedImportModel original = new ExposedImportModel();

        // Act: obtain a new instance via the protected method.
        ImportModel newInstance = original.invokeMakeNewInstance();

        // Assert: the returned object must be non‑null, a different object,
        // and an ImportModel (the concrete type returned by the implementation
        // is ImportModel, not the subclass).
        assertNotNull("makeNewInstance() must not return null", newInstance);
        assertNotSame("makeNewInstance() must return a new object", original, newInstance);
        assertThat("Returned object should be an ImportModel", newInstance,
                Matchers.instanceOf(ImportModel.class));

        // The implementation returns a plain ImportModel, not the subclass.
        // Therefore we only verify that the runtime class is ImportModel.
        assertEquals("Returned object should be of type ImportModel",
                ImportModel.class, newInstance.getClass());
    }
}
