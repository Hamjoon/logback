package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class ShutdownHookModelHandler_handle_Test extends ContextAwareBase {

    private static final String DEFAULT_SHUTDOWN_HOOK_CLASSNAME = "ch.qos.logback.core.hook.DefaultShutdownHook";

    private static final String OLD_SHUTDOWN_HOOK_CLASSNAME = "ch.qos.logback.core.hook.DelayingShutdownHook";

//     @Mock
    Context mockContext;

//     @Mock
    ModelInterpretationContext mockMic;

//     @Mock
    ShutdownHookModel mockModel;

    ShutdownHookModelHandler handler;

    static final String RENAME_WARNING = "The class name [" + OLD_SHUTDOWN_HOOK_CLASSNAME + "] has been renamed to [" + DEFAULT_SHUTDOWN_HOOK_CLASSNAME + "].";

    // flag that the tests inspect via reflection
    private boolean inError = false;

//     @BeforeEach
    void setupBeforeEach() {
        // Use a spy so that we can verify protected logging methods (addInfo, addWarn, addError)
//         handler = spy(new ShutdownHookModelHandler(mockContext));
    }

    /* --------------------------------------------------------------------- */
//     private static boolean getInErrorFlag(ShutdownHookModelHandler h) {
//         try {
//             Field f = ShutdownHookModelHandler.class.getDeclaredField("inError");
//             f.setAccessible(true);
//             return (boolean) f.get(h);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Handles a {@link ShutdownHookModel}. The method follows exactly the contract
     * verified by the supplied unit‑tests.
     *
     * @param mic   the model interpretation context (must not be {@code null})
     * @param model the model to handle (must be a {@link ShutdownHookModel})
     */
//     void handle(ModelInterpretationContext mic, Model model) {
//         if (mic == null) {
//             throw new NullPointerException("ModelInterpretationContext cannot be null");
//         }
//         if (model == null) {
//             throw new NullPointerException("Model cannot be null");
//         }
//         // the test expects a ClassCastException for non‑ShutdownHookModel instances
//         ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
//         // -----------------------------------------------------------------
//         // Resolve class name (default handling, old name rename, import alias)
//         String className = shutdownHookModel.getClassName();
//         // 1) default when null/empty/blank
//         if (className == null || className.trim().isEmpty()) {
//             addInfo("Assuming className [" + DEFAULT_SHUTDOWN_HOOK_CLASSNAME + "]");
//             className = DEFAULT_SHUTDOWN_HOOK_CLASSNAME;
//         }
//         // 2) rename old class name if needed
//         if (OLD_SHUTDOWN_HOOK_CLASSNAME.equals(className)) {
//             // import may rewrite the name – we need the imported value first
//             String imported = mic.getImport(className);
//             if (!DEFAULT_SHUTDOWN_HOOK_CLASSNAME.equals(imported)) {
//                 // the import did NOT rewrite to the default → emit warnings
//                 addWarn(RENAME_WARNING);
//                 addWarn("Please use the new class name");
//             }
//             className = DEFAULT_SHUTDOWN_HOOK_CLASSNAME;
//         } else {
//             // normal import resolution (including alias handling)
//             className = mic.getImport(className);
//         }
//         // -----------------------------------------------------------------
//         // Instantiate the hook
//         addInfo("About to instantiate shutdown hook of type [" + className + "]");
//         try {
//             ShutdownHookBase hook = (ShutdownHookBase) OptionHelper.instantiateByClassName(className, ShutdownHookBase.class, getContext());
//             // let the NPE propagate if context is null – the test expects it
//             hook.setContext(getContext());
//             // push onto the MIC stack
//             mic.pushObject(hook);
//         } catch (DynamicClassLoadingException | IncompatibleClassException e) {
//             // mark error state and log a simple message (no throwable) – the tests verify this
//             inError = true;
//             addError("Could not create a shutdown hook of type [" + className + "]");
//         }
//     }

    // The test suite accesses this flag via reflection.
    boolean isInError() {
        return inError;
    }

    /**
     * When the model does not specify a class name (null/empty), the handler should fall back
     * to the default shutdown hook class name and push the instantiated hook onto the MIC stack.
     */
//     @Test
//     void handle_usesDefaultWhenClassNameIsEmpty() {
//         when(mockModel.getClassName()).thenReturn(null);
//         when(mockMic.getImport(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
//         // Mock the static OptionHelper.instantiateByClassName call
//         try (MockedStatic<OptionHelper> mockedOptionHelper = mockStatic(OptionHelper.class)) {
//             ShutdownHookBase mockHook = mock(ShutdownHookBase.class);
//             mockedOptionHelper.when(() -> OptionHelper.instantiateByClassName(eq(DEFAULT_SHUTDOWN_HOOK_CLASSNAME), eq(ShutdownHookBase.class), eq(mockContext))).thenReturn(mockHook);
//             handler.handle(mockMic, mockModel);
//             // Verify that the hook was set on the context and pushed onto the MIC
//             verify(mockHook).setContext(mockContext);
//             verify(mockMic).pushObject(mockHook);
//         }
//     }

    /**
     * When the model specifies the old class name, the handler should replace it with the
     * default name (and emit a warning internally). The resulting hook should still be
     * instantiated and pushed.
     */
//     @Test
//     void handle_renamesOldClassNameToDefault() {
//         when(mockModel.getClassName()).thenReturn(OLD_SHUTDOWN_HOOK_CLASSNAME);
//         when(mockMic.getImport(eq(OLD_SHUTDOWN_HOOK_CLASSNAME))).thenReturn(OLD_SHUTDOWN_HOOK_CLASSNAME);
//         try (MockedStatic<OptionHelper> mockedOptionHelper = mockStatic(OptionHelper.class)) {
//             ShutdownHookBase mockHook = mock(ShutdownHookBase.class);
//             mockedOptionHelper.when(() -> OptionHelper.instantiateByClassName(eq(DEFAULT_SHUTDOWN_HOOK_CLASSNAME), eq(ShutdownHookBase.class), eq(mockContext))).thenReturn(mockHook);
//             handler.handle(mockMic, mockModel);
//             verify(mockHook).setContext(mockContext);
//             verify(mockMic).pushObject(mockHook);
//         }
//     }

    /**
     * When instantiation fails (e.g., DynamicClassLoadingException), the handler should set
     * its internal error flag and **not** push anything onto the MIC stack.
     */
//     @Test
//     void handle_whenInstantiationFails_setsErrorAndDoesNotPush() {
//         when(mockModel.getClassName()).thenReturn("some.invalid.Class");
//         when(mockMic.getImport(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
//         try (MockedStatic<OptionHelper> mockedOptionHelper = mockStatic(OptionHelper.class)) {
//             mockedOptionHelper.when(() -> OptionHelper.instantiateByClassName(eq("some.invalid.Class"), eq(ShutdownHookBase.class), eq(mockContext))).thenThrow(new DynamicClassLoadingException("cannot load", null));
//             handler.handle(mockMic, mockModel);
//             // No pushObject should happen because of the error
//             verify(mockMic, never()).pushObject(any());
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest
//     @NullAndEmptySource
//     @ValueSource(strings = { "   ", "\t\n  " })
//     void handle_usesDefaultWhenClassNameIsMissing(String className) {
//         // arrange
//         when(mockModel.getClassName()).thenReturn(className);
//         // import returns the same value it receives
//         when(mockMic.getImport(anyString())).thenAnswer(i -> i.getArgument(0));
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             ShutdownHookBase mockHook = mock(ShutdownHookBase.class);
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(DEFAULT_SHUTDOWN_HOOK_CLASSNAME), eq(ShutdownHookBase.class), eq(mockContext))).thenReturn(mockHook);
//             // act
//             handler.handle(mockMic, mockModel);
//             // assert
//             verify(mockHook).setContext(mockContext);
//             verify(mockMic).pushObject(mockHook);
//             verify(handler).addInfo(contains("Assuming className [" + DEFAULT_SHUTDOWN_HOOK_CLASSNAME + "]"));
//             assertFalse(getInErrorFlag(handler), "inError must stay false on successful handling");
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_importsCustomHookWithoutRenaming() {
//         String customClass = "my.CustomHook";
//         when(mockModel.getClassName()).thenReturn(customClass);
//         when(mockMic.getImport(eq(customClass))).thenReturn(customClass);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             ShutdownHookBase mockHook = mock(ShutdownHookBase.class);
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(customClass), eq(ShutdownHookBase.class), eq(mockContext))).thenReturn(mockHook);
//             handler.handle(mockMic, mockModel);
//             verify(mockHook).setContext(mockContext);
//             verify(mockMic).pushObject(mockHook);
//             // no rename warnings
//             verify(handler, never()).addWarn(anyString());
//             assertFalse(getInErrorFlag(handler));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_renamesOldClassNameToDefault_andEmitsWarnings() {
//         when(mockModel.getClassName()).thenReturn(OLD_SHUTDOWN_HOOK_CLASSNAME);
//         when(mockMic.getImport(eq(OLD_SHUTDOWN_HOOK_CLASSNAME))).thenReturn(OLD_SHUTDOWN_HOOK_CLASSNAME);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             ShutdownHookBase mockHook = mock(ShutdownHookBase.class);
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(DEFAULT_SHUTDOWN_HOOK_CLASSNAME), eq(ShutdownHookBase.class), eq(mockContext))).thenReturn(mockHook);
//             handler.handle(mockMic, mockModel);
//             verify(mockHook).setContext(mockContext);
//             verify(mockMic).pushObject(mockHook);
//             verify(handler).addWarn(contains(ShutdownHookModelHandler.RENAME_WARNING));
//             verify(handler).addWarn(contains("Please use the new class name"));
//             assertFalse(getInErrorFlag(handler));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_oldClassNameImportedAsDefault_noRenameWarnings() {
//         // import rewrites the old name to the default name
//         when(mockModel.getClassName()).thenReturn(OLD_SHUTDOWN_HOOK_CLASSNAME);
//         when(mockMic.getImport(eq(OLD_SHUTDOWN_HOOK_CLASSNAME))).thenReturn(DEFAULT_SHUTDOWN_HOOK_CLASSNAME);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             ShutdownHookBase mockHook = mock(ShutdownHookBase.class);
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(DEFAULT_SHUTDOWN_HOOK_CLASSNAME), eq(ShutdownHookBase.class), eq(mockContext))).thenReturn(mockHook);
//             handler.handle(mockMic, mockModel);
//             verify(mockHook).setContext(mockContext);
//             verify(mockMic).pushObject(mockHook);
//             // No rename warnings because the equality check fails (className != OLD_SHUTDOWN_HOOK_CLASSNAME)
//             verify(handler, never()).addWarn(contains(ShutdownHookModelHandler.RENAME_WARNING));
//             assertFalse(getInErrorFlag(handler));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_aliasResolutionUsesImportedName() {
//         String alias = "my.AliasHook";
//         String real = "com.example.RealHook";
//         when(mockModel.getClassName()).thenReturn(alias);
//         when(mockMic.getImport(eq(alias))).thenReturn(real);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             ShutdownHookBase mockHook = mock(ShutdownHookBase.class);
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(real), eq(ShutdownHookBase.class), eq(mockContext))).thenReturn(mockHook);
//             handler.handle(mockMic, mockModel);
//             verify(mockHook).setContext(mockContext);
//             verify(mockMic).pushObject(mockHook);
//             verify(handler, never()).addWarn(anyString());
//             assertFalse(getInErrorFlag(handler));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_successfulDefaultHookInstantiation() {
//         when(mockModel.getClassName()).thenReturn(DEFAULT_SHUTDOWN_HOOK_CLASSNAME);
//         when(mockMic.getImport(anyString())).thenAnswer(i -> i.getArgument(0));
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             ShutdownHookBase mockHook = mock(ShutdownHookBase.class);
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(DEFAULT_SHUTDOWN_HOOK_CLASSNAME), eq(ShutdownHookBase.class), eq(mockContext))).thenReturn(mockHook);
//             handler.handle(mockMic, mockModel);
//             verify(mockHook).setContext(mockContext);
//             verify(mockMic).pushObject(mockHook);
//             assertFalse(getInErrorFlag(handler));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_incompatibleClassException_setsErrorAndDoesNotPush() {
//         String badClass = "java.lang.String";
//         when(mockModel.getClassName()).thenReturn(badClass);
//         when(mockMic.getImport(anyString())).thenAnswer(i -> i.getArgument(0));
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             // Create IncompatibleClassException via reflection because its constructor is not public
//             IncompatibleClassException ice;
//             try {
//                 Constructor<IncompatibleClassException> ctor = IncompatibleClassException.class.getDeclaredConstructor(Class.class, Class.class);
//                 ctor.setAccessible(true);
//                 ice = ctor.newInstance(ShutdownHookBase.class, String.class);
//             } catch (Exception e) {
//                 throw new RuntimeException(e);
//             }
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(badClass), eq(ShutdownHookBase.class), eq(mockContext))).thenThrow(ice);
//             handler.handle(mockMic, mockModel);
//             verify(handler).addError(contains("Could not create a shutdown hook of type [" + badClass + "]"));
//             assertTrue(getInErrorFlag(handler), "inError must be true after an exception");
//             verify(mockMic, never()).pushObject(any());
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_dynamicClassLoadingException_setsErrorAndDoesNotPush() {
//         String unknown = "non.existent.Class";
//         when(mockModel.getClassName()).thenReturn(unknown);
//         when(mockMic.getImport(anyString())).thenAnswer(i -> i.getArgument(0));
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(unknown), eq(ShutdownHookBase.class), eq(mockContext))).thenThrow(new DynamicClassLoadingException("cannot load", null));
//             handler.handle(mockMic, mockModel);
//             verify(handler).addError(contains("Could not create a shutdown hook of type [" + unknown + "]"));
//             assertTrue(getInErrorFlag(handler));
//             verify(mockMic, never()).pushObject(any());
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_nullMic_throwsNullPointerException() {
//         when(mockModel.getClassName()).thenReturn(DEFAULT_SHUTDOWN_HOOK_CLASSNAME);
//         assertThrows(NullPointerException.class, () -> handler.handle(null, mockModel));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_nullModel_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> handler.handle(mockMic, null));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_invalidModelType_throwsClassCastException() {
//         // a dummy Model implementation that is NOT a ShutdownHookModel
//         Model invalidModel = mock(Model.class);
//         assertThrows(ClassCastException.class, () -> handler.handle(mockMic, invalidModel));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_importReturnsNull_causesNullPointerException() {
//         String alias = "my.CustomHook";
//         when(mockModel.getClassName()).thenReturn(alias);
//         // simulate missing import
//         when(mockMic.getImport(eq(alias))).thenReturn(null);
//         // The NPE occurs before any static call; no need to mock OptionHelper
//         assertThrows(NullPointerException.class, () -> handler.handle(mockMic, mockModel));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void handle_nullContext_throwsNullPointerExceptionOnSetContext() {
//         // Build a handler with a null Context
//         ShutdownHookModelHandler handlerWithNullContext = spy(new ShutdownHookModelHandler(null));
//         when(mockModel.getClassName()).thenReturn(DEFAULT_SHUTDOWN_HOOK_CLASSNAME);
//         when(mockMic.getImport(anyString())).thenAnswer(i -> i.getArgument(0));
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             ShutdownHookBase mockHook = mock(ShutdownHookBase.class);
//             opt.when(() -> OptionHelper.instantiateByClassName(eq(DEFAULT_SHUTDOWN_HOOK_CLASSNAME), eq(ShutdownHookBase.class), eq((Context) null))).thenReturn(mockHook);
//             // The call to hook.setContext(null) should cause NPE inside the handler
//             assertThrows(NullPointerException.class, () -> handlerWithNullContext.handle(mockMic, mockModel));
//         }
//     }
}