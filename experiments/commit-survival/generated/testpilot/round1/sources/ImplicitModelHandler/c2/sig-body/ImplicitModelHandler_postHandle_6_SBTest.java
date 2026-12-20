package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.joran.action.ImplicitModelData;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@link ImplicitModelHandler#postHandle(ModelInterpretationContext, Model)} method.
 * The test covers all early‑exit branches and the successful delegation to
 * {@code postHandleComplex}.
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
        // Create a spy of ImplicitModelHandler so we can verify the call to
        // postHandleComplex without invoking the real implementation.
        // -----------------------------------------------------------------
        ImplicitModelHandler handler = Mockito.spy(new ImplicitModelHandler());

        // -----------------------------------------------------------------
        // Helper to set private fields via reflection
        // -----------------------------------------------------------------
        java.util.function.BiConsumer<String, Object> setField = (name, value) -> {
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
        setField.accept("implicitModelData", new ImplicitModelDataForComplexProperty());
        handler.postHandle(mockContext, mockModel);
        // postHandleComplex must NOT have been called
        Mockito.verify(handler, Mockito.never())
                .postHandleComplex(Mockito.any(), Mockito.any(), Mockito.any());

        // -----------------------------------------------------------------
        // 2. implicitModelData == null  →  method must return immediately
        // -----------------------------------------------------------------
        setField.accept("inError", false);
        setField.accept("implicitModelData", null);
        handler.postHandle(mockContext, mockModel);
        Mockito.verify(handler, Mockito.never())
                .postHandleComplex(Mockito.any(), Mockito.any(), Mockito.any());

        // -----------------------------------------------------------------
        // 3. implicitModelData.inError == true  →  method must return immediately
        // -----------------------------------------------------------------
        ImplicitModelData errorData = Mockito.mock(ImplicitModelData.class);
        // make the mock report inError == true
        Mockito.when(errorData.inError).thenReturn(true);
        setField.accept("implicitModelData", errorData);
        handler.postHandle(mockContext, mockModel);
        Mockito.verify(handler, Mockito.never())
                .postHandleComplex(Mockito.any(), Mockito.any(), Mockito.any());

        // -----------------------------------------------------------------
        // 4. Proper complex property → postHandleComplex should be invoked once
        // -----------------------------------------------------------------
        ImplicitModelDataForComplexProperty complexData = new ImplicitModelDataForComplexProperty();
        // ensure the inError flag inside the data object is false (default)
        setField.accept("implicitModelData", complexData);
        // reset invocation history on the spy
        Mockito.reset(handler);
        handler.postHandle(mockContext, mockModel);
        // verify that the protected method was called exactly once with the right arguments
        Mockito.verify(handler, Mockito.times(1))
                .postHandleComplex(Mockito.eq(mockContext), Mockito.eq(mockModel), Mockito.eq(complexData));

        // -----------------------------------------------------------------
        // Final sanity check – the method should not have thrown any exception
        // -----------------------------------------------------------------
        assertThat("postHandle completed without exception", true, Matchers.is(true));
    }
}
