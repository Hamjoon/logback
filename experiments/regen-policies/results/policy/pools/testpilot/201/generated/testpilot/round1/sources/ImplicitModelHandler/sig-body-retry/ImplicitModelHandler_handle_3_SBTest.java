package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ImplicitModelHandler_handle_3_SBTest {

    @Test
    public void testHandle_whenObjectStackEmpty_setsInError() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Mock the required Logback infrastructure
        Context mockContext = Mockito.mock(Context.class);
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);

        // Create the handler using the constructor that Logback expects
        ImplicitModelHandler handler = new ImplicitModelHandler(mockContext, mockCache);

        // -----------------------------------------------------------------
        // Mock a ModelInterpretationContext without a compile‑time dependency
        // -----------------------------------------------------------------
        // The real class lives in ch.qos.logback.core.joran.spi, but it may be
        // absent from the test class‑path.  We therefore load it reflectively.
        Class<?> micClass = Class.forName("ch.qos.logback.core.joran.spi.ModelInterpretationContext");
        Object micMock = Mockito.mock(micClass, invocation -> {
            // Return true for isObjectStackEmpty(), otherwise default to null
            if ("isObjectStackEmpty".equals(invocation.getMethod().getName())) {
                return true;
            }
            return null;
        });

        // -----------------------------------------------------------------
        // Mock an ImplicitModel (the actual content is irrelevant for this test)
        // -----------------------------------------------------------------
        ImplicitModel implicitModel = Mockito.mock(ImplicitModel.class);

        // -----------------------------------------------------------------
        // Act – invoke the handler via reflection (the method signature uses the
        // reflective class we just created)
        // -----------------------------------------------------------------
        Method handleMethod = ImplicitModelHandler.class.getMethod("handle", micClass, ImplicitModel.class);
        handleMethod.invoke(handler, micMock, implicitModel);

        // -----------------------------------------------------------------
        // Assert – the private flag `inError` must be true
        // -----------------------------------------------------------------
        Field inErrorField = ImplicitModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        boolean inError = (boolean) inErrorField.get(handler);
        assertTrue("Handler should be in error state when object stack is empty", inError);

        // -----------------------------------------------------------------
        // Verify that the interpretation context received no further calls
        // (apart from the stubbed isObjectStackEmpty())
        // -----------------------------------------------------------------
        Mockito.verifyNoMoreInteractions(micMock);
    }
}
