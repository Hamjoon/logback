package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for the protected {@code makeNewInstance()} method of
 * {@link SequenceNumberGeneratorModel}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The method returns a non‑null object.</li>
 *   <li>The returned object is an instance of {@link SequenceNumberGeneratorModel}.</li>
 *   <li>The returned instance is a distinct object (i.e. not the same reference as the caller).</li>
 * </ul>
 */
public class SequenceNumberGeneratorModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a model instance that will invoke the protected method.
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();

        // Act: invoke the protected method (accessible because the test class is in the same package).
        SequenceNumberGeneratorModel newInstance = original.makeNewInstance();

        // Assert: the new instance must satisfy the expectations described above.
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertTrue("Returned object should be a SequenceNumberGeneratorModel",
                newInstance instanceof SequenceNumberGeneratorModel);
        assertNotSame("Returned instance must be a different object than the original",
                original, newInstance);

        // Optional sanity check: the new instance should have its own independent state.
        // For example, if the model has a sequence number field (commonly named 'nextSequenceNumber'),
        // it should start from its default value. Since we do not know the exact field name,
        // we simply ensure that the two objects are not equal according to Object.equals().
        assertFalse("The two instances should not be equal according to equals()", original.equals(newInstance));
    }
}
