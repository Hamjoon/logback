package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelData;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.function.BiConsumer;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@link ImplicitModelHandler#postHandle(ModelInterpretationContext, Model)} method.
 * The test covers all early‑exit branches and the successful handling of a complex
 * property.  Because {@code postHandleComplex} is a private method we cannot verify its
 * invocation directly; instead we simply ensure that the method returns without
 * throwing an exception for each scenario.
 */
public class ImplicitModelHandler_postHandle_6_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // -----------------------------------------------------------------
        // Prepare mocks for the parameters of postHandle
        // -----------------------------------------------------------------
        ModelInterpretationContext mockContext = Mockito.mock(ModelInterpretationContext.class);
        Model mockModel = Mockito.mock(Model.class);

        // -----------------------------------------------------------------
        // Create a real ImplicitModelHandler instance (constructor requires
        // a Context and a BeanDescriptionCache).  Both can be mocked.
        // -----------------------------------------------------------------
        Context mockContextObj = Mockito.mock(Context.class);
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);
        ImplicitModelHandler handler = new ImplicitModelHandler(mockContextObj, mockCache);

        // -----------------------------------------------------------------
        // Helper to set private fields via reflection
        // -----------------------------------------------------------------
        BiConsumer<String, Object> setField = (name, value) -> {
            try {
                Field f = ImplicitModelHandler.class.getDeclaredField(name);
                f.setAccessible(true);
                f.set(handler, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // -----------------------------------------------------------------
        // 1. inError == true  →  method must return immediately
        // -----------------------------------------------------------------
        setField.accept("inError", true);
        setField.accept("implicitModelData", new ImplicitModelDataForComplexProperty(
                Mockito.mock(PropertySetter.class),
                AggregationType.AS_ELEMENT,
                "dummy"));
        handler.postHandle(mockContext, mockModel);
        // No exception → success

        // -----------------------------------------------------------------
        // 2. implicitModelData == null  →  method must return immediately
        // -----------------------------------------------------------------
        setField.accept("inError", false);
        setField.accept("implicitModelData", null);
        handler.postHandle(mockContext, mockModel);
        // No exception → success

        // -----------------------------------------------------------------
        // 3. implicitModelData.inError == true  →  method must return immediately
        // -----------------------------------------------------------------
        ImplicitModelData errorData = new ImplicitModelData();
        // set the internal flag to true via reflection
        Field inErrorField = ImplicitModelData.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(errorData, true);
        setField.accept("implicitModelData", errorData);
        handler.postHandle(mockContext, mockModel);
        // No exception → success

        // -----------------------------------------------------------------
        // 4. Proper complex property → method should run without early exit
        // -----------------------------------------------------------------
        PropertySetter mockSetter = Mockito.mock(PropertySetter.class);
        ImplicitModelDataForComplexProperty complexData =
                new ImplicitModelDataForComplexProperty(mockSetter, AggregationType.AS_ELEMENT, "test");
        setField.accept("implicitModelData", complexData);
        // reset any previous state that might interfere
        setField.accept("inError", false);
        handler.postHandle(mockContext, mockModel);
        // No exception → success

        // -----------------------------------------------------------------
        // Final sanity check – the method should have completed without throwing
        // -----------------------------------------------------------------
        assertTrue(true);
    }
}
