package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Test for {@link ComponentModel#makeNewInstance()}.
 *
 * The test creates a concrete anonymous subclass of {@link ComponentModel}
 * (the class is abstract in the Logback source). It then uses reflection to
 * invoke the protected {@code makeNewInstance()} method and verifies that:
 *
 * <ul>
 *   <li>The method returns a non‑null object.</li>
 *   <li>Two successive invocations return distinct objects (i.e. a new
 *       instance is created each time).</li>
 *   <li>The objects returned by successive calls are of the same runtime
 *       class.</li>
 * </ul>
 *
 * This covers the contract of {@code makeNewInstance()} without needing to
 * know the concrete component class used by the model.
 */
public class ComponentModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Create a concrete (anonymous) subclass of ComponentModel.
        ComponentModel model = new ComponentModel() {
            // No additional behaviour required for this test.
        };

        // Access the protected makeNewInstance() method via reflection.
        Method makeNewInstanceMethod = ComponentModel.class
                .getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);

        // Invoke the method twice.
        Object firstInstance = makeNewInstanceMethod.invoke(model);
        Object secondInstance = makeNewInstanceMethod.invoke(model);

        // Verify that the returned objects are non‑null.
        assertNotNull("First instance should not be null", firstInstance);
        assertNotNull("Second instance should not be null", secondInstance);

        // Verify that each call creates a new object (different references).
        assertNotSame("Two calls should produce distinct instances",
                firstInstance, secondInstance);

        // Verify that both instances are of the same runtime class.
        assertEquals("Instances should be of the same class",
                firstInstance.getClass(), secondInstance.getClass());
    }
}
