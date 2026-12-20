package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test class for {@link ImportModel#makeNewInstance()}.
 * <p>
 * The test verifies that a new, distinct instance of {@link ImportModel}
 * is created and that the returned object is of the expected type.
 * </p>
 */
public class ImportModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a source ImportModel instance.
        ImportModel source = new ImportModel();

        // Act: invoke the protected method (accessible because the test class
        // resides in the same package).
        ImportModel result = source.makeNewInstance();

        // Assert: the result must be non‑null, a different object, and of the same type.
        assertNotNull("makeNewInstance() should not return null", result);
        assertNotSame("makeNewInstance() should return a new instance, not the original", source, result);
        assertEquals("Returned instance should be of the same class as the source",
                source.getClass(), result.getClass());

        // Additional sanity check using Hamcrest to demonstrate alternative assertion style.
        assertThat("Result should be an instance of ImportModel", result, Matchers.instanceOf(ImportModel.class));
    }
}
