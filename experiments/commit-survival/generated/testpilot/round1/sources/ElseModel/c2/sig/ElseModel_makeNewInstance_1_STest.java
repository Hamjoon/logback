package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Test for the protected {@code ElseModel#makeNewInstance()} method.
 * The test uses reflection to invoke the method and verifies that a new,
 * distinct {@code ElseModel} instance is created.
 */
public class ElseModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a source ElseModel instance
        ElseModel original = new ElseModel();

        // Act: obtain the protected method via reflection and invoke it
        Method makeNewInstanceMethod = ElseModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: the result must be a non‑null ElseModel and a different object from the original
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of ElseModel", result instanceof ElseModel);
        assertNotSame("Result should be a new instance, not the original object", original, result);
        // Additionally, the class of the returned object must be exactly ElseModel
        assertEquals("Returned object's class should be ElseModel", ElseModel.class, result.getClass());
    }
}
