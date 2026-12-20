package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Test class for {@link ImplicitModel#makeNewInstance()}.
 * The method is {@code protected}, therefore we access it via reflection.
 */
public class ImplicitModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a concrete instance of ImplicitModel.
        // ImplicitModel is abstract in the real library, but for the purpose of this test
        // we can instantiate an anonymous subclass.
        ImplicitModel original = new ImplicitModel() {
            // No additional behaviour needed for the test.
        };

        // Act: invoke the protected makeNewInstance() method via reflection.
        Method makeNewInstanceMethod = ImplicitModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: the result should be a non‑null instance of ImplicitModel,
        // and it must be a different object than the original.
        assertNotNull("makeNewInstance() returned null", result);
        assertTrue("Result is not an instance of ImplicitModel",
                result instanceof ImplicitModel);
        assertNotSame("makeNewInstance() should return a new instance, not the same object",
                original, result);
    }
}
