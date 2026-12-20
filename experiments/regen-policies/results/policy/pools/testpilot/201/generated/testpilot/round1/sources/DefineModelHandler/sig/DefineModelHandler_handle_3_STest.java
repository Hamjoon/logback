package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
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
        // Prepare model
        DefineModel literalModel = new DefineModel();
        literalModel.setName("literalProp");
        literalModel.setValue("literalValue");
        literalModel.setScope(ActionUtil.Scope.LOCAL.name());

        // Mock interpretation context and its underlying Context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Context ctx = mock(Context.class);
        when(mic.getContext()).thenReturn(ctx);

        // Create handler and invoke
        DefineModelHandler handler = new DefineModelHandler();
        handler.handle(mic, literalModel);

        // Verify that the property was added with the literal value
        verify(mic, times(1)).addSubstitutionProperty("literalProp", "literalValue");
        // No PropertyDefiner should have been touched
        verifyNoMoreInteractions(mic, ctx);

        // -----------------------------------------------------------------
        // 2. Test handling of a <define> element that uses a PropertyDefiner class
        // -----------------------------------------------------------------
        // Prepare model that references a PropertyDefiner
        DefineModel classModel = new DefineModel();
        classModel.setName("computedProp");
        classModel.setClassName("com.example.MyDefiner");
        classModel.setScope(ActionUtil.Scope.LOCAL.name());

        // Mock a PropertyDefiner instance
        PropertyDefiner mockDefiner = mock(PropertyDefiner.class);
        when(mockDefiner.getPropertyValue()).thenReturn("computedValue");

        // Mock static OptionHelper.instantiateByClassName to return our mock definer
        try (MockedStatic<OptionHelper> mockedOptionHelper = Mockito.mockStatic(OptionHelper.class)) {
            mockedOptionHelper.when(() ->
                    OptionHelper.instantiateByClassName(
                            eq("com.example.MyDefiner"),
                            eq(PropertyDefiner.class),
                            eq(ctx)))
                    .thenReturn(mockDefiner);

            // Invoke handler
            handler.handle(mic, classModel);
        }

        // Verify lifecycle of the PropertyDefiner
        verify(mockDefiner, times(1)).setContext(ctx);
        verify(mockDefiner, times(1)).start();
        verify(mockDefiner, times(1)).stop();

        // Verify that the computed value was added to the substitution map
        verify(mic, times(1)).addSubstitutionProperty("computedProp", "computedValue");
    }
}
