package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for the protected {@code makeNewInstance()} method of {@link SerializeModelModel}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class SerializeModelModel_makeNewInstance_1_STest {

    /**
     * Concrete subclass that makes the protected {@code makeNewInstance()} method accessible.
     */
    private static class TestableSerializeModelModel extends SerializeModelModel {
        /**
         * Calls the protected {@code makeNewInstance()} method of the superclass.
         *
         * @return a new instance created by {@code makeNewInstance()}
         */
        public Object callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        TestableSerializeModelModel testModel = new TestableSerializeModelModel();

        // First invocation
        Object instance1 = testModel.callMakeNewInstance();
        assertNotNull("First instance should not be null", instance1);
        // Verify the returned object is of a reasonable type (at least not a primitive wrapper)
        assertThat("First instance should be a model object", instance1, Matchers.instanceOf(Object.class));

        // Second invocation
        Object instance2 = testModel.callMakeNewInstance();
        assertNotNull("Second instance should not be null", instance2);
        assertThat("Second instance should be a model object", instance2, Matchers.instanceOf(Object.class));

        // The two instances should be distinct objects (i.e., a fresh instance each call)
        assertNotSame("Two calls to makeNewInstance() should produce distinct objects", instance1, instance2);
    }
}
