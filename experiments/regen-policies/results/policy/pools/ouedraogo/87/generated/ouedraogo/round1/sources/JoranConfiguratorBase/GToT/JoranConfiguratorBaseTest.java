package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.conditional.ElseAction;
import ch.qos.logback.core.joran.conditional.IfAction;
import ch.qos.logback.core.joran.conditional.ThenAction;
import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import ch.qos.logback.core.sift.SiftModelHandler;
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
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.Model;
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
 * The test class creates a concrete subclass of the abstract
 * {@code JoranConfiguratorBase} so that protected methods can be exercised.
 * It also supplies lightweight stub implementations of {@link RuleStore},
 * {@link SanityChecker} and {@link SaxEventInterpreter} that record the
 * interactions performed by the configurator.
 *
 * All public (or protected‑exposed) methods are covered with a basic happy‑path
 * test plus edge‑case / exception tests where applicable.
 */
public class JoranConfiguratorBaseTest {

    /** --------------------------------------------------------------------
     *  Helper concrete configurator used in the tests.
     *  ----------------------------------------------------------------- */
    private static class TestJoranConfigurator extends JoranConfiguratorBase<Object> {

        /** expose the protected method for the test */
        public void exposeAddElementSelectorAndActionAssociations(RuleStore rs) {
            super.addElementSelectorAndActionAssociations(rs);
        }

        /** expose performCheck */
        public void exposePerformCheck(SanityChecker checker, Model model) {
            super.performCheck(checker, model);
        }

        /** expose setImplicitRuleSupplier */
        public void exposeSetImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            super.setImplicitRuleSupplier(interpreter);
        }

