package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DefineModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // -----------------------------------------------------------------
        // 1. Test handling of a <define> element that supplies a literal value
        // -----------------------------------------------------------------
        // Prepare a mocked DefineModel that represents a literal definition
        DefineModel literalModel = mock(DefineModel.class);
        when(literalModel.getName()).thenReturn("literalProp");
        when(literalModel.getValue()).thenReturn("literalValue");
        when(literalModel.getClassName()).thenReturn(null); // no PropertyDefiner class
        when(literalModel.getScope()).thenReturn(ActionUtil.Scope.LOCAL.name());

        // Mock interpretation context and its underlying Context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Context ctx = mock(Context.class);
        when(mic.getContext()).thenReturn(ctx);

        // Create handler (it requires a Context) and invoke
        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, literalModel);

        // Verify that the property was added with the literal value
        verify(mic, times(1)).addSubstitutionProperty("literalProp", "literalValue");
        // No PropertyDefiner should have been touched
        verifyNoMoreInteractions(mic, ctx);

        // -----------------------------------------------------------------
        // 2. Test handling of a <define> element that uses a PropertyDefiner class
        // -----------------------------------------------------------------
        // Prepare a mocked DefineModel that references a PropertyDefiner
        DefineModel classModel = mock(DefineModel.class);
        when(classModel.getName()).thenReturn("computedProp");
        when(classModel.getValue()).thenReturn(null); // value is supplied by the definer
        when(classModel.getClassName()).thenReturn("com.example.MyDefiner");
        when(classModel.getScope()).thenReturn(ActionUtil.Scope.LOCAL.name());

        // Mock a PropertyDefiner instance that also implements LifeCycle
        PropertyDefiner mockDefiner = mock(PropertyDefiner.class,
                withSettings().extraInterfaces(LifeCycle.class));
        when(mockDefiner.getPropertyValue()).thenReturn("computedValue");

        // Mock static OptionHelper.instantiateByClassName to return our mock definer
        try (MockedStatic<OptionHelper> mockedOptionHelper = Mockito.mockStatic(OptionHelper.class)) {
            mockedOptionHelper.when(() ->
                    OptionHelper.instantiateByClassName(
                            eq("com.example.MyDefiner"),
                            eq(PropertyDefiner.class),
                            eq(ctx)))
                    .thenReturn(mockDefiner);

            // Invoke handler for the class‑based definition
            handler.handle(mic, classModel);
        }

        // Verify lifecycle of the PropertyDefiner (via the LifeCycle interface)
        verify(mockDefiner, times(1)).setContext(ctx);
        verify((LifeCycle) mockDefiner, times(1)).start();
        verify((LifeCycle) mockDefiner, times(1)).stop();

        // Verify that the computed value was added to the substitution map
        verify(mic, times(1)).addSubstitutionProperty("computedProp", "computedValue");
    }
}
