package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class IfModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create an instance of IfModel
        IfModel original = new IfModel();

        // Act: invoke the protected makeNewInstance() via reflection
        Method makeNewInstanceMethod = IfModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: the result is a non‑null, distinct IfModel instance
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of IfModel", result instanceof IfModel);
        assertEquals("Result should be exactly of type IfModel", IfModel.class, result.getClass());
        assertNotSame("Result should be a new instance, not the original", original, result);
    }
}