        /** expose addModelHandlerAssociations (currently a no‑op) */
        public void exposeAddModelHandlerAssociations(DefaultProcessor dp) {
            super.addModelHandlerAssociations(dp);
        }
    }

    /** --------------------------------------------------------------------
     *  Minimal stub for RuleStore that records added selectors, actions and
     *  transparent path parts.
     *  ----------------------------------------------------------------- */
    private static class StubRuleStore implements RuleStore {

        final Map<String, Supplier<Action>> selectorToAction = new LinkedHashMap<>();
        final List<String> transparentParts = new ArrayList<>();

        @Override
        public void addRule(ElementSelector elementSelector, String actionClassStr) {
            // Not used in JoranConfiguratorBase – ignore.
        }

        @Override
        public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {
            selectorToAction.put(elementSelector.toString(), actionSupplier);
        }

        @Override
        public Supplier<Action> matchActions(ElementPath elementPath) {
            return selectorToAction.get(elementPath.toString());
        }

        @Override
        public void addTransparentPathPart(String pathPart) {
            transparentParts.add(pathPart);
        }

        @Override
        public void addPathPathMapping(String originalName, String modifiedName) {
            // Not needed for the tests.
        }
    }

    /** --------------------------------------------------------------------
     *  Stub SanityChecker that records whether {@code check} was invoked and
     *  whether a {@link ContextAware} context was set.
     *  ----------------------------------------------------------------- */
    private static class StubSanityChecker extends ContextAwareBase implements SanityChecker {

        boolean checkInvoked = false;
        boolean contextSet = false;

        @Override
        public void check(Model model) {
            checkInvoked = true;
        }

        @Override
        public void setContext(Context context) {
            super.setContext(context);
            contextSet = true;
        }
    }

    /** --------------------------------------------------------------------
     *  Stub SaxEventInterpreter that allows us to retrieve the supplier set via
     *  {@code setImplicitActionSupplier}.
     *  ----------------------------------------------------------------- */
    private static class StubSaxEventInterpreter extends SaxEventInterpreter {

        private Supplier<Action> implicitSupplier;

        public StubSaxEventInterpreter(Context context, RuleStore rs, ElementPath initialElementPath,
                                       List<SaxEvent> saxEvents) {
            super(context, rs, initialElementPath, saxEvents);
        }

        @Override
        public void setImplicitActionSupplier(Supplier<Action> actionSupplier) {
            this.implicitSupplier = actionSupplier;
            super.setImplicitActionSupplier(actionSupplier);
        }

        public Supplier<Action> getImplicitSupplier() {
            return implicitSupplier;
        }
    }

    /** --------------------------------------------------------------------
     *  Helper to create a dummy Model instance (the concrete class is abstract,
     *  but we can use the concrete {@link Model} itself).
     *  ----------------------------------------------------------------- */
    private static Model dummyModel() {
        return new Model();
    }

    /** --------------------------------------------------------------------
     *  1. Test addElementSelectorAndActionAssociations – happy path.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddElementSelectorAndActionAssociations_HappyPath() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        StubRuleStore ruleStore = new StubRuleStore();

        configurator.exposeAddElementSelectorAndActionAssociations(ruleStore);

        // Verify that a representative subset of selectors has been added.
        assertTrue("Variable selector must be registered",
                ruleStore.selectorToAction.keySet().stream()
                        .anyMatch(s -> s.equals(new ElementSelector("*/variable").toString())));

        assertTrue("If/then/else selectors must be registered",
                ruleStore.selectorToAction.keySet().stream()
                        .anyMatch(s -> s.equals(new ElementSelector("*/if").toString())) &&
                ruleStore.selectorToAction.keySet().stream()
                        .anyMatch(s -> s.equals(new ElementSelector("*/if/then").toString())) &&
                ruleStore.selectorToAction.keySet().stream()
                        .anyMatch(s -> s.equals(new ElementSelector("*/if/else").toString())));

        // Verify transparent path parts
        assertThat("Transparent parts should contain if, then, else, sift",
                ruleStore.transparentParts,
                containsInAnyOrder("if", "then", "else", "sift"));
    }

    /** --------------------------------------------------------------------
     *  2. Edge case – null RuleStore should raise NPE.
     *  ----------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testAddElementSelectorAndActionAssociations_NullRuleStore() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        configurator.exposeAddElementSelectorAndActionAssociations(null);
    }

    /** --------------------------------------------------------------------
     *  3. Test sanityCheck – it delegates to performCheck with the concrete
     *     AppenderWithinAppenderSanityChecker.
     *  ----------------------------------------------------------------- */
    @Test
    public void testSanityCheck_UsesAppenderWithinAppenderSanityChecker() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();

        // Replace the default context with a dummy one to avoid side effects.
        Context dummyContext = new ContextBase();
        configurator.setContext(dummyContext);

        // Spy on the performCheck method by subclassing the configurator.
        TestJoranConfigurator spy = new TestJoranConfigurator() {
            boolean called = false;

            @Override
            protected void performCheck(SanityChecker sc, Model model) {
                called = true;
                // Verify that the supplied checker is indeed an AppenderWithinAppenderSanityChecker
                assertTrue(sc instanceof AppenderWithinAppenderSanityChecker);
                // Verify that the context has been set on the checker
                assertEquals(dummyContext, ((ContextAware) sc).getContext());
                // Let the original implementation run (which just calls sc.check)
                super.performCheck(sc, model);
            }
        };
        spy.setContext(dummyContext);
        Model model = dummyModel();

        // invoke the protected sanityCheck via reflection (or expose)
        spy.sanityCheck(model);

        assertTrue("performCheck should have been called from sanityCheck", ((TestJoranConfigurator) spy).called);
    }

    /** --------------------------------------------------------------------
     *  4. Test performCheck with a custom StubSanityChecker – happy path.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPerformCheck_HappyPath() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        Context dummyContext = new ContextBase();
        configurator.setContext(dummyContext);

        StubSanityChecker stubChecker = new StubSanityChecker();
        Model model = dummyModel();

        configurator.exposePerformCheck(stubChecker, model);

        assertTrue("check() must have been invoked on the supplied SanityChecker", stubChecker.checkInvoked);
        assertTrue("context must have been set on the SanityChecker", stubChecker.contextSet);
        assertEquals("context set on checker must be the configurator's context",
                dummyContext, stubChecker.getContext());
    }

    /** --------------------------------------------------------------------
     *  5. Edge case – performCheck with null SanityChecker should raise NPE.
     *  ----------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testPerformCheck_NullSanityChecker() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        configurator.exposePerformCheck(null, dummyModel());
    }

    /** --------------------------------------------------------------------
     *  6. Edge case – performCheck with null Model should raise NPE.
     *  ----------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testPerformCheck_NullModel() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        StubSanityChecker stub = new StubSanityChecker();
        configurator.exposePerformCheck(stub, null);
    }

    /** --------------------------------------------------------------------
     *  7. Test setImplicitRuleSupplier – verify that the interpreter receives the
     *     ImplicitModelAction supplier.
     *  ----------------------------------------------------------------- */
    @Test
    public void testSetImplicitRuleSupplier_HappyPath() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        Context dummyContext = new ContextBase();
        configurator.setContext(dummyContext);

        // Minimal objects required to build a StubSaxEventInterpreter
        RuleStore dummyRS = new StubRuleStore();
        ElementPath initialPath = new ElementPath();
        List<SaxEvent> emptyEvents = Collections.emptyList();

        StubSaxEventInterpreter interpreter = new StubSaxEventInterpreter(dummyContext, dummyRS,
                initialPath, emptyEvents);

        configurator.exposeSetImplicitRuleSupplier(interpreter);

        assertNotNull("Implicit supplier must be set on the interpreter",
                interpreter.getImplicitSupplier());

        // The supplier should create an ImplicitModelAction instance.
        Action action = interpreter.getImplicitSupplier().get();
        assertTrue("Supplier must produce an ImplicitModelAction",
                action instanceof ImplicitModelAction);
    }

    /** --------------------------------------------------------------------
     *  8. Edge case – setImplicitRuleSupplier with null interpreter should NPE.
     *  ----------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testSetImplicitRuleSupplier_NullInterpreter() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        configurator.exposeSetImplicitRuleSupplier(null);
    }

    /** --------------------------------------------------------------------
     *  9. Test buildModelInterpretationContext – ensure no exception and that the
     *     underlying super implementation is invoked. Because the super class
     *     does not expose its internal state, we only verify that the method
     *     executes without throwing.
     *  ----------------------------------------------------------------- */
    @Test
    public void testBuildModelInterpretationContext_Executes() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        Context dummyContext = new ContextBase();
        configurator.setContext(dummyContext);

        // The method is public; just call it and ensure no exception.
        configurator.buildModelInterpretationContext();
    }

    /** --------------------------------------------------------------------
     * 10. Test getInterpretationContext – happy path.
     * ----------------------------------------------------------------- */
    @Test
    public void testGetInterpretationContext_HappyPath() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        Context dummyContext = new ContextBase();
        configurator.setContext(dummyContext);

        // Build a real interpreter (the constructor needs a RuleStore etc.)
        RuleStore dummyRS = new StubRuleStore();
        ElementPath initialPath = new ElementPath();
        List<SaxEvent> emptyEvents = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(dummyContext, dummyRS,
                initialPath, emptyEvents);

        // Use reflection to inject the interpreter into the protected field of
        // GenericXMLConfigurator (named 'saxEventInterpreter').
        try {
            java.lang.reflect.Field f = GenericXMLConfigurator.class.getDeclaredField("saxEventInterpreter");
            f.setAccessible(true);
            f.set(configurator, interpreter);
        } catch (Exception e) {
            fail("Failed to inject SaxEventInterpreter: " + e);
        }

        SaxEventInterpretationContext ic = configurator.getInterpretationContext();
        assertNotNull("Interpretation context must be returned", ic);
        // Verify that the context inside the interpretation context matches the one we set.
        assertEquals(dummyContext, ic.getContext());
    }

    /** --------------------------------------------------------------------
     * 11. Edge case – getInterpretationContext when interpreter is null should NPE.
     * ----------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testGetInterpretationContext_NullInterpreter() throws Exception {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        // Ensure the protected field is null
        java.lang.reflect.Field f = GenericXMLConfigurator.class.getDeclaredField("saxEventInterpreter");
        f.setAccessible(true);
        f.set(configurator, null);

        configurator.getInterpretationContext(); // should NPE
    }

    /** --------------------------------------------------------------------
     * 12. Test addModelHandlerAssociations – currently a no‑op. Verify that it
     *     does not throw and that passing null is tolerated (no NPE).
     * ----------------------------------------------------------------- */
    @Test
    public void testAddModelHandlerAssociations_NoOp() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        // Passing a real DefaultProcessor (requires a Context and ModelInterpretationContext)
        Context dummyContext = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(dummyContext);
        DefaultProcessor dp = new DefaultProcessor(dummyContext, mic);

        // Should not throw
        configurator.exposeAddModelHandlerAssociations(dp);

        // Also test with null – the method does not dereference the argument.
        configurator.exposeAddModelHandlerAssociations(null);
    }
}

