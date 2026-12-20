package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link SerializeModelModel#makeNewInstance()}.
 */
public class SerializeModelModel_makeNewInstance_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code makeNewInstance()} method.
     */
    private static class ExposedSerializeModelModel extends SerializeModelModel {
        @Override
        protected SerializeModelModel makeNewInstance() {
            // delegate to the original implementation
            return super.makeNewInstance();
        }

        SerializeModelModel invokeMakeNewInstance() {
            return makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance of the exposing subclass
        ExposedSerializeModelModel subject = new ExposedSerializeModelModel();

        // Act: invoke the protected method via the public wrapper
        SerializeModelModel newInstance = subject.invokeMakeNewInstance();

        // Assert: the returned object is not null
        assertNotNull("makeNewInstance() should not return null", newInstance);

        // Assert: the returned object is a fresh instance (not the same as the caller)
        assertNotSame("makeNewInstance() should return a new instance", subject, newInstance);

        // Assert: the returned object is of the exact expected type
        assertThat("Returned instance should be of type SerializeModelModel",
                newInstance, Matchers.instanceOf(SerializeModelModel.class));

        // Additionally, ensure the class is exactly SerializeModelModel (no subclass)
        assertEquals("Returned instance should be exactly SerializeModelModel, not a subclass",
                SerializeModelModel.class, newInstance.getClass());
    }
}
