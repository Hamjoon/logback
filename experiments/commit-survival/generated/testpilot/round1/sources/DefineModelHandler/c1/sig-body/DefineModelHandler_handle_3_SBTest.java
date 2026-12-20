package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DefineModelHandler_handle_3_SBTest {

    /**
     * Tests {@link DefineModelHandler#handle(ch.qos.logback.core.model.processor.ModelInterpretationContext, Model)}.
     * <p>
     * The test covers two situations in a single method (as required):
     * <ul>
     *   <li>Successful handling – a proper {@link PropertyDefiner} instance is created and pushed onto the
     *       {@link ModelInterpretationContext}.</li>
     *   <li>Error handling – when the {@code name} attribute is missing the handler records an error and does
     *       not push any object.</li>
     * </ul>
     */
    @Test
    public void testHandle() throws Exception {
        // -----------------------------------------------------------------
        // Common test fixtures
        // -----------------------------------------------------------------
        // a dummy Context (used only to satisfy the handler's internal field)
        Context mockContext = mock(Context.class);

        // a mock ModelInterpretationContext – we only need getImport and pushObject
        ModelInterpretationContext mockInterpretationContext = mock(ModelInterpretationContext.class);
        // the import mechanism simply returns the class name unchanged
        when(mockInterpretationContext.getImport(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // -----------------------------------------------------------------
        // 1) SUCCESSFUL CASE
        // -----------------------------------------------------------------
        // a DefineModel mock that returns valid attributes
        DefineModel goodDefineModel = mock(DefineModel.class);
        when(goodDefineModel.getName()).thenReturn("myProperty");
        when(goodDefineModel.getClassName()).thenReturn(TestDefiner.class.getName());
        when(goodDefineModel.getScopeStr()).thenReturn("context");
        when(goodDefineModel.getTag()).thenReturn("define");
        when(goodDefineModel.getLineNumber()).thenReturn(42);

        // instantiate the handler and inject the mock Context via reflection
        DefineModelHandler handler = new DefineModelHandler();
        Field ctxField = DefineModelHandler.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(handler, mockContext);

        // invoke the method under test
        handler.handle(mockInterpretationContext, goodDefineModel);

        // verify that the definer was instantiated and pushed
        verify(mockInterpretationContext, times(1)).pushObject(argThat(o -> o instanceof TestDefiner));

        // also check that the private 'definer' field now holds the same instance
        Field definerField = DefineModelHandler.class.getDeclaredField("definer");
        definerField.setAccessible(true);
        Object definerObj = definerField.get(handler);
        assertNotNull("definer should have been set", definerObj);
        assertTrue("definer should be an instance of TestDefiner", definerObj instanceof TestDefiner);

        // -----------------------------------------------------------------
        // 2) ERROR CASE – missing property name
        // -----------------------------------------------------------------
        // reset interactions on the mock interpretation context
        reset(mockInterpretationContext);
        when(mockInterpretationContext.getImport(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // a DefineModel mock that lacks a name (error condition)
        DefineModel badDefineModel = mock(DefineModel.class);
        when(badDefineModel.getName()).thenReturn(null); // missing name
        when(badDefineModel.getClassName()).thenReturn(TestDefiner.class.getName());
        when(badDefineModel.getScopeStr()).thenReturn("context");
        when(badDefineModel.getTag()).thenReturn("define");
        when(badDefineModel.getLineNumber()).thenReturn(99);

        // invoke the handler again with the erroneous model
        handler.handle(mockInterpretationContext, badDefineModel);

        // verify that pushObject was never called because of the error
        verify(mockInterpretationContext, never()).pushObject(any());

        // the private 'inError' flag should be true
        Field inErrorField = DefineModelHandler.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        boolean inError = (boolean) inErrorField.get(handler);
        assertTrue("inError flag should be true when name is missing", inError);
    }

    /**
     * Minimal {@link PropertyDefiner} implementation used for the successful test case.
     */
    public static class TestDefiner implements PropertyDefiner {
        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return context;
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getPropertyValue() {
            return "test";
        }
    }
}
