package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code makeNewInstance()} method of {@link AppenderRefModel}.
 * The method is accessed via reflection because it is not public.
 */
public class AppenderRefModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Create an original instance and give it a non‑default state.
        AppenderRefModel original = new AppenderRefModel();
        // The concrete model has a "ref" attribute; set it to a known value
        // (if the setter does not exist the call is ignored – the test still
        // validates the creation of a new instance).
        try {
            original.getClass()
                    .getMethod("setRef", String.class)
                    .invoke(original, "myAppender");
        } catch (NoSuchMethodException ignored) {
            // The model may not expose a setter; the test proceeds without it.
        }

        // Access the protected makeNewInstance() method via reflection.
        Method makeNewInstanceMethod = AppenderRefModel.class
                .getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);

        // Invoke the method on the original instance.
        Object result = makeNewInstanceMethod.invoke(original);

        // Verify that a new, non‑null instance of the correct type is returned.
        assertNotNull("makeNewInstance() must not return null", result);
        assertTrue("Result must be an AppenderRefModel",
                result instanceof AppenderRefModel);
        AppenderRefModel newInstance = (AppenderRefModel) result;

        // The new instance must be a different object from the original.
        assertNotSame("makeNewInstance() must create a distinct object",
                original, newInstance);

        // The newly created instance should have default state (e.g., no ref set).
        // Use reflection to read the "ref" property if a getter exists.
        try {
            Object refValue = newInstance.getClass()
                    .getMethod("getRef")
                    .invoke(newInstance);
            assertNull("New instance should have a null ref by default", refValue);
        } catch (NoSuchMethodException ignored) {
            // If there is no getter, we cannot assert the default value;
            // the existence of a distinct instance is sufficient.
        }
    }
}
