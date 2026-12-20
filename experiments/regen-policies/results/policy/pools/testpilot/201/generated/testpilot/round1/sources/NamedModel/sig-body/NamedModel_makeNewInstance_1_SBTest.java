package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link NamedModel#makeNewInstance()}.
 */
public class NamedModel_makeNewInstance_1_SBTest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method.
     */
    private static class TestNamedModel extends NamedModel {
        NamedModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance of the exposing subclass
        TestNamedModel original = new TestNamedModel();

        // Act: invoke the protected method via the subclass
        NamedModel newInstance = original.invokeMakeNewInstance();

        // Assert: a new, non‑null instance of the exact type is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertThat("Returned object should be an instance of NamedModel",
                newInstance, Matchers.instanceOf(NamedModel.class));
        assertNotSame("Returned instance should be a different object",
                original, newInstance);
        // Optional sanity check: the class of the new instance should be exactly NamedModel,
        // not the subclass used to expose the method.
        assertEquals("Returned instance should be of type NamedModel",
                NamedModel.class, newInstance.getClass());
    }
}