/**
 * Minimal Context implementation required for tests that need a {@link Context}
 * instance. It simply extends {@link ContextAwareBase} and implements the
 * {@link Context} contract with no‑op methods.
 */
class ContextBase extends ContextAwareBase implements Context {

    @Override public String getName() { return "testContext"; }
    @Override public void setName(String name) {}
    @Override public void start() {}
    @Override public void stop() {}
    @Override public boolean isStarted() { return true; }
    @Override public void reset() {}
    @Override public StatusManager getStatusManager() { return new SimpleStatusManager(); }
    @Override public void putObject(String key, Object value) {}
    @Override public Object getObject(String key) { return null; }
    @Override public Object getObject(String key, Object defaultValue) { return defaultValue; }
    @Override public void addInstanceListener(Object listener) {}
    @Override public void removeInstanceListener(Object listener) {}
    @Override public List<Object> getInstanceListenerList() { return Collections.emptyList(); }
}

/**
 * Very small {@link StatusManager} implementation sufficient for the tests.
 */
class SimpleStatusManager implements StatusManager {
    private final List<Status> statuses = new ArrayList<>();

    @Override public void add(Status status) { statuses.add(status); }
    @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
    @Override public void addInfo(String msg) { add(new Status(Status.INFO, msg, null, this)); }
    @Override public void addInfo(String msg, Throwable ex) { add(new Status(Status.INFO, msg, ex, this)); }
    @Override public void addWarn(String msg) { add(new Status(Status.WARN, msg, null, this)); }
    @Override public void addWarn(String msg, Throwable ex) { add(new Status(Status.WARN, msg, ex, this)); }
    @Override public void addError(String msg) { add(new Status(Status.ERROR, msg, null, this)); }
    @Override public void addError(String msg, Throwable ex) { add(new Status(Status.ERROR, msg, ex, this)); }
    @Override public void add(Status status, int i) { add(status); }
    @Override public void add(Status status, int i, int i1) { add(status); }
}
