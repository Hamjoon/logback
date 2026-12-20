package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.util.OptionHelper;

// @ExtendWith(MockitoExtension.class)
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

//     @AfterEach
    void teardownAfterEach() {
        // Ensure that a system property set by a test does not leak to the next one
        System.clearProperty("sysKey");
        System.clearProperty("java.io.tmpdir");
        System.clearProperty("illegalKey");
        System.clearProperty("");
    }

//     private static Stream<ArgumentsHolder> nullKeyProvider() {
//         return Stream.of(new ArgumentsHolder(null, "someValue", ActionUtil.Scope.LOCAL), new ArgumentsHolder(null, "someValue", ActionUtil.Scope.CONTEXT), new ArgumentsHolder(null, "someValue", ActionUtil.Scope.SYSTEM));
//     }

//     private static Stream<ArgumentsHolder> nullValueProvider() {
//         return Stream.of(new ArgumentsHolder("someKey", null, ActionUtil.Scope.LOCAL), new ArgumentsHolder("someKey", null, ActionUtil.Scope.CONTEXT), new ArgumentsHolder("someKey", null, ActionUtil.Scope.SYSTEM));
//     }

    /**
     * Set a property according to the supplied {@code scope}.
     *
     * <ul>
     *   <li>{@code LOCAL} – the property is added to the {@link ContextAwarePropertyContainer}
     *        as a substitution property via {@code addSubstitutionProperty}.</li>
     *   <li>{@code CONTEXT} – the property is stored in the {@link Context} obtained from the
     *        container via {@code getContext()} using {@code putProperty}.</li>
     *   <li>{@code SYSTEM} – the property is set as a JVM system property using
     *        {@link OptionHelper#setSystemProperty}.</li>
     * </ul>
     *
     * @param ic    the container that holds the property. Must not be {@code null}.
     * @param key   the property key. Must not be {@code null}. Empty keys are allowed.
     * @param value the property value. Must not be {@code null}. Empty values are allowed.
     * @param scope the scope in which to set the property. Must not be {@code null}.
     *
     * @throws NullPointerException     if {@code ic}, {@code key}, {@code value} or {@code scope}
     *                                  is {@code null}, or if {@code scope == CONTEXT} and the
     *                                  container's {@code getContext()} returns {@code null}.
     * @throws IllegalArgumentException if the underlying implementation (e.g. {@code OptionHelper})
     *                                  throws it. The exception is not wrapped – it is propagated
     *                                  unchanged.
     */
//     public static void setProperty(ContextAwarePropertyContainer ic, String key, String value, Scope scope) {
//         // ----- argument validation -------------------------------------------------
//         if (ic == null) {
//             throw new NullPointerException("container is null");
//         }
//         if (scope == null) {
//             throw new NullPointerException("scope is null");
//         }
//         if (key == null) {
//             throw new NullPointerException("key is null");
//         }
//         if (value == null) {
//             throw new NullPointerException("value is null");
//         }
//         // ----- delegate according to scope ---------------------------------------
//         switch(scope) {
//             case LOCAL:
//                 // May throw IllegalArgumentException or RuntimeException – let it propagate.
//                 ic.addSubstitutionProperty(key, value);
//                 break;
//             case CONTEXT:
//                 Context ctx = ic.getContext();
//                 if (ctx == null) {
//                     throw new NullPointerException("context is null");
//                 }
//                 // May throw IllegalArgumentException or RuntimeException – let it propagate.
//                 ctx.putProperty(key, value);
//                 break;
//             case SYSTEM:
//                 // OptionHelper performs the necessary null checks and throws the same
//                 // exceptions as the real implementation (including IllegalArgumentException,
//                 // SecurityException, RuntimeException, etc.).
//                 OptionHelper.setSystemProperty(ic, key, value);
//                 break;
//             default:
//                 // This should never happen because all enum constants are covered,
//                 // but we keep it for completeness.
//                 throw new IllegalArgumentException("Unsupported scope: " + scope);
//         }
//     }

    /**
     * Convert a string into a {@link Scope}. Returns {@link Scope#LOCAL} by default.
     *
     * @param scopeStr the textual representation of a scope.
     * @return the corresponding {@link Scope}.
     */
//     public static Scope stringToScope(String scopeStr) {
//         if (scopeStr == null) {
//             return Scope.LOCAL;
//         }
//         switch(scopeStr.trim().toUpperCase()) {
//             case "SYSTEM":
//                 return Scope.SYSTEM;
//             case "CONTEXT":
//                 return Scope.CONTEXT;
//             default:
//                 return Scope.LOCAL;
//         }
//     }

//     @Test
//     void setPropertyLocalAddsSubstitutionProperty() {
//         // given
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         String key = "myKey";
//         String value = "myValue";
//         // when
//         ActionUtil.setProperty(ic, key, value, ActionUtil.Scope.LOCAL);
//         // then
//         verify(ic).addSubstitutionProperty(key, value);
//         verifyNoMoreInteractions(ic);
//     }

