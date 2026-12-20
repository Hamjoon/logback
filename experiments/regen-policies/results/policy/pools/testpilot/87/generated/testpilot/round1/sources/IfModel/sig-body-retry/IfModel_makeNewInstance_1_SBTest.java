package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IfModel_makeNewInstance_1_SBTest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method as a public one.
     */
    private static class ExposedIfModel extends IfModel {
        public IfModel exposeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance of the subclass that can call the protected method.
        ExposedIfModel original = new ExposedIfModel();

        // Act: invoke the protected method via the public wrapper.
        IfModel newInstance = original.exposeMakeNewInstance();

        // Assert: the returned object is a non‑null IfModel and a distinct instance.
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertThat(newInstance, instanceOf(IfModel.class));
        assertNotSame("makeNewInstance() should return a new instance, not the original", original, newInstance);

        // Additional sanity checks: the new instance should have default state (no parent, no children, etc.).
        // Since the internal state of IfModel is not publicly exposed, we simply verify that it is a fresh Model.
        assertTrue("The new instance should also be a Model", newInstance instanceof Model);
    }
}
