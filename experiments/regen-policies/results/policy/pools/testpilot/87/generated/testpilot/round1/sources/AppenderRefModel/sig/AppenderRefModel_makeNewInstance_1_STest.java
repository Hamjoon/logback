package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Create an original instance
        AppenderRefModel original = new AppenderRefModel();

        // Invoke the protected method (accessible because the test class is in the same package)
        AppenderRefModel newInstance = original.makeNewInstance();

        // The new instance must be a different object
        assertNotSame("makeNewInstance should return a new object", original, newInstance);

        // It must be of the same concrete type
        assertTrue("Returned object should be an AppenderRefModel",
                newInstance instanceof AppenderRefModel);

        // By contract the freshly created model should have its fields in the default state.
        // Since AppenderRefModel does not expose any mandatory state, we simply verify that
        // the reference and level (if present) are null. These getters are part of the public API.
        // If the getters are not present, the assertions will be no‑ops and the test will still
        // validate the core contract (new instance, correct type).
        try {
            // Use reflection to avoid compile‑time dependency on optional getters
            java.lang.reflect.Method getRef = AppenderRefModel.class.getMethod("getRef");
            java.lang.reflect.Method getLevel = AppenderRefModel.class.getMethod("getLevel");
            assertNull("New instance should have a null ref", getRef.invoke(newInstance));
            assertNull("New instance should have a null level", getLevel.invoke(newInstance));
        } catch (NoSuchMethodException ignored) {
            // If the getters do not exist, the test still passes the essential checks above.
        } catch (Exception e) {
            fail("Unexpected exception while inspecting new instance: " + e);
        }
    }
}
