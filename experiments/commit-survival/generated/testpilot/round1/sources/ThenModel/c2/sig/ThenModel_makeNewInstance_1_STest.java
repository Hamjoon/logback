package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for the protected {@code ThenModel#makeNewInstance()} method.
 */
public class ThenModel_makeNewInstance_1_STest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method as public.
     */
    private static class TestableThenModel extends ThenModel {
        public Model callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance of the testable subclass
        TestableThenModel original = new TestableThenModel();

        // Act: invoke the protected method via the public wrapper
        Model newInstance = original.callMakeNewInstance();

        // Assert: a new, non‑null instance of the correct type is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertThat("Returned object should be a ThenModel", newInstance, Matchers.instanceOf(ThenModel.class));
        assertNotSame("Returned instance should be a different object", original, newInstance);
    }
}
