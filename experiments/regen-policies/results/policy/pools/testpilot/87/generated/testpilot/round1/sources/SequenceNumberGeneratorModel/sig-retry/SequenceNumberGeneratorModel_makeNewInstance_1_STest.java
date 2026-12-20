package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link SequenceNumberGeneratorModel#makeNewInstance()}.
 */
public class SequenceNumberGeneratorModel_makeNewInstance_1_STest {

    /**
     * A concrete subclass that exposes the protected {@code makeNewInstance()} method
     * for testing purposes.
     */
    private static class TestableSequenceNumberGeneratorModel extends SequenceNumberGeneratorModel {
        public SequenceNumberGeneratorModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original instance
        TestableSequenceNumberGeneratorModel original = new TestableSequenceNumberGeneratorModel();

        // Act: invoke the protected method via the public wrapper
        SequenceNumberGeneratorModel newInstance = original.callMakeNewInstance();

        // Assert: the returned instance is non‑null
        assertNotNull("makeNewInstance() should not return null", newInstance);
        // Assert: it is a different object from the original
        assertNotSame("makeNewInstance() should return a new instance", original, newInstance);
        // Assert: the new instance is of the base type (the implementation returns a base instance)
        assertEquals("The new instance should be of type SequenceNumberGeneratorModel",
                SequenceNumberGeneratorModel.class, newInstance.getClass());
        // Assert: the new instance is an instance of SequenceNumberGeneratorModel (using Hamcrest)
        assertThat(newInstance, Matchers.instanceOf(SequenceNumberGeneratorModel.class));
    }
}
