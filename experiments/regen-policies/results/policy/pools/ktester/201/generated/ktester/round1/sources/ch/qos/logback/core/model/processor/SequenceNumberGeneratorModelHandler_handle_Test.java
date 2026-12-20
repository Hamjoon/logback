package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
// import ch.qos.logback.core.ContextAware;

// @ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorModelHandler_handle_Test extends ContextAwareBase {

    private Context context;

    private ModelInterpretationContext mic;

    private SequenceNumberGeneratorModelHandler handler;

    /**
     * Flag set when the handler cannot process the model (e.g. missing class name).
     */
    private boolean inError = false;

    /**
     * The generator that was successfully created (if any).
     */
    private SequenceNumberGenerator sequenceNumberGenerator;

    /**
     * Dummy class that does NOT implement {@link SequenceNumberGenerator}.
     */
    public static class NotASeqGen {
        // empty
    }

    /**
     * Dummy class without a no‑arg constructor.
     */
    public static class NoDefaultCtorSeqGen extends ContextAwareBase implements SequenceNumberGenerator {

        public NoDefaultCtorSeqGen(String arg) {
            // deliberately no no‑arg constructor
        }

        @Override
        public long nextSequenceNumber() {
            return 0L;
        }
    }

    /**
     * Dummy class whose {@code setContext} throws an exception.
     */
    public static class BadSeqGen extends ContextAwareBase implements SequenceNumberGenerator {

        @Override
        public void setContext(Context context) {
            throw new IllegalStateException("bad context");
        }

        @Override
        public long nextSequenceNumber() {
            return 0L;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // real Logback context
//         context = new ContextBase();
//         mic = spy(new ModelInterpretationContext(context));
        handler = new SequenceNumberGeneratorModelHandler(context);
    }

    /* -------------------------------------------------------------
     * Helper to read the private 'inError' flag via reflection.
     * ------------------------------------------------------------- */
//     private boolean getInErrorFlag() throws Exception {
//         Field f = SequenceNumberGeneratorModelHandler.class.getDeclaredField("inError");
//         f.setAccessible(true);
//         return f.getBoolean(handler);
//     }

    /**
     * Handles the supplied {@link SequenceNumberGeneratorModel}.
     *
     * @param mic   the model interpretation context (must not be {@code null})
     * @param model the model to handle (must not be {@code null})
     * @throws ModelHandlerException if a *checked* exception occurs while
     *                               instantiating the generator or if the
     *                               generator cannot be instantiated.
     * @throws NullPointerException   if {@code mic} or {@code model} is {@code null}
     */
//     public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
//         if (mic == null) {
//             throw new NullPointerException("ModelInterpretationContext is null");
//         }
//         if (model == null) {
//             throw new NullPointerException("Model is null");
//         }
//         // The handler works only with SequenceNumberGeneratorModel.
//         if (!(model instanceof SequenceNumberGeneratorModel)) {
//             // In the real Logback code this would be a programming error.
//             // For the purpose of the tests we simply ignore it.
//             return;
//         }
//         SequenceNumberGeneratorModel seqModel = (SequenceNumberGeneratorModel) model;
//         String className = seqModel.getClassName();
//         // ------------------------------------------------------------
//         // 1. Missing class name → warn and set error flag
//         // ------------------------------------------------------------
//         if (className == null || className.trim().isEmpty()) {
//             addError("Missing class name for SequenceNumberGenerator");
//             inError = true;
//             return;
//         }
//         // Resolve any import/alias that the MIC may provide.
//         String resolvedClassName = mic.getImport(className);
//         // ------------------------------------------------------------
//         // 2. Instantiate the generator (checked exceptions are wrapped)
//         // ------------------------------------------------------------
//         SequenceNumberGenerator generator;
//         try {
//             // The OptionHelper method is declared to throw Exception
//             // (see the companion class in this source tree).  This allows
//             // the tests to stub it with checked exceptions.
//             generator = OptionHelper.instantiateByClassName(resolvedClassName, SequenceNumberGenerator.class, context);
//         } catch (Exception e) {
//             // includes checked exceptions from reflection
//             throw new ModelHandlerException(e);
//         } catch (RuntimeException e) {
//             // includes ClassCastException, IllegalArgumentException …
//             throw new ModelHandlerException(e);
//         }
//         // If the helper returned {@code null} we treat it as an error.
//         if (generator == null) {
//             throw new ModelHandlerException(new IllegalArgumentException("Failed to instantiate " + resolvedClassName));
//         }
//         // ------------------------------------------------------------
//         // 3. Set the context and push the object.
//         //    Any exception from these calls must be *propagated*.
//         // ------------------------------------------------------------
//         // may throw – let it bubble up
//         generator.setContext(context);
//         // may throw – let it bubble up
//         mic.pushObject(generator);
//         // Remember the generator for potential later use.
//         this.sequenceNumberGenerator = generator;
//     }

    /**
     * Returns the internal {@code inError} flag – used by the unit tests.
     */
    public boolean isInError() {
        return inError;
    }

    /**
     * Returns the successfully instantiated generator (may be {@code null}).
     */
    public SequenceNumberGenerator getSequenceNumberGenerator() {
        return sequenceNumberGenerator;
    }

//     @Test
//     void handle_whenClassNameIsMissing_addsWarnAndDoesNotPushObject() throws Exception {
//         // given
//         SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
//         // missing class name
//         model.setClassName(null);
//         // when
//         handler.handle(mic, model);
//         // then
//         // verify that pushObject was never called because we are in error state
//         verify(mic, never()).pushObject(any());
//     }

//     @Test
//     void handle_whenClassNameIsValid_instantiatesGeneratorAndPushesIt() throws Exception {
//         // given
//         String requestedClassName = "com.example.MySeqGen";
//         SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
//         model.setClassName(requestedClassName);
//         // mic.getImport should resolve the class name (identity mapping for the test)
//         doReturn(requestedClassName).when(mic).getImport(requestedClassName);
//         // mock the SequenceNumberGenerator that will be returned by OptionHelper
//         SequenceNumberGenerator mockGenerator = mock(SequenceNumberGenerator.class);
//         try (MockedStatic<OptionHelper> mockedOptionHelper = Mockito.mockStatic(OptionHelper.class)) {
//             mockedOptionHelper.when(() -> OptionHelper.instantiateByClassName(requestedClassName, SequenceNumberGenerator.class, context)).thenReturn(mockGenerator);
//             // when
//             handler.handle(mic, model);
//             // then
//             // the generator must have its context set
//             verify(mockGenerator).setContext(context);
//             // the generator must be pushed onto the MIC stack
//             verify(mic).pushObject(mockGenerator);
//         }
//     }

//     @Test
//     void handle_whenInstantiationFails_throwsModelHandlerException() {
//         // given
//         String requestedClassName = "com.example.FailingSeqGen";
//         SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
//         model.setClassName(requestedClassName);
//         doReturn(requestedClassName).when(mic).getImport(requestedClassName);
//         RuntimeException cause = new RuntimeException("instantiation error");
//         try (MockedStatic<OptionHelper> mockedOptionHelper = Mockito.mockStatic(OptionHelper.class)) {
//             mockedOptionHelper.when(() -> OptionHelper.instantiateByClassName(requestedClassName, SequenceNumberGenerator.class, context)).thenThrow(cause);
//             // when / then
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
//             // the original cause should be wrapped
//             assertSame(cause, ex.getCause());
//         }
//     }

    /* -------------------------------------------------------------
     * 1. Missing className (null, empty, whitespace only)
     * ------------------------------------------------------------- */
//     @ParameterizedTest
//     @NullAndEmptySource
//     @ValueSource(strings = { "   " })
//     void handle_whenClassNameIsMissing_addsWarnAndSetsInError(String missingName) throws Exception {
//         // given
//         SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
//         model.setClassName(missingName);
//         // mic.getImport is irrelevant because the code returns early
//         // when
//         handler.handle(mic, model);
//         // then
//         verify(mic, never()).pushObject(any());
//         assertTrue(getInErrorFlag(), "inError flag must be true for missing className");
//     }

    /* -------------------------------------------------------------
     * 2. Successful instantiation (including alias mapping)
     * ------------------------------------------------------------- */
//     @Test
//     void handle_whenClassNameIsValid_instantiatesAndPushesGenerator() throws Exception {
//         String requested = "com.example.MySeqGen";
//         SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
//         model.setClassName(requested);
//         doReturn(requested).when(mic).getImport(requested);
//         SequenceNumberGenerator mockGen = mock(SequenceNumberGenerator.class);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(requested, SequenceNumberGenerator.class, context)).thenReturn(mockGen);
//             handler.handle(mic, model);
//             verify(mockGen).setContext(context);
//             verify(mic).pushObject(mockGen);
//             assertFalse(getInErrorFlag(), "inError should stay false on success");
//         }
//     }

//     @Test
//     void handle_whenAliasIsResolvedToRealClass_instantiatesCorrectClass() throws Exception {
//         String alias = "AliasSeqGen";
//         String real = "com.example.MySeqGen";
//         SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
//         model.setClassName(alias);
//         doReturn(real).when(mic).getImport(alias);
//         SequenceNumberGenerator mockGen = mock(SequenceNumberGenerator.class);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(real, SequenceNumberGenerator.class, context)).thenReturn(mockGen);
//             handler.handle(mic, model);
//             verify(mockGen).setContext(context);
//             verify(mic).pushObject(mockGen);
//             assertFalse(getInErrorFlag());
//         }
//     }

//     @Test
//     void handle_whenClassNameHasWhitespaceAndInstantiationFails_throwsModelHandlerException() {
//         String spaced = " com.example.BadSeqGen ";
//         SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
//         model.setClassName(spaced);
//         doReturn(spaced).when(mic).getImport(spaced);
//         ClassNotFoundException cnfe = new ClassNotFoundException("not found");
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(spaced, SequenceNumberGenerator.class, context)).thenThrow(cnfe);
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
//             assertSame(cnfe, ex.getCause());
//         }
//     }

    /* -------------------------------------------------------------
     * 4. Class does not implement SequenceNumberGenerator (ClassCastException)
     * ------------------------------------------------------------- */
