package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ImplicitModelHandler_doComplex_5_SBTest {

    /**
     * Dummy component used for the test. It implements {@link ContextAware}
     * so that we can verify that the handler correctly injects the {@link Context}
     * into the newly created instance.
     */
    public static class DummyComponent implements ContextAware {
        private Context context;

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return this.context; }

        // The remaining ContextAware methods are not needed for the test.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    @Test
    public void testDoComplex() throws Exception {
        // -----------------------------------------------------------------
        // Mocks and test data
        // -----------------------------------------------------------------
        // Mock the Context that will be injected into the created component.
        Context mockContext = mock(Context.class);

        // Mock the ModelInterpretationContext used by the handler.
        ModelInterpretationContext mockInterpretationContext = mock(ModelInterpretationContext.class);
        // The class name supplied by the component model.
        String simpleClassName = "DummyComponent";
        // Fully‑qualified class name of the dummy component (inner static class).
        String fqcn = ImplicitModelHandler_doComplex_5_SBTest.DummyComponent.class.getName();

        // The handler performs a substitution on the class name; we simply return it unchanged.
        when(mockInterpretationContext.subst(simpleClassName)).thenReturn(simpleClassName);
        // The import map returns the fully‑qualified name for the simple name.
        when(mockInterpretationContext.getImport(simpleClassName)).thenReturn(fqcn);
        // pushObject is a void method – we only need to verify that it is called later.
        doNothing().when(mockInterpretationContext).pushObject(any());

        // Mock the ComponentModel that supplies the class name and tag.
        ComponentModel mockComponentModel = mock(ComponentModel.class);
        when(mockComponentModel.getClassName()).thenReturn(simpleClassName);
        when(mockComponentModel.getTag()).thenReturn("dummyTag");

        // Mock the action data object that carries information for the complex property.
        ImplicitModelDataForComplexProperty mockActionData = mock(ImplicitModelDataForComplexProperty.class);
        // parentBean is not used in this path because the import resolves the class.
        when(mockActionData.parentBean).thenReturn(null);
        // propertyName / aggregationType are irrelevant for this particular scenario.
        when(mockActionData.getPropertyName()).thenReturn("someProperty");
        when(mockActionData.getAggregationType()).thenReturn(AggregationType.AS_ELEMENT);

        // -----------------------------------------------------------------
        // Create the handler and inject the mocked Context.
        // -----------------------------------------------------------------
        ImplicitModelHandler handler = new ImplicitModelHandler();

        // ImplicitModelHandler inherits from ContextAwareBase, which provides a
        // public setContext(Context) method. If for any reason the method is not
        // present (e.g., a different Logback version), fall back to reflection.
        try {
            handler.getClass().getMethod("setContext", Context.class)
                    .invoke(handler, mockContext);
        } catch (NoSuchMethodException e) {
            // Use reflection to set the private 'context' field directly.
            Field ctxField = ImplicitModelHandler.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            ctxField.set(handler, mockContext);
        }

        // -----------------------------------------------------------------
        // Execute the method under test.
        // -----------------------------------------------------------------
        handler.doComplex(mockInterpretationContext, mockComponentModel, mockActionData);

        // -----------------------------------------------------------------
        // Verify that a new instance of DummyComponent was created,
        // that it was stored in the action data, that the context was set,
        // and that the instance was pushed onto the interpretation stack.
        // -----------------------------------------------------------------
        ArgumentCaptor<Object> nestedCaptor = ArgumentCaptor.forClass(Object.class);
        verify(mockActionData, times(1)).setNestedComplexProperty(nestedCaptor.capture());

        Object nestedInstance = nestedCaptor.getValue();
        assertNotNull("The nested complex property should not be null", nestedInstance);
        assertTrue("The nested instance should be of type DummyComponent",
                nestedInstance instanceof DummyComponent);

        DummyComponent dummy = (DummyComponent) nestedInstance;
        // The handler should have called setContext on the newly created component.
        assertSame("The DummyComponent should have received the same Context as the handler",
                mockContext, dummy.getContext());

        // Verify that the handler pushed the newly created component onto the stack.
        verify(mockInterpretationContext, times(1)).pushObject(nestedInstance);
    }
}
