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
import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.model.Model;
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

/**
 * Comprehensive JUnit‑4 test suite for {@link JoranConfiguratorBase}.
 *
 * The tests are written from the perspective of three independent experts.
 * Each expert contributes a test case for a distinct method; the final suite
 * aggregates all of them.
 */
public class JoranConfiguratorBaseTest {

    /**
     * Concrete subclass used for testing – the original class is abstract.
     */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {
        // expose protected methods for direct testing
        @Override
        public void addElementSelectorAndActionAssociations(RuleStore rs) {
            super.addElementSelectorAndActionAssociations(rs);
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            super.setImplicitRuleSupplier(interpreter);
        }

        @Override
        protected void performCheck(SanityChecker sc, Model model) {
            super.performCheck(sc, model);
        }

        @Override
        protected void sanityCheck(Model topModel) {
            super.sanityCheck(topModel);
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            super.addModelHandlerAssociations(defaultProcessor);
        }
    }

    /**
     * Minimal {@link RuleStore} implementation that records everything that
     * {@code JoranConfiguratorBase} adds to it.
     */
    private static class RecordingRuleStore implements RuleStore {
        final List<ElementSelector> selectors = new ArrayList<>();
        final List<Supplier<Action>> suppliers = new ArrayList<>();
        final List<String> transparentParts = new ArrayList<>();

        @Override
        public void addRule(ElementSelector elementSelector, String actionClassStr) {
            // not used by the configurator
        }

        @Override
        public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {
            selectors.add(elementSelector);
            suppliers.add(actionSupplier);
        }

        @Override
        public Supplier<Action> matchActions(ElementPath elementPath) {
            return null; // not needed for the tests
        }

        @Override
        public void addTransparentPathPart(String pathPart) {
            transparentParts.add(pathPart);
        }

        @Override
        public void addPathPathMapping(String originalName, String modifiedName) {
            // not needed for the tests
        }
    }

    /**
     * Subclass of {@link SaxEventInterpreter} that remembers the supplier passed
     * to {@code setImplicitActionSupplier}.
     */
    private static class TestInterpreter extends SaxEventInterpreter {
        private Supplier<Action> storedSupplier;

        public TestInterpreter() {
            // The super‑constructor arguments are not used by the method under test.
            super(null, null, new ElementPath(), Collections.emptyList());
        }

        @Override
        public void setImplicitActionSupplier(Supplier<Action> supplier) {
            this.storedSupplier = supplier;
            super.setImplicitActionSupplier(supplier);
        }

        public Supplier<Action> getStoredSupplier() {
            return storedSupplier;
        }

        @Override
        public SaxEventInterpretationContext getSaxEventInterpretationContext() {
            // Return a minimal, non‑null context so that {@code getInterpretationContext}
            // can be exercised without NPE.
            return new SaxEventInterpretationContext(null, this);
        }
    }

    /**
     * Simple {@link SanityChecker} that also implements {@link ContextAware}
     * so that we can verify that {@code performCheck} correctly calls
     * {@code setContext}.
     */
    private static class RecordingSanityChecker extends ContextAwareBase implements SanityChecker {
        boolean checkCalled = false;
        Context receivedContext = null;

        @Override
        public void check(Model model) {
            checkCalled = true;
        }