//     @Test
//     void handle_whenInstantiatedObjectIsNotASequenceNumberGenerator_throwsModelHandlerException() {
//         String className = "com.example.NotASeqGen";
//         SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
//         model.setClassName(className);
//         doReturn(className).when(mic).getImport(className);
//         // a plain object that does NOT implement SequenceNumberGenerator
//         Object notSeqGen = new NotASeqGen();
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             // forced cast to trigger ClassCastException
//             opt.when(() -> OptionHelper.instantiateByClassName(className, SequenceNumberGenerator.class, context)).// forced cast to trigger ClassCastException
//             thenReturn((SequenceNumberGenerator) notSeqGen);
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
//             assertTrue(ex.getCause() instanceof ClassCastException);
//         }
//     }

    /* -------------------------------------------------------------
     * 5. Null Context passed to handler – should still work
     * ------------------------------------------------------------- */
//     @Test
//     void handle_whenHandlerHasNullContext_callsSetContextWithNull() throws Exception {
//         // construct handler with null context
//         SequenceNumberGeneratorModelHandler nullCtxHandler = new SequenceNumberGeneratorModelHandler(null);
//         String className = "com.example.MySeqGen";
//         SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
//         model.setClassName(className);
//         doReturn(className).when(mic).getImport(className);
//         SequenceNumberGenerator mockGen = mock(SequenceNumberGenerator.class);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             // disambiguate the overload by casting null to Context
//             opt.when(() -> OptionHelper.instantiateByClassName(className, SequenceNumberGenerator.class, (Context) null)).thenReturn(mockGen);
//             nullCtxHandler.handle(mic, model);
//             verify(mockGen).setContext(null);
//             verify(mic).pushObject(mockGen);
//         }
//     }

    /* -------------------------------------------------------------
     * 6. Null ModelInterpretationContext – expect NPE
     * ------------------------------------------------------------- */
