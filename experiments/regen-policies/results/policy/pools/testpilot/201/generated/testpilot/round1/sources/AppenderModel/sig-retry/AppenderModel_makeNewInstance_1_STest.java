package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code makeNewInstance()} method of {@link AppenderModel}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class AppenderModel_makeNewInstance_1_STest {

    /**
     * Simple concrete subclass that makes the protected {@code makeNewInstance()}
     * method visible for testing.
     */
    private static class TestableAppenderModel extends AppenderModel {
        @Override
        public AppenderModel makeNewInstance() {
            // delegate to the protected implementation in the super‑class
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // arrange – create a concrete instance and give it a distinct state
        TestableAppenderModel original = new TestableAppenderModel();
        original.setName("originalAppender");
        // (the original test also tried to set a context name, but AppenderModel
        // does not expose such a setter; the test now focuses on the fields that
        // are actually available.)

        // act – invoke the protected method via the public wrapper
        AppenderModel newInstance = original.makeNewInstance();

        // assert – a new, distinct object of the same concrete type is returned
        assertNotNull("makeNewInstance() must not return null", newInstance);
        assertThat(newInstance, Matchers.instanceOf(TestableAppenderModel.class));
        assertNotSame("The returned instance must be a different object", original, newInstance);

        // the newly created instance should have default (null) values for the fields
        // that were set on the original – i.e. state is not copied.
        assertNull("Name should be null on the freshly created instance", newInstance.getName());
        // No context‑name assertion because AppenderModel does not provide a
        // getContextName()/setContextName() API.
    }
}
