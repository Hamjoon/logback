package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code makeNewInstance()} method of {@link IfModel}.
 * The method is accessed via reflection because it is not public.
 *
 * <p>The original test tried to access a field named {@code test}, but the
 * current Logback source uses a different field name (e.g. {@code condition}).
 * To make the test robust against such implementation details we use the
 * public setter/getter methods ( {@code setTest}/{@code getTest} or
 * {@code setCondition}/{@code getCondition}) instead of accessing the field
 * directly.</p>
 */
public class IfModel_makeNewInstance_1_STest {

    /**
     * Helper that tries to locate a setter method for the condition string.
     * It first looks for {@code setTest(String)} and, if not found,
     * falls back to {@code setCondition(String)}.
     */
    private static Method findConditionSetter() throws NoSuchMethodException {
        try {
            return IfModel.class.getDeclaredMethod("setTest", String.class);
        } catch (NoSuchMethodException e) {
            // older/newer Logback versions may use a different name
            return IfModel.class.getDeclaredMethod("setCondition", String.class);
        }
    }

    /**
     * Helper that tries to locate a getter method for the condition string.
     * It first looks for {@code getTest()} and, if not found,
     * falls back to {@code getCondition()}.
     */
    private static Method findConditionGetter() throws NoSuchMethodException {
        try {
            return IfModel.class.getDeclaredMethod("getTest");
        } catch (NoSuchMethodException e) {
            return IfModel.class.getDeclaredMethod("getCondition");
        }
    }

    @Test
    public void testMakeNewInstance() throws Exception {
        // Create an original IfModel and give it a non‑default state.
        IfModel original = new IfModel();

        // Set the condition to a non‑null value using the appropriate setter.
        Method setter = findConditionSetter();
        setter.setAccessible(true);
        setter.invoke(original, "someCondition");

        // Access the protected makeNewInstance() method via reflection.
        Method makeNewInstanceMethod = IfModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Model newInstance = (Model) makeNewInstanceMethod.invoke(original);

        // The new instance must be a different object.
        assertNotSame("makeNewInstance should return a new object", original, newInstance);

        // It must be of the same concrete type (IfModel).
        assertTrue("Returned instance should be an IfModel", newInstance instanceof IfModel);

        // Verify that the condition field of the new instance is cleared (default state).
        Method getter = findConditionGetter();
        getter.setAccessible(true);
        Object newConditionValue = getter.invoke(newInstance);
        assertNull("The condition field of the new instance should be null", newConditionValue);
    }
}
