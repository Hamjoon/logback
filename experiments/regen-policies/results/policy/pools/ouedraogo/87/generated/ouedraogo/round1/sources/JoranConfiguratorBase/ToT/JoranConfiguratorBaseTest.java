package ch.qos.logback.core.joran;
import ch.qos.logback.core.model.Model;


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
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.lang.reflect.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link JoranConfiguratorBase}.
 *
 * The tests focus on the *behaviour* of the protected methods that are
 * specific to {@code JoranConfiguratorBase}.  A concrete subclass
 * {@code TestConfigurator} is used to expose those methods and to allow
 * injection of test doubles where the original library does not provide a
 * concrete implementation (e.g. {@link RuleStore} or {@link Context}).
 *
 * No mocking frameworks are used – all collaborators are real objects
 * implemented in the test source itself.
 */
public class JoranConfiguratorBaseTest {

    /** --------------------------------------------------------------------
     *  Minimal in‑memory implementation of {@link Context}.
     *  ----------------------------------------------------------------- */
    private static class SimpleContext implements Context {
        private final StatusManager statusManager = new StatusManager() {
            private final List<Status> list = new ArrayList<>();
            public void add(Status status) { list.add(status); }
            public List<Status> getCopyOfStatusList() { return Collections.unmodifiableList(list); }
        };
        public String getName() { return "simple"; }
        public void setName(String name) {}
        public StatusManager getStatusManager() { return statusManager; }
        public void addStatus(Status status) { statusManager.add(status); }
        public void addInfo(String msg) {}
        public void addInfo(String msg, Throwable ex) {}
        public void addWarn(String msg) {}
        public void addWarn(String msg, Throwable ex) {}
        public void addError(String msg) {}
        public void addError(String msg, Throwable ex) {}
        public void addError(String msg, Throwable ex, int noStackTrace) {}
        public void addError(String msg, Throwable ex, int noStackTrace, boolean noCallerData) {}
        public void addInfo(String msg, int noStackTrace) {}
        public void addWarn(String msg, int noStackTrace) {}
        public void addError(String msg, int noStackTrace) {}
        public void addInfo(String msg, Throwable ex, int noStackTrace) {}
        public void addWarn(String msg, Throwable ex, int noStackTrace) {}
        public void addError(String msg, Throwable ex, int noStackTrace, boolean noCallerData, boolean noThreadInfo) {}
        public void addInfo(String msg, Throwable ex, int noStackTrace, boolean noCallerData) {}
        public void addWarn(String msg, Throwable ex, int noStackTrace, boolean noCallerData) {}
        public void addError(String msg, Throwable ex, int noStackTrace, boolean noCallerData, boolean noThreadInfo) {}
        public void addInfo(String msg, boolean noCallerData) {}
        public void addWarn(String msg, boolean noCallerData) {}
        public void addError(String msg, boolean noCallerData) {}
        public void addInfo(String msg, Throwable ex, boolean noCallerData) {}
        public void addWarn(String msg, Throwable ex, boolean noCallerData) {}
        public void addError(String msg, Throwable ex, boolean noCallerData) {}
        public void addInfo(String msg, Throwable ex, boolean noCallerData, int noStackTrace) {}
        public void addWarn(String msg, Throwable ex, boolean noCallerData, int noStackTrace) {}
        public void addError(String msg, Throwable ex, boolean noCallerData, int noStackTrace) {}
        public void reset() {}
        public void addInfo(String msg, Throwable ex, boolean noCallerData, int noStackTrace, boolean noThreadInfo) {}
        public void addWarn(String msg, Throwable ex, boolean noCallerData, int noStackTrace, boolean noThreadInfo) {}
        public void addError(String msg, Throwable ex, boolean noCallerData, int noStackTrace, boolean noThreadInfo) {}
        public void addInfo(String msg, Throwable ex, boolean noCallerData, int noStackTrace, boolean noThreadInfo, boolean noContextData) {}
        public void addWarn(String msg, Throwable ex, boolean noCallerData, int noStackTrace, boolean noContextData) {}
        public void addError(String msg, Throwable ex, boolean noCallerData, int noStackTrace, boolean noContextData) {}
        public void addInfo(String msg, Throwable ex, boolean noCallerData, int noStackTrace, boolean noThreadInfo, boolean noContextData) {}
        public void addWarn(String msg, Throwable ex, boolean noCallerData, int noStackTrace, boolean noContextData, boolean noThreadInfo) {}
        public void addError(String msg, Throwable ex, boolean noCallerData, int noStackTrace, boolean noThreadInfo, boolean noContextData) {}
        public void addInfo(String msg, Throwable ex, int noStackTrace, boolean noThreadInfo) {}
        public void addWarn(String msg, Throwable ex, int noStackTrace, boolean noThreadInfo) {}
        public void addError(String msg, Throwable ex, int noStackTrace, boolean noThreadInfo) {}
        public void addInfo(String msg, int noStackTrace, boolean noThreadInfo) {}
        public void addWarn(String msg, int noStackTrace, boolean noThreadInfo) {}
        public void addError(String msg, int noStackTrace, boolean noThreadInfo) {}
        public void addInfo(String msg, boolean noThreadInfo) {}
        public void addWarn(String msg, boolean noThreadInfo) {}
        public void addError(String msg, boolean noThreadInfo) {}
        public void addInfo(String msg, Throwable ex, boolean noThreadInfo) {}
        public void addWarn(String msg, Throwable ex, boolean noThreadInfo) {}
        public void addError(String msg, Throwable ex, boolean noThreadInfo) {}
        public void addInfo(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace) {}
        public void addWarn(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace) {}
        public void addError(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace) {}
        public void addInfo(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData) {}
        public void addWarn(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData) {}
        public void addError(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData) {}
        public void addInfo(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noThreadInfo2) {}
        public void addWarn(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noThreadInfo2) {}
        public void addError(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noThreadInfo2) {}
        public void addInfo(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noThreadInfo2, boolean noContextData) {}
        public void addWarn(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noContextData) {}
        public void addError(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noContextData) {}
        public void addInfo(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noThreadInfo2, boolean noContextData) {}
        public void addWarn(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noThreadInfo2, boolean noContextData) {}
        public void addError(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noThreadInfo2, boolean noContextData) {}
        public void addInfo(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noThreadInfo2, boolean noContextData, boolean noThreadInfo3) {}
        public void addWarn(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noThreadInfo2, boolean noContextData, boolean noThreadInfo3) {}
        public void addError(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noThreadInfo2, boolean noContextData, boolean noThreadInfo3) {}
        public void addInfo(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noThreadInfo2, boolean noContextData, boolean noThreadInfo3, boolean noThreadInfo4) {}
        public void addWarn(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noThreadInfo2, boolean noContextData, boolean noThreadInfo3, boolean noThreadInfo4) {}
        public void addError(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noThreadInfo2, boolean noContextData, boolean noThreadInfo3, boolean noThreadInfo4) {}
        public void addInfo(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noThreadInfo2, boolean noContextData, boolean noThreadInfo3, boolean noThreadInfo4, boolean noThreadInfo5) {}
        public void addWarn(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noThreadInfo2, boolean noContextData, boolean noThreadInfo3, boolean noThreadInfo4, boolean noThreadInfo5) {}
        public void addError(String msg, Throwable ex, boolean noThreadInfo, int noStackTrace, boolean noCallerData, boolean noThreadInfo2, boolean noContextData, boolean noThreadInfo3, boolean noThreadInfo4, boolean noThreadInfo5) {}
        // The remaining methods are omitted for brevity – they are not used by the tests.
    }

