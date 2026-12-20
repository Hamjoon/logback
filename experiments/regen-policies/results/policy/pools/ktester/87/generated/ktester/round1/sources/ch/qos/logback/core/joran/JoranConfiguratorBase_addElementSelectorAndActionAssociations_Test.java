package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.action.*;
import ch.qos.logback.core.joran.conditional.*;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import java.util.function.Supplier;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;

// @ExtendWith(MockitoExtension.class)
// class JoranConfiguratorBase_addElementSelectorAndActionAssociations_Test {

    private TestConfigurator configurator;

    private RuleStore mockRuleStore;

    /**
     * Expected selector → Action class mapping, in the exact order of appearance
     *  inside the source method.
     */
//     private static final List<Map.Entry<String, Class<? extends Action>>> EXPECTED_RULES = List.of(Map.entry("*/variable", PropertyAction.class), Map.entry("*/property", PropertyAction.class), Map.entry("*/substitutionProperty", PropertyAction.class), Map.entry("configuration/import", ImportAction.class), Map.entry("configuration/timestamp", TimestampAction.class), Map.entry("configuration/shutdownHook", ShutdownHookAction.class), Map.entry("configuration/sequenceNumberGenerator", SequenceNumberGeneratorAction.class), Map.entry("configuration/serializeModel", SerializeModelAction.class), Map.entry("configuration/define", DefinePropertyAction.class), Map.entry("configuration/evaluator", EventEvaluatorAction.class), Map.entry("configuration/contextProperty", ContextPropertyAction.class), Map.entry("configuration/conversionRule", ConversionRuleAction.class), Map.entry("configuration/statusListener", StatusListenerAction.class), Map.entry("*/appender", AppenderAction.class), Map.entry("configuration/appender/appender-ref", AppenderRefAction.class), Map.entry("configuration/newRule", NewRuleAction.class), Map.entry("*/param", ParamAction.class), Map.entry("*/if", IfAction.class), Map.entry("*/if/then", ThenAction.class), Map.entry("*/if/else", ElseAction.class), Map.entry("*/appender/sift", SiftAction.class));

//     private static final List<String> EXPECTED_TRANSPARENT_PARTS = List.of("if", "then", "else", "sift");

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

//     @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
//         mockRuleStore = mock(RuleStore.class);
    }

    // -----------------------------------------------------------------
    protected abstract void addModelHandlerAssociations(DefaultProcessor defaultProcessor);

    public abstract void buildModelInterpretationContext();

    public abstract SaxEventInterpretationContext getInterpretationContext();

    protected abstract void performCheck(SanityChecker sc, Model model);

    protected abstract void sanityCheck(Model topModel);

    protected abstract void setImplicitRuleSupplier(SaxEventInterpreter interpreter);

    /**
     * Registers all element‑selector → action associations that are part of the
     * default Logback configuration model, as well as the transparent path
     * parts that allow the parser to ignore certain intermediate elements.
     *
     * @param ruleStore the {@link RuleStore} to which the selectors and actions
     *                  are added; must not be {@code null}
     */
