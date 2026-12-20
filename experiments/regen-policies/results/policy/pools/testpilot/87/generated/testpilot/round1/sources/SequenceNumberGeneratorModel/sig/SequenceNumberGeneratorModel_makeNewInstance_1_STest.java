package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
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
        // Assert: the type of the new instance is exactly the same as the original's class
        assertEquals("The new instance should be of the same concrete class",
                original.getClass(), newInstance.getClass());
        // Assert: the new instance is an instance of SequenceNumberGeneratorModel (using Hamcrest)
        assertThat(newInstance, Matchers.instanceOf(SequenceNumberGeneratorModel.class));
    }
}
