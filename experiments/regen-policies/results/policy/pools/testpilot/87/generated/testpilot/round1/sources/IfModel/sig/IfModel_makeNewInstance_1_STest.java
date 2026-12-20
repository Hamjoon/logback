package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code makeNewInstance()} method of {@link IfModel}.
 * The method is accessed via reflection because it is not public.
 */
public class IfModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Create an original IfModel and give it a non‑default state.
        IfModel original = new IfModel();

        // The field that holds the condition is called "test" in the source.
        // We set it to a non‑null value so we can later verify that the new
        // instance does not copy this state.
        Field testField = IfModel.class.getDeclaredField("test");
        testField.setAccessible(true);
        testField.set(original, "someCondition");

        // Access the protected makeNewInstance() method via reflection.
        Method makeNewInstanceMethod = IfModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Model newInstance = (Model) makeNewInstanceMethod.invoke(original);

        // The new instance must be a different object.
        assertNotSame("makeNewInstance should return a new object", original, newInstance);

        // It must be of the same concrete type (IfModel).
        assertTrue("Returned instance should be an IfModel", newInstance instanceof IfModel);

        // The state of the new instance must be the default (i.e., the 'test' field cleared).
        Object newTestValue = testField.get(newInstance);
        assertNull("The 'test' field of the new instance should be null", newTestValue);
    }
}