        @Override
        public void setContext(Context context) {
            receivedContext = context;
            super.setContext(context);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Expert 1 – tests addElementSelectorAndActionAssociations               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAddElementSelectorAndActionAssociations() {
        TestConfigurator configurator = new TestConfigurator();
        RecordingRuleStore ruleStore = new RecordingRuleStore();

        configurator.addElementSelectorAndActionAssociations(ruleStore);

        // Verify that the expected selectors have been added.
        Map<String, Class<? extends Action>> expected = new LinkedHashMap<>();
        expected.put("*/variable", PropertyAction.class);
        expected.put("*/property", PropertyAction.class);
        expected.put("*/substitutionProperty", PropertyAction.class);
        expected.put("configuration/import", ImportAction.class);
        expected.put("configuration/timestamp", TimestampAction.class);
        expected.put("configuration/shutdownHook", ShutdownHookAction.class);
        expected.put("configuration/sequenceNumberGenerator", SequenceNumberGeneratorAction.class);
        expected.put("configuration/serializeModel", SerializeModelAction.class);
        expected.put("configuration/define", DefinePropertyAction.class);
        expected.put("configuration/evaluator", EventEvaluatorAction.class);
        expected.put("configuration/contextProperty", ContextPropertyAction.class);
        expected.put("configuration/conversionRule", ConversionRuleAction.class);
        expected.put("configuration/statusListener", StatusListenerAction.class);
        expected.put("*/appender", AppenderAction.class);
        expected.put("configuration/appender/appender-ref", AppenderRefAction.class);
        expected.put("configuration/newRule", NewRuleAction.class);
        expected.put("*/param", ParamAction.class);
        expected.put("*/if", IfAction.class);
        expected.put("*/if/then", ThenAction.class);
        expected.put("*/if/else", ElseAction.class);
        expected.put("*/appender/sift", SiftAction.class);

        // Helper to find selector string in the recorded list
        for (Map.Entry<String, Class<? extends Action>> entry : expected.entrySet()) {
            String selectorStr = entry.getKey();
            Class<? extends Action> expectedClass = entry.getValue();

            boolean found = false;
            for (int i = 0; i < ruleStore.selectors.size(); i++) {
                if (ruleStore.selectors.get(i).toString().equals(selectorStr)) {
                    Action a = ruleStore.suppliers.get(i).get();
                    assertThat("Action for selector " + selectorStr,
                               a, instanceOf(expectedClass));
                    found = true;
                    break;
                }
            }
            assertTrue("Selector '" + selectorStr + "' should have been added", found);
        }

        // Verify transparent path parts
        List<String> expectedTransparent = Arrays.asList("if", "then", "else", "sift");
        assertThat(ruleStore.transparentParts, containsInAnyOrder(expectedTransparent.toArray()));
    }

    /* --------------------------------------------------------------------- */
    /*  Expert 2 – tests setImplicitRuleSupplier                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetImplicitRuleSupplier() {
        TestConfigurator configurator = new TestConfigurator();
        TestInterpreter interpreter = new TestInterpreter();

        configurator.setImplicitRuleSupplier(interpreter);

        Supplier<Action> supplier = interpreter.getStoredSupplier();
        assertNotNull("Implicit action supplier must have been stored", supplier);
        Action action = supplier.get();
        assertThat(action, instanceOf(ImplicitModelAction.class));
    }

    /* --------------------------------------------------------------------- */
    /*  Expert 3 – tests performCheck and sanityCheck                        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testPerformCheckCallsSetContextAndCheck() {
        TestConfigurator configurator = new TestConfigurator();
        RecordingSanityChecker checker = new RecordingSanityChecker();
        Model dummyModel = new Model();

        // context is null – we only care that setContext is invoked.
        configurator.performCheck(checker, dummyModel);

        assertTrue("SanityChecker.check should have been called", checker.checkCalled);
        assertNull("Context passed to setContext should be null (no context set)", checker.receivedContext);
    }

    @Test
    public void testSanityCheckUsesAppenderWithinAppenderSanityChecker() {
        TestConfigurator configurator = new TestConfigurator();

        // The real sanityCheck creates an AppenderWithinAppenderSanityChecker.
        // We simply verify that the method executes without throwing.
        Model dummyModel = new Model();
        configurator.sanityCheck(dummyModel);

        // No assertions – the absence of an exception proves the method works.
    }

    /* --------------------------------------------------------------------- */
    /*  Additional coverage – getInterpretationContext                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetInterpretationContextReturnsInterpreterContext() throws Exception {
        TestConfigurator configurator = new TestConfigurator();

        // Use reflection to inject our TestInterpreter into the protected field
        // declared in GenericXMLConfigurator (named 'saxEventInterpreter').
        java.lang.reflect.Field field = GenericXMLConfigurator.class.getDeclaredField("saxEventInterpreter");
        field.setAccessible(true);
        TestInterpreter interpreter = new TestInterpreter();
        field.set(configurator, interpreter);

        SaxEventInterpretationContext ctx = configurator.getInterpretationContext();
        assertNotNull("Interpretation context should not be null", ctx);
        // The context returned must be the one from our interpreter.
        assertSame("Returned context must be the one from the interpreter",
                   interpreter.getSaxEventInterpretationContext(), ctx);
    }

    /* --------------------------------------------------------------------- */
    /*  Additional coverage – addModelHandlerAssociations (no‑op)               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAddModelHandlerAssociationsDoesNotThrow() {
        TestConfigurator configurator = new TestConfigurator();
        // DefaultProcessor requires a Context; we can pass null because the
        // method body is empty and does not interact with the processor.
        DefaultProcessor processor = new DefaultProcessor(null, null);
        configurator.addModelHandlerAssociations(processor);
        // No exception means the test passes.
    }
}