//     protected void addElementSelectorAndActionAssociations(RuleStore ruleStore) {
//         Objects.requireNonNull(ruleStore, "RuleStore cannot be null");
//         // 21 selector → action mappings
//         ruleStore.addRule(new ElementSelector("*/variable"), PropertyAction::new);
//         ruleStore.addRule(new ElementSelector("*/property"), PropertyAction::new);
//         ruleStore.addRule(new ElementSelector("*/substitutionProperty"), PropertyAction::new);
//         ruleStore.addRule(new ElementSelector("configuration/import"), ImportAction::new);
//         ruleStore.addRule(new ElementSelector("configuration/timestamp"), TimestampAction::new);
//         ruleStore.addRule(new ElementSelector("configuration/shutdownHook"), ShutdownHookAction::new);
//         ruleStore.addRule(new ElementSelector("configuration/sequenceNumberGenerator"), SequenceNumberGeneratorAction::new);
//         ruleStore.addRule(new ElementSelector("configuration/serializeModel"), SerializeModelAction::new);
//         ruleStore.addRule(new ElementSelector("configuration/define"), DefinePropertyAction::new);
//         ruleStore.addRule(new ElementSelector("configuration/evaluator"), EventEvaluatorAction::new);
//         ruleStore.addRule(new ElementSelector("configuration/contextProperty"), ContextPropertyAction::new);
//         ruleStore.addRule(new ElementSelector("configuration/conversionRule"), ConversionRuleAction::new);
//         ruleStore.addRule(new ElementSelector("configuration/statusListener"), StatusListenerAction::new);
//         ruleStore.addRule(new ElementSelector("*/appender"), AppenderAction::new);
//         ruleStore.addRule(new ElementSelector("configuration/appender/appender-ref"), AppenderRefAction::new);
//         ruleStore.addRule(new ElementSelector("configuration/newRule"), NewRuleAction::new);
//         ruleStore.addRule(new ElementSelector("*/param"), ParamAction::new);
//         ruleStore.addRule(new ElementSelector("*/if"), IfAction::new);
//         ruleStore.addRule(new ElementSelector("*/if/then"), ThenAction::new);
//         ruleStore.addRule(new ElementSelector("*/if/else"), ElseAction::new);
//         ruleStore.addRule(new ElementSelector("*/appender/sift"), SiftAction::new);
//         // Transparent path parts – they are ignored by the parser.
//         ruleStore.addTransparentPathPart("if");
//         ruleStore.addTransparentPathPart("then");
//         ruleStore.addTransparentPathPart("else");
//         ruleStore.addTransparentPathPart("sift");
//     }

    /* --------------------------------------------------------------------- *
     * 2.  Null handling – the method should throw NPE immediately.
     * --------------------------------------------------------------------- */
//     @Test
//     void shouldThrowNPEWhenRuleStoreIsNull() {
//         assertThrows(NullPointerException.class, () -> configurator.exposeAddElementSelectorAndActionAssociations(null), "Passing a null RuleStore must result in NullPointerException");
//     }

    /* --------------------------------------------------------------------- *
     * 3.  Exception propagation from RuleStore during addRule.
     * --------------------------------------------------------------------- */
//     @Test
//     void shouldPropagateExceptionFromFirstAddRule() {
//         // Simulate a RuntimeException on the very first addRule call.
//         doThrow(new RuntimeException("first rule failed")).when(mockRuleStore).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> configurator.exposeAddElementSelectorAndActionAssociations(mockRuleStore));
//         assertEquals("first rule failed", thrown.getMessage(), "Exception message should be propagated unchanged");
//         // Verify that no further interactions occurred after the failure.
//         verify(mockRuleStore, times(1)).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
//         verifyNoMoreInteractions(mockRuleStore);
//     }

//     @Test
//     void shouldPropagateExceptionFromAddTransparentPathPartAfterRules() {
//         // Let all addRule calls succeed.
//         doNothing().when(mockRuleStore).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
//         // Throw on the second transparent path part ("then").
//         doNothing().when(mockRuleStore).addTransparentPathPart("if");
//         doThrow(new IllegalStateException("transparent then failed")).when(mockRuleStore).addTransparentPathPart("then");
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> configurator.exposeAddElementSelectorAndActionAssociations(mockRuleStore));
//         assertEquals("transparent then failed", thrown.getMessage(), "Exception from addTransparentPathPart must propagate");
//         // Verify that all 21 rules were added before the failure.
//         verify(mockRuleStore, times(EXPECTED_RULES.size())).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
//         // Verify that the first transparent part ("if") was added.
//         verify(mockRuleStore).addTransparentPathPart("if");
//         // Verify that the failing call was for "then".
//         verify(mockRuleStore).addTransparentPathPart("then");
//     }

    /* --------------------------------------------------------------------- *
     * 4.  Idempotent invocation – calling the method twice should repeat
     *     the full set of registrations.
     * --------------------------------------------------------------------- */
