package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Method;

public class IfModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange: create a concrete IfModel instance
        IfModel original = new IfModel();

        // Act: invoke the protected makeNewInstance() via reflection
        Method makeNewInstanceMethod = IfModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);

        // Assert: result is a non‑null IfModel and a distinct object
        assertNotNull("makeNewInstance() should not return null", result);
        assertTrue("Result should be an instance of IfModel", result instanceof IfModel);
        assertNotSame("Result should be a new instance, not the original", original, result);
        // Additionally, the class of the new instance should be exactly IfModel
        assertEquals("The new instance should be of the same class as the original",
                original.getClass(), result.getClass());
    }
}
