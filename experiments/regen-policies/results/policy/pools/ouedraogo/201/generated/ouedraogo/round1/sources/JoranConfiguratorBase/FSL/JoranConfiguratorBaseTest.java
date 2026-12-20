package ch.qos.logback.core.joran;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;


import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.action.*;
import ch.qos.logback.core.joran.conditional.ElseAction;
import ch.qos.logback.core.joran.conditional.IfAction;
import ch.qos.logback.core.joran.conditional.ThenAction;
import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class JoranConfiguratorBaseTest {

    /**
     * Minimal concrete implementation of {@link JoranConfiguratorBase}
     * that exposes the {@code performCheck} method for verification.
     */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {
        // expose performCheck for the test
        SanityChecker capturedChecker;
        Model capturedModel;

        @Override
        protected void performCheck(SanityChecker sc, Model model) {
            this.capturedChecker = sc;
            this.capturedModel = model;
            // invoke the real implementation to keep behaviour unchanged
            super.performCheck(sc, model);
        }

        // The remaining abstract members are already implemented in the super‑class
    }

    /**
     * Simple {@link RuleStore} implementation that records the selectors,
     * suppliers and transparent path parts added by the configurator.
     */
    private static class RecordingRuleStore implements RuleStore {
        final List<ElementSelector> selectors = new ArrayList<>();
        final List<Supplier<Action>> suppliers = new ArrayList<>();
        final List<String> transparentParts = new ArrayList<>();

        @Override
        public void addRule(ElementSelector elementSelector, String actionClassStr) {
            throw new UnsupportedOperationException("Not used in this test");
        }

        @Override
        public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {
            selectors.add(elementSelector);
            suppliers.add(actionSupplier);
        }

        @Override
        public Supplier<Action> matchActions(ElementPath elementPath) {
            throw new UnsupportedOperationException("Not used in this test");
        }

        @Override
        public void addTransparentPathPart(String pathPart) {
            transparentParts.add(pathPart);
        }

        @Override
        public void addPathPathMapping(String originalName, String modifiedName) {
            throw new UnsupportedOperationException("Not used in this test");
        }
    }

    @Test
    public void testAddElementSelectorAndActionAssociations_registersAllRulesAndTransparentParts() {
        // Arrange
        RecordingRuleStore ruleStore = new RecordingRuleStore();
        TestConfigurator configurator = new TestConfigurator();

        // Act
        configurator.addElementSelectorAndActionAssociations(ruleStore);

        // Assert – total number of rules (should match the count in the source)
        assertEquals("Expected 21 rules to be registered", 21, ruleStore.selectors.size());

        // Verify a few specific selectors are present
        boolean containsVariable = ruleStore.selectors.stream()
                .anyMatch(es -> es.fullPathMatch(new ElementPath("foo/variable")));
        assertTrue("Selector for */variable must be registered", containsVariable);

        boolean containsImport = ruleStore.selectors.stream()
                .anyMatch(es -> es.fullPathMatch(new ElementPath("configuration/import")));
        assertTrue("Selector for configuration/import must be registered", containsImport);

        boolean containsIfThen = ruleStore.selectors.stream()
                .anyMatch(es -> es.fullPathMatch(new ElementPath("bar/if/then")));
        assertTrue("Selector for */if/then must be registered", containsIfThen);

        // Verify transparent path parts
        List<String> expectedTransparentParts = List.of("if", "then", "else", "sift");
        assertEquals("Transparent path parts must match expected order",
                expectedTransparentParts, ruleStore.transparentParts);
    }

    @Test
    public void testSanityCheck_performsCheckWithoutException() {
        // Arrange
        TestConfigurator configurator = new TestConfigurator();
        Model model = new Model(); // empty model – sufficient for the sanity checker

        // Act
        configurator.sanityCheck(model);

        // Assert – the configurator should have captured the checker used internally
        assertNotNull("SanityChecker should have been captured", configurator.capturedChecker);
        assertTrue("Captured SanityChecker must be an instance of AppenderWithinAppenderSanityChecker",
                configurator.capturedChecker instanceof AppenderWithinAppenderSanityChecker);
        assertSame("Model passed to performCheck must be the one we supplied", model, configurator.capturedModel);
    }

    @Test
    public void testSetImplicitRuleSupplier_assignsImplicitModelActionSupplier() {
        // Arrange
        // Create a minimal RuleStore (no behaviour needed for this test)
        RuleStore dummyRuleStore = new RuleStore() {
            @Override public void addRule(ElementSelector elementSelector, String actionClassStr) {}
            @Override public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {}
            @Override public Supplier<Action> matchActions(ElementPath elementPath) { return null; }
            @Override public void addTransparentPathPart(String pathPart) {}
            @Override public void addPathPathMapping(String originalName, String modifiedName) {}
        };

        // The SaxEventInterpreter constructor requires a Context; we can pass null because the test
        // only checks that the supplier is set – the interpreter does not use the context during that call.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, dummyRuleStore,
                new ElementPath(), new ArrayList<>());

        TestConfigurator configurator = new TestConfigurator();

        // Act
        configurator.setImplicitRuleSupplier(interpreter);

        // Assert – using reflection to verify the supplier field was set.
        // SaxEventInterpreter does not expose a getter, but we can invoke the private field via reflection.
        try {
            java.lang.reflect.Field field = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Supplier<Action> supplier = (Supplier<Action>) field.get(interpreter);
            assertNotNull("Implicit action supplier must have been set", supplier);
            Action action = supplier.get();
            assertTrue("Supplier must produce an ImplicitModelAction instance",
                    action instanceof ImplicitModelAction);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while checking implicit action supplier: " + e.getMessage());
        }
    }
}
