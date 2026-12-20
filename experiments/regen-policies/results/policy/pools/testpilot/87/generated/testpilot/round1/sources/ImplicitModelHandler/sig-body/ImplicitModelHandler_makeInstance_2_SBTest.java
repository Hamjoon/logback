package ch.qos.logback.core.model.processor;

// Required imports
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ImplicitModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class ImplicitModelHandler_makeInstance_2_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the dependencies
        Context context = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        BeanDescriptionCache beanCache = Mockito.mock(BeanDescriptionCache.class);
        Mockito.when(mic.getBeanDescriptionCache()).thenReturn(beanCache);

        // Act: invoke the static factory method
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(context, mic);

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
        assertSame("BeanDescriptionCache should be the one supplied by the ModelInterpretationContext",
                beanCache, actualCache);
    }
}
