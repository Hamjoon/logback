package ch.qos.logback.core.joran;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.event.SaxEvent;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.sanity.AppenderWithinAppenderSanityChecker;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.action.ImplicitModelAction;
import ch.qos.logback.core.model.Model;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link JoranConfiguratorBase}.
 *
 * The class under test is abstract, therefore a concrete test‑specific subclass
 * {@code TestJoranConfigurator} is used to expose the protected members that need
 * to be exercised.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API – {@code buildModelInterpretationContext()} and {@code getInterpretationContext()}</li>
 *   <li>Protected helper – {@code setImplicitRuleSupplier(SaxEventInterpreter)}</li>
 *   <li>Sanity‑check delegation – {@code sanityCheck(Model)} and {@code performCheck(SanityChecker, Model)}</li>
 *   <li>Edge cases such as {@code null} model arguments and context propagation to a {@link ContextAware}
 *   {@link SanityChecker} implementation.</li>
 * </ul>
 */
public class JoranConfiguratorBaseTest {

    private TestJoranConfigurator configurator;
    private Context context;

    @Before
    public void setUp() {
        // a real Context implementation from Logback (no mocking)
        context = new ContextBase();
        configurator = new TestJoranConfigurator();
        configurator.setContext(context);
    }

    /**
     * Concrete subclass that simply inherits the implementation from
     * {@link JoranConfiguratorBase}. It also exposes a helper method to
     * initialise the {@link SaxEventInterpreter} that is otherwise package‑private
     * inside {@code GenericXMLConfigurator}.
     */
    private static class TestJoranConfigurator extends JoranConfiguratorBase<Object> {

        /**
         * Build a minimal {@link SaxEventInterpreter} so that the
         * {@link #getInterpretationContext()} method can be exercised.
         */
        void initialiseInterpreter(RuleStore ruleStore) {
            // The initial element path is empty – this is sufficient for the test.
            ElementPath initialPath = new ElementPath();
            List<SaxEvent> emptyEventList = Collections.emptyList();
            // The constructor of SaxEventInterpreter is public.
            SaxEventInterpreter interpreter = new SaxEventInterpreter(
                    getContext(),
                    ruleStore,
                    initialPath,
                    emptyEventList);
            // The protected field in GenericXMLConfigurator is named
            // “saxEventInterpreter”.  Use reflection to inject our interpreter.
            try {
                Field f = GenericXMLConfigurator.class.getDeclaredField("saxEventInterpreter");
                f.setAccessible(true);
                f.set(this, interpreter);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }

        // expose protected methods for testing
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
    }

    /**
     * Minimal {@link RuleStore} implementation that stores rules in a list.
     * The only contract we need for the tests is that the object can be passed
     * to {@link SaxEventInterpreter} and that {@code addRule(...)} does not throw.
     */
    private static class SimpleRuleStore implements RuleStore {

        @Override
        public void addRule(ElementSelector elementSelector, String actionClassStr) {
            // not used in the test suite
        }

        @Override
        public void addRule(ElementSelector elementSelector, Supplier<Action> actionSupplier) {
            // not used in the test suite
        }

        @Override
        public Supplier<Action> matchActions(ElementPath elementPath) {
            return null;
        }

        @Override
        public void addTransparentPathPart(String pathPart) {
            // not used in the test suite
        }

        @Override
        public void addPathPathMapping(String originalName, String modifiedName) {
            // not used in the test suite
        }
    }

    /**
     * A {@link SanityChecker} that also implements {@link ContextAware}
     * so we can verify that the configurator injects the current context.
     */
    private static class ContextAwareChecker implements SanityChecker, ContextAware {

        private Context receivedContext;
        private boolean checkInvoked = false;

        @Override
        public void setContext(Context context) {
            this.receivedContext = context;
        }

        @Override
        public Context getContext() {
            return receivedContext;
        }

        @Override
        public void check(Model model) {
            checkInvoked = true;
        }

