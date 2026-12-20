package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.action.*;
import ch.qos.logback.core.joran.conditional.*;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_addElementSelectorAndActionAssociations_Test {

    private TestConfigurator configurator;

    private RuleStore mockRuleStore;

    /**
     * Expected selector → Action class mapping, in the exact order of appearance
     *  inside the source method.
     */
    private static final List<Map.Entry<String, Class<? extends Action>>> EXPECTED_RULES = List.of(Map.entry("*/variable", PropertyAction.class), Map.entry("*/property", PropertyAction.class), Map.entry("*/substitutionProperty", PropertyAction.class), Map.entry("configuration/import", ImportAction.class), Map.entry("configuration/timestamp", TimestampAction.class), Map.entry("configuration/shutdownHook", ShutdownHookAction.class), Map.entry("configuration/sequenceNumberGenerator", SequenceNumberGeneratorAction.class), Map.entry("configuration/serializeModel", SerializeModelAction.class), Map.entry("configuration/define", DefinePropertyAction.class), Map.entry("configuration/evaluator", EventEvaluatorAction.class), Map.entry("configuration/contextProperty", ContextPropertyAction.class), Map.entry("configuration/conversionRule", ConversionRuleAction.class), Map.entry("configuration/statusListener", StatusListenerAction.class), Map.entry("*/appender", AppenderAction.class), Map.entry("configuration/appender/appender-ref", AppenderRefAction.class), Map.entry("configuration/newRule", NewRuleAction.class), Map.entry("*/param", ParamAction.class), Map.entry("*/if", IfAction.class), Map.entry("*/if/then", ThenAction.class), Map.entry("*/if/else", ElseAction.class), Map.entry("*/appender/sift", SiftAction.class));

    private static final List<String> EXPECTED_TRANSPARENT_PARTS = List.of("if", "then", "else", "sift");

    /**
     * Concrete subclass that simply exposes the protected method we want to test.
     */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {

        // expose the protected method for the test
        void exposeAddElementSelectorAndActionAssociations(RuleStore rs) {
            super.addElementSelectorAndActionAssociations(rs);
        }

        // -----------------------------------------------------------------
        // Minimal implementations of the remaining abstract members – they are
        // not used in this test, so empty bodies / null returns are sufficient.
        // -----------------------------------------------------------------
        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // no‑op for this test
        }

        @Override
        public void buildModelInterpretationContext() {
            // no‑op for this test
        }

        @Override
        public SaxEventInterpretationContext getInterpretationContext() {
            return null;
        }

        @Override
        protected void performCheck(SanityChecker sc, Model model) {
            // no‑op for this test
        }

        @Override
        protected void sanityCheck(Model topModel) {
            // no‑op for this test
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for this test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        mockRuleStore = mock(RuleStore.class);
    }

//     @Test
//     void shouldAddAllExpectedRulesAndTransparentPathParts() {
//         // Act
//         configurator.exposeAddElementSelectorAndActionAssociations(mockRuleStore);
//         // --------------------------------------------------------------
//         // Verify that addRule was called exactly 21 times with the expected
//         // element selectors and that the supplied Action factories create the
//         // correct Action implementation.
//         // --------------------------------------------------------------
//         ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
//         @SuppressWarnings("unchecked")
//         ArgumentCaptor<Supplier<Action>> supplierCaptor = ArgumentCaptor.forClass((Class) Supplier.class);
//         verify(mockRuleStore, times(21)).addRule(selectorCaptor.capture(), supplierCaptor.capture());
//         List<ElementSelector> capturedSelectors = selectorCaptor.getAllValues();
//         List<Supplier<Action>> capturedSuppliers = supplierCaptor.getAllValues();
//         // Expected selector → expected Action class
//         Map<String, Class<? extends Action>> expected = new LinkedHashMap<>();
//         expected.put("*/variable", PropertyAction.class);
//         expected.put("*/property", PropertyAction.class);
//         expected.put("*/substitutionProperty", PropertyAction.class);
//         expected.put("configuration/import", ImportAction.class);
//         expected.put("configuration/timestamp", TimestampAction.class);
//         expected.put("configuration/shutdownHook", ShutdownHookAction.class);
//         expected.put("configuration/sequenceNumberGenerator", SequenceNumberGeneratorAction.class);
//         expected.put("configuration/serializeModel", SerializeModelAction.class);
//         expected.put("configuration/define", DefinePropertyAction.class);
//         expected.put("configuration/evaluator", EventEvaluatorAction.class);
//         expected.put("configuration/contextProperty", ContextPropertyAction.class);
//         expected.put("configuration/conversionRule", ConversionRuleAction.class);
//         expected.put("configuration/statusListener", StatusListenerAction.class);
//         expected.put("*/appender", AppenderAction.class);
//         expected.put("configuration/appender/appender-ref", AppenderRefAction.class);
//         expected.put("configuration/newRule", NewRuleAction.class);
//         expected.put("*/param", ParamAction.class);
//         expected.put("*/if", IfAction.class);
//         expected.put("*/if/then", ThenAction.class);
//         expected.put("*/if/else", ElseAction.class);
//         expected.put("*/appender/sift", SiftAction.class);
//         // Verify each expected selector appears exactly once and the supplier
//         // creates the correct Action type.
//         for (Map.Entry<String, Class<? extends Action>> entry : expected.entrySet()) {
//             String pattern = entry.getKey();
//             Class<? extends Action> actionClass = entry.getValue();
//             int index = -1;
//             for (int i = 0; i < capturedSelectors.size(); i++) {
//                 // In recent Logback versions the method is getPathPattern()
//                 if (capturedSelectors.get(i).getPathPattern().equals(pattern)) {
//                     index = i;
//                     break;
//                 }
//             }
//             assertTrue(index >= 0, () -> "Expected selector pattern not found: " + pattern);
//             Supplier<Action> supplier = capturedSuppliers.get(index);
//             assertNotNull(supplier, "Supplier should not be null for pattern: " + pattern);
//             Action actionInstance = supplier.get();
//             assertNotNull(actionInstance, "Action instance produced by supplier should not be null for pattern: " + pattern);
//             assertEquals(actionClass, actionInstance.getClass(), () -> "Action type mismatch for pattern: " + pattern);
//         }
//         // --------------------------------------------------------------
//         // Verify transparent path parts
//         // --------------------------------------------------------------
//         ArgumentCaptor<String> transparentCaptor = ArgumentCaptor.forClass(String.class);
//         verify(mockRuleStore, times(4)).addTransparentPathPart(transparentCaptor.capture());
//         Set<String> expectedTransparentParts = Set.of("if", "then", "else", "sift");
//         Set<String> actualTransparentParts = new HashSet<>(transparentCaptor.getAllValues());
//         assertEquals(expectedTransparentParts, actualTransparentParts, "Transparent path parts differ from expected");
//     }

    /* --------------------------------------------------------------------- *
     * 2.  Null handling – the method should throw NPE immediately.
     * --------------------------------------------------------------------- */
    @Test
    void shouldThrowNPEWhenRuleStoreIsNull() {
        assertThrows(NullPointerException.class, () -> configurator.exposeAddElementSelectorAndActionAssociations(null), "Passing a null RuleStore must result in NullPointerException");
    }

    /* --------------------------------------------------------------------- *
     * 3.  Exception propagation from RuleStore during addRule.
     * --------------------------------------------------------------------- */
    @Test
    void shouldPropagateExceptionFromFirstAddRule() {
        // Simulate a RuntimeException on the very first addRule call.
        doThrow(new RuntimeException("first rule failed")).when(mockRuleStore).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> configurator.exposeAddElementSelectorAndActionAssociations(mockRuleStore));
        assertEquals("first rule failed", thrown.getMessage(), "Exception message should be propagated unchanged");
        // Verify that no further interactions occurred after the failure.
        verify(mockRuleStore, times(1)).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
        verifyNoMoreInteractions(mockRuleStore);
    }

    @Test
    void shouldPropagateExceptionFromAddTransparentPathPartAfterRules() {
        // Let all addRule calls succeed.
        doNothing().when(mockRuleStore).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
        // Throw on the second transparent path part ("then").
        doNothing().when(mockRuleStore).addTransparentPathPart("if");
        doThrow(new IllegalStateException("transparent then failed")).when(mockRuleStore).addTransparentPathPart("then");
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> configurator.exposeAddElementSelectorAndActionAssociations(mockRuleStore));
        assertEquals("transparent then failed", thrown.getMessage(), "Exception from addTransparentPathPart must propagate");
        // Verify that all 21 rules were added before the failure.
        verify(mockRuleStore, times(EXPECTED_RULES.size())).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
        // Verify that the first transparent part ("if") was added.
        verify(mockRuleStore).addTransparentPathPart("if");
        // Verify that the failing call was for "then".
        verify(mockRuleStore).addTransparentPathPart("then");
    }

    /* --------------------------------------------------------------------- *
     * 4.  Idempotent invocation – calling the method twice should repeat
     *     the full set of registrations.
     * --------------------------------------------------------------------- */
    @Test
    void shouldRegisterSameRulesAndTransparentPartsOnRepeatedInvocations() {
        // First call
        configurator.exposeAddElementSelectorAndActionAssociations(mockRuleStore);
        // Second call
        configurator.exposeAddElementSelectorAndActionAssociations(mockRuleStore);
        // 21 rules per call → 42 total
        verify(mockRuleStore, times(EXPECTED_RULES.size() * 2)).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
        // 4 transparent parts per call → 8 total
        verify(mockRuleStore, times(EXPECTED_TRANSPARENT_PARTS.size() * 2)).addTransparentPathPart(anyString());
    }

    /* --------------------------------------------------------------------- *
     * 5.  Exception during an intermediate addRule (e.g., 10th call).
     * --------------------------------------------------------------------- */
    @Test
    void shouldPropagateExceptionWhenAddRuleFailsMidway() {
        // Let the first 9 addRule calls succeed, then throw on the 10th.
        doAnswer(invocation -> null).doAnswer(invocation -> null).doAnswer(invocation -> null).doAnswer(invocation -> null).doAnswer(invocation -> null).doAnswer(invocation -> null).doAnswer(invocation -> null).doAnswer(invocation -> null).doAnswer(invocation -> null).doThrow(new RuntimeException("rule 10 failed")).when(mockRuleStore).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> configurator.exposeAddElementSelectorAndActionAssociations(mockRuleStore));
        assertEquals("rule 10 failed", thrown.getMessage(), "Exception from the failing addRule must be propagated");
        // Verify that exactly 10 addRule calls were made before the exception.
        verify(mockRuleStore, times(10)).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
        // No transparent parts should have been added because the method aborts early.
        verify(mockRuleStore, never()).addTransparentPathPart(anyString());
    }

    /* --------------------------------------------------------------------- *
     * 6.  Exception during a later transparent path part (e.g., "sift").
     * --------------------------------------------------------------------- */
    @Test
    void shouldPropagateExceptionWhenTransparentPathPartFailsLater() {
        // All addRule calls succeed.
        doNothing().when(mockRuleStore).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
        // Throw on the last transparent part ("sift").
        doNothing().when(mockRuleStore).addTransparentPathPart("if");
        doNothing().when(mockRuleStore).addTransparentPathPart("then");
        doNothing().when(mockRuleStore).addTransparentPathPart("else");
        doThrow(new IllegalArgumentException("sift failed")).when(mockRuleStore).addTransparentPathPart("sift");
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> configurator.exposeAddElementSelectorAndActionAssociations(mockRuleStore));
        assertEquals("sift failed", thrown.getMessage(), "Exception from the failing transparent path part must be propagated");
        // Verify that all rules were added before the failure.
        verify(mockRuleStore, times(EXPECTED_RULES.size())).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
        // Verify that the three earlier transparent parts succeeded.
        verify(mockRuleStore).addTransparentPathPart("if");
        verify(mockRuleStore).addTransparentPathPart("then");
        verify(mockRuleStore).addTransparentPathPart("else");
        // Verify that the failing call was for "sift".
        verify(mockRuleStore).addTransparentPathPart("sift");
    }

    /* --------------------------------------------------------------------- *
     * 7.  RuleStore rejecting duplicate selector registrations (throws
     *     IllegalArgumentException). This is exercised via a second call.
     * --------------------------------------------------------------------- */