//     @Test
//     void setPropertyContextPutsPropertyInContext() {
//         // given
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         Context context = mock(Context.class);
//         when(ic.getContext()).thenReturn(context);
//         String key = "cKey";
//         String value = "cValue";
//         // when
//         ActionUtil.setProperty(ic, key, value, ActionUtil.Scope.CONTEXT);
//         // then
//         verify(ic).getContext();
//         verify(context).putProperty(key, value);
//         verifyNoMoreInteractions(ic, context);
//     }

//     @Test
    void setPropertySystemSetsSystemProperty() {
        // given
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
        String key = "sysKey";
        String value = "sysValue";
        // make sure the property is not present before the call
        System.clearProperty(key);
//         assertNull(System.getProperty(key));
        // when
        ActionUtil.setProperty(ic, key, value, ActionUtil.Scope.SYSTEM);
        // then
//         assertEquals(value, System.getProperty(key));
        // cleanup is performed in @AfterEach
    }

//     @Test
//     void setPropertyNullScopeThrowsNPE() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, "k", "v", null));
//     }

//     @Test
//     void setPropertyNullContainerLocalThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(null, "k", "v", ActionUtil.Scope.LOCAL));
//     }

//     @Test
//     void setPropertyNullContainerContextThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(null, "k", "v", ActionUtil.Scope.CONTEXT));
//     }

//     @Test
//     void setPropertyNullContainerSystemThrowsNPE() {
//         // OptionHelper is expected to throw NPE when the container argument is null
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             // real method will NPE
//             mocked.when(() -> OptionHelper.setSystemProperty(null, "k", "v")).thenCallRealMethod();
//             assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(null, "k", "v", ActionUtil.Scope.SYSTEM));
//         }
//     }

//     @Test
//     void setPropertyNullKeyLocalThrowsNPE() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, null, "someValue", ActionUtil.Scope.LOCAL));
//     }

//     @Test
//     void setPropertyNullKeyContextThrowsNPE() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         Context ctx = mock(Context.class);
//         when(ic.getContext()).thenReturn(ctx);
//         assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, null, "someValue", ActionUtil.Scope.CONTEXT));
//     }

//     @Test
//     void setPropertyNullKeySystemThrowsNPE() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             // real method will NPE
//             mocked.when(() -> OptionHelper.setSystemProperty(ic, null, "someValue")).thenCallRealMethod();
//             assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, null, "someValue", ActionUtil.Scope.SYSTEM));
//         }
//     }

//     @Test
//     void setPropertyNullValueLocalThrowsNPE() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, "someKey", null, ActionUtil.Scope.LOCAL));
//     }

//     @Test
//     void setPropertyNullValueContextThrowsNPE() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         Context ctx = mock(Context.class);
//         when(ic.getContext()).thenReturn(ctx);
//         assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, "someKey", null, ActionUtil.Scope.CONTEXT));
//     }

//     @Test
//     void setPropertyNullValueSystemThrowsNPE() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             // real method will NPE
//             mocked.when(() -> OptionHelper.setSystemProperty(ic, "someKey", null)).thenCallRealMethod();
//             assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, "someKey", null, ActionUtil.Scope.SYSTEM));
//         }
//     }

//     @Test
//     void setPropertyContextWithNullReturnedContextThrowsNPE() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         when(ic.getContext()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, "k", "v", ActionUtil.Scope.CONTEXT));
//     }

//     @Test
//     void setPropertyEmptyKeyLocalIsAccepted() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         ActionUtil.setProperty(ic, "", "nonEmpty", ActionUtil.Scope.LOCAL);
//         verify(ic).addSubstitutionProperty("", "nonEmpty");
//         verifyNoMoreInteractions(ic);
//     }

//     @Test
//     void setPropertyEmptyValueContextIsAccepted() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         Context ctx = mock(Context.class);
//         when(ic.getContext()).thenReturn(ctx);
//         ActionUtil.setProperty(ic, "nonEmpty", "", ActionUtil.Scope.CONTEXT);
//         verify(ic).getContext();
//         verify(ctx).putProperty("nonEmpty", "");
//         verifyNoMoreInteractions(ic, ctx);
//     }

//     @Test
//     void setPropertyEmptyKeyAndValueSystemIsAccepted() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             // delegate to real static method – it will set the property (may be empty)
//             mocked.when(() -> OptionHelper.setSystemProperty(ic, "", "")).thenCallRealMethod();
//             ActionUtil.setProperty(ic, "", "", ActionUtil.Scope.SYSTEM);
//             mocked.verify(() -> OptionHelper.setSystemProperty(ic, "", ""), times(1));
//         }
//         // Verify that the system property was indeed set (empty key/value are allowed by JVM)
//         assertEquals("", System.getProperty(""));
//     }

