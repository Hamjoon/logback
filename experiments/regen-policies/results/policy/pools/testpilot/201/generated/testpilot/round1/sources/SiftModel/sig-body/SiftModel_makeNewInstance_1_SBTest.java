package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link SiftModel#makeNewInstance()}.
 */
public class SiftModel_makeNewInstance_1_SBTest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance} method.
     */
    private static class TestableSiftModel extends SiftModel {
        public SiftModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance of the testable subclass
        TestableSiftModel original = new TestableSiftModel();

        // Act: invoke the protected method via the public wrapper
        SiftModel newInstance = original.callMakeNewInstance();

        // Assert: the method should return a non‑null, distinct SiftModel instance
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertNotSame("makeNewInstance should return a different instance", original, newInstance);
        assertThat("Returned object should be a SiftModel", newInstance, Matchers.instanceOf(SiftModel.class));
    }
}
