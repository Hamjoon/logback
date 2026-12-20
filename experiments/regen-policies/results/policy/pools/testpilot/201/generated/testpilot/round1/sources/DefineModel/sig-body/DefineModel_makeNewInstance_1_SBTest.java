package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link DefineModel#makeNewInstance()}.
 */
public class DefineModel_makeNewInstance_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code makeNewInstance} method.
     */
    private static class TestDefineModel extends DefineModel {
        public DefineModel callMakeNewInstance() {
            // invoke the protected method from the superclass
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance of the test subclass
        TestDefineModel original = new TestDefineModel();

        // Act: obtain a new instance via the protected method
        DefineModel newInstance = original.callMakeNewInstance();

        // Assert: the returned object is a non‑null DefineModel and not the same as the original
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertThat(newInstance, Matchers.instanceOf(DefineModel.class));
        assertNotSame("makeNewInstance() should return a new instance", original, newInstance);
    }
}
