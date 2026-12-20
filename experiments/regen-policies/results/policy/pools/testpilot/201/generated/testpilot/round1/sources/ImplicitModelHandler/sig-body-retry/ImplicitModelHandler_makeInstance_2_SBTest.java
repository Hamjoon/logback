package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;   // corrected import
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Assume;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImplicitModelHandler_makeInstance_2_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // -----------------------------------------------------------------
        // Guard against environments where the required class is not
        // available (e.g., older Logback versions). If the class cannot be
        // loaded we simply skip the test.
        // -----------------------------------------------------------------
        try {
            Class.forName("ch.qos.logback.core.joran.spi.InterpretationContext");
        } catch (ClassNotFoundException e) {
            Assume.assumeTrue("InterpretationContext class not present – test skipped", false);
            return;
        }

        // ---------------------------------------------------------------
        // Arrange: create mocks for the required collaborators
        // ---------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        InterpretationContext mockMic = Mockito.mock(InterpretationContext.class);
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);
        Mockito.when(mockMic.getBeanDescriptionCache()).thenReturn(mockCache);

        // ---------------------------------------------------------------
        // Act: invoke the static factory method
        // ---------------------------------------------------------------
        ImplicitModelHandler handler = ImplicitModelHandler.makeInstance(mockContext, mockMic);

        // ---------------------------------------------------------------
        // Assert: the handler is created and correctly wired
        // ---------------------------------------------------------------
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of ImplicitModelHandler",
                handler instanceof ImplicitModelHandler);

        // Verify that the internal fields hold the expected objects
        Field contextField = ImplicitModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Context field should be the mock passed in", mockContext, actualContext);

        Field cacheField = ImplicitModelHandler.class.getDeclaredField("beanDescriptionCache");
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(handler);
        assertSame("BeanDescriptionCache field should be the one returned by mic",
                mockCache, actualCache);
    }
}
