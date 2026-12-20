package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code doComplex} method of {@link ImplicitModelHandler}.
 */
public class ImplicitModelHandler_doComplex_5_SBTest {

    /**
     * A simple component class used for the test. It implements {@link ContextAware}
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
            return context;
        }

        // ----- ContextAware required methods (no‑op implementations) -----
        @Override
        public void addError(String msg) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for test
        }
    }

    @Test
    public void testDoComplex() throws Exception {
        // -----------------------------------------------------------------
        // Mocks and stubs
        // -----------------------------------------------------------------
        // Mock the interpretation context
        ModelInterpretationContext interpretationContext = mock(ModelInterpretationContext.class);
        when(interpretationContext.subst(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        // Return the fully‑qualified name of DummyComponent for any import request
        when(interpretationContext.getImport(anyString())).thenReturn(DummyComponent.class.getName());
        // pushObject is a void method – we just verify the call later
        doNothing().when(interpretationContext).pushObject(any());

        // Mock the component model
        ComponentModel componentModel = mock(ComponentModel.class);
        when(componentModel.getClassName()).thenReturn("DummyComponent");
        when(componentModel.getTag()).thenReturn("dummyTag");

        // Mock the action data object
        ImplicitModelDataForComplexProperty actionData = mock(ImplicitModelDataForComplexProperty.class);
        // Capture the nested complex property that the handler sets
        final Object[] nestedHolder = new Object[1];
        doAnswer(invocation -> {
            nestedHolder[0] = invocation.getArgument(0);
            return null;
        }).when(actionData).setNestedComplexProperty(any());
        when(actionData.getNestedComplexProperty()).thenAnswer(invocation -> nestedHolder[0]);

        // -----------------------------------------------------------------
        // Handler under test
        // -----------------------------------------------------------------
        Context mockContext = mock(Context.class);
        // BeanDescriptionCache needs a Context in its constructor
        BeanDescriptionCache beanCache = new BeanDescriptionCache(mockContext);
        ImplicitModelHandler handler = new ImplicitModelHandler(mockContext, beanCache);

        // -----------------------------------------------------------------
        // Execute the method under test
        // -----------------------------------------------------------------
        handler.doComplex(interpretationContext, componentModel, actionData);

        // -----------------------------------------------------------------
        // Verify results
        // -----------------------------------------------------------------
        // The nested property must have been created
        assertNotNull("Nested complex property should have been instantiated", nestedHolder[0]);
        assertTrue("Nested complex property should be an instance of DummyComponent",
                nestedHolder[0] instanceof DummyComponent);

        // The handler must have pushed the newly created object onto the stack
        verify(interpretationContext, times(1)).pushObject(nestedHolder[0]);

        // Because DummyComponent implements ContextAware, the handler must have injected the context
        DummyComponent createdInstance = (DummyComponent) nestedHolder[0];
        assertSame("Context should have been set on the created component", mockContext, createdInstance.getContext());
    }
}