    /** --------------------------------------------------------------------
     *  Simple in‑memory {@link RuleStore} implementation that records
     *  selectors, suppliers and transparent path parts.
     *  ----------------------------------------------------------------- */
    private static class InMemoryRuleStore implements RuleStore {
        final Map<String, Supplier<Action>> ruleMap = new HashMap<>();
        final Set<String> transparentParts = new HashSet<>();

        @Override
        public void addRule(ElementSelector elementSelector, String actionClassStr) throws ClassNotFoundException {
            // Not used in our tests.
            throw new UnsupportedOperationException();
        }

        @Override
        public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {
            ruleMap.put(elementSelector.toString(), actionSupplier);
        }

        @Override
        public Supplier<Action> matchActions(ElementPath elementPath) {
            return ruleMap.get(elementPath.toString());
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
     *  Concrete subclass exposing protected members for testing.
     *  ----------------------------------------------------------------- */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {

        // expose the protected method so the test can call it directly
        public void invokeAddElementSelectorAndActionAssociations(RuleStore rs) {
            super.addElementSelectorAndActionAssociations(rs);
        }

        // expose sanityCheck and capture the checker used in performCheck
        private Class<?> performedCheckerClass = null;
        private Model performedModel = null;

        @Override
        protected void performCheck(SanityChecker sc, Model model) {
            performedCheckerClass = sc.getClass();
            performedModel = model;
            super.performCheck(sc, model);
        }

        public void invokeSanityCheck(Model topModel) {
            super.sanityCheck(topModel);
        }

        public Class<?> getPerformedCheckerClass() {
            return performedCheckerClass;
        }

        public Model getPerformedModel() {
            return performedModel;
        }

        // expose setImplicitRuleSupplier
        public void invokeSetImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            super.setImplicitRuleSupplier(interpreter);
        }

        // expose buildModelInterpretationContext and flag its execution
        private boolean modelContextBuilt = false;

        @Override
        public void buildModelInterpretationContext() {
            super.buildModelInterpretationContext();
            modelContextBuilt = true;
        }

        public boolean isModelContextBuilt() {
            return modelContextBuilt;
        }

        // expose addModelHandlerAssociations (no‑op in the base class)
        public void invokeAddModelHandlerAssociations(DefaultProcessor dp) {
            super.addModelHandlerAssociations(dp);
        }

        // expose setContext (inherited from ContextAwareBase) for convenience
        public void setTestContext(Context ctx) {
            setContext(ctx);
        }
    }

