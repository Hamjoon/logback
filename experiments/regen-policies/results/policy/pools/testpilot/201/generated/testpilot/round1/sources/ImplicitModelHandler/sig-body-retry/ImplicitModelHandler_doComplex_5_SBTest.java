package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ImplicitModelHandler_doComplex_5_SBTest {

    /**
     * Simple component used for the test. Implements {@link ContextAware}
     * so that we can verify that the handler correctly injects the {@link Context}
     * into the newly created instance.
     */
    public static class DummyComponent implements ContextAware {
        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void addInfo(String msg) { }

        @Override
        public void addInfo(String msg, Throwable ex) { }

        @Override
        public void addWarn(String msg) { }

        @Override
        public void addWarn(String msg, Throwable ex) { }

        @Override
        public void addError(String msg) { }

        @Override
        public void addError(String msg, Throwable ex) { }
    }

    @Test
    public void testDoComplex() throws Exception {
        // -----------------------------------------------------------------
        // Mocks & test data
        // -----------------------------------------------------------------
        // Mock the Logback Context that will be injected into the component.
        Context mockContext = mock(Context.class);

        // Mock the interpretation context used by the handler.
        ModelInterpretationContext mockInterpretationContext = mock(ModelInterpretationContext.class);
        when(mockInterpretationContext.subst("DummyComponent")).thenReturn("DummyComponent");
        // No explicit import – we want the handler to resolve the class via implicit rules.
        when(mockInterpretationContext.getImport("DummyComponent")).thenReturn(null);
        // The default nested component registry is not needed for this test.
        when(mockInterpretationContext.getDefaultNestedComponentRegistry()).thenReturn(null);

        // Mock the component model that supplies the class name.
        ComponentModel mockComponentModel = mock(ComponentModel.class);
        when(mockComponentModel.getClassName()).thenReturn("DummyComponent");
        when(mockComponentModel.getTag()).thenReturn("dummyTag");

        // Mock the PropertySetter that supplies the implicit‑rule lookup.
        PropertySetter mockParentBean = mock(PropertySetter.class);
        when(mockParentBean.getClassNameViaImplicitRules(
                eq("dummyProp"),
                any(AggregationType.class),
                isNull()))
                .thenReturn((Class<?>) DummyComponent.class);

        // -----------------------------------------------------------------
        // Prepare the action data (real instance, fields set via reflection)
        // -----------------------------------------------------------------
        ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty();

        // parentBean
        Field parentBeanField = ImplicitModelDataForComplexProperty.class.getDeclaredField("parentBean");
        parentBeanField.setAccessible(true);
        parentBeanField.set(actionData, mockParentBean);

        // propertyName
        Field propertyNameField = ImplicitModelDataForComplexProperty.class.getDeclaredField("propertyName");
        propertyNameField.setAccessible(true);
        propertyNameField.set(actionData, "dummyProp");

        // aggregationType (any value – we use AS_ELEMENT)
        Field aggregationTypeField = ImplicitModelDataForComplexProperty.class.getDeclaredField("aggregationType");
        aggregationTypeField.setAccessible(true);
        aggregationTypeField.set(actionData, AggregationType.AS_ELEMENT);

        // -----------------------------------------------------------------
        // Instantiate the handler and inject the mocked Context.
        // -----------------------------------------------------------------
        ImplicitModelHandler handler = new ImplicitModelHandler();

        // The handler stores the Context in a private field named "context".
        Field ctxField = ImplicitModelHandler.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(handler, mockContext);

        // -----------------------------------------------------------------
        // Execute the method under test.
        // -----------------------------------------------------------------
        handler.doComplex(mockInterpretationContext, mockComponentModel, actionData);

        // -----------------------------------------------------------------
        // Verify the results.
        // -----------------------------------------------------------------
        // The nested complex property must have been created.
        Object nested = actionData.getNestedComplexProperty();
        assertNotNull("Nested complex property should not be null", nested);
        assertTrue("Nested complex property should be an instance of DummyComponent",
                nested instanceof DummyComponent);

        // The component must have received the Context.
        DummyComponent dummy = (DummyComponent) nested;
        assertSame("Context should have been injected into the component", mockContext, dummy.getContext());

        // The interpretation context must have received the new object on its stack.
        verify(mockInterpretationContext, times(1)).pushObject(dummy);
    }
}
