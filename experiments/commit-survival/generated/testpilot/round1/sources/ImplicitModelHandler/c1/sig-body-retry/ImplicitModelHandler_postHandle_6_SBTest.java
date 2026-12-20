package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelData;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImplicitModelHandler_postHandle_6_SBTest {

    /**
     * Verifies that {@link ImplicitModelHandler#postHandle(ModelInterpretationContext, Model)}
     * delegates to {@code postHandleComplex} when the stored {@code implicitModelData}
     * is an instance of {@link ImplicitModelDataForComplexProperty} and no error flags are set.
     */
    @Test
    public void testPostHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the constructor arguments required by ImplicitModelHandler
        Context mockContext = Mockito.mock(Context.class);
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);

        // Create a concrete handler that records a call to postHandleComplex
        class TestHandler extends ImplicitModelHandler {
            boolean postHandleComplexCalled = false;
            ModelInterpretationContext receivedContext = null;
            Model receivedModel = null;
            ImplicitModelDataForComplexProperty receivedData = null;

            TestHandler() {
                super(mockContext, mockCache);
            }

            @Override
            protected void postHandleComplex(ModelInterpretationContext intercon,
                                             Model model,
                                             ImplicitModelDataForComplexProperty data) {
                postHandleComplexCalled = true;
                receivedContext = intercon;
                receivedModel = model;
                receivedData = data;
            }
        }

        TestHandler handler = new TestHandler();

        // Force the internal state: inError = false, implicitModelData = mock of
        // ImplicitModelDataForComplexProperty with inError = false
        Field inErrorField = ImplicitModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        inErrorField.setBoolean(handler, false);

        // mock the complex property data
        ImplicitModelDataForComplexProperty complexData = Mockito.mock(ImplicitModelDataForComplexProperty.class);
        // ensure its inError flag is false (the field is defined in the super‑class ImplicitModelData)
        Field dataErrorField = ImplicitModelData.class.getDeclaredField("inError");
        dataErrorField.setAccessible(true);
        dataErrorField.setBoolean(complexData, false);

        // inject the mock into the handler
        Field dataField = ImplicitModelHandler.class.getDeclaredField("implicitModelData");
        dataField.setAccessible(true);
        dataField.set(handler, complexData);

        // mock the parameters passed to postHandle
        ModelInterpretationContext mockInterpretationContext = Mockito.mock(ModelInterpretationContext.class);
        Model mockModel = Mockito.mock(Model.class);

        // ----- act -----------------------------------------------------------
        handler.postHandle(mockInterpretationContext, mockModel);

        // ----- assert --------------------------------------------------------
        assertTrue("postHandleComplex should have been invoked", handler.postHandleComplexCalled);
        assertSame("Context passed to postHandleComplex must be the same as the one supplied to postHandle",
                mockInterpretationContext, handler.receivedContext);
        assertSame("Model passed to postHandleComplex must be the same as the one supplied to postHandle",
                mockModel, handler.receivedModel);
        assertSame("ImplicitModelDataForComplexProperty instance must be forwarded unchanged",
                complexData, handler.receivedData);
    }
}
