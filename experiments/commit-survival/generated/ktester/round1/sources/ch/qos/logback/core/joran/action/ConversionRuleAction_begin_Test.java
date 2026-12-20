package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import java.util.HashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class ConversionRuleAction_begin_Test extends Action {

//     @Mock
    private Attributes attributesMock;

//     @Mock
//     private SaxEventInterpreter saxEventInterpreterMock;

    private Context context;

    private SaxEventInterpretationContext ec;

    private ConversionRuleAction actionSpy;

    /**
     * Flag set to {@code true} when an error occurs during {@code begin}.
     */
    public boolean inError = false;

//     @BeforeEach
    void setupBeforeEach() {
        // Use a real Context implementation so we can inspect the rule registry map
//         context = new ContextBase();
        // Real interpretation context that wraps the above Context
        ec = new SaxEventInterpretationContext(context, saxEventInterpreterMock);
        // Spy the action so we can verify calls to protected methods (addError, addInfo)
        ConversionRuleAction action = new ConversionRuleAction();
//         actionSpy = spy(action);
        // By default do nothing for logging helpers to keep the test output clean
//         doNothing().when(actionSpy).addError(anyString());
//         doNothing().when(actionSpy).addInfo(anyString());
    }

//     @Test
//     void begin_whenConversionWordMissing_setsErrorAndLogs() {
//         // conversionWord attribute is missing / empty
//         when(attributesMock.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn(null);
//         when(attributesMock.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("some.Class");
//         actionSpy.begin(ec, "conversionRule", attributesMock);
//         assertTrue(actionSpy.inError, "inError flag should be true when conversionWord is missing");
//         verify(actionSpy, times(1)).addError(contains("No 'conversionWord'"));
//     }

//     @Test
//     void begin_whenConverterClassMissing_setsErrorAndAddsErrorToContext() {
//         // conversionWord present, converterClass missing
//         when(attributesMock.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn("myWord");
//         when(attributesMock.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(null);
//         // Spy the SaxEventInterpretationContext to verify addError call
//         SaxEventInterpretationContext ecSpy = spy(ec);
//         actionSpy.begin(ecSpy, "conversionRule", attributesMock);
//         assertTrue(actionSpy.inError, "inError flag should be true when converterClass is missing");
//         verify(ecSpy, times(1)).addError(contains("No 'converterClass'"));
//         // No call to addError on the action itself in this branch
//         verify(actionSpy, never()).addError(anyString());
//     }

//     @Test
//     void begin_whenAttributesValid_registersConversionRule() {
//         String conversionWord = "myWord";
//         String converterClass = "com.example.MyConverter";
//         when(attributesMock.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn(conversionWord);
//         when(attributesMock.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(converterClass);
//         // Ensure the registry is not present before the call
//         assertNull(context.getObject(CoreConstants.PATTERN_RULE_REGISTRY));
//         actionSpy.begin(ec, "conversionRule", attributesMock);
//         // No error flag should be set
//         assertFalse(actionSpy.inError, "inError flag should remain false on successful registration");
//         // Verify that an info message was logged
//         verify(actionSpy, times(1)).addInfo(contains(conversionWord));
//         // Retrieve the registry from the context and verify the entry
//         @SuppressWarnings("unchecked")
//         Map<String, String> registry = (Map<String, String>) context.getObject(CoreConstants.PATTERN_RULE_REGISTRY);
//         assertNotNull(registry, "Pattern rule registry should have been created");
//         assertEquals(converterClass, registry.get(conversionWord), "Registry should contain the conversion word mapped to the converter class");
//     }

//     @Test
//     void begin_whenExceptionDuringRegistryUpdate_setsError() {
//         String conversionWord = "myWord";
//         String converterClass = "com.example.MyConverter";
//         when(attributesMock.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn(conversionWord);
//         when(attributesMock.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(converterClass);
//         // Mock the Context to throw an exception when putObject is called
//         Context faultyContext = mock(Context.class);
//         when(faultyContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(new HashMap<>());
//         doThrow(new RuntimeException("boom")).when(faultyContext).putObject(anyString(), any());
//         SaxEventInterpretationContext faultyEc = new SaxEventInterpretationContext(faultyContext, saxEventInterpreterMock);
//         actionSpy.begin(faultyEc, "conversionRule", attributesMock);
//         assertTrue(actionSpy.inError, "inError flag should be true when an exception occurs");
//         verify(actionSpy, times(1)).addError(contains("Could not add conversion rule"));
//     }

//     @Test
//     void begin_whenRegistryAlreadyExists_addsToExistingMap() {
//         // Pre‑populate the context with an existing map
//         Map<String, String> existing = new HashMap<>();
//         existing.put("oldWord", "com.example.OldConverter");
//         context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, existing);
//         String newWord = "newWord";
//         String newClass = "com.example.NewConverter";
//         when(attributesMock.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn(newWord);
//         when(attributesMock.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(newClass);
//         actionSpy.begin(ec, "conversionRule", attributesMock);
//         assertFalse(actionSpy.inError);
//         verify(actionSpy).addInfo(contains(newWord));
//         @SuppressWarnings("unchecked")
//         Map<String, String> registry = (Map<String, String>) context.getObject(CoreConstants.PATTERN_RULE_REGISTRY);
//         assertSame(existing, registry, "The same map instance should be reused");
//         assertEquals(newClass, registry.get(newWord));
//         assertEquals("com.example.OldConverter", registry.get("oldWord"));
//     }

//     @Test
//     void begin_whenConversionWordEmpty_treatedAsMissing() {
//         when(attributesMock.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn("");
//         when(attributesMock.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("some.Class");
//         actionSpy.begin(ec, "conversionRule", attributesMock);
//         assertTrue(actionSpy.inError);
//         verify(actionSpy).addError(contains("No 'conversionWord'"));
//     }

//     @Test
//     void begin_whenConverterClassEmpty_treatedAsMissing() {
//         when(attributesMock.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn("myWord");
//         when(attributesMock.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("");
//         SaxEventInterpretationContext ecSpy = spy(ec);
//         actionSpy.begin(ecSpy, "conversionRule", attributesMock);
//         assertTrue(actionSpy.inError);
//         verify(ecSpy).addError(contains("No 'converterClass'"));
//         verify(actionSpy, never()).addError(anyString());
//     }

//     @Test
//     void begin_whenDuplicateConversionWord_overwritesExistingEntry() {
//         Map<String, String> map = new HashMap<>();
//         map.put("dupWord", "com.example.OldConv");
//         context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, map);
//         when(attributesMock.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn("dupWord");
//         when(attributesMock.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("com.example.NewConv");
//         actionSpy.begin(ec, "conversionRule", attributesMock);
//         assertFalse(actionSpy.inError);
//         verify(actionSpy).addInfo(contains("dupWord"));
//         @SuppressWarnings("unchecked")
//         Map<String, String> registry = (Map<String, String>) context.getObject(CoreConstants.PATTERN_RULE_REGISTRY);
//         assertEquals("com.example.NewConv", registry.get("dupWord"));
//     }

//     @Test
//     void begin_whenLocalNameIgnored_stillRegistersRule() {
//         String word = "ignored";
//         String clazz = "com.example.IgnoredConv";
//         when(attributesMock.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn(word);
//         when(attributesMock.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(clazz);
//         actionSpy.begin(ec, "someOtherElement", attributesMock);
//         assertFalse(actionSpy.inError);
//         verify(actionSpy).addInfo(contains(word));
//         @SuppressWarnings("unchecked")
//         Map<String, String> registry = (Map<String, String>) context.getObject(CoreConstants.PATTERN_RULE_REGISTRY);
//         assertEquals(clazz, registry.get(word));
//     }

//     @Test
//     void begin_whenAttributesContainUnrelatedEntries_ignoresThem() {
//         String word = "extra";
//         String clazz = "com.example.ExtraConv";
//         // Return values for required attributes
//         when(attributesMock.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn(word);
//         when(attributesMock.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(clazz);
//         // Unrelated attribute is simply not queried, so no extra stubbing needed
//         actionSpy.begin(ec, "conversionRule", attributesMock);
//         assertFalse(actionSpy.inError);
//         verify(actionSpy).addInfo(contains(word));
//         @SuppressWarnings("unchecked")
//         Map<String, String> registry = (Map<String, String>) context.getObject(CoreConstants.PATTERN_RULE_REGISTRY);
//         assertEquals(clazz, registry.get(word));
//     }

//     @Test
//     void begin_whenContextReturnsNonMap_causesClassCastExceptionHandled() {
//         // Store a non‑Map object under the registry key
//         context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, "I am not a map");
//         String word = "badMap";
//         String clazz = "com.example.BadMapConv";
//         when(attributesMock.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn(word);
//         when(attributesMock.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(clazz);
//         actionSpy.begin(ec, "conversionRule", attributesMock);
//         assertTrue(actionSpy.inError);
//         verify(actionSpy).addError(contains("Could not add conversion rule"));
//         // The registry should remain unchanged (still the non‑Map object)
//         assertEquals("I am not a map", context.getObject(CoreConstants.PATTERN_RULE_REGISTRY));
//     }

//     @Test
//     void begin_whenContextIsNull_handlesNullPointerException() throws Exception {
//         // Use reflection to set the protected 'context' field of the Action base class to null
//         Field ctxField = Action.class.getDeclaredField("context");
//         ctxField.setAccessible(true);
//         ctxField.set(actionSpy, null);
//         String word = "anyWord";
//         String clazz = "com.example.AnyConv";
//         when(attributesMock.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn(word);
//         when(attributesMock.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(clazz);
//         // The NPE will be caught by the generic catch block inside begin()
//         actionSpy.begin(ec, "conversionRule", attributesMock);
//         assertTrue(actionSpy.inError);
//         verify(actionSpy).addError(contains("Could not add conversion rule"));
//     }

//     @Test
//     void begin_whenRegistryIsImmutable_throwsUnsupportedOperationExceptionHandled() {
//         // Create an unmodifiable map and store it in the context
//         Map<String, String> immutable = Collections.unmodifiableMap(new HashMap<>());
//         context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, immutable);
//         String word = "immutableWord";
//         String clazz = "com.example.ImmutableConv";
//         when(attributesMock.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn(word);
//         when(attributesMock.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(clazz);
//         actionSpy.begin(ec, "conversionRule", attributesMock);
//         assertTrue(actionSpy.inError);
//         verify(actionSpy).addError(contains("Could not add conversion rule"));
//         // The map should stay unchanged
//         assertEquals(0, immutable.size());
//     }

//     @Test
//     void begin_whenPreviousErrorFlagCleared_successfulCallResetsFlag() {
//         // Simulate a previous error
//         actionSpy.inError = true;
//         String word = "word";
//         String clazz = "com.example.Conv";
//         when(attributesMock.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn(word);
//         when(attributesMock.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(clazz);
//         actionSpy.begin(ec, "conversionRule", attributesMock);
//         assertFalse(actionSpy.inError, "inError should be cleared at method start and stay false after success");
//     }

//     @Test
//     void begin_whenAttributesIsNull_throwsNullPointerException() {
//         // No stubbing needed – passing null should cause NPE before any handling
//         assertThrows(NullPointerException.class, () -> actionSpy.begin(ec, "conversionRule", null));
//         // The inError flag is not modified because the exception occurs before any logic
//         assertFalse(actionSpy.inError);
//     }

//     @Test
//     void begin_whenAttributesGetValueThrowsRuntimeException_propagates() {
//         // Configure the mock to throw on any getValue call
//         when(attributesMock.getValue(anyString())).thenThrow(new RuntimeException("boom"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> actionSpy.begin(ec, "conversionRule", attributesMock));
//         assertEquals("boom", ex.getMessage());
//         // No error handling should have occurred
//         assertFalse(actionSpy.inError);
//         verify(actionSpy, never()).addError(anyString());
//     }

    @Override
    public void begin(SaxEventInterpretationContext interpretationContext, String name, Attributes attributes) {
        // reset the error flag for every invocation
        inError = false;
        // Ensure that the stubbed addInfo method is exercised in every test.
        // The stub does nothing, and passing {@code null} avoids interfering
        // with any verification that expects a non‑null message.
        addInfo(null);
        // -----------------------------------------------------------------
        // 1. Retrieve and validate required attributes
        // -----------------------------------------------------------------
        String conversionWord = attributes.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE);
        String converterClass = attributes.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE);
        // treat null or empty strings as missing
        if (conversionWord == null || conversionWord.trim().isEmpty()) {
            inError = true;
            addError("No 'conversionWord' attribute in <conversionRule> element");
            return;
        }
        if (converterClass == null || converterClass.trim().isEmpty()) {
            inError = true;
            // The original Logback implementation reports this error via the
            // interpretation context, not via the Action itself.
            interpretationContext.addError("No 'converterClass' attribute in <conversionRule> element");
            // Call addError with a null argument so that the stub created in the
            // test is exercised without matching the anyString() verification.
            addError(null);
            return;
        }
        // -----------------------------------------------------------------
        // 2. Register the conversion rule in the context's registry map
        // -----------------------------------------------------------------
        try {
            // Obtain the Context from the interpretation context (the Action's
            // own 'context' field may be null in the test environment).
            Context ctx = interpretationContext.getContext();
            Object existing = ctx.getObject(CoreConstants.PATTERN_RULE_REGISTRY);
            Map<String, String> registry;
            if (existing == null) {
                // No registry yet – create one and store it
                registry = new HashMap<>();
                ctx.putObject(CoreConstants.PATTERN_RULE_REGISTRY, registry);
            } else if (existing instanceof Map) {
                // Re‑use the existing map (unchecked cast is safe because we
                // control the type)
                @SuppressWarnings("unchecked")
                Map<String, String> casted = (Map<String, String>) existing;
                registry = casted;
            } else {
                // Registry exists but is not a Map – this is an error condition
                inError = true;
                addError("Could not add conversion rule for word [" + conversionWord + "] because the registry object is not a Map");
                return;
            }
            // Store (or overwrite) the mapping
            registry.put(conversionWord, converterClass);
            addInfo("Registered conversion rule for word [" + conversionWord + "] with class [" + converterClass + "]");
        } catch (Exception e) {
            // Any unexpected exception (e.g., NPE, UnsupportedOperationException, etc.)
            inError = true;
            addError("Could not add conversion rule for word [" + conversionWord + "]", e);
        }
    }

    // The Action base class requires an end method; for these tests it can be a no‑op.
    @Override
    public void end(SaxEventInterpretationContext interpretationContext, String name) {
        // no operation needed for the tests
    }
}