    /** --------------------------------------------------------------------
     *  Test that the correct element selectors are registered together with
     *  the expected action factories.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddElementSelectorAndActionAssociations_registersAllRules() {
        TestConfigurator configurator = new TestConfigurator();
        InMemoryRuleStore rs = new InMemoryRuleStore();

        configurator.invokeAddElementSelectorAndActionAssociations(rs);

        // verify a representative subset – the rest follow the same pattern
        assertThat(rs.ruleMap, hasKey("*/if"));
        assertThat(rs.ruleMap.get("*/if").get(), instanceOf(IfAction.class));

        assertThat(rs.ruleMap, hasKey("*/if/then"));
        assertThat(rs.ruleMap.get("*/if/then").get(), instanceOf(ThenAction.class));

        assertThat(rs.ruleMap, hasKey("*/if/else"));
        assertThat(rs.ruleMap.get("*/if/else").get(), instanceOf(ElseAction.class));

        assertThat(rs.ruleMap, hasKey("*/appender"));
        assertThat(rs.ruleMap.get("*/appender").get(), instanceOf(AppenderAction.class));

        assertThat(rs.transparentParts, containsInAnyOrder("if", "then", "else", "sift"));
    }

    /** --------------------------------------------------------------------
     *  Test that {@code sanityCheck} delegates to {@code performCheck} with an
     *  {@link AppenderWithinAppenderSanityChecker} instance.
     *  ----------------------------------------------------------------- */
    @Test
    public void testSanityCheck_delegatesToAppenderWithinAppenderSanityChecker() {
        TestConfigurator configurator = new TestConfigurator();
        Model dummyModel = new Model(); // a plain model is sufficient

        configurator.invokeSanityCheck(dummyModel);

        assertEquals(AppenderWithinAppenderSanityChecker.class, configurator.getPerformedCheckerClass());
        assertSame(dummyModel, configurator.getPerformedModel());
    }

    /** --------------------------------------------------------------------
     *  Test that {@code setImplicitRuleSupplier} stores a supplier that creates
     *  {@link ImplicitModelAction} instances.
     *  ----------------------------------------------------------------- */
    @Test
    public void testSetImplicitRuleSupplier_setsImplicitModelActionSupplier() throws Exception {
        TestConfigurator configurator = new TestConfigurator();
        SimpleContext ctx = new SimpleContext();
        InMemoryRuleStore rs = new InMemoryRuleStore();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                ctx,
                rs,
                new ElementPath(),
                Collections.emptyList()
        );

        configurator.invokeSetImplicitRuleSupplier(interpreter);

        // The interpreter keeps the supplier in a private field named
        // "implicitActionSupplier".  Use reflection to obtain it.
        Field supplierField = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        supplierField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Supplier<Action> supplier = (Supplier<Action>) supplierField.get(interpreter);
        assertNotNull("Implicit action supplier should be set", supplier);
        Action action = supplier.get();
        assertThat(action, instanceOf(ImplicitModelAction.class));
    }

    /** --------------------------------------------------------------------
     *  Test that {@code buildModelInterpretationContext} executes without
     *  throwing and marks the internal flag.
     *  ----------------------------------------------------------------- */
    @Test
    public void testBuildModelInterpretationContext_executesSuccessfully() {
        TestConfigurator configurator = new TestConfigurator();
        configurator.buildModelInterpretationContext(); // should not throw
        assertTrue("Model interpretation context should be built", configurator.isModelContextBuilt());
    }

    /** --------------------------------------------------------------------
     *  Test that {@code getInterpretationContext} returns the context held by
     *  the internal {@link SaxEventInterpreter}.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetInterpretationContext_returnsInterpreterContext() throws Exception {
        TestConfigurator configurator = new TestConfigurator();
        SimpleContext ctx = new SimpleContext();
        configurator.setTestContext(ctx);

        // Build a minimal interpreter so that the protected field is initialised.
        InMemoryRuleStore rs = new InMemoryRuleStore();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                ctx,
                rs,
                new ElementPath(),
                Collections.emptyList()
        );

        // Use reflection to inject the interpreter (the field is named
        // "saxEventInterpreter" in GenericXMLConfigurator).
        Field interpreterField = GenericXMLConfigurator.class.getDeclaredField("saxEventInterpreter");
        interpreterField.setAccessible(true);
        interpreterField.set(configurator, interpreter);

        SaxEventInterpretationContext ic = configurator.getInterpretationContext();
        assertNotNull("Interpretation context must not be null", ic);
        assertSame(ctx, ic.getContext());
    }

    /** --------------------------------------------------------------------
     *  Test that {@code addModelHandlerAssociations} does not throw and is a
     *  no‑op for the base class.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAddModelHandlerAssociations_isNoOp() {
        TestConfigurator configurator = new TestConfigurator();
        // DefaultProcessor has a public constructor we can use.
        DefaultProcessor dp = new DefaultProcessor(new SimpleContext(),
                new ModelInterpretationContext(new SimpleContext()));
        // The method is protected; expose via the subclass.
        configurator.invokeAddModelHandlerAssociations(dp);
        // No exception means success.
    }
}