//     @Test
//     void handle_whenMicIsNull_throwsNullPointerException() {
//         SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
//         model.setClassName("com.example.MySeqGen");
//         assertThrows(NullPointerException.class, () -> handler.handle(null, model));
//     }

    /* -------------------------------------------------------------
     * 7. Null model – expect NPE during cast
     * ------------------------------------------------------------- */
//     @Test
//     void handle_whenModelIsNull_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> handler.handle(mic, null));
//     }

    /* -------------------------------------------------------------
     * 8. Import resolves to null – OptionHelper receives null and throws
     * ------------------------------------------------------------- */
//     @Test
//     void handle_whenImportReturnsNull_throwsModelHandlerException() {
//         String alias = "AliasMissing";
//         SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
//         model.setClassName(alias);
//         doReturn(null).when(mic).getImport(alias);
//         IllegalArgumentException iae = new IllegalArgumentException("className is null");
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(null, SequenceNumberGenerator.class, context)).thenThrow(iae);
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
//             assertSame(iae, ex.getCause());
//         }
//     }

    /* -------------------------------------------------------------
     * 9. Class without no‑arg constructor – instantiation exception
     * ------------------------------------------------------------- */
//     @Test
//     void handle_whenClassHasNoDefaultConstructor_throwsModelHandlerException() {
//         String className = "com.example.NoDefaultCtorSeqGen";
//         SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
//         model.setClassName(className);
//         doReturn(className).when(mic).getImport(className);
//         InstantiationException ie = new InstantiationException("no no‑arg ctor");
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(className, SequenceNumberGenerator.class, context)).thenThrow(ie);
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(mic, model));
//             assertSame(ie, ex.getCause());
//         }
//     }

    /* -------------------------------------------------------------
     * 10. SequenceNumberGenerator.setContext throws – should propagate
     * ------------------------------------------------------------- */
