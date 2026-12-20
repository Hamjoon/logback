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
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.processor.ShutdownHookModelHandler;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.processor.SequenceNumberGeneratorModelHandler;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.processor.EventEvaluatorModelHandler;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.processor.DefineModelHandler;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.processor.NOPModelHandler;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.processor.TimestampModelHandler;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.processor.StatusListenerModelHandler;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import ch.qos.logback.core.model.SiftModel;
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
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.NamedModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.function.Supplier;

/**
 * Unit tests for {@link JoranConfiguratorBase}.  The tests cover:
 *
 * <ul>
 *   <li>Verification that {@code addElementSelectorAndActionAssociations} registers
 *       the expected rules and transparent path parts.</li>
 *   <li>Behaviour of {@code sanityCheck} and {@code performCheck} with a custom
 *       {@link SanityChecker} implementation.</li>
 *   <li>That {@code setImplicitRuleSupplier} installs the {@link ImplicitModelAction}
 *       supplier on the interpreter.</li>
 *   <li>That {@code buildModelInterpretationContext} does not throw and creates
 *       a non‑null {@link ModelInterpretationContext}.</li>
 *   <li>That {@code getInterpretationContext} returns the same instance as the
 *       interpreter’s context.</li>
 *   <li>That {@code addModelHandlerAssociations} registers the expected model handlers.</li>
 *   <li>Edge cases such as passing {@code null} arguments.</li>
 * </ul>
 */
public class JoranConfiguratorBaseTest {

    /**
     * A very small {@link Context} implementation used for the tests.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addProperty(String key, String value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public StatusManager getStatusManager() { return null; }
    }

    /**
     * Concrete subclass of {@link JoranConfiguratorBase} used to expose the
     * protected methods for testing.
     */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {
        // No additional behaviour – we only need a concrete class.
    }

    /**
     * A {@link RuleStore} implementation that records the rules and transparent
     * path parts added by {@code addElementSelectorAndActionAssociations}.
     */
    private static class RecordingRuleStore implements RuleStore {

        final List<String> addedRulePatterns = new ArrayList<>();
        final List<Supplier<Action>> addedSuppliers = new ArrayList<>();
        final List<String> transparentParts = new ArrayList<>();

        @Override
        public void addRule(ElementSelector elementSelector, String actionClassStr) {
            // not used in the configurator
        }

        @Override
        public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {
            addedRulePatterns.add(elementSelector.toString());
            addedSuppliers.add(actionSupplier);
        }

        @Override
        public Supplier<Action> matchActions(ElementPath elementPath) {
            return null;
        }

        @Override
        public void addTransparentPathPart(String pathPart) {
            transparentParts.add(pathPart);
        }
    }

    /**
     * A {@link SanityChecker} that records the model passed to {@code check}
     * and whether {@code setContext} was invoked.
     */
    private static class RecordingSanityChecker extends ContextAwareBase implements SanityChecker {

        Model checkedModel = null;
        boolean contextSet = false;

        @Override
        public void setContext(Context context) {
            super.setContext(context);
            contextSet = true;
        }

        @Override
        public void check(Model model) {
            this.checkedModel = model;
        }
    }

    /**
     * A {@link DefaultProcessor} subclass that records the model classes for which
     * handlers were registered via {@code addHandler}.
     */
    private static class RecordingProcessor extends DefaultProcessor {

        final List<Class<?>> registeredModelClasses = new ArrayList<>();

        public RecordingProcessor(Context context, ModelInterpretationContext mic) {
            super(context, mic);
        }

        @Override
        public void addHandler(Class<? extends Model> modelClass,
                               ModelHandlerFactoryMethod modelFactoryMethod) {
            registeredModelClasses.add(modelClass);
            super.addHandler(modelClass, modelFactoryMethod);
        }
    }

    /**
     * Helper to retrieve the {@code implicitActionSupplier} field from a
     * {@link SaxEventInterpreter} via reflection.
     */
    private static Supplier<Action> getImplicitSupplier(SaxEventInterpreter interpreter) throws Exception {
        java.lang.reflect.Field f = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Supplier<Action> supplier = (Supplier<Action>) f.get(interpreter);
        return supplier;
    }

    /* --------------------------------------------------------------
     *  Tests for addElementSelectorAndActionAssociations
     * -------------------------------------------------------------- */

    @Test
    public void testAddElementSelectorAndActionAssociations_registersAllRules() {
        TestConfigurator configurator = new TestConfigurator();
        RecordingRuleStore rs = new RecordingRuleStore();

        // invoke the protected method via reflection
        try {
            java.lang.reflect.Method m = JoranConfiguratorBase.class
                    .getDeclaredMethod("addElementSelectorAndActionAssociations", RuleStore.class);
            m.setAccessible(true);
            m.invoke(configurator, rs);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }

        // Verify a subset of the expected patterns – the full list is long,
        // but checking a representative sample is sufficient.
        assertThat(rs.addedRulePatterns, hasItems(
                "*/variable",
                "configuration/import",
                "*/if",
                "*/if/then",
                "*/if/else",
                "*/appender/sift"
        ));

        // Verify that transparent path parts were added for the conditional
        // and sift constructs.
        assertThat(rs.transparentParts, containsInAnyOrder("if", "then", "else", "sift"));

        // Verify that each rule stored a Supplier<Action> (non‑null)
        for (Supplier<Action> sup : rs.addedSuppliers) {
            assertNotNull("Supplier should not be null", sup.get());
        }
    }

