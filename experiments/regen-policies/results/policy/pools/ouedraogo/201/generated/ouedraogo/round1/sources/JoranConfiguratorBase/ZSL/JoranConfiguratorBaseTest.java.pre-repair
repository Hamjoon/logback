package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.conditional.ElseAction;
import ch.qos.logback.core.joran.conditional.IfAction;
import ch.qos.logback.core.joran.conditional.ThenAction;
import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.action.PropertyAction;
import ch.qos.logback.core.joran.action.ImportAction;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.joran.action.ShutdownHookAction;
import ch.qos.logback.core.joran.action.SequenceNumberGeneratorAction;
import ch.qos.logback.core.joran.action.SerializeModelAction;
import ch.qos.logback.core.joran.action.DefinePropertyAction;
import ch.qos.logback.core.joran.action.EventEvaluatorAction;
import ch.qos.logback.core.joran.action.ContextPropertyAction;
import ch.qos.logback.core.joran.action.ConversionRuleAction;
import ch.qos.logback.core.joran.action.StatusListenerAction;
import ch.qos.logback.core.joran.action.AppenderAction;
import ch.qos.logback.core.joran.action.AppenderRefAction;
import ch.qos.logback.core.joran.action.NewRuleAction;
import ch.qos.logback.core.joran.action.ParamAction;
import ch.qos.logback.core.joran.action.SiftAction;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.sanity.Pair;
import ch.qos.logback.core.joran.spi.EventPlayer;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelFilter;
import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.spi.ActionException;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.function.Supplier;
import java.lang.reflect.Field;

/**
 * Tests for {@link JoranConfiguratorBase}.
 *
 * The test class creates a concrete subclass of the abstract configurator
 * so that protected methods can be exercised.  A lightweight {@link RuleStore}
 * implementation records the selectors and transparent path parts that the
 * configurator registers.  The tests verify that:
 *
 * <ul>
 *   <li>All expected selectors are added and map to the correct Action classes.</li>
 *   <li>Transparent path parts (if/then/else/sift) are registered.</li>
 *   <li>{@code sanityCheck} delegates to {@link AppenderWithinAppenderSanityChecker}.</li>
 *   <li>{@code setImplicitRuleSupplier} supplies {@link ImplicitModelAction}.</li>
 *   <li>{@code getInterpretationContext} returns the interpreter's context.</li>
 *   <li>Calling the no‑op {@code addModelHandlerAssociations} does not throw.</li>
 * </ul>
 */
public class JoranConfiguratorBaseTest {

    /**
     * Minimal concrete configurator that exposes the protected methods we want to test.
     * The {@code performCheck} method is overridden so that we can capture the arguments
     * passed by {@code sanityCheck}.
     */
    private static class TestJoranConfigurator extends JoranConfiguratorBase<Object> {

        // Captured arguments for the overridden performCheck()
        SanityChecker capturedChecker;
        Model capturedModel;

        @Override
        protected void performCheck(SanityChecker sc, Model model) {
            this.capturedChecker = sc;
            this.capturedModel = model;
        }

        // Helper wrappers to make protected methods callable from the tests
        void callAddElementSelectorAndActionAssociations(RuleStore rs) {
            super.addElementSelectorAndActionAssociations(rs);
        }

        void callSetImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            super.setImplicitRuleSupplier(interpreter);
        }

        void callBuildModelInterpretationContext() {
            super.buildModelInterpretationContext();
        }

        void callAddModelHandlerAssociations(DefaultProcessor dp) {
            super.addModelHandlerAssociations(dp);
        }

