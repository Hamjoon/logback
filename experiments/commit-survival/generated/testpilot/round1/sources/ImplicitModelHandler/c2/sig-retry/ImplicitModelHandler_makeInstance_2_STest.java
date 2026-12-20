package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Method;

/**
 * Tests for {@link ImplicitModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 *
 * The test verifies that the static factory method returns a non‑null
 * {@link ImplicitModelHandler} instance and that the returned object is of the
 * expected type.  The method is exercised with a mocked {@link Context}
 * instance; the second argument is passed as {@code null} via reflection to
 * avoid a direct compile‑time dependency on {@code ModelInterpretationContext},
 * which may be absent in some test environments.
 */
public class ImplicitModelHandler_makeInstance_2_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create a mock Context
        Context mockContext = Mockito.mock(Context.class);

        // Act: locate the static factory method via reflection and invoke it
        Method makeInstanceMethod = null;
        for (Method m : ImplicitModelHandler.class.getDeclaredMethods()) {
            if ("makeInstance".equals(m.getName()) && m.getParameterCount() == 2) {
                makeInstanceMethod = m;
                break;
            }
        }
        assertNotNull("Could not find makeInstance method via reflection", makeInstanceMethod);
        makeInstanceMethod.setAccessible(true);

        // The second argument (ModelInterpretationContext) is passed as null
        Object result = makeInstanceMethod.invoke(null, mockContext, null);

        // Assert: a non‑null handler of the correct type is returned
        assertNotNull("makeInstance should not return null", result);
        assertTrue("Returned object should be an ImplicitModelHandler",
                result instanceof ImplicitModelHandler);
    }
}
