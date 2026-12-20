package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SerializeModelModel#makeNewInstance()}.
 */
public class SerializeModelModel_makeNewInstance_1_SBTest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method as public.
     */
    private static class TestableSerializeModelModel extends SerializeModelModel {
        public SerializeModelModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a testable instance
        TestableSerializeModelModel original = new TestableSerializeModelModel();

        // Act: invoke the protected method via the public wrapper
        SerializeModelModel newInstance = original.callMakeNewInstance();

        // Assert: the returned object is not null
        assertNotNull("makeNewInstance() should not return null", newInstance);
        // Assert: the returned object is a distinct instance
        assertNotSame("makeNewInstance() should return a new instance", original, newInstance);
        // Assert: the returned object is of the expected type
        assertThat(newInstance, Matchers.instanceOf(SerializeModelModel.class));
        // Assert: the class of the returned instance is exactly SerializeModelModel (no subclass)
        assertEquals("Returned instance should be of type SerializeModelModel",
                SerializeModelModel.class, newInstance.getClass());
    }
}