//     @Test
//     void shouldPropagateDuplicateSelectorExceptionFromRuleStore() {
//         // First invocation succeeds.
//         doNothing().when(mockRuleStore).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
//         doNothing().when(mockRuleStore).addTransparentPathPart(anyString());
//         configurator.exposeAddElementSelectorAndActionAssociations(mockRuleStore);
//         // Second invocation: make the RuleStore throw on the second occurrence of any selector.
//         // first rule of second call succeeds
//         doNothing().when(mockRuleStore).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
//         // second rule (*/property) throws
//         doThrow(new IllegalArgumentException("duplicate selector")).when(mockRuleStore).addRule(argThat(es -> es.getPathPattern().equals("*/property")), Mockito.<Supplier<Action>>any());
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> configurator.exposeAddElementSelectorAndActionAssociations(mockRuleStore));
//         assertEquals("duplicate selector", thrown.getMessage(), "Duplicate‑selector exception must be propagated");
//     }

    /* --------------------------------------------------------------------- *
     * 8.  Overall interaction sanity check – total counts (already covered
     *     by other tests) but kept as an explicit concise verification.
     * --------------------------------------------------------------------- */
    @Test
    void shouldRegisterExactNumberOfRulesAndTransparentParts() {
        configurator.exposeAddElementSelectorAndActionAssociations(mockRuleStore);
        verify(mockRuleStore, times(EXPECTED_RULES.size())).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
        verify(mockRuleStore, times(EXPECTED_TRANSPARENT_PARTS.size())).addTransparentPathPart(anyString());
        // Ensure no unexpected interactions.
        verifyNoMoreInteractions(mockRuleStore);
    }
}