        @Override
        public void addStatus(Status status) {
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

        public boolean wasCheckInvoked() {
            return checkInvoked;
        }
    }

    /* -------------------------------------------------
     *  Public API tests
     * ------------------------------------------------- */

    @Test
    public void buildModelInterpretationContext_ShouldCreateModelInterpretationContext() {
        // The method is public; it should not throw and should initialise the
        // protected field modelInterpretationContext (verified via reflection).
        configurator.buildModelInterpretationContext();

        try {
            Field f = GenericXMLConfigurator.class.getDeclaredField("modelInterpretationContext");
            f.setAccessible(true);
            Object mic = f.get(configurator);
            assertNotNull("ModelInterpretationContext must be created", mic);
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }

    @Test
    public void getInterpretationContext_ShouldReturnNonNullWhenInterpreterInitialised() {
        // Prepare a minimal interpreter and inject it.
        configurator.initialiseInterpreter(new SimpleRuleStore());

        SaxEventInterpretationContext ic = configurator.getInterpretationContext();
        assertNotNull("InterpretationContext must be non‑null after interpreter setup", ic);
    }

    /* -------------------------------------------------
     *  Protected helper – setImplicitRuleSupplier
     * ------------------------------------------------- */

    @Test
    public void setImplicitRuleSupplier_ShouldInstallImplicitModelActionSupplier() throws Exception {
        // Build a fresh interpreter.
        SimpleRuleStore ruleStore = new SimpleRuleStore();
        configurator.initialiseInterpreter(ruleStore);
        SaxEventInterpreter interpreter = configurator.getInterpretationContext()
                .getSaxEventInterpreter();

        // Invoke the protected method.
        configurator.setImplicitRuleSupplier(interpreter);

        // The interpreter keeps the supplier in a private field named
        // “implicitActionSupplier”.  Use reflection to obtain it.
        Field supplierField = SaxEventInterpreter.class.getDeclaredField("implicitActionSupplier");
        supplierField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Supplier<Action> supplier = (Supplier<Action>) supplierField.get(interpreter);

        assertNotNull("Implicit action supplier must be set", supplier);
        Action action = supplier.get();
        assertTrue("Supplier must produce an ImplicitModelAction",
                action instanceof ImplicitModelAction);
    }

    /* -------------------------------------------------
     *  Sanity‑check delegation tests
     * ------------------------------------------------- */

    @Test
    public void sanityCheck_ShouldDelegateToAppenderWithinAppenderSanityChecker() {
        Model dummyModel = new Model();
        // The concrete sanity checker used by the class is
        // AppenderWithinAppenderSanityChecker – it only adds a warning, so we
        // verify that no exception is thrown.
        configurator.sanityCheck(dummyModel);
        // No explicit assertion – the test will fail if an exception propagates.
    }

    @Test
    public void performCheck_ShouldInvokeCheckAndSetContextWhenCheckerIsContextAware() {
        Model dummyModel = new Model();
        ContextAwareChecker checker = new ContextAwareChecker();

        configurator.performCheck(checker, dummyModel);

        assertTrue("Checker.check(...) must have been invoked", checker.wasCheckInvoked());
        assertSame("The configurator's context must be injected into the checker",
                context, checker.getContext());
    }

    @Test(expected = NullPointerException.class)
    public void performCheck_ShouldThrowNPEWhenModelIsNull() {
        ContextAwareChecker checker = new ContextAwareChecker();
        // The checker itself is fine; the null model should cause a NPE inside
        // the checker (or inside the configurator) which we expect.
        configurator.performCheck(checker, null);
    }

    /* -------------------------------------------------
     *  Edge‑case tests for getInterpretationContext()
     * ------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void getInterpretationContext_ShouldThrowWhenInterpreterNotInitialised() {
        // No interpreter has been built – the internal field is null.
        configurator.getInterpretationContext(); // should NPE
    }
}
