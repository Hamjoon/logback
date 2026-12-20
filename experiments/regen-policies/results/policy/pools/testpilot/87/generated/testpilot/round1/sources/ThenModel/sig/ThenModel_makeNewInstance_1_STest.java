package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Test for the protected {@code makeNewInstance()} method of {@link ThenModel}.
 * The test verifies that a new, distinct instance of {@code ThenModel} is created.
 */
public class ThenModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a concrete instance of ThenModel.
        // ThenModel is abstract in the original library, so we use an anonymous subclass.
        ThenModel original = new ThenModel() {
            // No additional behaviour needed for this test.
        };

        // Act: invoke the protected makeNewInstance() via reflection.
        Method makeNewInstanceMethod = ThenModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: the result should be a non‑null, distinct instance of ThenModel.
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of ThenModel", result instanceof ThenModel);
        assertNotSame("Result should be a new instance, not the original object", original, result);

        // Additionally, verify that the new instance is also a Model (as ThenModel implements Model).
        assertTrue("Result should also be an instance of Model", result instanceof Model);
    }
}
