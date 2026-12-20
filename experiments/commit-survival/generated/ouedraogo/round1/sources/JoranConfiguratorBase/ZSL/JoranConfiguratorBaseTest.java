package ch.qos.logback.core.joran;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.TimestampModel;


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
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.event.SaxEvent;
import java.util.*;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JoranConfiguratorBaseTest {

    /**
     * Minimal concrete implementation of the abstract configurator so we can
     * invoke the protected methods.
     */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {
        // expose protected methods for testing
        @Override
        public void addElementSelectorAndActionAssociations(RuleStore rs) {
            super.addElementSelectorAndActionAssociations(rs);
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            super.setImplicitRuleSupplier(interpreter);
        }

        @Override
        protected void sanityCheck(Model topModel) {
            super.sanityCheck(topModel);
        }

        @Override
        protected void performCheck(SanityChecker sc, Model model) {
            super.performCheck(sc, model);
        }

        @Override
        public void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            super.addModelHandlerAssociations(defaultProcessor);
        }
    }

    /**
     * Simple RuleStore implementation that records added rules and transparent
     * path parts.
     */
    private static class RecordingRuleStore implements RuleStore {
        static class RuleEntry {
            final ElementSelector selector;
            final Supplier<?> supplier;
            RuleEntry(ElementSelector selector, Supplier<?> supplier) {
                this.selector = selector;
                this.supplier = supplier;
            }
        }

        final List<RuleEntry> rules = new ArrayList<>();
        final List<String> transparentParts = new ArrayList<>();

        @Override
        public void addRule(ElementSelector elementSelector, String actionClassStr) {
            // not used in our configurator
            throw new UnsupportedOperationException();
        }

        @Override
        public void addRule(ElementSelector elementSelector, Supplier<?> actionSupplier) {
            rules.add(new RuleEntry(elementSelector, actionSupplier));
        }

        @Override
        public Supplier<?> matchActions(ElementPath elementPath) {
            // simple linear search
            for (RuleEntry re : rules) {
                if (re.selector.fullPathMatch(elementPath)) {
                    return re.supplier;
                }
            }
            return null;
        }

        @Override
        public void addTransparentPathPart(String pathPart) {
            transparentParts.add(pathPart);
        }
    }

    /**
     * Very small stub Context implementation – the real Context interface has
     * many methods but the configurator only needs to store a reference.
     */
    private static class DummyContext implements Context {
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(Status status) {}
        @Override public List<Status> getStatusManager() { return Collections.emptyList(); }
        @Override public void reset() {}
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void register(Object o) {}
        @Override public void deregister(Object o) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(Status status) {}
        @Override public void addStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public void removeStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
        @Override public List<ch.qos.logback.core.status.StatusListener> getStatusListenerList() { return Collections.emptyList(); }
        @Override public void addTurboFilter(ch.qos.logback.core.turbo.TurboFilter filter) {}
        @Override public List<ch.qos.logback.core.turbo.TurboFilter> getTurboFilterListCopy() { return Collections.emptyList(); }
    }

    /**
     * Simple SaxEventInterpreter that forwards to the real constructor but
     * allows us to retrieve the implicit action supplier via reflection.
     */
    private static class TestSaxEventInterpreter extends SaxEventInterpreter {
        private Supplier<?> implicitSupplier;

        public TestSaxEventInterpreter(Context context, RuleStore rs, ElementPath initialElementPath, List<SaxEvent> saxEvents) {
            super(context, rs, initialElementPath, saxEvents);
        }

        @Override
        public void setImplicitActionSupplier(Supplier<?> actionSupplier) {
            this.implicitSupplier = actionSupplier;
            super.setImplicitActionSupplier(actionSupplier);
        }

        Supplier<?> getImplicitActionSupplier() {
            return implicitSupplier;
        }
    }

    /**
     * DefaultProcessor subclass that records every call to addHandler().
     */
    private static class RecordingProcessor extends DefaultProcessor {
        final List<Class<?>> recordedModelClasses = new ArrayList<>();

        public RecordingProcessor() {
            super(null, null); // Context and ModelInterpretationContext are not needed for our test
        }

        @Override
        public void addHandler(Class<? extends Model> modelClass, ModelHandlerFactoryMethod modelFactoryMethod) {
            recordedModelClasses.add(modelClass);
        }
    }

    // ----------------------------------------------------------------------
    // Test cases
    // ----------------------------------------------------------------------

    @Test
    public void testAddElementSelectorAndActionAssociations() {
        TestConfigurator configurator = new TestConfigurator();
        RecordingRuleStore ruleStore = new RecordingRuleStore();

        configurator.addElementSelectorAndActionAssociations(ruleStore);

        // Verify a few representative selectors are present
        Set<String> selectorStrings = new HashSet<>();
        for (RecordingRuleStore.RuleEntry e : ruleStore.rules) {
            selectorStrings.add(e.selector.toString());
        }

        assertTrue(selectorStrings.contains("*/variable"));
        assertTrue(selectorStrings.contains("configuration/import"));
        assertTrue(selectorStrings.contains("*/if"));
        assertTrue(selectorStrings.contains("*/if/then"));
        assertTrue(selectorStrings.contains("*/if/else"));
        assertTrue(selectorStrings.contains("*/appender/sift"));

        // Verify transparent path parts
        assertThat(ruleStore.transparentParts, containsInAnyOrder("if", "then", "else", "sift"));
    }

    @Test
    public void testSetImplicitRuleSupplier() {
        TestConfigurator configurator = new TestConfigurator();
        DummyContext context = new DummyContext();
        RecordingRuleStore ruleStore = new RecordingRuleStore();
        TestSaxEventInterpreter interpreter = new TestSaxEventInterpreter(context, ruleStore,
                new ElementPath(), Collections.emptyList());

        configurator.setImplicitRuleSupplier(interpreter);
        Supplier<?> supplier = interpreter.getImplicitActionSupplier();

        assertNotNull("Implicit action supplier should be set", supplier);
        // The supplier must produce an instance of ImplicitModelAction
        Object action = supplier.get();
        assertTrue("Supplier must create ImplicitModelAction", action instanceof ImplicitModelAction);
    }

    @Test
    public void testSanityCheckInvokesPerformCheckWithContext() {
        // Subclass to capture performCheck arguments
        class CaptureConfigurator extends TestConfigurator {
            SanityChecker capturedChecker;
            Model capturedModel;
            @Override
            protected void performCheck(SanityChecker sc, Model model) {
                this.capturedChecker = sc;
                this.capturedModel = model;
                // we deliberately do NOT call super to avoid side effects
            }
        }

        CaptureConfigurator configurator = new CaptureConfigurator();
        DummyContext dummyContext = new DummyContext();
        configurator.setContext(dummyContext);

        Model dummyModel = new Model() {}; // anonymous concrete subclass

        configurator.sanityCheck(dummyModel);

        assertNotNull("SanityChecker should be captured", configurator.capturedChecker);
        assertTrue("Captured checker should be an AppenderWithinAppenderSanityChecker",
                configurator.capturedChecker instanceof AppenderWithinAppenderSanityChecker);
        // The checker should have received the same context as the configurator
        assertSame("Context should be propagated to sanity checker",
                dummyContext,
                ((AppenderWithinAppenderSanityChecker) configurator.capturedChecker).getContext());

        assertSame("Model passed to performCheck must be the one supplied", dummyModel,
                configurator.capturedModel);
    }

    @Test
    public void testGetInterpretationContextReturnsInterpreterContext() throws Exception {
        TestConfigurator configurator = new TestConfigurator();
        DummyContext context = new DummyContext();
        RecordingRuleStore ruleStore = new RecordingRuleStore();
        TestSaxEventInterpreter interpreter = new TestSaxEventInterpreter(context, ruleStore,
                new ElementPath(), Collections.emptyList());

        // Use reflection to inject the interpreter (field is protected in GenericXMLConfigurator)
        java.lang.reflect.Field f = GenericXMLConfigurator.class.getDeclaredField("saxEventInterpreter");
        f.setAccessible(true);
        f.set(configurator, interpreter);

        SaxEventInterpretationContext returned = configurator.getInterpretationContext();
        assertSame("Returned interpretation context must be the one from the interpreter",
                interpreter.getSaxEventInterpretationContext(),
                returned);
    }

    @Test
    public void testAddModelHandlerAssociationsRegistersAllHandlers() {
        TestConfigurator configurator = new TestConfigurator();
        RecordingProcessor processor = new RecordingProcessor();

        configurator.addModelHandlerAssociations(processor);

        // Expected model classes (as per source)
        List<Class<?>> expected = Arrays.asList(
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
        );

        assertThat("All expected model handler classes should be registered",
                processor.recordedModelClasses,
                containsInAnyOrder(expected.toArray()));
    }
}