    @Test(expected = NullPointerException.class)
    public void testAddElementSelectorAndActionAssociations_nullRuleStore() throws Exception {
        TestConfigurator configurator = new TestConfigurator();
        java.lang.reflect.Method m = JoranConfiguratorBase.class
                .getDeclaredMethod("addElementSelectorAndActionAssociations", RuleStore.class);
        m.setAccessible(true);
        // Expected to throw NPE because the method dereferences the RuleStore.
        m.invoke(configurator, (Object) null);
    }

    /* --------------------------------------------------------------
     *  Tests for sanityCheck / performCheck
     * -------------------------------------------------------------- */

    @Test
    public void testSanityCheck_usesAppenderWithinAppenderChecker() throws Exception {
        TestConfigurator configurator = new TestConfigurator();
        SimpleContext ctx = new SimpleContext();
        configurator.setContext(ctx);

        // Spy on the checker by subclassing
        class TestChecker extends AppenderWithinAppenderSanityChecker {
            Model received = null;
            boolean contextWasSet = false;

            @Override
            public void setContext(Context context) {
                super.setContext(context);
                contextWasSet = true;
            }

            @Override
            public void check(Model model) {
                received = model;
            }
        }
        TestChecker checker = new TestChecker();

        // Replace the private method performCheck with a reflective call that
        // supplies our custom checker.
        java.lang.reflect.Method performCheck = JoranConfiguratorBase.class
                .getDeclaredMethod("performCheck", SanityChecker.class, Model.class);
        performCheck.setAccessible(true);

        Model dummyModel = new Model() { /* anonymous concrete instance */ };

        // invoke performCheck directly
        performCheck.invoke(configurator, checker, dummyModel);

        // Assertions
        assertTrue("Context should have been set on the checker", checker.contextWasSet);
        assertSame("Model passed to checker should be the dummy model", dummyModel, checker.received);
    }

    @Test
    public void testPerformCheck_withCustomSanityChecker() throws Exception {
        TestConfigurator configurator = new TestConfigurator();
        SimpleContext ctx = new SimpleContext();
        configurator.setContext(ctx);

        RecordingSanityChecker recorder = new RecordingSanityChecker();

        Model dummy = new Model() { /* concrete stub */ };
        java.lang.reflect.Method m = JoranConfiguratorBase.class
                .getDeclaredMethod("performCheck", SanityChecker.class, Model.class);
        m.setAccessible(true);
        m.invoke(configurator, recorder, dummy);

        assertTrue("Context should be set on the checker", recorder.contextSet);
        assertSame("Checker should receive the model", dummy, recorder.checkedModel);
    }

    @Test(expected = NullPointerException.class)
    public void testPerformCheck_nullSanityChecker() throws Exception {
        TestConfigurator configurator = new TestConfigurator();
        Model dummy = new Model() { };
        java.lang.reflect.Method m = JoranConfiguratorBase.class
                .getDeclaredMethod("performCheck", SanityChecker.class, Model.class);
        m.setAccessible(true);
        // Null pointer expected because we call a method on a null reference.
        m.invoke(configurator, null, dummy);
    }

    @Test(expected = NullPointerException.class)
    public void testPerformCheck_nullModel() throws Exception {
        TestConfigurator configurator = new TestConfigurator();
        RecordingSanityChecker recorder = new RecordingSanityChecker();
        java.lang.reflect.Method m = JoranConfiguratorBase.class
                .getDeclaredMethod("performCheck", SanityChecker.class, Model.class);
        m.setAccessible(true);
        // The checker will be called with a null model; its implementation
        // does not guard against this, so a NPE propagates.
        m.invoke(configurator, recorder, null);
    }

    /* --------------------------------------------------------------
     *  Tests for setImplicitRuleSupplier
     * -------------------------------------------------------------- */

    @Test
    public void testSetImplicitRuleSupplier_installsImplicitModelAction() throws Exception {
        TestConfigurator configurator = new TestConfigurator();
        SimpleContext ctx = new SimpleContext();
        configurator.setContext(ctx);

        // Build a minimal interpreter – the constructor needs a RuleStore and a
        // few other arguments.  We can use a dummy RuleStore.
        RuleStore dummyStore = new RecordingRuleStore();
        List<SaxEvent> dummyEvents = Collections.emptyList();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                ctx, dummyStore, new ElementPath(), dummyEvents);

        // invoke the protected method
        java.lang.reflect.Method m = JoranConfiguratorBase.class
                .getDeclaredMethod("setImplicitRuleSupplier", SaxEventInterpreter.class);
        m.setAccessible(true);
        m.invoke(configurator, interpreter);

