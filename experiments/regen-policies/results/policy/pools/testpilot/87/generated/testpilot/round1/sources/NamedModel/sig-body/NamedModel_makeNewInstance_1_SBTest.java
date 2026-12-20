package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class NamedModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original NamedModel instance
        NamedModel original = new NamedModel();

        // Act: invoke the protected makeNewInstance() method
        NamedModel newInstance = original.makeNewInstance();

        // Assert: the returned instance should be non‑null
        assertNotNull("makeNewInstance() returned null", newInstance);

        // Assert: the returned instance should be a different object
        assertNotSame("makeNewInstance() returned the same instance", original, newInstance);

        // Assert: the returned instance should be of type NamedModel
        assertThat(newInstance, Matchers.instanceOf(NamedModel.class));

        // (Optional) Verify that default state is as expected – here we only check that
        // the name (if any) is null, which is the typical default for a freshly created model.
        // This is defensive; if NamedModel does not expose a getName() method the line is ignored.
        try {
            java.lang.reflect.Method getName = NamedModel.class.getMethod("getName");
            Object nameValue = getName.invoke(newInstance);
            assertNull("New instance should have a null name by default", nameValue);
        } catch (NoSuchMethodException ignored) {
            // NamedModel does not have a getName() method – nothing to assert.
        } catch (Exception e) {
            fail("Unexpected exception while checking default state: " + e);
        }
    }
}
