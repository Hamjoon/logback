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
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.SiftModel;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;
import java.util.function.Supplier;
import java.lang.reflect.Field;

/**
 * Unit tests for {@link JoranConfiguratorBase}. The tests focus on the
 * protected helper methods that are unique to this class.
 */
public class JoranConfiguratorBaseTest {

    /**
     * Minimal concrete subclass of {@link JoranConfiguratorBase} so that we can
     * instantiate it and call the protected methods.
     */
    private static class TestJoranConfigurator extends JoranConfiguratorBase<Object> {
        // No additional behaviour – we just inherit the implementations.
    }

    /**
     * Simple in‑memory {@link RuleStore} implementation that records the
     * selectors, the supplied action factories and the transparent path parts.
     */
    private static class RecordingRuleStore implements RuleStore {

        final List<ElementSelector> selectors = new ArrayList<>();
        final List<Supplier<Action>> suppliers = new ArrayList<>();
        final List<String> transparentParts = new ArrayList<>();

        @Override
        public void addRule(ElementSelector elementSelector, String actionClassStr) {
            // Not used by JoranConfiguratorBase – ignore.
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
     * A {@link SanityChecker} implementation that records whether its
     * {@code setContext} and {@code check} methods have been invoked.
     */
    private static class RecordingSanityChecker extends ContextAwareBase implements SanityChecker {

        boolean contextWasSet = false;
        boolean checkWasCalled = false;
        Context receivedContext = null;

        @Override
        public void setContext(Context context) {
            super.setContext(context);
            this.receivedContext = context;
            this.contextWasSet = true;
        }

        @Override
        public void check(Model model) {
            this.checkWasCalled = true;
        }
    }

    @Test
    public void testAddElementSelectorAndActionAssociations() {
        RecordingRuleStore ruleStore = new RecordingRuleStore();
        TestJoranConfigurator configurator = new TestJoranConfigurator();

        configurator.addElementSelectorAndActionAssociations(ruleStore);

        // Expected number of selectors – derived from the source code.
        final int EXPECTED_SELECTORS = 27; // count of addRule calls in the method
        assertEquals("All selectors must be registered", EXPECTED_SELECTORS, ruleStore.selectors.size());

        // Verify that the transparent path parts are exactly the ones added.
        List<String> expectedTransparent = Arrays.asList("if", "then", "else", "sift");
        assertTrue("Transparent path parts must contain 'if', 'then', 'else', 'sift'",
                ruleStore.transparentParts.containsAll(expectedTransparent));

        // Spot‑check a few selectors → the supplied Action type must match the
        // expected concrete class.
        boolean foundIf = false, foundThen = false, foundSift = false;
        for (int i = 0; i < ruleStore.selectors.size(); i++) {
            String selectorString = ruleStore.selectors.get(i).toString();
            Action action = ruleStore.suppliers.get(i).get();

            if ("*/if".equals(selectorString)) {
                assertTrue("*/if must be bound to IfAction", action instanceof IfAction);
                foundIf = true;
            } else if ("*/if/then".equals(selectorString)) {
                assertTrue("*/if/then must be bound to ThenAction", action instanceof ThenAction);
                foundThen = true;
            } else if ("*/appender/sift".equals(selectorString)) {
                assertTrue("*/appender/sift must be bound to SiftAction", action instanceof SiftAction);
                foundSift = true;
            }
        }
        assertTrue("Selector */if must be present", foundIf);
        assertTrue("Selector */if/then must be present", foundThen);
        assertTrue("Selector */appender/sift must be present", foundSift);
    }

    @Test
    public void testPerformCheckInvokesCheckerAndSetsContext() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        RecordingSanityChecker checker = new RecordingSanityChecker();
        Model dummyModel = new Model();

        // give the configurator a context – the checker should receive the same one
        Context ctx = new Context();
        configurator.setContext(ctx);

        configurator.performCheck(checker, dummyModel);

        assertTrue("Checker must have received the context", checker.contextWasSet);
        assertSame("The context passed to the checker must be the configurator's context",
                ctx, checker.receivedContext);
        assertTrue("Checker's check method must have been invoked", checker.checkWasCalled);
    }

    @Test
    public void testSanityCheckDoesNotThrow() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        configurator.setContext(new Context());
        Model model = new Model();

        // The method uses the concrete AppenderWithinAppenderSanityChecker.
        // We only assert that no exception propagates.
        configurator.sanityCheck(model);
    }

    @Test
    public void testSetImplicitRuleSupplierAssignsCorrectSupplier() throws Exception {
        Context ctx = new Context();
        RecordingRuleStore rs = new RecordingRuleStore();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                ctx,
                rs,
                new ElementPath(),
                Collections.emptyList());

        TestJoranConfigurator configurator = new TestJoranConfigurator();
        configurator.setImplicitRuleSupplier(interpreter);

        // The SaxEventInterpreter does not expose the supplier, so we reach
        // into the private field via reflection.
        Field supplierField = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        supplierField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Supplier<Action> supplier = (Supplier<Action>) supplierField.get(interpreter);
        assertNotNull("Implicit action supplier must have been set", supplier);
        Action action = supplier.get();
        assertTrue("The supplier must create an ImplicitModelAction", action instanceof ImplicitModelAction);
    }

    @Test
    public void testGetInterpretationContextReturnsInterpreterContext() throws Exception {
        Context ctx = new Context();
        RecordingRuleStore rs = new RecordingRuleStore();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                ctx,
                rs,
                new ElementPath(),
                Collections.emptyList());

        TestJoranConfigurator configurator = new TestJoranConfigurator();

        // Inject the interpreter into the configurator (the field is defined in
        // GenericXMLConfigurator).  Reflection is used because the field is
        // protected/private.
        Field interpreterField = GenericXMLConfigurator.class.getDeclaredField("saxEventInterpreter");
        interpreterField.setAccessible(true);
        interpreterField.set(configurator, interpreter);

        SaxEventInterpretationContext ic = configurator.getInterpretationContext();
        assertSame("The returned interpretation context must be the one belonging to the interpreter",
                interpreter.getSaxEventInterpretationContext(),
                ic);
    }

    @Test
    public void testBuildModelInterpretationContextInitialisesContext() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        configurator.setContext(new Context());

        // The method should complete without throwing.  It also creates the
        // ModelInterpretationContext, which we can verify is not null.
        configurator.buildModelInterpretationContext();

        assertNotNull("ModelInterpretationContext must be created", configurator.getModelInterpretationContext());
    }

    @Test
    public void testAddModelHandlerAssociationsIsANoOp() {
        // The base implementation does nothing, but we verify that invoking it
        // does not raise an exception.
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        DefaultProcessor processor = new DefaultProcessor(new Context(),
                new ModelInterpretationContext(new Context()));

        configurator.addModelHandlerAssociations(processor);
        // No assertions – the absence of an exception is the success condition.
    }
}
