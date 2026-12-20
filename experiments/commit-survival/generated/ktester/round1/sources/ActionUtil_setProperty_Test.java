package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActionUtil_setProperty_Test {

    @AfterEach
    void teardownAfterEach() {
        // Ensure that a possible system property set by a previous test does not leak.
        System.clearProperty("test.key");
        System.clearProperty("system.key");
        System.clearProperty("secure.key");
        System.clearProperty("null.key");
    }

    @Test
    void setProperty_localScope_delegatesToAddSubstitutionProperty() {
        // Arrange
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String key = "local.key";
        String value = "localValue";
        // Act
        ActionUtil.setProperty(mic, key, value, Scope.LOCAL);
        // Assert
        verify(mic, times(1)).addSubstitutionProperty(key, value);
        verifyNoMoreInteractions(mic);
    }

    @Test
    void setProperty_contextScope_delegatesToContextPutProperty() {
        // Arrange
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Context ctx = mock(Context.class);
        when(mic.getContext()).thenReturn(ctx);
        String key = "ctx.key";
        String value = "ctxValue";
        // Act
        ActionUtil.setProperty(mic, key, value, Scope.CONTEXT);
        // Assert
        verify(mic, times(1)).getContext();
        verify(ctx, times(1)).putProperty(key, value);
        verifyNoMoreInteractions(mic, ctx);
    }

    @Test
    void setProperty_systemScope_delegatesToOptionHelperSetSystemProperty() {
        // Arrange
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String key = "sys.key";
        String value = "sysValue";
        try (MockedStatic<OptionHelper> mockedOptionHelper = mockStatic(OptionHelper.class)) {
            // Act
            ActionUtil.setProperty(mic, key, value, Scope.SYSTEM);
            // Assert – verify that the static helper was invoked with the exact arguments
            mockedOptionHelper.verify(() -> OptionHelper.setSystemProperty(mic, key, value), times(1));
        }
    }

    @Test
    void setProperty_systemScope_setsActualSystemProperty_whenOptionHelperWorks() {
        // This test goes a step further and checks the real side‑effect of the
        // OptionHelper implementation (it ultimately calls System.setProperty).
        // It is kept separate from the pure mock‑based test above to avoid
        // depending on the internal behaviour of OptionHelper.
        // Arrange
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String key = "test.key";
        String value = "testValue";
        // Act
        ActionUtil.setProperty(mic, key, value, Scope.SYSTEM);
        // Assert – the system property must be present with the expected value.
        assertEquals(value, System.getProperty(key));
    }

    @Test
    void setProperty_nullInterpretationContext_throwsNullPointerException() {
        // Arrange
        ModelInterpretationContext mic = null;
        String key = "any.key";
        String value = "anyValue";
        // Act & Assert
        assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(mic, key, value, Scope.LOCAL));
    }

    @Test
    void setProperty_nullScopeEnum_throwsNullPointerException() {
        // Arrange
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String key = "any.key";
        String value = "anyValue";
        // Act & Assert
        assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(mic, key, value, null));
    }

    @Test
    void setProperty_nullKey_localScope_delegatesCallWithNullKey() {
        // Arrange
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String value = "someValue";
        // Act
        ActionUtil.setProperty(mic, null, value, Scope.LOCAL);
        // Assert – the method should forward the null key to the delegate.
        verify(mic, times(1)).addSubstitutionProperty(null, value);
        verifyNoMoreInteractions(mic);
    }

    @Test
    void setProperty_nullValue_contextScope_delegatesCallWithNullValue() {
        // Arrange
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Context ctx = mock(Context.class);
        when(mic.getContext()).thenReturn(ctx);
        String key = "some.key";
        // Act
        ActionUtil.setProperty(mic, key, null, Scope.CONTEXT);
        // Assert
        verify(mic, times(1)).getContext();
        verify(ctx, times(1)).putProperty(key, null);
        verifyNoMoreInteractions(mic, ctx);
    }

    @Test
    void setProperty_emptyKeyAndValue_systemScope_delegatesCorrectly() {
        // Arrange
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String empty = "";
        try (MockedStatic<OptionHelper> mockedOptionHelper = mockStatic(OptionHelper.class)) {
            // Act
            ActionUtil.setProperty(mic, empty, empty, Scope.SYSTEM);
            // Assert
            mockedOptionHelper.verify(() -> OptionHelper.setSystemProperty(mic, empty, empty), times(1));
        }
    }

    @Test
    void setProperty_nullContextInContextScope_throwsNullPointerException() {
        // Arrange
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getContext()).thenReturn(null);
        String key = "some.key";
        String value = "someValue";
        // Act & Assert
        assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(mic, key, value, Scope.CONTEXT));
    }

    @Test
    void setProperty_nullKey_systemScope_propagatesOptionHelperException() {
        // Arrange
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String value = "someValue";
        try (MockedStatic<OptionHelper> mockedOptionHelper = mockStatic(OptionHelper.class)) {
            mockedOptionHelper.when(() -> OptionHelper.setSystemProperty(mic, null, value)).thenThrow(new IllegalArgumentException("key cannot be null"));
            // Act & Assert
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ActionUtil.setProperty(mic, null, value, Scope.SYSTEM));
            assertEquals("key cannot be null", ex.getMessage());
            mockedOptionHelper.verify(() -> OptionHelper.setSystemProperty(mic, null, value), times(1));
        }
    }

    @Test
    void setProperty_securityExceptionOnSystemScope_propagatesSecurityException() {
        // Arrange
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        String key = "secure.key";
        String value = "secureValue";
        try (MockedStatic<OptionHelper> mockedOptionHelper = mockStatic(OptionHelper.class)) {
            mockedOptionHelper.when(() -> OptionHelper.setSystemProperty(mic, key, value)).thenThrow(new SecurityException("Access denied"));
            // Act & Assert
            SecurityException ex = assertThrows(SecurityException.class, () -> ActionUtil.setProperty(mic, key, value, Scope.SYSTEM));
            assertEquals("Access denied", ex.getMessage());
            mockedOptionHelper.verify(() -> OptionHelper.setSystemProperty(mic, key, value), times(1));
        }
    }
}
