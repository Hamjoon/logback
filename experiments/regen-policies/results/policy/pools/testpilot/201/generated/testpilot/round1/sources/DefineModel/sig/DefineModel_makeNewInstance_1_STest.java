package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link DefineModel#makeNewInstance()}.
 */
public class DefineModel_makeNewInstance_1_STest {

    /**
     * Simple concrete subclass that exposes the protected {@code makeNewInstance}
     * method for testing.
     */
    private static class TestDefineModel extends DefineModel {
        public DefineModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original instance
        TestDefineModel original = new TestDefineModel();

        // Act: invoke the protected method via the subclass helper
        DefineModel newInstance = original.callMakeNewInstance();

        // Assert: a new, non‑null instance of the same type is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different object", original, newInstance);
        assertThat("Returned object should be an instance of DefineModel", newInstance,
                Matchers.instanceOf(DefineModel.class));
    }
}