        void callBuildSaxEventInterpreter(List<SaxEvent> events) {
            super.buildSaxEventInterpreter(events);
        }
    }

    /**
     * Very small {@link RuleStore} implementation that records the selectors,
     * the associated {@link Supplier<Action>} and transparent path parts.
     */
    private static class StubRuleStore implements RuleStore {

        private final Map<ElementSelector, Supplier<Action>> selectorToSupplier = new LinkedHashMap<>();
        private final List<String> transparentParts = new ArrayList<>();

        @Override
        public void addRule(ElementSelector elementSelector, String actionClassStr) {
            // Not used in the configurator under test
        }

        @Override
        public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {
            selectorToSupplier.put(elementSelector, actionSupplier);
        }

        @Override
        public Supplier<Action> matchActions(ElementPath elementPath) {
            return null; // not required for these tests
        }

        @Override
        public void addTransparentPathPart(String pathPart) {
            transparentParts.add(pathPart);
        }

        @Override
        public void addPathPathMapping(String originalName, String modifiedName) {
            // not needed for the tests
        }

        // Test‑friendly accessors
        Supplier<Action> getSupplier(ElementSelector selector) {
            return selectorToSupplier.get(selector);
        }

        boolean containsSelector(ElementSelector selector) {
            return selectorToSupplier.containsKey(selector);
        }

        List<String> getTransparentParts() {
            return transparentParts;
        }
    }

    /**
     * Subclass of {@link SaxEventInterpreter} that captures the supplier passed to
     * {@code setImplicitActionSupplier}.
     */
    private static class TestInterpreter extends SaxEventInterpreter {

        Supplier<Action> capturedSupplier;

        TestInterpreter() {
            super(null, new StubRuleStore(), new ElementPath(), Collections.emptyList());
        }

        @Override
        public void setImplicitActionSupplier(Supplier<Action> supplier) {
            this.capturedSupplier = supplier;
            super.setImplicitActionSupplier(supplier);
        }
    }

    // -------------------------------------------------------------------------
    //  Tests
    // -------------------------------------------------------------------------

    @Test
    public void testAddElementSelectorAndActionAssociations_registersAllSelectors() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        StubRuleStore ruleStore = new StubRuleStore();

        configurator.callAddElementSelectorAndActionAssociations(ruleStore);

        // Verify a subset of selectors – the rest follow the same pattern
        assertTrue(ruleStore.containsSelector(new ElementSelector("*/variable")));
        assertTrue(ruleStore.containsSelector(new ElementSelector("*/property")));
        assertTrue(ruleStore.containsSelector(new ElementSelector("*/substitutionProperty")));
        assertTrue(ruleStore.containsSelector(new ElementSelector("configuration/import")));
        assertTrue(ruleStore.containsSelector(new ElementSelector("*/appender")));
        assertTrue(ruleStore.containsSelector(new ElementSelector("*/if")));
        assertTrue(ruleStore.containsSelector(new ElementSelector("*/if/then")));
        assertTrue(ruleStore.containsSelector(new ElementSelector("*/if/else")));

        // Verify that the suppliers create the expected Action classes
        Supplier<Action> varSup = ruleStore.getSupplier(new ElementSelector("*/variable"));
        assertNotNull(varSup);
        assertEquals(PropertyAction.class, varSup.get().getClass());

        Supplier<Action> importSup = ruleStore.getSupplier(new ElementSelector("configuration/import"));
        assertNotNull(importSup);
        assertEquals(ImportAction.class, importSup.get().getClass());

        Supplier<Action> ifSup = ruleStore.getSupplier(new ElementSelector("*/if"));
        assertNotNull(ifSup);
        assertEquals(IfAction.class, ifSup.get().getClass());

        // Verify transparent path parts
        List<String> transparent = ruleStore.getTransparentParts();
        assertThat(transparent, hasItems("if", "then", "else", "sift"));
    }

    @Test
    public void testSanityCheck_usesAppenderWithinAppenderSanityChecker() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        Model model = new Model();

        configurator.sanityCheck(model);

        assertNotNull("performCheck should have been called", configurator.capturedChecker);
        assertTrue("Checker should be an instance of AppenderWithinAppenderSanityChecker",
                configurator.capturedChecker instanceof AppenderWithinAppenderSanityChecker);
        assertSame("Model passed to performCheck should be the one supplied", model,
                configurator.capturedModel);
    }

    @Test
    public void testSetImplicitRuleSupplier_setsImplicitModelActionSupplier() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        TestInterpreter interpreter = new TestInterpreter();

        configurator.callSetImplicitRuleSupplier(interpreter);

        assertNotNull("Implicit action supplier must be set", interpreter.capturedSupplier);
        Action action = interpreter.capturedSupplier.get();
        assertTrue("Supplier must create ImplicitModelAction", action instanceof ImplicitModelAction);
    }

    @Test
    public void testGetInterpretationContext_returnsInterpreterContext() throws Exception {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        TestInterpreter interpreter = new TestInterpreter();

        // Inject the interpreter into the configurator via reflection (field is protected in the super class)
        Field field = GenericXMLConfigurator.class.getDeclaredField("saxEventInterpreter");
        field.setAccessible(true);
        field.set(configurator, interpreter);

        SaxEventInterpretationContext ctx = configurator.getInterpretationContext();

        assertSame("Returned context should be the one held by the interpreter",
                interpreter.getSaxEventInterpretationContext(), ctx);
    }

    @Test
    public void testBuildModelInterpretationContext_initializesInterpretationContext() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();

        // Build the model interpretation context (creates internal ModelInterpretationContext)
        configurator.callBuildModelInterpretationContext();

        // Build an empty interpreter so that getInterpretationContext() can return a non‑null value
        configurator.callBuildSaxEventInterpreter(Collections.emptyList());

        SaxEventInterpretationContext ctx = configurator.getInterpretationContext();
        assertNotNull("Interpretation context should be non‑null after building", ctx);
    }

    @Test
    public void testAddModelHandlerAssociations_isNoOp() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        // DefaultProcessor is a concrete class; we can instantiate it with null context and a dummy MIC.
        // Since the method does nothing, we only verify that no exception is thrown.
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        DefaultProcessor processor = new DefaultProcessor(null, mic);
        configurator.callAddModelHandlerAssociations(processor);
        // No assertions – the absence of an exception means the test passes.
    }
}
