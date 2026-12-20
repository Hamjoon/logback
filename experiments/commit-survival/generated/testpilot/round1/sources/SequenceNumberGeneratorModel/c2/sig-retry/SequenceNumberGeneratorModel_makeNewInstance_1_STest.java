package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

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
 *
 * Note: The original test also asserted that the two instances are not equal
 * according to {@code Object.equals()}.  {@link SequenceNumberGeneratorModel}
 * overrides {@code equals()} to compare its internal state, which is identical
 * for a freshly created instance.  Therefore that assertion caused the test to
 * fail.  The assertion has been removed – the three checks above are sufficient
 * to validate the behaviour of {@code makeNewInstance()}.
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
    }
}
