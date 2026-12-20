package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.AggregationType;
import ch.qos.logback.core.joran.action.ImplicitModelData;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.action.PropertySetter;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ImplicitModelHandler_postHandle_6_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create mocks required by the handler
        // --------------------------------------------------------------------
        ModelInterpretationContext context = Mockito.mock(ModelInterpretationContext.class);
        Model model = Mockito.mock(Model.class);
        Context logbackContext = Mockito.mock(Context.class);
        BeanDescriptionCache beanCache = Mockito.mock(BeanDescriptionCache.class);

        // --------------------------------------------------------------------
        // A concrete handler that records whether postHandleComplex is invoked
        // --------------------------------------------------------------------
        class TestHandler extends ImplicitModelHandler {
            boolean complexHandled = false;

            TestHandler() {
                super(logbackContext, beanCache);
            }

            @Override
            protected void postHandleComplex(ModelInterpretationContext intercon,
                                             Model model,
                                             ImplicitModelDataForComplexProperty data) {
                complexHandled = true;
            }
        }

        // --------------------------------------------------------------------
        // 1️⃣ Verify the path where implicitModelData is a complex property
        // --------------------------------------------------------------------
        TestHandler handler = new TestHandler();

        // set inError = false
        java.lang.reflect.Field inErrorField = ImplicitModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(handler, false);

        // set implicitModelData to a non‑error complex instance
        java.lang.reflect.Field dataField = ImplicitModelHandler.class.getDeclaredField("implicitModelData");
        dataField.setAccessible(true);
        PropertySetter dummySetter = Mockito.mock(PropertySetter.class);
        ImplicitModelDataForComplexProperty complexData =
                new ImplicitModelDataForComplexProperty(dummySetter, AggregationType.SINGLE, "test");

        // make sure the data itself is not in error
        java.lang.reflect.Field dataInError = ImplicitModelData.class.getDeclaredField("inError");
        dataInError.setAccessible(true);
        dataInError.setBoolean(complexData, false);

        dataField.set(handler, complexData);

        // act
        handler.postHandle(context, model);

        // assert
        assertTrue("postHandleComplex should be invoked for a complex property",
                handler.complexHandled);

        // --------------------------------------------------------------------
        // 2️⃣ Verify the early‑return path when implicitModelData is null
        // --------------------------------------------------------------------
        TestHandler handler2 = new TestHandler();

        // reset fields for the second instance
        inErrorField.setBoolean(handler2, false);
        dataField.set(handler2, null);
        handler2.complexHandled = false; // ensure clean state

        // act
        handler2.postHandle(context, model);

        // assert
        assertFalse("postHandleComplex must NOT be invoked when implicitModelData is null",
                handler2.complexHandled);
    }
}