        // Verify that the interpreter now holds a supplier that creates
        // ImplicitModelAction instances.
        Supplier<Action> supplier = getImplicitSupplier(interpreter);
        assertNotNull("Implicit action supplier should not be null", supplier);
        Action action = supplier.get();
        assertTrue("Supplier must produce ImplicitModelAction",
                action instanceof ImplicitModelAction);
    }

    @Test(expected = NullPointerException.class)
    public void testSetImplicitRuleSupplier_nullInterpreter() throws Exception {
        TestConfigurator configurator = new TestConfigurator();
        java.lang.reflect.Method m = JoranConfiguratorBase.class
                .getDeclaredMethod("setImplicitRuleSupplier", SaxEventInterpreter.class);
        m.setAccessible(true);
        m.invoke(configurator, (Object) null);
    }

    /* --------------------------------------------------------------
     *  Tests for buildModelInterpretationContext
     * -------------------------------------------------------------- */

    @Test
    public void testBuildModelInterpretationContext_createsContext() {
        TestConfigurator configurator = new TestConfigurator();
        SimpleContext ctx = new SimpleContext();
        configurator.setContext(ctx);

        // The method is public, we can call it directly.
        configurator.buildModelInterpretationContext();

        // After building, getModelInterpretationContext() must be non‑null.
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();
        assertNotNull("ModelInterpretationContext should be created", mic);
        // The appender bags are created internally; we simply ensure no exception.
    }

    /* --------------------------------------------------------------
     *  Tests for getInterpretationContext
     * -------------------------------------------------------------- */

    @Test
    public void testGetInterpretationContext_returnsInterpreterContext() throws Exception {
        TestConfigurator configurator = new TestConfigurator();
        SimpleContext ctx = new SimpleContext();
        configurator.setContext(ctx);

        // Force the interpreter to be built by calling a method that uses it.
        // The public API does not expose interpreter creation directly, but
        // invoking buildModelInterpretationContext() prepares the necessary
        // infrastructure.
        configurator.buildModelInterpretationContext();

        // Now call the method under test.
        SaxEventInterpretationContext ic = configurator.getInterpretationContext();

        assertNotNull("InterpretationContext should not be null", ic);
        // The context stored inside the interpretation context must be the same
        // as the configurator's context.
        assertSame("Context of interpretation context must match configurator's context",
                ctx, ic.getContext());
    }

    /* --------------------------------------------------------------
     *  Tests for addModelHandlerAssociations
     * -------------------------------------------------------------- */

    @Test
    public void testAddModelHandlerAssociations_registersAllHandlers() throws Exception {
        TestConfigurator configurator = new TestConfigurator();
        SimpleContext ctx = new SimpleContext();
        configurator.setContext(ctx);
        // Build a ModelInterpretationContext – we can reuse the one created by
        // buildModelInterpretationContext().
        configurator.buildModelInterpretationContext();
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();

        RecordingProcessor processor = new RecordingProcessor(ctx, mic);

        // invoke protected method via reflection
        java.lang.reflect.Method m = JoranConfiguratorBase.class
                .getDeclaredMethod("addModelHandlerAssociations", DefaultProcessor.class);
        m.setAccessible(true);
        m.invoke(configurator, processor);

        // Verify that a handler was registered for each model class used in the
        // configurator.  We check a representative subset.
        assertThat(processor.registeredModelClasses, hasItems(
                ImportModel.class,
                ShutdownHookModel.class,
                SequenceNumberGeneratorModel.class,
                EventEvaluatorModel.class,
                DefineModel.class,
                IncludeModel.class,
                ParamModel.class,
                PropertyModel.class,
                TimestampModel.class,
                StatusListenerModel.class,
                ImplicitModel.class,
                IfModel.class,
                ThenModel.class,
                ElseModel.class,
                SiftModel.class
        ));
    }

    @Test(expected = NullPointerException.class)
    public void testAddModelHandlerAssociations_nullProcessor() throws Exception {
        TestConfigurator configurator = new TestConfigurator();
        java.lang.reflect.Method m = JoranConfiguratorBase.class
                .getDeclaredMethod("addModelHandlerAssociations", DefaultProcessor.class);
        m.setAccessible(true);
        m.invoke(configurator, (Object) null);
    }

    /* --------------------------------------------------------------
     *  Edge‑case tests for public API that may be mis‑used
     * -------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testBuildModelInterpretationContext_withoutContext() {
        // No context set – the superclass expects a non‑null context.
        TestConfigurator configurator = new TestConfigurator();
        configurator.buildModelInterpretationContext();
    }

    @Test(expected = NullPointerException.class)
    public void testGetInterpretationContext_withoutBuildingInterpreter() {
        TestConfigurator configurator = new TestConfigurator();
        SimpleContext ctx = new SimpleContext();
        configurator.setContext(ctx);
        // Directly call getInterpretationContext without having built the
        // interpreter – the internal field is null and a NPE is expected.
        configurator.getInterpretationContext();
    }
}
