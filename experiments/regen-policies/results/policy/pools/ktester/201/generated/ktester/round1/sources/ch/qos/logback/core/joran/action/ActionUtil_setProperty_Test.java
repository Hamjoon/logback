package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class ActionUtil_setProperty_Test {

    // -------------------------------------------------------------------------
//     @Mock
    ContextAwarePropertyContainer mockContainer;

//     @Mock
    Context mockContext;

//     @BeforeEach
    void setupBeforeEach() {
        // The MockitoExtension automatically injects the @Mock fields.
        // Ensure the container returns the mocked context when asked.
//         when(mockContainer.getContext()).thenReturn(mockContext);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Remove any system property that might have been set by a test.
        System.clearProperty("test.key");
        System.clearProperty("sysKey");
        System.clearProperty("secureKey");
        System.clearProperty("nullKey");
        System.clearProperty("emptyKey");
    }

    /**
     * Set a property according to the supplied {@code scope}.
     *
     * @param container the container that holds the property (must not be {@code null})
     * @param key       the property key (may be {@code null})
     * @param value     the property value (may be {@code null})
     * @param scope     the scope in which the property should be set (must not be {@code null})
     * @throws NullPointerException if {@code container} or {@code scope} is {@code null},
     *                              or if {@code scope == CONTEXT} and the container's context is {@code null}
     */
//     public static void setProperty(ContextAwarePropertyContainer container, String key, String value, Scope scope) {
//         Objects.requireNonNull(container, "container must not be null");
//         Objects.requireNonNull(scope, "scope must not be null");
//         switch(scope) {
//             case LOCAL:
//                 // Directly add the property to the container's substitution map.
//                 container.addSubstitutionProperty(key, value);
//                 break;
//             case CONTEXT:
//                 // Obtain the Context from the container and store the property there.
//                 Context ctx = container.getContext();
//                 Objects.requireNonNull(ctx, "container.getContext() returned null");
//                 ctx.putProperty(key, value);
//                 break;
//             case SYSTEM:
//                 // Set a JVM system property.
//                 if (key != null) {
//                     // System.setProperty permits a null value (it removes the property).
//                     System.setProperty(key, value);
//                 }
//                 break;
//             default:
//                 // This should never happen because we cover all enum constants.
//                 throw new IllegalArgumentException("Unsupported scope: " + scope);
//         }
//     }

    /**
     * Convert a textual representation of a scope into a {@link Scope} enum value.
     * The conversion is case‑insensitive. If the supplied string is {@code null}
     * or does not match any known value, {@link Scope#LOCAL} is returned.
     *
     * @param scopeStr textual scope name
     * @return the corresponding {@link Scope}
     */
//     public static Scope stringToScope(String scopeStr) {
//         if (scopeStr == null) {
//             return Scope.LOCAL;
//         }
//         switch(scopeStr.trim().toUpperCase()) {
//             case "LOCAL":
//                 return Scope.LOCAL;
//             case "CONTEXT":
//                 return Scope.CONTEXT;
//             case "SYSTEM":
//                 return Scope.SYSTEM;
//             default:
//                 return Scope.LOCAL;
//         }
//     }

//     @Test
//     void setProperty_localScope_delegatesToContainer() {
//         // GIVEN
//         String key = "local.key";
//         String value = "localValue";
//         // WHEN
//         ActionUtil.setProperty(mockContainer, key, value, ActionUtil.Scope.LOCAL);
//         // THEN
//         verify(mockContainer, times(1)).addSubstitutionProperty(key, value);
//         verifyNoMoreInteractions(mockContainer);
//         verifyNoInteractions(mockContext);
//     }

//     @Test
//     void setProperty_contextScope_delegatesToContext() {
//         // GIVEN
//         String key = "ctx.key";
//         String value = "ctxValue";
//         // WHEN
//         ActionUtil.setProperty(mockContainer, key, value, ActionUtil.Scope.CONTEXT);
//         // THEN
//         verify(mockContainer, times(1)).getContext();
//         verify(mockContext, times(1)).putProperty(key, value);
//         verifyNoMoreInteractions(mockContainer, mockContext);
//     }

//     @Test
//     void setProperty_systemScope_setsSystemProperty() {
//         // GIVEN
//         String key = "test.key";
//         String value = "systemValue";
//         // Ensure the property is not already set.
//         assertNull(System.getProperty(key));
//         // WHEN
//         ActionUtil.setProperty(mockContainer, key, value, ActionUtil.Scope.SYSTEM);
//         // THEN
//         // The container should not be touched for the SYSTEM scope.
//         verifyNoInteractions(mockContainer, mockContext);
//         // The JVM system property must have been set.
//         assertEquals(value, System.getProperty(key));
//     }

//     @Test
//     void setProperty_nullKey_localScope_forwardsNull() {
//         // GIVEN
//         String key = null;
//         String value = "someValue";
//         // WHEN / THEN – no exception expected, just delegation
//         ActionUtil.setProperty(mockContainer, key, value, ActionUtil.Scope.LOCAL);
//         verify(mockContainer).addSubstitutionProperty(null, value);
//     }

//     @Test
//     void setProperty_nullValue_contextScope_forwardsNull() {
//         // GIVEN
//         String key = "someKey";
//         String value = null;
//         // WHEN / THEN – no exception expected
//         ActionUtil.setProperty(mockContainer, key, value, ActionUtil.Scope.CONTEXT);
//         verify(mockContainer).getContext();
//         verify(mockContext).putProperty(key, null);
//     }

//     @Test
//     void setProperty_nullContainer_throwsNPE_localScope() {
//         // GIVEN
//         ContextAwarePropertyContainer nullContainer = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(nullContainer, "anyKey", "anyValue", ActionUtil.Scope.LOCAL));
//     }

//     @Test
//     void setProperty_nullContainer_throwsNPE_contextScope() {
//         // GIVEN
//         ContextAwarePropertyContainer nullContainer = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(nullContainer, "anyKey", "anyValue", ActionUtil.Scope.CONTEXT));
//     }

//     @Test
//     void setProperty_nullContainer_throwsNPE_systemScope() {
//         // GIVEN
//         ContextAwarePropertyContainer nullContainer = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(nullContainer, "anyKey", "anyValue", ActionUtil.Scope.SYSTEM));
//     }

//     @Test
//     void setProperty_nullScope_throwsNPE() {
//         // GIVEN
//         ActionUtil.Scope nullScope = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(mockContainer, "k", "v", nullScope));
//     }

//     @Test
//     void setProperty_contextScope_nullReturnedContext_throwsNPE() {
//         // GIVEN
//         when(mockContainer.getContext()).thenReturn(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ActionUtil.setProperty(mockContainer, "k", "v", ActionUtil.Scope.CONTEXT));
//     }

//     @Test
//     void setProperty_emptyKey_localScope_forwardsEmpty() {
//         ActionUtil.setProperty(mockContainer, "", "nonEmpty", ActionUtil.Scope.LOCAL);
//         verify(mockContainer).addSubstitutionProperty("", "nonEmpty");
//     }

//     @Test
//     void setProperty_emptyValue_contextScope_forwardsEmpty() {
//         ActionUtil.setProperty(mockContainer, "nonEmpty", "", ActionUtil.Scope.CONTEXT);
//         verify(mockContainer).getContext();
//         verify(mockContext).putProperty("nonEmpty", "");
//     }

//     @Test
//     void setProperty_localScope_underlyingException_propagates() {
//         // GIVEN
//         RuntimeException ex = new RuntimeException("add failed");
//         doThrow(ex).when(mockContainer).addSubstitutionProperty("key", "value");
//         // WHEN / THEN
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> ActionUtil.setProperty(mockContainer, "key", "value", ActionUtil.Scope.LOCAL));
//         assertSame(ex, thrown);
//     }

//     @Test
//     void setProperty_localScope_noUnexpectedInteractions() {
//         ActionUtil.setProperty(mockContainer, "k", "v", ActionUtil.Scope.LOCAL);
//         verify(mockContainer, times(1)).addSubstitutionProperty("k", "v");
//         verifyNoMoreInteractions(mockContainer);
//         verifyNoInteractions(mockContext);
//     }

//     @Test
//     void setProperty_contextScope_noUnexpectedInteractions() {
//         ActionUtil.setProperty(mockContainer, "k", "v", ActionUtil.Scope.CONTEXT);
//         verify(mockContainer, times(1)).getContext();
//         verify(mockContext, times(1)).putProperty("k", "v");
//         verifyNoMoreInteractions(mockContainer, mockContext);
//     }
}