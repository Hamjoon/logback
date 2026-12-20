package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.spi.AggregationType;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.util.StatusUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ImplicitModelHandler_doComplex_5_SBTest {

    /**
     * A simple dummy component that implements {@link ch.qos.logback.core.spi.ContextAware}
     * so that we can verify that the {@code Context} is injected by {@code doComplex}.
     */
    public static class DummyComponent implements ch.qos.logback.core.spi.ContextAware {
        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        // The remaining ContextAware methods are no‑ops for the test.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
    }

    @Test
    public void testDoComplex() throws Exception {
        // ----- Mocks & test data -------------------------------------------------
        // Mock the interpretation context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // Mock the component model
        ComponentModel componentModel = mock(ComponentModel.class);
        // Mock the parent bean (not used when fqcn is supplied)
        PropertySetter parentBean = mock(PropertySetter.class);
        // Mock the Logback context that will be injected into the created component
        Context logbackContext = mock(Context.class);

        // Prepare a holder for the nested complex property instance
        AtomicReference<Object> nestedInstance = new AtomicReference<>();

        // ----- Stubbing -----------------------------------------------------------
        when(componentModel.getClassName()).thenReturn(DummyComponent.class.getName());
        when(componentModel.getTag()).thenReturn("dummyTag");

        // The interpretation context simply returns the same string for substitution
        when(mic.subst(DummyComponent.class.getName())).thenReturn(DummyComponent.class.getName());
        // The import map resolves the class name to the fully‑qualified name of DummyComponent
        when(mic.getImport(DummyComponent.class.getName())).thenReturn(DummyComponent.class.getName());
        // Default nested component registry is not needed for this path
        when(mic.getDefaultNestedComponentRegistry()).thenReturn(null);
        // pushObject should receive the newly created component instance
        doNothing().when(mic).pushObject(any());

        // Action data – we use a real instance because the handler accesses its fields directly
        ImplicitModelDataForComplexProperty actionData = new ImplicitModelDataForComplexProperty();
        actionData.parentBean = parentBean;
        actionData.propertyName = "dummyProperty";
        actionData.aggregationType = AggregationType.AS_ELEMENT;

        // Capture the instance set via setNestedComplexProperty
        doAnswer(invocation -> {
            nestedInstance.set(invocation.getArgument(0));
            return null;
        }).when(actionData).setNestedComplexProperty(any());

        // Return the stored instance when getNestedComplexProperty is called
        when(actionData.getNestedComplexProperty()).thenAnswer(invocation -> nestedInstance.get());

        // ----- Handler under test -------------------------------------------------
        BeanDescriptionCache cache = mock(BeanDescriptionCache.class);
        ImplicitModelHandler handler = new ImplicitModelHandler(logbackContext, cache);

        // ----- Execute the method ------------------------------------------------
        handler.doComplex(mic, componentModel, actionData);

        // ----- Verify outcomes ----------------------------------------------------
        // Verify that a nested instance was created and stored
        Object created = nestedInstance.get();
        assertNotNull("Nested complex property should have been created", created);
        assertTrue("Created instance should be of type DummyComponent",
                created instanceof DummyComponent);

        // Verify that the handler pushed the instance onto the object stack
        verify(mic, times(1)).pushObject(created);

        // Verify that the created DummyComponent received the Logback context
        DummyComponent dummy = (DummyComponent) created;
        assertSame("Context should have been injected into the created component",
                logbackContext, dummy.getContext());

        // Ensure that the action data is not marked as error
        assertFalse("Action data should not be in error state", actionData.inError);
    }
}
