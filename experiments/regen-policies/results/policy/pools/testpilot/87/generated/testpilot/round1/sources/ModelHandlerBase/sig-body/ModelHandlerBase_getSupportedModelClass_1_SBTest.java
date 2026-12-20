package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import org.mockito.Mockito;

/**
 * Tests the protected {@code getSupportedModelClass()} method of {@link ModelHandlerBase}.
 * The method is expected to return {@link Model}.class by default.
 */
public class ModelHandlerBase_getSupportedModelClass_1_SBTest {

    @Test
    public void testGetSupportedModelClass() throws Exception {
        // Create a real‑method mock of the abstract class so that the protected method
        // can be invoked without needing a concrete subclass implementation.
        ModelHandlerBase handler = Mockito.mock(ModelHandlerBase.class, Mockito.CALLS_REAL_METHODS);

        // Access the protected method via reflection.
        Method method = ModelHandlerBase.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);

        // Invoke the method and capture the result.
        @SuppressWarnings("unchecked")
        Class<? extends Model> result = (Class<? extends Model>) method.invoke(handler);

        // Verify that the default implementation returns Model.class.
        assertEquals("The supported model class should be Model.class", Model.class, result);
    }
}
