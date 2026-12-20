package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ActionUtil_setProperty_Test {

    /**
     * Simple holder class for parameterised arguments.
     */
    private static class ArgumentsHolder {

        final String key;

        final String value;

        final ActionUtil.Scope scope;

        ArgumentsHolder(String key, String value, ActionUtil.Scope scope) {
            this.key = key;
            this.value = value;
            this.scope = scope;
        }

        @Override
        public String toString() {
            return "key=" + key + ", value=" + value + ", scope=" + scope;
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure that a system property set by a test does not leak to the next one
        System.clearProperty("sysKey");
        System.clearProperty("java.io.tmpdir");
        System.clearProperty("illegalKey");
        System.clearProperty("");
    }

    private static Stream<ArgumentsHolder> nullKeyProvider() {
        return Stream.of(new ArgumentsHolder(null, "someValue", ActionUtil.Scope.LOCAL), new ArgumentsHolder(null, "someValue", ActionUtil.Scope.CONTEXT), new ArgumentsHolder(null, "someValue", ActionUtil.Scope.SYSTEM));
    }

    private static Stream<ArgumentsHolder> nullValueProvider() {
        return Stream.of(new ArgumentsHolder("someKey", null, ActionUtil.Scope.LOCAL), new ArgumentsHolder("someKey", null, ActionUtil.Scope.CONTEXT), new ArgumentsHolder("someKey", null, ActionUtil.Scope.SYSTEM));
    }

    @Test
    void setPropertyLocalAddsSubstitutionProperty() {
        // given
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        String key = "myKey";
        String value = "myValue";
        // when
        ActionUtil.setProperty(ic, key, value, ActionUtil.Scope.LOCAL);
        // then
        verify(ic).addSubstitutionProperty(key, value);
        verifyNoMoreInteractions(ic);
    }

    @Test
    void setPropertyContextPutsPropertyInContext() {
        // given
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        Context context = mock(Context.class);
        when(ic.getContext()).thenReturn(context);
        String key = "cKey";
        String value = "cValue";
        // when
        ActionUtil.setProperty(ic, key, value, ActionUtil.Scope.CONTEXT);
        // then
        verify(ic).getContext();
        verify(context).putProperty(key, value);
        verifyNoMoreInteractions(ic, context);
    }

    @Test
    void setPropertySystemSetsSystemProperty() {
        // given
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        String key = "sysKey";
        String value = "sysValue";
        // make sure the property is not present before the call
        System.clearProperty(key);
        assertNull(System.getProperty(key));
        // when
        ActionUtil.setProperty(ic, key, value, ActionUtil.Scope.SYSTEM);
        // then
        assertEquals(value, System.getProperty(key));
        // cleanup is performed in @AfterEach
    }

    @Test
    void setPropertyNullScopeThrowsNPE() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, "k", "v", null));
    }

    @Test
    void setPropertyNullContainerLocalThrowsNPE() {
        assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(null, "k", "v", ActionUtil.Scope.LOCAL));
    }

    @Test
    void setPropertyNullContainerContextThrowsNPE() {
        assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(null, "k", "v", ActionUtil.Scope.CONTEXT));
    }

    @Test
    void setPropertyNullContainerSystemThrowsNPE() {
        // OptionHelper is expected to throw NPE when the container argument is null
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.setSystemProperty(null, "k", "v")).// real method will NPE
            thenCallRealMethod();
            assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(null, "k", "v", ActionUtil.Scope.SYSTEM));
        }
    }

    @Test
    void setPropertyNullKeyLocalThrowsNPE() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, null, "someValue", ActionUtil.Scope.LOCAL));
    }

    @Test
    void setPropertyNullKeyContextThrowsNPE() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        Context ctx = mock(Context.class);
        when(ic.getContext()).thenReturn(ctx);
        assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, null, "someValue", ActionUtil.Scope.CONTEXT));
    }

    @Test
    void setPropertyNullKeySystemThrowsNPE() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.setSystemProperty(ic, null, "someValue")).// real method will NPE
            thenCallRealMethod();
            assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, null, "someValue", ActionUtil.Scope.SYSTEM));
        }
    }

    @Test
    void setPropertyNullValueLocalThrowsNPE() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, "someKey", null, ActionUtil.Scope.LOCAL));
    }

    @Test
    void setPropertyNullValueContextThrowsNPE() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        Context ctx = mock(Context.class);
        when(ic.getContext()).thenReturn(ctx);
        assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, "someKey", null, ActionUtil.Scope.CONTEXT));
    }

    @Test
    void setPropertyNullValueSystemThrowsNPE() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.setSystemProperty(ic, "someKey", null)).// real method will NPE
            thenCallRealMethod();
            assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, "someKey", null, ActionUtil.Scope.SYSTEM));
        }
    }

    @Test
    void setPropertyContextWithNullReturnedContextThrowsNPE() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        when(ic.getContext()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, "k", "v", ActionUtil.Scope.CONTEXT));
    }

    @Test
    void setPropertyEmptyKeyLocalIsAccepted() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        ActionUtil.setProperty(ic, "", "nonEmpty", ActionUtil.Scope.LOCAL);
        verify(ic).addSubstitutionProperty("", "nonEmpty");
        verifyNoMoreInteractions(ic);
    }

    @Test
    void setPropertyEmptyValueContextIsAccepted() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        Context ctx = mock(Context.class);
        when(ic.getContext()).thenReturn(ctx);
        ActionUtil.setProperty(ic, "nonEmpty", "", ActionUtil.Scope.CONTEXT);
        verify(ic).getContext();
        verify(ctx).putProperty("nonEmpty", "");
        verifyNoMoreInteractions(ic, ctx);
    }

    @Test
    void setPropertyEmptyKeyAndValueSystemIsAccepted() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            // delegate to real static method – it will set the property (may be empty)
            mocked.when(() -> OptionHelper.setSystemProperty(ic, "", "")).thenCallRealMethod();
            ActionUtil.setProperty(ic, "", "", ActionUtil.Scope.SYSTEM);
            mocked.verify(() -> OptionHelper.setSystemProperty(ic, "", ""), times(1));
        }
        // Verify that the system property was indeed set (empty key/value are allowed by JVM)
        assertEquals("", System.getProperty(""));
    }

    @Test
    void setPropertyLocalDelegatesIllegalArgumentException() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        doThrow(new IllegalArgumentException("bad key")).when(ic).addSubstitutionProperty("illegalKey", "someValue");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ActionUtil.setProperty(ic, "illegalKey", "someValue", ActionUtil.Scope.LOCAL));
        assertEquals("bad key", ex.getMessage());
    }

    @Test
    void setPropertyContextDelegatesIllegalArgumentException() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        Context ctx = mock(Context.class);
        when(ic.getContext()).thenReturn(ctx);
        doThrow(new IllegalArgumentException("bad context put")).when(ctx).putProperty("illegalKey", "someValue");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ActionUtil.setProperty(ic, "illegalKey", "someValue", ActionUtil.Scope.CONTEXT));
        assertEquals("bad context put", ex.getMessage());
    }

    @Test
    void setPropertySystemDelegatesIllegalArgumentException() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.setSystemProperty(ic, "illegalKey", "someValue")).thenThrow(new IllegalArgumentException("bad system prop"));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ActionUtil.setProperty(ic, "illegalKey", "someValue", ActionUtil.Scope.SYSTEM));
            assertEquals("bad system prop", ex.getMessage());
        }
    }

    @Test
    void setPropertySystemDelegatesSecurityException() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.setSystemProperty(ic, "java.home", "/restricted")).thenThrow(new SecurityException("not allowed"));
            SecurityException ex = assertThrows(SecurityException.class, () -> ActionUtil.setProperty(ic, "java.home", "/restricted", ActionUtil.Scope.SYSTEM));
            assertEquals("not allowed", ex.getMessage());
        }
    }

    @Test
    void setPropertyLocalRuntimeExceptionPropagates() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        doThrow(new RuntimeException("runtime failure")).when(ic).addSubstitutionProperty("runtimeKey", "runtimeValue");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ActionUtil.setProperty(ic, "runtimeKey", "runtimeValue", ActionUtil.Scope.LOCAL));
        assertEquals("runtime failure", ex.getMessage());
    }

    @Test
    void setPropertyContextRuntimeExceptionPropagates() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        Context ctx = mock(Context.class);
        when(ic.getContext()).thenReturn(ctx);
        doThrow(new RuntimeException("context runtime")).when(ctx).putProperty("runtimeKey", "runtimeValue");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ActionUtil.setProperty(ic, "runtimeKey", "runtimeValue", ActionUtil.Scope.CONTEXT));
        assertEquals("context runtime", ex.getMessage());
    }

    @Test
    void setPropertySystemRuntimeExceptionPropagates() {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
            mocked.when(() -> OptionHelper.setSystemProperty(ic, "runtimeKey", "runtimeValue")).thenThrow(new RuntimeException("system runtime"));
            RuntimeException ex = assertThrows(RuntimeException.class, () -> ActionUtil.setProperty(ic, "runtimeKey", "runtimeValue", ActionUtil.Scope.SYSTEM));
            assertEquals("system runtime", ex.getMessage());
        }
    }

    @ParameterizedTest(name = "null key with scope {2}")
    @MethodSource("nullKeyProvider")
    void setPropertyNullKeyThrowsNPE(ArgumentsHolder holder) {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        if (holder.scope == ActionUtil.Scope.CONTEXT) {
            when(ic.getContext()).thenReturn(mock(Context.class));
        }
        // For SYSTEM we need to mock the static helper to let the real method throw NPE
        if (holder.scope == ActionUtil.Scope.SYSTEM) {
            try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
                mocked.when(() -> OptionHelper.setSystemProperty(ic, null, holder.value)).// real method will NPE
                thenCallRealMethod();
                assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, null, holder.value, holder.scope));
            }
        } else {
            assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, null, holder.value, holder.scope));
        }
    }

    @ParameterizedTest(name = "null value with scope {2}")
    @MethodSource("nullValueProvider")
    void setPropertyNullValueThrowsNPE(ArgumentsHolder holder) {
        ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        if (holder.scope == ActionUtil.Scope.CONTEXT) {
            when(ic.getContext()).thenReturn(mock(Context.class));
        }
        if (holder.scope == ActionUtil.Scope.SYSTEM) {
            try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
                mocked.when(() -> OptionHelper.setSystemProperty(ic, holder.key, null)).// real method will NPE
                thenCallRealMethod();
                assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, holder.key, null, holder.scope));
            }
        } else {
            assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, holder.key, null, holder.scope));
        }
    }
}
