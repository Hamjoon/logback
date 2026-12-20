package ch.qos.logback.core.model.processor;

// Required imports
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;   // <-- corrected import
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ImplicitModelHandler#makeInstance(Context, InterpretationContext)}.
 *
 * The original test failed because the class {@code ModelInterpretationContext}
 * does not exist in the version of Logback used for the kata.  In the current
 * Logback API the same functionality is provided by {@code InterpretationContext}.
 * The test has been updated to use the correct type while keeping the original
 * verification logic.
 */
public class ImplicitModelHandler_makeInstance_2_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the dependencies
        Context context = Mockito.mock(Context.class);
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        BeanDescriptionCache beanCache = Mockito.mock(BeanDescriptionCache.class);
        Mockito.when(ic.getBeanDescriptionCache()).thenReturn(beanCache);

        // Act: invoke the static factory method
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(context, ic);

        // Assert: the handler is created and holds the supplied arguments
        assertNotNull("Handler should not be null", handler);

        // Use reflection to verify the internal fields (they are private in the production code)
        java.lang.reflect.Field ctxField = ImplicitModelHandler.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Object actualContext = ctxField.get(handler);
        assertSame("Context should be the one supplied to makeInstance", context, actualContext);

        java.lang.reflect.Field cacheField = ImplicitModelHandler.class.getDeclaredField("beanDescriptionCache");
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(handler);
        assertSame(
                "BeanDescriptionCache should be the one supplied by the InterpretationContext",
                beanCache,
                actualCache
        );
    }
}
