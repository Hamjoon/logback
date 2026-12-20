package ch.qos.logback.core.model.processor;

// @ExtendWith(MockitoExtension.class)
class SequenceNumberGeneratorModelHandler_handle_Test {

//     private static Context context;

    private SequenceNumberGeneratorModelHandler handler;

//     @BeforeAll
    static void setupBeforeAll() {
        // a concrete Context implementation used by Logback components
//         context = new ContextBase();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // the handler is created fresh for each test
        handler = new SequenceNumberGeneratorModelHandler(context);
    }

//     @Test
//     void testHandleWithMissingClassName() throws Exception {
//         // Arrange
//         SequenceNumberGeneratorModel model = mock(SequenceNumberGeneratorModel.class);
//         when(model.getClassName()).thenReturn(null);
//         ModelInterpretationContext mic = spy(new ModelInterpretationContext(context));
//         try (MockedStatic<OptionHelper> optHelper = Mockito.mockStatic(OptionHelper.class)) {
//             // cast null to String to avoid the overload‑ambiguity error
//             optHelper.when(() -> OptionHelper.isNullOrEmpty((String) null)).thenReturn(true);
//             // Act
//             handler.handle(mic, model);
//             // Assert
//             // No object should be pushed onto the mic stack
//             verify(mic, never()).pushObject(any());
//             // inError should be true and sequenceNumberGenerator should stay null
//             assertTrue(getPrivateField(handler, "inError"), "inError should be true when className is missing");
//             assertNull(getPrivateField(handler, "sequenceNumberGenerator"));
//         }
//     }

//     @Test
//     void testHandleSuccessfulInstantiation() throws Exception {
//         // Arrange
//         final String className = "com.example.MySeqGen";
//         SequenceNumberGeneratorModel model = mock(SequenceNumberGeneratorModel.class);
//         when(model.getClassName()).thenReturn(className);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         // import returns same name
//         when(mic.getImport(className)).thenReturn(className);
//         SequenceNumberGenerator mockSeqGen = mock(SequenceNumberGenerator.class);
//         SequenceNumberGeneratorModelHandler spyHandler = spy(handler);
//         try (MockedStatic<OptionHelper> optHelper = Mockito.mockStatic(OptionHelper.class)) {
//             optHelper.when(() -> OptionHelper.isNullOrEmpty(className)).thenReturn(false);
//             optHelper.when(() -> OptionHelper.instantiateByClassName(className, SequenceNumberGenerator.class, context)).thenReturn(mockSeqGen);
//             // Act
//             spyHandler.handle(mic, model);
//             // Assert
//             verify(spyHandler).addInfo(contains("About to instantiate SequenceNumberGenerator"));
//             verify(mockSeqGen).setContext(context);
//             verify(mic).pushObject(mockSeqGen);
//             assertFalse(getPrivateField(spyHandler, "inError"), "inError should remain false on success");
//             assertSame(mockSeqGen, getPrivateField(spyHandler, "sequenceNumberGenerator"), "sequenceNumberGenerator should be set");
//         }
//     }

//     @ParameterizedTest
//     @NullAndEmptySource
//     void testHandleWithMissingClassName_nullOrEmpty(String missingClassName) throws Exception {
//         // Arrange
//         SequenceNumberGeneratorModel model = mock(SequenceNumberGeneratorModel.class);
//         when(model.getClassName()).thenReturn(missingClassName);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         // spy the handler to verify protected logging methods
//         SequenceNumberGeneratorModelHandler spyHandler = spy(handler);
//         try (MockedStatic<OptionHelper> optHelper = Mockito.mockStatic(OptionHelper.class)) {
//             optHelper.when(() -> OptionHelper.isNullOrEmpty(missingClassName)).thenReturn(true);
//             // Act
//             spyHandler.handle(mic, model);
//             // Assert
//             // verify warning logged and early return (no pushObject)
//             verify(spyHandler).addWarn(contains("Missing className"));
//             verify(mic, never()).pushObject(any());
//             // internal error flag must be true
//             assertTrue(getPrivateField(spyHandler, "inError"), "inError should be true when className is missing");
//             assertNull(getPrivateField(spyHandler, "sequenceNumberGenerator"), "sequenceNumberGenerator must stay null");
//         }
//     }

//     @Test
//     void testHandleInstantiationThrowsException() throws Exception {
//         // Arrange
//         final String badClass = "com.example.BadSeqGen";
//         SequenceNumberGeneratorModel model = mock(SequenceNumberGeneratorModel.class);
//         when(model.getClassName()).thenReturn(badClass);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getImport(badClass)).thenReturn(badClass);
//         RuntimeException cause = new RuntimeException("boom");
//         SequenceNumberGeneratorModelHandler spyHandler = spy(handler);
//         try (MockedStatic<OptionHelper> optHelper = Mockito.mockStatic(OptionHelper.class)) {
//             optHelper.when(() -> OptionHelper.isNullOrEmpty(badClass)).thenReturn(false);
//             optHelper.when(() -> OptionHelper.instantiateByClassName(badClass, SequenceNumberGenerator.class, context)).thenThrow(cause);
//             // Act & Assert
//             ModelHandlerException mhe = assertThrows(ModelHandlerException.class, () -> spyHandler.handle(mic, model), "Expected ModelHandlerException when instantiateByClassName throws");
//             assertSame(cause, mhe.getCause(), "Cause of ModelHandlerException should be the original exception");
//             verify(spyHandler).addError(contains("Could not create a SequenceNumberGenerator"), eq(cause));
//             assertTrue(getPrivateField(spyHandler, "inError"), "inError must be true after failure");
//             assertNull(getPrivateField(spyHandler, "sequenceNumberGenerator"), "sequenceNumberGenerator must stay null");
//         }
//     }

//     @Test
//     void testHandleInstantiateReturnsNull() throws Exception {
//         // Arrange
//         final String className = "com.example.NullSeqGen";
//         SequenceNumberGeneratorModel model = mock(SequenceNumberGeneratorModel.class);
//         when(model.getClassName()).thenReturn(className);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getImport(className)).thenReturn(className);
//         SequenceNumberGeneratorModelHandler spyHandler = spy(handler);
//         try (MockedStatic<OptionHelper> optHelper = Mockito.mockStatic(OptionHelper.class)) {
//             optHelper.when(() -> OptionHelper.isNullOrEmpty(className)).thenReturn(false);
//             optHelper.when(() -> OptionHelper.instantiateByClassName(className, SequenceNumberGenerator.class, context)).thenReturn(null);
//             // Act & Assert
//             ModelHandlerException mhe = assertThrows(ModelHandlerException.class, () -> spyHandler.handle(mic, model));
//             // The null leads to a NullPointerException inside the try block
//             assertTrue(mhe.getCause() instanceof NullPointerException, "Cause should be NullPointerException when result is null");
//             verify(spyHandler).addError(contains("Could not create a SequenceNumberGenerator"));
//             assertTrue(getPrivateField(spyHandler, "inError"));
//             assertNull(getPrivateField(spyHandler, "sequenceNumberGenerator"));
//         }
//     }

//     @Test
//     void testHandleSetContextThrowsException() throws Exception {
//         // Arrange
//         final String className = "com.example.BadContextSeqGen";
//         SequenceNumberGeneratorModel model = mock(SequenceNumberGeneratorModel.class);
//         when(model.getClassName()).thenReturn(className);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getImport(className)).thenReturn(className);
//         SequenceNumberGenerator badSeqGen = mock(SequenceNumberGenerator.class);
//         doThrow(new RuntimeException("setContext failed")).when(badSeqGen).setContext(context);
//         SequenceNumberGeneratorModelHandler spyHandler = spy(handler);
//         try (MockedStatic<OptionHelper> optHelper = Mockito.mockStatic(OptionHelper.class)) {
//             optHelper.when(() -> OptionHelper.isNullOrEmpty(className)).thenReturn(false);
//             optHelper.when(() -> OptionHelper.instantiateByClassName(className, SequenceNumberGenerator.class, context)).thenReturn(badSeqGen);
//             // Act & Assert
//             ModelHandlerException mhe = assertThrows(ModelHandlerException.class, () -> spyHandler.handle(mic, model));
//             assertTrue(mhe.getCause() instanceof RuntimeException);
//             assertEquals("setContext failed", mhe.getCause().getMessage());
//             verify(spyHandler).addError(contains("Could not create a SequenceNumberGenerator"));
//             assertTrue(getPrivateField(spyHandler, "inError"));
//             assertNull(getPrivateField(spyHandler, "sequenceNumberGenerator"));
//         }
//     }

//     @Test
//     void testHandleWhitespaceClassName() throws Exception {
//         // Arrange
//         final String className = "   ";
//         SequenceNumberGeneratorModel model = mock(SequenceNumberGeneratorModel.class);
//         when(model.getClassName()).thenReturn(className);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getImport(className)).thenReturn(className);
//         SequenceNumberGeneratorModelHandler spyHandler = spy(handler);
//         try (MockedStatic<OptionHelper> optHelper = Mockito.mockStatic(OptionHelper.class)) {
//             // whitespace is not considered null/empty by OptionHelper.isNullOrEmpty
//             optHelper.when(() -> OptionHelper.isNullOrEmpty(className)).thenReturn(false);
//             optHelper.when(() -> OptionHelper.instantiateByClassName(className, SequenceNumberGenerator.class, context)).thenThrow(new ClassNotFoundException("invalid class"));
//             // Act & Assert
//             ModelHandlerException mhe = assertThrows(ModelHandlerException.class, () -> spyHandler.handle(mic, model));
//             assertTrue(mhe.getCause() instanceof ClassNotFoundException);
//             verify(spyHandler).addInfo(contains("About to instantiate SequenceNumberGenerator"));
//             verify(spyHandler).addError(contains("Could not create a SequenceNumberGenerator"));
//             assertTrue(getPrivateField(spyHandler, "inError"));
//             assertNull(getPrivateField(spyHandler, "sequenceNumberGenerator"));
//         }
//     }

//     @Test
//     void testHandleImportReturnsNull() throws Exception {
//         // Arrange
//         final String original = "com.example.SomeSeqGen";
//         SequenceNumberGeneratorModel model = mock(SequenceNumberGeneratorModel.class);
//         when(model.getClassName()).thenReturn(original);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         // import resolves to null
//         when(mic.getImport(original)).thenReturn(null);
//         SequenceNumberGeneratorModelHandler spyHandler = spy(handler);
//         try (MockedStatic<OptionHelper> optHelper = Mockito.mockStatic(OptionHelper.class)) {
//             optHelper.when(() -> OptionHelper.isNullOrEmpty(original)).thenReturn(false);
//             // instantiateByClassName will be called with null and should throw IllegalArgumentException
//             optHelper.when(() -> OptionHelper.instantiateByClassName(null, SequenceNumberGenerator.class, context)).thenThrow(new IllegalArgumentException("className is null"));
//             // Act & Assert
//             ModelHandlerException mhe = assertThrows(ModelHandlerException.class, () -> spyHandler.handle(mic, model));
//             assertTrue(mhe.getCause() instanceof IllegalArgumentException);
//             verify(spyHandler).addError(contains("Could not create a SequenceNumberGenerator"));
//             assertTrue(getPrivateField(spyHandler, "inError"));
//             assertNull(getPrivateField(spyHandler, "sequenceNumberGenerator"));
//         }
//     }

//     @Test
//     void testHandlePushObjectThrowsException() throws Exception {
//         // Arrange
//         final String className = "com.example.GoodSeqGen";
//         SequenceNumberGeneratorModel model = mock(SequenceNumberGeneratorModel.class);
//         when(model.getClassName()).thenReturn(className);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getImport(className)).thenReturn(className);
//         doThrow(new RuntimeException("push failed")).when(mic).pushObject(any());
//         SequenceNumberGenerator mockSeqGen = mock(SequenceNumberGenerator.class);
//         SequenceNumberGeneratorModelHandler spyHandler = spy(handler);
//         try (MockedStatic<OptionHelper> optHelper = Mockito.mockStatic(OptionHelper.class)) {
//             optHelper.when(() -> OptionHelper.isNullOrEmpty(className)).thenReturn(false);
//             optHelper.when(() -> OptionHelper.instantiateByClassName(className, SequenceNumberGenerator.class, context)).thenReturn(mockSeqGen);
//             // Act & Assert
//             RuntimeException re = assertThrows(RuntimeException.class, () -> spyHandler.handle(mic, model));
//             assertEquals("push failed", re.getMessage());
//             // The exception occurs after the try‑catch block, so inError stays false
//             assertFalse(getPrivateField(spyHandler, "inError"), "inError should remain false when pushObject fails");
//             // sequenceNumberGenerator should have been set before the push
//             assertSame(mockSeqGen, getPrivateField(spyHandler, "sequenceNumberGenerator"));
//         }
//     }

//     @Test
//     void testHandleInstantiateWrongType() throws Exception {
//         // Arrange
//         final String className = "com.example.WrongTypeSeqGen";
//         SequenceNumberGeneratorModel model = mock(SequenceNumberGeneratorModel.class);
//         when(model.getClassName()).thenReturn(className);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getImport(className)).thenReturn(className);
//         // does NOT implement SequenceNumberGenerator
//         Object wrongObject = new Object();
//         SequenceNumberGeneratorModelHandler spyHandler = spy(handler);
//         try (MockedStatic<OptionHelper> optHelper = Mockito.mockStatic(OptionHelper.class)) {
//             optHelper.when(() -> OptionHelper.isNullOrEmpty(className)).thenReturn(false);
//             // Return an object of wrong type; the cast inside the handler will cause ClassCastException
//             optHelper.when(() -> OptionHelper.instantiateByClassName(className, SequenceNumberGenerator.class, context)).thenReturn(wrongObject);
//             // Act & Assert
//             ModelHandlerException mhe = assertThrows(ModelHandlerException.class, () -> spyHandler.handle(mic, model));
//             assertTrue(mhe.getCause() instanceof ClassCastException);
//             verify(spyHandler).addError(contains("Could not create a SequenceNumberGenerator"));
//             assertTrue(getPrivateField(spyHandler, "inError"));
//             assertNull(getPrivateField(spyHandler, "sequenceNumberGenerator"));
//         }
//     }

//     @Test
//     void testHandleImportAlias() throws Exception {
//         // Arrange
//         final String original = "com.example.Original";
//         final String alias = "com.example.Alias";
//         SequenceNumberGeneratorModel model = mock(SequenceNumberGeneratorModel.class);
//         when(model.getClassName()).thenReturn(original);
//         ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
//         when(mic.getImport(original)).thenReturn(alias);
//         SequenceNumberGenerator mockSeqGen = mock(SequenceNumberGenerator.class);
//         SequenceNumberGeneratorModelHandler spyHandler = spy(handler);
//         try (MockedStatic<OptionHelper> optHelper = Mockito.mockStatic(OptionHelper.class)) {
//             optHelper.when(() -> OptionHelper.isNullOrEmpty(original)).thenReturn(false);
//             optHelper.when(() -> OptionHelper.instantiateByClassName(alias, SequenceNumberGenerator.class, context)).thenReturn(mockSeqGen);
//             // Act
//             spyHandler.handle(mic, model);
//             // Assert
//             verify(spyHandler).addInfo(contains("About to instantiate SequenceNumberGenerator"));
//             verify(mockSeqGen).setContext(context);
//             verify(mic).pushObject(mockSeqGen);
//             assertFalse(getPrivateField(spyHandler, "inError"));
//             assertSame(mockSeqGen, getPrivateField(spyHandler, "sequenceNumberGenerator"));
//         }
//     }

    /**
     * Helper to read private fields via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }
}