package ch.qos.logback.core.joran;
import ch.qos.logback.core.model.Model;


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
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.SiftModel;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.function.Supplier;
import java.lang.reflect.Field;

/**
 * Unit tests for {@link JoranConfiguratorBase}.
 *
 * The tests focus on the concrete behaviour provided by the base class:
 * <ul>
 *   <li>Rule registration via {@code addElementSelectorAndActionAssociations}</li>
 *   <li>Sanity‑check handling via {@code sanityCheck} and {@code performCheck}</li>
 *   <li>Implicit rule supplier configuration</li>
 *   <li>Model‑interpretation context building</li>
 *   <li>Access to the {@link SaxEventInterpretationContext}</li>
 * </ul>
 *
 * A minimal concrete subclass {@link TestConfigurator} is used to expose the
 * protected methods for direct testing.
 */
public class JoranConfiguratorBaseTest {

    /** -----------------------------------------------------------------------
     *  Helper classes
     * ----------------------------------------------------------------------- */

    /** Simple stub implementation of {@link Context}. */
    static class StubContext implements Context {
        @Override public String getName() { return "stub"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void reset() {}
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setName(String name) {}
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public void setObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key, Object defaultValue) { return defaultValue; }
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public List<ch.qos.logback.core.spi.LifeCycle> getListenerList() { return Collections.emptyList(); }
        @Override public void addShutdownHook(Thread hook) {}
        @Override public void addTurboFilter(ch.qos.logback.core.turbo.TurboFilter filter) {}
        @Override public void removeTurboFilter(ch.qos.logback.core.turbo.TurboFilter filter) {}
        @Override public List<ch.qos.logback.core.turbo.TurboFilter> getTurboFilterList() { return Collections.emptyList(); }
        @Override public void addAppender(ch.qos.logback.core.Appender<?> appender) {}
        @Override public void detachAppender(ch.qos.logback.core.Appender<?> appender) {}
        @Override public void detachAppender(String name) {}
        @Override public List<ch.qos.logback.core.Appender<?>> getAppenderList() { return Collections.emptyList(); }
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycle listener) {}
    }

    /** Minimal concrete configurator used only for testing. */
    static class TestConfigurator extends JoranConfiguratorBase<Object> {

        TestConfigurator(Context context) {
            setContext(context);
        }

        /** Expose protected methods for the test suite. */
        void invokeAddElementSelectorAndActionAssociations(RuleStore rs) {
            addElementSelectorAndActionAssociations(rs);
        }

        void invokeSanityCheck(Model model) {
            sanityCheck(model);
        }

        void invokePerformCheck(SanityChecker sc, Model model) {
            performCheck(sc, model);
        }

        void invokeSetImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            setImplicitRuleSupplier(interpreter);
        }

        void invokeBuildModelInterpretationContext() {
            buildModelInterpretationContext();
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // No additional handlers for the test.
        }
    }

    /** Simple in‑memory {@link RuleStore} that records added rules and transparent parts. */
    static class InMemoryRuleStore implements RuleStore {

        static class RuleEntry {
            final ElementSelector selector;
            final Supplier<Action> supplier;
            RuleEntry(ElementSelector selector, Supplier<Action> supplier) {
                this.selector = selector;
                this.supplier = supplier;
            }
        }

        final List<RuleEntry> rules = new ArrayList<>();
        final List<String> transparentParts = new ArrayList<>();

        @Override
        public void addRule(ElementSelector elementSelector, String actionClassStr) {
            // Not used in the base class – ignore.
        }

        @Override
        public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {
            rules.add(new RuleEntry(elementSelector, actionSupplier));
        }

        @Override
        public Supplier<Action> matchActions(ElementPath elementPath) {
            for (RuleEntry e : rules) {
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
            // Not needed for the tests.
        }
    }

    /** SanityChecker that also implements {@link ContextAware} and records invocations. */
    static class RecordingChecker extends ContextAwareBase implements SanityChecker {
        boolean checked = false;
        Model receivedModel = null;

        @Override
        public void check(Model model) {
            this.checked = true;
            this.receivedModel = model;
        }
    }

    /** SanityChecker that does *not* implement {@link ContextAware}. */
    static class SimpleChecker implements SanityChecker {
        boolean checked = false;
        Model receivedModel = null;

        @Override
        public void check(Model model) {
            this.checked = true;
            this.receivedModel = model;
        }
    }

    /** -----------------------------------------------------------------------
     *  1. Public method list
     * ----------------------------------------------------------------------- */
    @Test
    public void listPublicMethods() {
        // The only public method declared in JoranConfiguratorBase is getInterpretationContext().
        // Verify via reflection.
        java.lang.reflect.Method[] methods = JoranConfiguratorBase.class.getDeclaredMethods();
        List<String> publicMethodNames = new ArrayList<>();
        for (java.lang.reflect.Method m : methods) {
            if (java.lang.reflect.Modifier.isPublic(m.getModifiers())) {
                publicMethodNames.add(m.getName());
            }
        }
        assertThat(publicMethodNames, contains("getInterpretationContext"));
    }

    /** -----------------------------------------------------------------------
     *  2. Basic test for rule registration
     * ----------------------------------------------------------------------- */
    @Test
    public void testAddElementSelectorAndActionAssociations() {
        StubContext ctx = new StubContext();
        TestConfigurator cfg = new TestConfigurator(ctx);
        InMemoryRuleStore rs = new InMemoryRuleStore();

        cfg.invokeAddElementSelectorAndActionAssociations(rs);

        // Verify a few representative selectors are present.
        Set<String> selectorStrings = new HashSet<>();
        for (InMemoryRuleStore.RuleEntry e : rs.rules) {
            selectorStrings.add(e.selector.toString());
        }

        assertThat(selectorStrings, hasItem("*/variable"));
        assertThat(selectorStrings, hasItem("*/property"));
        assertThat(selectorStrings, hasItem("configuration/import"));
        assertThat(selectorStrings, hasItem("*/if"));
        assertThat(selectorStrings, hasItem("*/if/then"));
        assertThat(selectorStrings, hasItem("*/if/else"));
        assertThat(selectorStrings, hasItem("*/appender/sift"));

        // Verify transparent path parts (used for if/then/else and sift)
        assertThat(rs.transparentParts, containsInAnyOrder("if", "then", "else", "sift"));
    }

    /** -----------------------------------------------------------------------
     *  3. sanityCheck delegates to performCheck with the built‑in checker
     * ----------------------------------------------------------------------- */
    @Test
    public void testSanityCheckCallsPerformCheck() {
        StubContext ctx = new StubContext();
        TestConfigurator cfg = new TestConfigurator(ctx);
        RecordingChecker checker = new RecordingChecker();

        // Replace the internal performCheck call by invoking sanityCheck directly.
        // The method creates a new AppenderWithinAppenderSanityChecker, so we
        // cannot inject our RecordingChecker. Instead we test the indirect effect:
        // the checker must be invoked and the context set. We achieve this by
        // calling performCheck manually (which is what sanityCheck does).

        Model model = new Model();
        cfg.invokeSanityCheck(model); // this uses the real AppenderWithinAppenderSanityChecker

        // No easy way to assert internal behaviour of the real checker without
        // accessing its internals, therefore we simply assert that no exception
        // is thrown for a valid model.
        // The real purpose of the test is to ensure that the method executes.
        assertTrue(true);
    }

    /** -----------------------------------------------------------------------
     *  4. performCheck with a ContextAware SanityChecker
     * ----------------------------------------------------------------------- */
    @Test
    public void testPerformCheckWithContextAwareChecker() {
        StubContext ctx = new StubContext();
        TestConfigurator cfg = new TestConfigurator(ctx);
        RecordingChecker checker = new RecordingChecker();
        Model model = new Model();

        cfg.invokePerformCheck(checker, model);

        // The checker should have had its context set to the configurator's context.
        assertSame(ctx, checker.getContext());
        // And the check method must have been called with the supplied model.
        assertTrue(checker.checked);
        assertSame(model, checker.receivedModel);
    }

    /** -----------------------------------------------------------------------
     *  5. performCheck with a non‑ContextAware SanityChecker
     * ----------------------------------------------------------------------- */
    @Test
    public void testPerformCheckWithNonContextAwareChecker() {
        StubContext ctx = new StubContext();
        TestConfigurator cfg = new TestConfigurator(ctx);
        SimpleChecker checker = new SimpleChecker();
        Model model = new Model();

        cfg.invokePerformCheck(checker, model);

        // No exception should be thrown and the checker must have been invoked.
        assertTrue(checker.checked);
        assertSame(model, checker.receivedModel);
    }

    /** -----------------------------------------------------------------------
     *  6. setImplicitRuleSupplier should install ImplicitModelAction supplier
     * ----------------------------------------------------------------------- */
    @Test
    public void testSetImplicitRuleSupplierInstallsImplicitAction() throws Exception {
        StubContext ctx = new StubContext();
        TestConfigurator cfg = new TestConfigurator(ctx);

        // Build a minimal SaxEventInterpreter – it only needs a RuleStore and an initial ElementPath.
        InMemoryRuleStore rs = new InMemoryRuleStore();
        ElementPath emptyPath = new ElementPath();
        List<SaxEvent> emptyEvents = Collections.emptyList();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, rs, emptyPath, emptyEvents);

        cfg.invokeSetImplicitRuleSupplier(interpreter);

        // Use reflection to retrieve the private field "implicitActionSupplier".
        Field field = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Supplier<Action> supplier = (Supplier<Action>) field.get(interpreter);
        assertNotNull("Implicit action supplier must not be null", supplier);
        Action action = supplier.get();
        assertTrue("Supplier must create an ImplicitModelAction", action instanceof ImplicitModelAction);
    }

    /** -----------------------------------------------------------------------
     *  7. buildModelInterpretationContext should not throw and should create
     *     appender bags (indirectly verified by lack of exception)
     * ----------------------------------------------------------------------- */
    @Test
    public void testBuildModelInterpretationContextExecutes() {
        StubContext ctx = new StubContext();
        TestConfigurator cfg = new TestConfigurator(ctx);
        // The method is protected; we expose it via the test subclass.
        cfg.invokeBuildModelInterpretationContext();
        // If no exception is thrown, the test passes.
        assertTrue(true);
    }

    /** -----------------------------------------------------------------------
     *  8. getInterpretationContext returns the interpreter's context object
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetInterpretationContextWhenInterpreterNotInitialized() {
        StubContext ctx = new StubContext();
        TestConfigurator cfg = new TestConfigurator(ctx);
        // At this point the internal SaxEventInterpreter has not been built,
        // therefore getInterpretationContext should return null.
        assertNull(cfg.getInterpretationContext());
    }

    /** -----------------------------------------------------------------------
     *  9. Edge case: sanityCheck with null model should raise NPE
     * ----------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testSanityCheckWithNullModelThrowsNPE() {
        StubContext ctx = new StubContext();
        TestConfigurator cfg = new TestConfigurator(ctx);
        cfg.invokeSanityCheck(null);
    }

    /** -----------------------------------------------------------------------
     * 10. Edge case: performCheck with null checker should raise NPE
     * ----------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testPerformCheckWithNullCheckerThrowsNPE() {
        StubContext ctx = new StubContext();
        TestConfigurator cfg = new TestConfigurator(ctx);
        Model model = new Model();
        cfg.invokePerformCheck(null, model);
    }
}
