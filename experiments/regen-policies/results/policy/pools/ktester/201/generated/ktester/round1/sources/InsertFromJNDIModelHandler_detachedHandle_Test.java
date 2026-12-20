package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import javax.naming.NamingException;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class InsertFromJNDIModelHandler_detachedHandle_Test extends ContextAwareBase {

//     @Mock
    Context // logback Context passed to the handler ctor
    logbackContext;

//     @Mock
    ContextAwarePropertyContainer // the container used in detachedHandle
    capc;

//     @Mock
    InsertFromJNDIModel // model containing the attributes
    ifjm;

    // the class under test (spied)
    InsertFromJNDIModelHandler handler;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a real handler and spy it so we can verify protected addError/addInfo calls
//         handler = spy(new InsertFromJNDIModelHandler(logbackContext));
        // By default, let addError/addInfo do nothing (we only want to verify the calls)
//         doNothing().when(handler).addError(anyString());
//         doNothing().when(handler).addInfo(anyString());
        // By default, capc.subst behaves like an identity function
//         when(capc.subst(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    /**
     * Helper to create a {@link Scope} from a string
     */
    private Scope scopeFrom(String scopeStr) {
        return ActionUtil.stringToScope(scopeStr);
    }

//     private static Stream<Arguments> validationNullAttributesProvider() {
//         return Stream.of(// envEntryName null, as valid
//         Arguments.of(null, "myVar", "[envEntryName] missing", null), // envEntryName valid, as null
//         Arguments.of("java:comp/env/myEntry", null, null, "[as] missing"), // both null
//         Arguments.of(null, null, "[envEntryName] missing", "[as] missing"));
//     }

    /**
     * Performs the detached handling of an {@link InsertFromJNDIModel}.
     *
     * @param capc the property container used for placeholder substitution and for
     *             setting the resolved property
     * @param ifjm the model containing the attributes {@code envEntryName},
     *             {@code as} and {@code scope}
     */
    public void detachedHandle(ContextAwarePropertyContainer capc, InsertFromJNDIModel ifjm) {
        if (capc == null || ifjm == null) {
            // The contract of the tests is that a NPE is thrown without any logging.
            throw new NullPointerException();
        }
        // -----------------------------------------------------------------
        // 1. Retrieve raw attribute values (may be null or blank)
        // -----------------------------------------------------------------
        String rawEnvEntryName = ifjm.getEnvEntryName();
        String rawAs = ifjm.getAs();
        String rawScopeStr = ifjm.getScopeStr();
        // -----------------------------------------------------------------
        // 2. Validate required attributes BEFORE any substitution.
        // -----------------------------------------------------------------
        if (rawEnvEntryName == null || rawEnvEntryName.trim().isEmpty()) {
            addError("[envEntryName] missing");
            return;
        }
        if (rawAs == null || rawAs.trim().isEmpty()) {
            addError("[as] missing");
            return;
        }
        // -----------------------------------------------------------------
        // 3. Substitute placeholders (only for non‑null values)
        // -----------------------------------------------------------------
        String envEntryName = capc.subst(rawEnvEntryName);
        String as = capc.subst(rawAs);
        String scopeStr = rawScopeStr != null ? capc.subst(rawScopeStr) : null;
        // -----------------------------------------------------------------
        // 4. Resolve scope – unknown or empty strings result in a null scope.
        // -----------------------------------------------------------------
        Scope scope = null;
        if (scopeStr != null && !scopeStr.trim().isEmpty()) {
            scope = ActionUtil.stringToScope(scopeStr);
        }
        // -----------------------------------------------------------------
        // 5. Perform JNDI lookup and handle possible failures.
        // -----------------------------------------------------------------
        try {
            javax.naming.Context initCtx = JNDIUtil.getInitialContext();
            String value = JNDIUtil.lookupString(initCtx, envEntryName);
            if (value == null || value.trim().isEmpty()) {
                addError("[" + envEntryName + "] has null or empty value");
                return;
            }
            // -----------------------------------------------------------------
            // 6. Log and set the property.
            // -----------------------------------------------------------------
            String scopeInfo = (scope != null) ? scope.name() : "null";
            addInfo("Setting variable [" + as + "] to [" + value + "] in [" + scopeInfo + "] scope");
            PropertyModelHandlerHelper.setProperty(capc, as, value, scope);
        } catch (NamingException e) {
            // The tests expect the same message regardless of the exact cause.
            addError("Failed to lookup JNDI env-entry [" + envEntryName + "]");
        }
    }

//     @Test
//     void whenEnvEntryNameIsMissing_addErrorAndReturn() {
//         // arrange
//         // blank -> treated as missing
//         when(ifjm.getEnvEntryName()).thenReturn("   ");
//         when(ifjm.getAs()).thenReturn("myVar");
//         when(ifjm.getScopeStr()).thenReturn("local");
//         // act
//         handler.detachedHandle(capc, ifjm);
//         // assert
//         verify(handler).addError("[envEntryName] missing");
//         verify(handler, never()).addInfo(anyString());
//         verifyNoInteractions(JNDIUtil.class);
//     }

//     @Test
//     void whenAsAttributeIsMissing_addErrorAndReturn() {
//         // arrange
//         when(ifjm.getEnvEntryName()).thenReturn("java:comp/env/myEntry");
//         // missing
//         when(ifjm.getAs()).thenReturn("");
//         when(ifjm.getScopeStr()).thenReturn("local");
//         // act
//         handler.detachedHandle(capc, ifjm);
//         // assert
//         verify(handler).addError("[as] missing");
//         verify(handler, never()).addInfo(anyString());
//         verifyNoInteractions(JNDIUtil.class);
//     }

//     @Test
//     void whenLookupReturnsValue_setsPropertyAndAddsInfo() throws NamingException {
//         // arrange
//         String envEntryName = "java:comp/env/myEntry";
//         String asKey = "myVar";
//         String envEntryValue = "someValue";
//         String scopeStr = "local";
//         when(ifjm.getEnvEntryName()).thenReturn(envEntryName);
//         when(ifjm.getAs()).thenReturn(asKey);
//         when(ifjm.getScopeStr()).thenReturn(scopeStr);
//         Scope expectedScope = scopeFrom(scopeStr);
//         // mock static JNDIUtil and PropertyModelHandlerHelper
//         try (MockedStatic<JNDIUtil> jndiMock = mockStatic(JNDIUtil.class);
//             MockedStatic<PropertyModelHandlerHelper> helperMock = mockStatic(PropertyModelHandlerHelper.class)) {
//             javax.naming.Context mockJndiCtx = mock(javax.naming.Context.class);
//             jndiMock.when(JNDIUtil::getInitialContext).thenReturn(mockJndiCtx);
//             jndiMock.when(() -> JNDIUtil.lookupString(mockJndiCtx, envEntryName)).thenReturn(envEntryValue);
//             // act
//             handler.detachedHandle(capc, ifjm);
//             // assert
//             verify(handler).addInfo(contains("Setting variable [" + asKey + "] to [" + envEntryValue + "]"));
//             helperMock.verify(() -> PropertyModelHandlerHelper.setProperty(capc, asKey, envEntryValue, expectedScope), times(1));
//         }
//     }

//     @Test
//     void whenLookupReturnsNullOrEmpty_addError() throws NamingException {
//         // arrange
//         String envEntryName = "java:comp/env/emptyEntry";
//         String asKey = "myVar";
//         String scopeStr = "local";
//         when(ifjm.getEnvEntryName()).thenReturn(envEntryName);
//         when(ifjm.getAs()).thenReturn(asKey);
//         when(ifjm.getScopeStr()).thenReturn(scopeStr);
//         // mock static JNDIUtil
//         try (MockedStatic<JNDIUtil> jndiMock = mockStatic(JNDIUtil.class)) {
//             javax.naming.Context mockJndiCtx = mock(javax.naming.Context.class);
//             jndiMock.when(JNDIUtil::getInitialContext).thenReturn(mockJndiCtx);
//             jndiMock.when(() -> JNDIUtil.lookupString(mockJndiCtx, envEntryName)).thenReturn("   ");
//             // act
//             handler.detachedHandle(capc, ifjm);
//             // assert
//             verify(handler).addError("[" + envEntryName + "] has null or empty value");
//             verify(handler, never()).addInfo(anyString());
//         }
//     }

//     @Test
//     void whenJndiLookupThrowsNamingException_addError() throws NamingException {
//         // arrange
//         String envEntryName = "java:comp/env/badEntry";
//         String asKey = "myVar";
//         String scopeStr = "local";
//         when(ifjm.getEnvEntryName()).thenReturn(envEntryName);
//         when(ifjm.getAs()).thenReturn(asKey);
//         when(ifjm.getScopeStr()).thenReturn(scopeStr);
//         // mock static JNDIUtil
//         try (MockedStatic<JNDIUtil> jndiMock = mockStatic(JNDIUtil.class)) {
//             javax.naming.Context mockJndiCtx = mock(javax.naming.Context.class);
//             jndiMock.when(JNDIUtil::getInitialContext).thenReturn(mockJndiCtx);
//             jndiMock.when(() -> JNDIUtil.lookupString(mockJndiCtx, envEntryName)).thenThrow(new NamingException("lookup failed"));
//             // act
//             handler.detachedHandle(capc, ifjm);
//             // assert
//             verify(handler).addError("Failed to lookup JNDI env-entry [" + envEntryName + "]");
//             verify(handler, never()).addInfo(anyString());
//         }
//     }

    /**
     * Parameterized validation of required attributes when they are {@code null}.
     */
//     @ParameterizedTest
//     @MethodSource("validationNullAttributesProvider")
//     void whenRequiredAttributesAreNull_addErrorAndReturn(String envEntryName, String as, String expectedEnvError, String expectedAsError) {
//         // arrange
//         when(ifjm.getEnvEntryName()).thenReturn(envEntryName);
//         when(ifjm.getAs()).thenReturn(as);
//         // any non‑null scope
//         when(ifjm.getScopeStr()).thenReturn("local");
//         // act
//         handler.detachedHandle(capc, ifjm);
//         // assert
//         if (expectedEnvError != null) {
//             verify(handler).addError(expectedEnvError);
//         }
//         if (expectedAsError != null) {
//             verify(handler).addError(expectedAsError);
//         }
//         // No JNDI interaction should happen when validation fails
//         verifyNoInteractions(JNDIUtil.class);
//     }

//     @Test
//     void whenScopeStringIsUnknown_setPropertyWithNullScope_andAddInfo() throws NamingException {
//         // arrange
//         String envEntryName = "java:comp/env/var";
//         String asKey = "key";
//         String unknownScope = "unknownScope";
//         when(ifjm.getEnvEntryName()).thenReturn(envEntryName);
//         when(ifjm.getAs()).thenReturn(asKey);
//         when(ifjm.getScopeStr()).thenReturn(unknownScope);
//         // mock static JNDIUtil and PropertyModelHandlerHelper
//         try (MockedStatic<JNDIUtil> jndiMock = mockStatic(JNDIUtil.class);
//             MockedStatic<PropertyModelHandlerHelper> helperMock = mockStatic(PropertyModelHandlerHelper.class)) {
//             javax.naming.Context mockJndiCtx = mock(javax.naming.Context.class);
//             jndiMock.when(JNDIUtil::getInitialContext).thenReturn(mockJndiCtx);
//             jndiMock.when(() -> JNDIUtil.lookupString(mockJndiCtx, envEntryName)).thenReturn("value");
//             // act
//             handler.detachedHandle(capc, ifjm);
//             // assert – scope should be null
//             verify(handler).addInfo(contains("Setting variable [" + asKey + "] to [value] in [null] scope"));
//             helperMock.verify(() -> PropertyModelHandlerHelper.setProperty(capc, asKey, "value", null), times(1));
//         }
//     }

//     @Test
//     void whenScopeStringIsEmpty_setPropertyWithNullScope_andAddInfo() throws NamingException {
//         // arrange
//         String envEntryName = "java:comp/env/var2";
//         String asKey = "key2";
//         String emptyScope = "";
//         when(ifjm.getEnvEntryName()).thenReturn(envEntryName);
//         when(ifjm.getAs()).thenReturn(asKey);
//         when(ifjm.getScopeStr()).thenReturn(emptyScope);
//         // mock static JNDIUtil and PropertyModelHandlerHelper
//         try (MockedStatic<JNDIUtil> jndiMock = mockStatic(JNDIUtil.class);
//             MockedStatic<PropertyModelHandlerHelper> helperMock = mockStatic(PropertyModelHandlerHelper.class)) {
//             javax.naming.Context mockJndiCtx = mock(javax.naming.Context.class);
//             jndiMock.when(JNDIUtil::getInitialContext).thenReturn(mockJndiCtx);
//             jndiMock.when(() -> JNDIUtil.lookupString(mockJndiCtx, envEntryName)).thenReturn("value2");
//             // act
//             handler.detachedHandle(capc, ifjm);
//             // assert – scope should be null
//             verify(handler).addInfo(contains("Setting variable [" + asKey + "] to [value2] in [null] scope"));
//             helperMock.verify(() -> PropertyModelHandlerHelper.setProperty(capc, asKey, "value2", null), times(1));
//         }
//     }

//     @Test
//     void whenPlaceholdersAreSubstituted_correctlyInsertProperty() throws NamingException {
//         // arrange – placeholders in the model
//         when(ifjm.getEnvEntryName()).thenReturn("${env}");
//         when(ifjm.getAs()).thenReturn("${as}");
//         when(ifjm.getScopeStr()).thenReturn("${scope}");
//         // custom substitution behavior
//         when(capc.subst("${env}")).thenReturn("java:comp/env/realVar");
//         when(capc.subst("${as}")).thenReturn("realKey");
//         when(capc.subst("${scope}")).thenReturn("context");
//         // mock static JNDIUtil and PropertyModelHandlerHelper
//         try (MockedStatic<JNDIUtil> jndiMock = mockStatic(JNDIUtil.class);
//             MockedStatic<PropertyModelHandlerHelper> helperMock = mockStatic(PropertyModelHandlerHelper.class)) {
//             javax.naming.Context mockJndiCtx = mock(javax.naming.Context.class);
//             jndiMock.when(JNDIUtil::getInitialContext).thenReturn(mockJndiCtx);
//             jndiMock.when(() -> JNDIUtil.lookupString(mockJndiCtx, "java:comp/env/realVar")).thenReturn("realValue");
//             // act
//             handler.detachedHandle(capc, ifjm);
//             // assert
//             verify(handler).addInfo(contains("Setting variable [realKey] to [realValue] in [CONTEXT] scope"));
//             helperMock.verify(() -> PropertyModelHandlerHelper.setProperty(capc, "realKey", "realValue", Scope.CONTEXT), times(1));
//         }
//     }

    /**
     * Null argument tests – expect NPE without any logging.
     */
//     @Test
//     void whenCapcIsNull_NullPointerExceptionIsThrown() {
//         // arrange
//         when(ifjm.getEnvEntryName()).thenReturn("myEnv");
//         when(ifjm.getAs()).thenReturn("myKey");
//         when(ifjm.getScopeStr()).thenReturn("context");
//         // act & assert
//         assertThrows(NullPointerException.class, () -> handler.detachedHandle(null, ifjm));
//         // No logging should have happened
//         verify(handler, never()).addError(anyString());
//         verify(handler, never()).addInfo(anyString());
//     }

//     @Test
//     void whenIfjmIsNull_NullPointerExceptionIsThrown() {
//         // act & assert
//         assertThrows(NullPointerException.class, () -> handler.detachedHandle(capc, null));
//         // No logging should have happened
//         verify(handler, never()).addError(anyString());
//         verify(handler, never()).addInfo(anyString());
//     }

//     @Test
//     void whenBothArgumentsAreNull_NullPointerExceptionIsThrownImmediately() {
//         // act & assert
//         assertThrows(NullPointerException.class, () -> handler.detachedHandle(null, null));
//         // No logging should have happened
//         verify(handler, never()).addError(anyString());
//         verify(handler, never()).addInfo(anyString());
//     }

//     @Test
//     void whenInitialContextAcquisitionFails_addErrorAndSkipPropertySetting() throws NamingException {
//         // arrange
//         String envEntryName = "java:comp/env/failingVar";
//         String asKey = "myKey";
//         String scopeStr = "context";
//         when(ifjm.getEnvEntryName()).thenReturn(envEntryName);
//         when(ifjm.getAs()).thenReturn(asKey);
//         when(ifjm.getScopeStr()).thenReturn(scopeStr);
//         // mock static JNDIUtil to throw on getInitialContext()
//         try (MockedStatic<JNDIUtil> jndiMock = mockStatic(JNDIUtil.class);
//             MockedStatic<PropertyModelHandlerHelper> helperMock = mockStatic(PropertyModelHandlerHelper.class)) {
//             jndiMock.when(JNDIUtil::getInitialContext).thenThrow(new NamingException("cannot obtain initial context"));
//             // act
//             handler.detachedHandle(capc, ifjm);
//             // assert – same error message as lookup failure
//             verify(handler).addError("Failed to lookup JNDI env-entry [" + envEntryName + "]");
//             verify(handler, never()).addInfo(anyString());
//             // PropertyHelper must never be called
//             helperMock.verifyNoInteractions();
//         }
//     }
}