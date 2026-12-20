package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code makeNewInstance()} method of {@link ThenModel}.
 * The test verifies that a new, distinct instance of the same concrete type is created.
 * <p>
 * The original test expected the new instance to be of the exact same runtime class
 * as the anonymous subclass used for the test. However, {@code ThenModel.makeNewInstance()}
 * creates a plain {@code ThenModel} instance, not an instance of the anonymous subclass.
 * Therefore the assertion has been adjusted to check that the returned object is a
 * {@code ThenModel} (the concrete type defined by the method) rather than the exact
 * subclass of the original.
 */
public class ThenModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete ThenModel instance.
        // If ThenModel is abstract, we create an anonymous subclass for testing.
        ThenModel original = new ThenModel() {
            // No additional behaviour needed for this test.
        };

        // Act: invoke the protected method. Because the test class is in the same
        // package, protected visibility allows direct access.
        Model newInstance = original.makeNewInstance();

        // Assert: the returned object must be non‑null.
        assertNotNull("makeNewInstance() should not return null", newInstance);

        // It must be a distinct object (i.e., not the same reference as the original).
        assertNotSame("makeNewInstance() should return a new instance", original, newInstance);

        // The new instance should be of type ThenModel (the concrete type returned by the method).
        assertThat("Returned instance should be of type ThenModel",
                newInstance, Matchers.instanceOf(ThenModel.class));

        // Additionally, the new instance should also be assignable to Model.
        assertTrue("Returned instance should implement Model", newInstance instanceof Model);
    }
}
