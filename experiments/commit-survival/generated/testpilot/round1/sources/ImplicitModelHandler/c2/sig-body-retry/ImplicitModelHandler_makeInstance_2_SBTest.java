package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;   // <-- corrected import
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ImplicitModelHandler#makeInstance(Context, InterpretationContext)}.
 */
public class ImplicitModelHandler_makeInstance_2_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        InterpretationContext mockMic = Mockito.mock(InterpretationContext.class);
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);

        // Stub the mic to return the mocked BeanDescriptionCache
        Mockito.when(mockMic.getBeanDescriptionCache()).thenReturn(mockCache);

        // Act: invoke the static factory method
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned object is not null and of the correct type
        assertNotNull("Handler should not be null", handler);
        assertThat(handler, instanceOf(ImplicitModelHandler.class));

        // Use reflection to verify that the internal fields were set correctly
        java.lang.reflect.Field contextField = ImplicitModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Context field should be the same instance passed to makeInstance",
                mockContext, actualContext);

        java.lang.reflect.Field cacheField = ImplicitModelHandler.class.getDeclaredField("beanDescriptionCache");
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(handler);
        assertSame("BeanDescriptionCache field should be the same instance returned by mic",
                mockCache, actualCache);
    }
}