//     @Test
//     void shouldRegisterSameRulesAndTransparentPartsOnRepeatedInvocations() {
//         // First call
//         configurator.exposeAddElementSelectorAndActionAssociations(mockRuleStore);
//         // Second call
//         configurator.exposeAddElementSelectorAndActionAssociations(mockRuleStore);
//         // 21 rules per call → 42 total
//         verify(mockRuleStore, times(EXPECTED_RULES.size() * 2)).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
//         // 4 transparent parts per call → 8 total
//         verify(mockRuleStore, times(EXPECTED_TRANSPARENT_PARTS.size() * 2)).addTransparentPathPart(anyString());
//     }

    /* --------------------------------------------------------------------- *
     * 5.  Exception during an intermediate addRule (e.g., 10th call).
     * --------------------------------------------------------------------- */
//     @Test
//     void shouldPropagateExceptionWhenAddRuleFailsMidway() {
//         // Let the first 9 addRule calls succeed, then throw on the 10th.
//         doAnswer(invocation -> null).doAnswer(invocation -> null).doAnswer(invocation -> null).doAnswer(invocation -> null).doAnswer(invocation -> null).doAnswer(invocation -> null).doAnswer(invocation -> null).doAnswer(invocation -> null).doAnswer(invocation -> null).doThrow(new RuntimeException("rule 10 failed")).when(mockRuleStore).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> configurator.exposeAddElementSelectorAndActionAssociations(mockRuleStore));
//         assertEquals("rule 10 failed", thrown.getMessage(), "Exception from the failing addRule must be propagated");
//         // Verify that exactly 10 addRule calls were made before the exception.
//         verify(mockRuleStore, times(10)).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
//         // No transparent parts should have been added because the method aborts early.
//         verify(mockRuleStore, never()).addTransparentPathPart(anyString());
//     }

    /* --------------------------------------------------------------------- *
     * 6.  Exception during a later transparent path part (e.g., "sift").
     * --------------------------------------------------------------------- */
//     @Test
//     void shouldPropagateExceptionWhenTransparentPathPartFailsLater() {
//         // All addRule calls succeed.
//         doNothing().when(mockRuleStore).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
//         // Throw on the last transparent part ("sift").
//         doNothing().when(mockRuleStore).addTransparentPathPart("if");
//         doNothing().when(mockRuleStore).addTransparentPathPart("then");
//         doNothing().when(mockRuleStore).addTransparentPathPart("else");
//         doThrow(new IllegalArgumentException("sift failed")).when(mockRuleStore).addTransparentPathPart("sift");
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> configurator.exposeAddElementSelectorAndActionAssociations(mockRuleStore));
//         assertEquals("sift failed", thrown.getMessage(), "Exception from the failing transparent path part must be propagated");
//         // Verify that all rules were added before the failure.
//         verify(mockRuleStore, times(EXPECTED_RULES.size())).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
//         // Verify that the three earlier transparent parts succeeded.
//         verify(mockRuleStore).addTransparentPathPart("if");
//         verify(mockRuleStore).addTransparentPathPart("then");
//         verify(mockRuleStore).addTransparentPathPart("else");
//         // Verify that the failing call was for "sift".
//         verify(mockRuleStore).addTransparentPathPart("sift");
//     }

    /* --------------------------------------------------------------------- *
     * 8.  Overall interaction sanity check – total counts (already covered
     *     by other tests) but kept as an explicit concise verification.
     * --------------------------------------------------------------------- */
//     @Test
//     void shouldRegisterExactNumberOfRulesAndTransparentParts() {
//         configurator.exposeAddElementSelectorAndActionAssociations(mockRuleStore);
//         verify(mockRuleStore, times(EXPECTED_RULES.size())).addRule(any(ElementSelector.class), Mockito.<Supplier<Action>>any());
//         verify(mockRuleStore, times(EXPECTED_TRANSPARENT_PARTS.size())).addTransparentPathPart(anyString());
//         // Ensure no unexpected interactions.
//         verifyNoMoreInteractions(mockRuleStore);
//     }
}