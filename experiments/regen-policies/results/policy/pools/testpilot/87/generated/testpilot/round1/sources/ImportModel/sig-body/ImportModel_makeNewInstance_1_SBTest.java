package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ImportModel#makeNewInstance()}.
 */
public class ImportModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original ImportModel instance
        ImportModel original = new ImportModel();

        // Act: invoke the protected makeNewInstance method (accessible because the test
        // class is in the same package)
        ImportModel newInstance = original.makeNewInstance();

        // Assert: a new, non‑null ImportModel is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertTrue("Returned object should be an ImportModel",
                newInstance instanceof ImportModel);

        // The new instance must be a different object from the original
        assertNotSame("makeNewInstance() should return a distinct instance",
                original, newInstance);
    }
}