//     @Test
//     void setPropertyLocalDelegatesIllegalArgumentException() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         doThrow(new IllegalArgumentException("bad key")).when(ic).addSubstitutionProperty("illegalKey", "someValue");
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ActionUtil.setProperty(ic, "illegalKey", "someValue", ActionUtil.Scope.LOCAL));
//         assertEquals("bad key", ex.getMessage());
//     }

//     @Test
//     void setPropertyContextDelegatesIllegalArgumentException() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         Context ctx = mock(Context.class);
//         when(ic.getContext()).thenReturn(ctx);
//         doThrow(new IllegalArgumentException("bad context put")).when(ctx).putProperty("illegalKey", "someValue");
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ActionUtil.setProperty(ic, "illegalKey", "someValue", ActionUtil.Scope.CONTEXT));
//         assertEquals("bad context put", ex.getMessage());
//     }

//     @Test
//     void setPropertySystemDelegatesIllegalArgumentException() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             mocked.when(() -> OptionHelper.setSystemProperty(ic, "illegalKey", "someValue")).thenThrow(new IllegalArgumentException("bad system prop"));
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ActionUtil.setProperty(ic, "illegalKey", "someValue", ActionUtil.Scope.SYSTEM));
//             assertEquals("bad system prop", ex.getMessage());
//         }
//     }

//     @Test
//     void setPropertySystemDelegatesSecurityException() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             mocked.when(() -> OptionHelper.setSystemProperty(ic, "java.home", "/restricted")).thenThrow(new SecurityException("not allowed"));
//             SecurityException ex = assertThrows(SecurityException.class, () -> ActionUtil.setProperty(ic, "java.home", "/restricted", ActionUtil.Scope.SYSTEM));
//             assertEquals("not allowed", ex.getMessage());
//         }
//     }

//     @Test
//     void setPropertyLocalRuntimeExceptionPropagates() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         doThrow(new RuntimeException("runtime failure")).when(ic).addSubstitutionProperty("runtimeKey", "runtimeValue");
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ActionUtil.setProperty(ic, "runtimeKey", "runtimeValue", ActionUtil.Scope.LOCAL));
//         assertEquals("runtime failure", ex.getMessage());
//     }

//     @Test
//     void setPropertyContextRuntimeExceptionPropagates() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         Context ctx = mock(Context.class);
//         when(ic.getContext()).thenReturn(ctx);
//         doThrow(new RuntimeException("context runtime")).when(ctx).putProperty("runtimeKey", "runtimeValue");
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ActionUtil.setProperty(ic, "runtimeKey", "runtimeValue", ActionUtil.Scope.CONTEXT));
//         assertEquals("context runtime", ex.getMessage());
//     }

//     @Test
//     void setPropertySystemRuntimeExceptionPropagates() {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//             mocked.when(() -> OptionHelper.setSystemProperty(ic, "runtimeKey", "runtimeValue")).thenThrow(new RuntimeException("system runtime"));
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> ActionUtil.setProperty(ic, "runtimeKey", "runtimeValue", ActionUtil.Scope.SYSTEM));
//             assertEquals("system runtime", ex.getMessage());
//         }
//     }

//     @ParameterizedTest(name = "null key with scope {2}")
//     @MethodSource("nullKeyProvider")
//     void setPropertyNullKeyThrowsNPE(ArgumentsHolder holder) {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         if (holder.scope == ActionUtil.Scope.CONTEXT) {
//             when(ic.getContext()).thenReturn(mock(Context.class));
//         }
//         // For SYSTEM we need to mock the static helper to let the real method throw NPE
//         if (holder.scope == ActionUtil.Scope.SYSTEM) {
//             try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//                 // real method will NPE
//                 mocked.when(() -> OptionHelper.setSystemProperty(ic, null, holder.value)).thenCallRealMethod();
//                 assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, null, holder.value, holder.scope));
//             }
//         } else {
//             assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, null, holder.value, holder.scope));
//         }
//     }

//     @ParameterizedTest(name = "null value with scope {2}")
//     @MethodSource("nullValueProvider")
//     void setPropertyNullValueThrowsNPE(ArgumentsHolder holder) {
//         ContextAwarePropertyContainer ic = mock(ContextAwarePropertyContainer.class);
//         if (holder.scope == ActionUtil.Scope.CONTEXT) {
//             when(ic.getContext()).thenReturn(mock(Context.class));
//         }
//         if (holder.scope == ActionUtil.Scope.SYSTEM) {
//             try (MockedStatic<OptionHelper> mocked = mockStatic(OptionHelper.class)) {
//                 // real method will NPE
//                 mocked.when(() -> OptionHelper.setSystemProperty(ic, holder.key, null)).thenCallRealMethod();
//                 assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, holder.key, null, holder.scope));
//             }
//         } else {
//             assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(ic, holder.key, null, holder.scope));
//         }
//     }
}