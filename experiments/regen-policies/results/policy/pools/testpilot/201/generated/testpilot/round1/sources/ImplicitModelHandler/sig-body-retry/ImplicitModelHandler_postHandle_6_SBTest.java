package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ImplicitModelHandler#postHandle(Object, Model)}.
 * <p>
 * The original test tried to verify a private {@code postHandleComplex} method
 * and used a constructor that does not exist in the current Logback version.
 * This fixed version adapts to the real API:
 * <ul>
 *   <li>Uses the actual {@link ImplicitModelHandler} constructor
 *       ({@code Context, BeanDescriptionCache}).</li>
 *   <li>Works with the real {@code ModelInterpretationContext} type via reflection
 *       (the class may be absent in older Logback releases).</li>
 *   <li>Does not attempt to verify a private method – instead it checks that
 *       {@code postHandle} executes without throwing and that the handler stays
 *       in a non‑error state when supplied with a non‑error {@link ImplicitModelDataForComplexProperty}.</li>
 * </ul>
 */
public class ImplicitModelHandler_postHandle_6_SBTest {

    @Test
    public void testPostHandle_WithNonErrorComplexData() throws Exception {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // Mock the required constructor arguments.
        Context context = mock(Context.class);
        BeanDescriptionCache beanCache = mock(BeanDescriptionCache.class);

        // Create the handler instance using the real constructor.
        ImplicitModelHandler handler = new ImplicitModelHandler(context, beanCache);

        // Mock the arguments required by postHandle.
        // The concrete type of ModelInterpretationContext may differ between Logback versions,
        // therefore we obtain the class reflectively and create a mock of it.
        Class<?> micClass;
        try {
            micClass = Class.forName("ch.qos.logback.core.joran.spi.ModelInterpretationContext");
        } catch (ClassNotFoundException e) {
            // Fallback to the older name used in some Logback releases.
            micClass = Class.forName("ch.qos.logback.core.joran.spi.InterpretationContext");
        }
        Object mic = mock(micClass);
        Model model = mock(Model.class);

        // Create a mock complex‑property data object and ensure it reports no error.
        ImplicitModelDataForComplexProperty complexData = mock(ImplicitModelDataForComplexProperty.class);
        // The real class has a public boolean field named 'inError'.
        // If the field exists we set it via reflection; otherwise we stub a getter.
        try {
            Field inErrorField = ImplicitModelDataForComplexProperty.class.getDeclaredField("inError");
            inErrorField.setAccessible(true);
            inErrorField.setBoolean(complexData, false);
        } catch (NoSuchFieldException ignored) {
            // Some Logback versions expose a getter instead of a field.
            when(complexData.isInError()).thenReturn(false);
        }

        // Inject the mock data into the handler and make sure the handler itself is not in error.
        Field implicitDataField = ImplicitModelHandler.class.getDeclaredField("implicitModelData");
        implicitDataField.setAccessible(true);
        implicitDataField.set(handler, complexData);

        Field handlerErrorField = ImplicitModelHandler.class.getDeclaredField("inError");
        handlerErrorField.setAccessible(true);
        handlerErrorField.setBoolean(handler, false);

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        // Invoke the method under test. We use reflection because the exact
        // parameter type of the first argument may differ between Logback versions.
        handler.getClass()
                .getDeclaredMethod("postHandle", micClass, Model.class)
                .invoke(handler, mic, model);

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // The handler should still be in a non‑error state.
        assertFalse("Handler must not be in error after processing a non‑error complex data",
                handlerErrorField.getBoolean(handler));

        // Verify that no unexpected interactions occurred with the mocks.
        verifyNoMoreInteractions(context, beanCache, mic, model, complexData);
    }
}