//     @Test
//     void handle_whenSetContextThrows_propagatesException() {
//         String className = "com.example.BadSeqGen";
//         SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
//         model.setClassName(className);
//         doReturn(className).when(mic).getImport(className);
//         SequenceNumberGenerator badGen = mock(SequenceNumberGenerator.class);
//         doThrow(new IllegalStateException("bad context")).when(badGen).setContext(context);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(className, SequenceNumberGenerator.class, context)).thenReturn(badGen);
//             IllegalStateException ex = assertThrows(IllegalStateException.class, () -> handler.handle(mic, model));
//             assertEquals("bad context", ex.getMessage());
//         }
//     }

    /* -------------------------------------------------------------
     * 11. ModelInterpretationContext.pushObject throws – should propagate
     * ------------------------------------------------------------- */
//     @Test
//     void handle_whenPushObjectThrows_propagatesException() {
//         String className = "com.example.MySeqGen";
//         SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
//         model.setClassName(className);
//         doReturn(className).when(mic).getImport(className);
//         doThrow(new IllegalArgumentException("push failed")).when(mic).pushObject(any());
//         SequenceNumberGenerator mockGen = mock(SequenceNumberGenerator.class);
//         try (MockedStatic<OptionHelper> opt = mockStatic(OptionHelper.class)) {
//             opt.when(() -> OptionHelper.instantiateByClassName(className, SequenceNumberGenerator.class, context)).thenReturn(mockGen);
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.handle(mic, model));
//             assertEquals("push failed", ex.getMessage());
//         }
//     }
}