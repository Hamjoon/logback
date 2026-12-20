package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.MockedStatic;

import static org.mockito.Mockito.*;

public class ModelUtil_setProperty_2_SBDTest {

    @Test
    public void testSetProperty() {
        // common test data
        String key = "testKey";
        String value = "testValue";

        // -----------------------------------------------------------------
        // 1. LOCAL scope – should delegate to mic.addSubstitutionProperty(...)
        // -----------------------------------------------------------------
        ModelInterpretationContext micLocal = mock(ModelInterpretationContext.class);
        ModelUtil.setProperty(micLocal, key, value, Scope.LOCAL);
        verify(micLocal, times(1)).addSubstitutionProperty(eq(key), eq(value));
        verifyNoMoreInteractions(micLocal);

        // -----------------------------------------------------------------
        // 2. CONTEXT scope – should put the property into the underlying Context
        // -----------------------------------------------------------------
        ModelInterpretationContext micContext = mock(ModelInterpretationContext.class);
        Context mockContext = mock(Context.class);
        when(micContext.getContext()).thenReturn(mockContext);

        ModelUtil.setProperty(micContext, key, value, Scope.CONTEXT);
        verify(micContext, times(1)).getContext();
        verify(mockContext, times(1)).putProperty(eq(key), eq(value));
        verifyNoMoreInteractions(micContext, mockContext);

        // -----------------------------------------------------------------
        // 3. SYSTEM scope – should call OptionHelper.setSystemProperty(...)
        // -----------------------------------------------------------------
        ModelInterpretationContext micSystem = mock(ModelInterpretationContext.class);
        try (MockedStatic<OptionHelper> mockedOptionHelper = mockStatic(OptionHelper.class)) {
            ModelUtil.setProperty(micSystem, key, value, Scope.SYSTEM);
            mockedOptionHelper.verify(() ->
                    OptionHelper.setSystemProperty(eq(micSystem), eq(key), eq(value)),
                    times(1));
        }
    }
}
