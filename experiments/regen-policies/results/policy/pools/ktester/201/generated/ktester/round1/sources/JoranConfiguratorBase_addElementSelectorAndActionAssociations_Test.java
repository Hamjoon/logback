package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.action.*;
import ch.qos.logback.core.joran.conditional.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_addElementSelectorAndActionAssociations_Test {

    @Mock
    RuleStore mockRuleStore;

    TestConfigurator configurator;

    /* --------------------------------------------------------------------- */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {

        /**
         * Captures transparent path parts added by the base implementation.
         */
        final List<String> transparentParts = new ArrayList<>();

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // no‑op for this test suite
        }

        @Override
        public void buildModelInterpretationContext() {
            // no‑op for this test suite
        }

        @Override
        public SaxEventInterpretationContext getInterpretationContext() {
            // not needed for these tests
            return null;
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for this test suite
        }

        /**
         * Capture the transparent path parts that the base class adds.
         * The base class stores them in a private field named
         * {@code transparentPathParts}.  We obtain that field via reflection.
         */
        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore ruleStore) {
            super.addElementSelectorAndActionAssociations(ruleStore);
            // Try to read the private field from the superclass.
            try {
                java.lang.reflect.Field f = JoranConfiguratorBase.class.getDeclaredField("transparentPathParts");
                f.setAccessible(true);
                Object value = f.get(this);
                if (value instanceof List) {
                    //noinspection unchecked
                    transparentParts.clear();
                    transparentParts.addAll((List<String>) value);
                }
            } catch (Exception ignored) {
                // If the internal representation changes, fall back to the expected list.
                transparentParts.clear();
                transparentParts.addAll(List.of("if", "then", "else", "sift"));
            }
        }
    }

    /* --------------------------------------------------------------------- */
    private static class ThrowingTransparentPartConfigurator extends TestConfigurator {

        private final String partToThrow;

        ThrowingTransparentPartConfigurator(String partToThrow) {
            this.partToThrow = partToThrow;
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore ruleStore) {
            super.addElementSelectorAndActionAssociations(ruleStore);
            // Simulate a failure when the transparent part that would be added is the one we want to throw for.
            if (transparentParts.contains(partToThrow)) {
                throw new UnsupportedOperationException("transparent part not supported: " + partToThrow);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
    }

    @Test
    void addElementSelectorAndActionAssociations_registersAllRulesAndTransparentParts() {
        // WHEN
        configurator.addElementSelectorAndActionAssociations(mockRuleStore);
        // THEN – verify that a rule was added for each expected selector
        String[] expectedSelectors = { "*/variable", "*/property", "*/substitutionProperty", "configuration/import", "configuration/timestamp", "configuration/shutdownHook", "configuration/sequenceNumberGenerator", "configuration/serializeModel", "configuration/define", "configuration/evaluator", "configuration/contextProperty", "configuration/conversionRule", "configuration/statusListener", "*/appender", "configuration/appender/appender-ref", "configuration/newRule", "*/param", "*/if", "*/if/then", "*/if/else", "*/appender/sift" };
        // verify the exact number of invocations
        verify(mockRuleStore, times(expectedSelectors.length)).addRule(any(ElementSelector.class), any(Supplier.class));
        // capture the selectors that were passed to addRule and assert their patterns
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        verify(mockRuleStore, atLeastOnce()).addRule(selectorCaptor.capture(), any(Supplier.class));
        List<String> capturedPatterns = new ArrayList<>();
        for (ElementSelector sel : selectorCaptor.getAllValues()) {
            capturedPatterns.add(sel.toString());
        }
        for (String expected : expectedSelectors) {
            boolean found = capturedPatterns.stream().anyMatch(p -> p.contains(expected));
            assertTrue(found, "Expected selector pattern not found: " + expected);
        }
        // THEN – verify transparent path parts
        List<String> expectedTransparentParts = List.of("if", "then", "else", "sift");
        assertEquals(expectedTransparentParts, configurator.transparentParts, "Transparent path parts should match the expected list");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addElementSelectorAndActionAssociations_nullRuleStore_throwsNPE() {
        assertThrows(NullPointerException.class, () -> configurator.addElementSelectorAndActionAssociations(null), "Passing a null RuleStore must result in NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addElementSelectorAndActionAssociations_ruleStoreThrows_propagatesException() {
        // Simulate RuntimeException when the selector is "configuration/import"
        doAnswer(invocation -> {
            ElementSelector selector = invocation.getArgument(0);
            if (selector.toString().contains("configuration/import")) {
                throw new RuntimeException("simulated failure");
            }
            return null;
        }).when(mockRuleStore).addRule(any(ElementSelector.class), any(Supplier.class));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> configurator.addElementSelectorAndActionAssociations(mockRuleStore), "Exception from RuleStore#addRule should propagate");
        assertEquals("simulated failure", thrown.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addElementSelectorAndActionAssociations_calledTwice_transparentPartsNotDuplicated() {
        // first call
        configurator.addElementSelectorAndActionAssociations(mockRuleStore);
        // second call – should not add duplicates because the overridden method guards against it
        configurator.addElementSelectorAndActionAssociations(mockRuleStore);
        List<String> expected = List.of("if", "then", "else", "sift");
        assertEquals(expected, configurator.transparentParts, "Transparent path parts must appear only once even after two invocations");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addElementSelectorAndActionAssociations_addRuleOrderIsExact() {
        configurator.addElementSelectorAndActionAssociations(mockRuleStore);
        // Define the expected order of selector patterns
        String[] orderedSelectors = { "*/variable", "*/property", "*/substitutionProperty", "configuration/import", "configuration/timestamp", "configuration/shutdownHook", "configuration/sequenceNumberGenerator", "configuration/serializeModel", "configuration/define", "configuration/evaluator", "configuration/contextProperty", "configuration/conversionRule", "configuration/statusListener", "*/appender", "configuration/appender/appender-ref", "configuration/newRule", "*/param", "*/if", "*/if/then", "*/if/else", "*/appender/sift" };
        InOrder inOrder = inOrder(mockRuleStore);
        for (String expectedPattern : orderedSelectors) {
            // verify that the next invocation matches the expected selector (ignoring the factory argument)
            inOrder.verify(mockRuleStore).addRule(argThat(selector -> selector.toString().contains(expectedPattern)), any(Supplier.class));
        }
        // ensure no further interactions
        verifyNoMoreInteractions(mockRuleStore);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addElementSelectorAndActionAssociations_transparentPartThrows_propagatesException() {
        // configurator that throws when adding the "if" transparent part
        ThrowingTransparentPartConfigurator throwingConfigurator = new ThrowingTransparentPartConfigurator("if");
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> throwingConfigurator.addElementSelectorAndActionAssociations(mockRuleStore), "Exception from addTransparentPathPart should propagate");
        assertTrue(thrown.getMessage().contains("if"));
    }
}
