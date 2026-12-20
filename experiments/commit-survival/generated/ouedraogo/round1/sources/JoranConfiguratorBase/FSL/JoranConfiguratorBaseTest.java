package ch.qos.logback.core.joran;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.TimestampModel;


import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Test suite for {@link JoranConfiguratorBase}.
 */
public class JoranConfiguratorBaseTest {

    /**
     * Concrete subclass that simply delegates to {@link JoranConfiguratorBase}
     * implementations. This allows us to instantiate the abstract class.
     */
    private static class TestJoranConfigurator extends JoranConfiguratorBase<Object> {
        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // Use the real implementation from the base class.
            super.addElementSelectorAndActionAssociations(rs);
        }
    }

    /**
     * Simple {@link RuleStore} implementation that records calls made by
     * {@link JoranConfiguratorBase#addElementSelectorAndActionAssociations(RuleStore)}.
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
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        public void addTransparentPathPart(String pathPart) {
            transparentParts.add(pathPart);
        }
    }

    /**
     * Simple {@link SanityChecker} that records whether {@code check} was invoked.
     */
    private static class RecordingSanityChecker extends ContextAwareBase implements SanityChecker {

        boolean checked = false;
        Model modelSeen = null;

        @Override
        public void check(Model model) {
            this.checked = true;
            this.modelSeen = model;
        }
    }

    /**
     * Subclass of {@link DefaultProcessor} that records handler registrations.
     */
    private static class RecordingProcessor extends DefaultProcessor {

        final List<Class<? extends Model>> registeredModelClasses = new ArrayList<>();
        final List<ModelHandlerFactoryMethod> registeredFactories = new ArrayList<>();

        public RecordingProcessor(ContextAware context, ModelInterpretationContext mic) {
            super(context, mic);
        }

        @Override
        public void addHandler(Class<? extends Model> modelClass,
                               ModelHandlerFactoryMethod modelFactoryMethod) {
            registeredModelClasses.add(modelClass);
            registeredFactories.add(modelFactoryMethod);
        }
    }

    @Test
    public void testAddElementSelectorAndActionAssociations_registersAllRulesAndTransparentParts() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        RecordingRuleStore ruleStore = new RecordingRuleStore();

        configurator.addElementSelectorAndActionAssociations(ruleStore);

        // Expected number of rules (see source code – 21 distinct addRule calls)
        assertEquals("Wrong number of rule selectors registered", 21, ruleStore.selectors.size());

        // Verify a few representative selectors are present
        List<String> selectorStrings = new ArrayList<>();
        for (ElementSelector es : ruleStore.selectors) {
            selectorStrings.add(es.toString());
        }
        assertTrue("Missing selector for */variable", selectorStrings.contains("*/variable"));
        assertTrue("Missing selector for configuration/import", selectorStrings.contains("configuration/import"));
        assertTrue("Missing selector for */if/then", selectorStrings.contains("*/if/then"));
        assertTrue("Missing selector for */appender/sift", selectorStrings.contains("*/appender/sift"));

        // Verify transparent path parts
        List<String> expectedTransparent = List.of("if", "then", "else", "sift");
        assertEquals("Transparent path parts differ", expectedTransparent, ruleStore.transparentParts);
    }

    @Test
    public void testPerformCheck_setsContextAndInvokesCheck() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();
        RecordingSanityChecker checker = new RecordingSanityChecker();
        Model dummyModel = new Model();

        // No context is set on the configurator (null is acceptable)
        configurator.performCheck(checker, dummyModel);

        assertTrue("SanityChecker.check(...) was not invoked", checker.checked);
        assertSame("Model passed to check(...) is not the expected instance", dummyModel, checker.modelSeen);
    }

    @Test
    public void testGetInterpretationContext_returnsNonNullContextAfterConfiguration() throws Exception {
        // Minimal valid XML for a Logback configuration
        String xml = "<configuration></configuration>";
        ByteArrayInputStream input = new ByteArrayInputStream(xml.getBytes("UTF-8"));

        TestJoranConfigurator configurator = new TestJoranConfigurator();
        configurator.doConfigure(input); // triggers full configuration pipeline

        SaxEventInterpretationContext ctx = configurator.getInterpretationContext();
        assertNotNull("Interpretation context should not be null after configuration", ctx);
    }

    @Test
    public void testAddModelHandlerAssociations_registersAllModelHandlers() {
        TestJoranConfigurator configurator = new TestJoranConfigurator();

        // ContextAware and ModelInterpretationContext are not needed for the
        // verification of handler registration; we can safely pass null.
        RecordingProcessor processor = new RecordingProcessor(null, null);

        configurator.addModelHandlerAssociations(processor);

        // Expected model classes (see source – 15 addHandler calls)
        List<Class<? extends Model>> expected = List.of(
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

        assertEquals("Number of model handlers registered differs", expected.size(),
                processor.registeredModelClasses.size());

        for (Class<? extends Model> cls : expected) {
            assertTrue("Handler for model class " + cls.getSimpleName() + " was not registered",
                    processor.registeredModelClasses.contains(cls));
        }
    }

    @Test
    public void testSetImplicitRuleSupplier_assignsImplicitActionSupplier() throws Exception {
        // Build a minimal RuleStore required by the interpreter
        RecordingRuleStore ruleStore = new RecordingRuleStore();

        // Empty element path and no events – we only need the interpreter instance
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                null,               // no Context needed for this test
                ruleStore,
                new ElementPath(),
                new ArrayList<SaxEvent>()
        );

        TestJoranConfigurator configurator = new TestJoranConfigurator();
        configurator.setImplicitRuleSupplier(interpreter);

        // Verify that the interpreter now holds a supplier that creates an ImplicitModelAction
        // (the supplier is not directly accessible, so we invoke it via reflection)
        java.lang.reflect.Field supplierField = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        supplierField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Supplier<Action> supplier = (Supplier<Action>) supplierField.get(interpreter);
        assertNotNull("Implicit action supplier should have been set", supplier);
        Action action = supplier.get();
        assertEquals("Implicit action supplier should produce an ImplicitModelAction",
                ImplicitModelAction.class, action.getClass());
    }
}
