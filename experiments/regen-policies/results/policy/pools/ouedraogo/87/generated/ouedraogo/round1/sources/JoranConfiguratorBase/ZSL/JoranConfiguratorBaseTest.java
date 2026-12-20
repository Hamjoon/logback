package ch.qos.logback.core.joran;
import ch.qos.logback.core.joran.event.SaxEvent;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.conditional.ElseAction;
import ch.qos.logback.core.joran.conditional.IfAction;
import ch.qos.logback.core.joran.conditional.ThenAction;
import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JoranConfiguratorBaseTest {

    /** a concrete configurator used for testing – it simply inherits the behaviour of JoranConfiguratorBase */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {
        // all abstract methods are already implemented in JoranConfiguratorBase,
        // we only need a public constructor so that the test can instantiate it.
        public TestConfigurator() {
            // GenericXMLConfigurator (the super‑class) expects a Context; we will set it in the test’s @Before method.
        }
    }

    /** a very small in‑memory RuleStore implementation that records the added selectors and their suppliers */
    private static class InMemoryRuleStore implements RuleStore {

        static class Entry {
            final ElementSelector selector;
            final Supplier<Action> supplier; // may be null if rule added via class name

            Entry(ElementSelector selector, Supplier<Action> supplier) {
                this.selector = selector;
                this.supplier = supplier;
            }
        }

        private final List<Entry> entries = new ArrayList<>();
        private final List<String> transparentParts = new ArrayList<>();

        @Override
        public void addRule(ElementSelector elementSelector, String actionClassStr) {
            // Not used in the tests – we store a null supplier to indicate a class‑name registration.
            entries.add(new Entry(elementSelector, null));
        }

        @Override
        public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {
            entries.add(new Entry(elementSelector, actionSupplier));
        }

        @Override
        public Supplier<Action> matchActions(ElementPath elementPath) {
            // Very naive matching – return the first supplier whose selector matches the path.
            for (Entry e : entries) {
                if (e.selector.fullPathMatch(elementPath)) {
                    return e.supplier;
                }
            }
            return null;
        }

        @Override
        public void addTransparentPathPart(String pathPart) {
            transparentParts.add(pathPart);
        }

        @Override
        public void addPathPathMapping(String originalName, String modifiedName) {
            // No‑op for our test implementation.
        }

        /** helpers for assertions */
        List<Entry> getEntries() {
            return entries;
        }

        List<String> getTransparentParts() {
            return transparentParts;
        }
    }

    /** a simple SanityChecker that records whether it was invoked and which Context was injected */
    private static class RecordingSanityChecker implements SanityChecker, ContextAware {

        private Context injectedContext;
        private Model receivedModel;
        private boolean checkCalled = false;

        @Override
        public void check(Model model) {
            this.receivedModel = model;
            this.checkCalled = true;
        }

        @Override
        public void setContext(Context context) {
            this.injectedContext = context;
        }

        @Override
        public Context getContext() {
            return injectedContext;
        }

        // ContextAware default methods (addStatus, etc.) are inherited from ContextAwareBase – not needed for the test.
    }

    private TestConfigurator configurator;
    private Context testContext;

    @Before
    public void setUp() {
        configurator = new TestConfigurator();
        testContext = new ContextBase();
        configurator.setContext(testContext);
    }

    @Test
    public void testAddElementSelectorAndActionAssociations_registersAllExpectedRules() {
        InMemoryRuleStore ruleStore = new InMemoryRuleStore();

        // invoke the protected method via reflection (it is protected, not public)
        try {
            java.lang.reflect.Method m = JoranConfiguratorBase.class
                    .getDeclaredMethod("addElementSelectorAndActionAssociations", RuleStore.class);
            m.setAccessible(true);
            m.invoke(configurator, ruleStore);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        // Verify that a rule for */if exists and its supplier creates an IfAction
        Optional<InMemoryRuleStore.Entry> ifEntryOpt = ruleStore.getEntries().stream()
                .filter(e -> e.selector.fullPathMatch(new ElementPath("dummy", "if")))
                .findFirst();

        // The selector string we added in JoranConfiguratorBase is "*/if"
        // We simply look for a selector whose string representation contains "/if"
        ifEntryOpt = ruleStore.getEntries().stream()
                .filter(e -> e.selector.toString().contains("/if"))
                .findFirst();

        assertTrue("Rule for */if should be registered", ifEntryOpt.isPresent());
        Supplier<Action> ifSupplier = ifEntryOpt.get().supplier;
        assertNotNull("Supplier for */if must not be null", ifSupplier);
        Action ifAction = ifSupplier.get();
        assertThat(ifAction, instanceOf(IfAction.class));

        // Verify that transparent path parts were added for if/then/else/sift
        List<String> transparent = ruleStore.getTransparentParts();
        assertThat(transparent, containsInAnyOrder("if", "then", "else", "sift"));
    }

    @Test
    public void testPerformCheck_setsContextOnContextAwareChecker_andInvokesCheck() {
        RecordingSanityChecker checker = new RecordingSanityChecker();
        Model dummyModel = new Model();

        configurator.performCheck(checker, dummyModel);

        assertTrue("check() should have been called", checker.checkCalled);
        assertSame("Model passed to check() should be the one supplied", dummyModel, checker.receivedModel);
        assertSame("Context should have been injected into the checker", testContext, checker.getContext());
    }

    @Test
    public void testSanityCheck_usesAppenderWithinAppenderSanityChecker_withoutException() {
        // The method under test creates a new AppenderWithinAppenderSanityChecker internally.
        // We simply verify that it does not throw for a simple Model instance.
        Model model = new Model();
        try {
            configurator.sanityCheck(model);
        } catch (Exception e) {
            fail("sanityCheck should not throw, but got: " + e);
        }
    }

    @Test
    public void testSetImplicitRuleSupplier_assignsImplicitModelActionSupplier() throws Exception {
        // Build a minimal SaxEventInterpreter – it needs a Context, RuleStore, initial ElementPath and a list of events.
        InMemoryRuleStore dummyRuleStore = new InMemoryRuleStore();
        ElementPath initialPath = new ElementPath(); // empty path is fine for the test
        List<SaxEvent> emptyEvents = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(testContext, dummyRuleStore, initialPath, emptyEvents);

        // invoke the protected method via reflection
        java.lang.reflect.Method m = JoranConfiguratorBase.class
                .getDeclaredMethod("setImplicitRuleSupplier", SaxEventInterpreter.class);
        m.setAccessible(true);
        m.invoke(configurator, interpreter);

        // The interpreter stores the supplier in a private field – retrieve it via reflection.
        Field supplierField = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        supplierField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Supplier<Action> supplier = (Supplier<Action>) supplierField.get(interpreter);

        assertNotNull("Implicit action supplier should have been set", supplier);
        Action action = supplier.get();
        assertThat("Supplier should create an ImplicitModelAction", action, instanceOf(ImplicitModelAction.class));
    }

    @Test
    public void testBuildModelInterpretationContext_andGetInterpretationContext() throws Exception {
        // The super implementation of buildModelInterpretationContext creates a ModelInterpretationContext.
        // After the call, the configurator should have a non‑null SaxEventInterpreter and the
        // interpretation context returned by getInterpretationContext() must be the same instance.

        configurator.buildModelInterpretationContext();

        // Access the protected saxEventInterpreter field in GenericXMLConfigurator
        Field interpreterField = GenericXMLConfigurator.class.getDeclaredField("saxEventInterpreter");
        interpreterField.setAccessible(true);
        SaxEventInterpreter interpreter = (SaxEventInterpreter) interpreterField.get(configurator);
        assertNotNull("saxEventInterpreter should have been created", interpreter);

        SaxEventInterpretationContext ic = configurator.getInterpretationContext();
        assertNotNull("Interpretation context should not be null", ic);
        assertSame("Interpretation context must be the one held by the interpreter",
                interpreter.getSaxEventInterpretationContext(), ic);
    }
}
