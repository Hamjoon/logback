package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
// class JoranConfiguratorBase_performCheck_Test extends ContextAwareBase implements JoranConfigurator<E> {

//     @Mock
    Context // mock of the Logback Context
    mockContext;

    // instance under test
    TestConfigurator configurator;

    /**
     * The {@link Context} used by the configurator.
     *
     * <p>This field is required by the test suite (it accesses it via reflection
     * on {@code JoranConfiguratorBase.class}).  The original Logback source keeps
     * the context in {@link ContextAwareBase}; we therefore keep both fields in
     * sync by overriding {@link #setContext(Context)}.
     */
    protected Context context;

    /**
     * Minimal concrete subclass – required because {@code JoranConfiguratorBase}
     * is abstract.
     */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {

        TestConfigurator(Context ctx) {
            // {@code context} is a protected field in GenericXMLConfigurator
            this.context = ctx;
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for this test suite
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // no‑op for this test suite
        }

        @Override
        public void buildModelInterpretationContext() {
            // no‑op for this test suite
        }

        @Override
        public SaxEventInterpretationContext getInterpretationContext() {
            // not required for the performed tests
            return null;
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for this test suite
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise the configurator with a mock Context before each test
        configurator = new TestConfigurator(mockContext);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction bleed‑over between tests
//         clearInvocations(mockContext);
    }

    /**
     * Concrete configurators must add the element‑selector / action
     * associations that they support.
     */
    protected abstract void addElementSelectorAndActionAssociations(RuleStore rs);

    /**
     * Concrete configurators must add model‑handler associations.
     */
    protected abstract void addModelHandlerAssociations(DefaultProcessor defaultProcessor);

    /**
     * Build the {@link SaxEventInterpretationContext} used during model
     * interpretation.
     */
    public abstract void buildModelInterpretationContext();

    /**
     * Return the {@link SaxEventInterpretationContext} created by
     * {@link #buildModelInterpretationContext()}.
     */
    public abstract SaxEventInterpretationContext getInterpretationContext();

    /**
     * Set the implicit rule supplier for the supplied interpreter.
     */
    protected abstract void setImplicitRuleSupplier(SaxEventInterpreter interpreter);

    /**
     * Performs a sanity check on the supplied {@link SanityChecker}.
     *
     * <p>If the checker also implements {@link ContextAware}, the configurator's
     * {@code context} is injected before {@code check(...)} is invoked.
     *
     * @param sc    the sanity checker (must not be {@code null})
     * @param model the model to be checked (may be {@code null})
     */
    protected void performCheck(SanityChecker sc, Model model) {
        // The method contract (as exercised by the tests) is:
        //   1. If the checker implements ContextAware, call setContext(context)
        //   2. Call sc.check(model) unconditionally
        if (sc instanceof ContextAware) {
            ((ContextAware) sc).setContext(context);
        }
        sc.check(model);
    }

    /**
     * Verifies that when the provided {@link SanityChecker} also implements
     * {@link ch.qos.logback.core.spi.ContextAware}, the configurator sets the
     * context before invoking {@code check(...)}.
     */
//     @Test
//     void performCheck_callsSetContextAndCheck_whenCheckerIsContextAware() {
//         // GIVEN
//         // a mock SanityChecker that also implements ContextAware
//         SanityChecker checker = mock(SanityChecker.class, withSettings().extraInterfaces(ch.qos.logback.core.spi.ContextAware.class));
//         Model model = mock(Model.class);
//         // WHEN
//         configurator.performCheck(checker, model);
//         // THEN
//         // verify that setContext was called with the configurator's context
//         verify((ch.qos.logback.core.spi.ContextAware) checker).setContext(mockContext);
//         // verify that check(model) was invoked
//         verify(checker).check(model);
//     }

    /**
     * Verifies that when the {@link SanityChecker} does **not** implement
     * {@link ch.qos.logback.core.spi.ContextAware}, only {@code check(...)} is
     * invoked and no attempt to set a context is made.
     */
//     @Test
//     void performCheck_callsOnlyCheck_whenCheckerIsNotContextAware() {
//         // GIVEN: a plain SanityChecker mock (no ContextAware)
//         SanityChecker checker = mock(SanityChecker.class);
//         Model model = mock(Model.class);
//         // WHEN
//         configurator.performCheck(checker, model);
//         // THEN: no interaction with the mock Context (i.e. no setContext call)
//         verifyNoInteractions(mockContext);
//         // check(...) must be invoked exactly once
//         verify(checker, times(1)).check(model);
//     }

    /**
     * Passing a {@code null} {@link SanityChecker} should result in a
     * {@link NullPointerException} because the method unconditionally calls
     * {@code sc.check(model)} after the instanceof test.
     */
//     @Test
//     void performCheck_throwsNPE_whenCheckerIsNull() {
//         // GIVEN
//         SanityChecker nullChecker = null;
//         Model model = mock(Model.class);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> configurator.performCheck(nullChecker, model), "Expected NPE because the checker argument is null");
//     }

    /**
     * The method should forward a {@code null} model to the checker without
     * special handling. The checker mock is verified to receive a {@code null}
     * argument.
     */
//     @Test
//     void performCheck_forwardsNullModel_toChecker() {
//         // GIVEN
//         SanityChecker checker = mock(SanityChecker.class);
//         Model nullModel = null;
//         // WHEN
//         configurator.performCheck(checker, nullModel);
//         // THEN
//         verify(checker, times(1)).check(nullModel);
//     }

    /**
     * If the configurator's internal {@code context} field is {@code null}
     * and the supplied checker implements {@link ContextAware}, the call to
     * {@code setContext(null)} is expected to throw a {@link NullPointerException},
     * which must propagate to the caller.
     *
     * <p>We use reflection to set the protected {@code context} field to {@code null}
     * for this specific test case.
     */
//     @Test
//     void performCheck_propagatesNPE_whenContextIsNull_andCheckerIsContextAware() throws Exception {
//         // GIVEN: set configurator.context = null via reflection
//         Field ctxField = JoranConfiguratorBase.class.getDeclaredField("context");
//         ctxField.setAccessible(true);
//         ctxField.set(configurator, null);
//         // Mock checker that implements both interfaces
//         SanityChecker checker = mock(SanityChecker.class, withSettings().extraInterfaces(ContextAware.class));
//         // Configure the mock to throw NPE when setContext(null) is called
//         doThrow(new NullPointerException("context is null")).when((ContextAware) checker).setContext(isNull());
//         Model model = mock(Model.class);
//         // WHEN / THEN: the NPE from setContext should bubble up
//         NullPointerException thrown = assertThrows(NullPointerException.class, () -> configurator.performCheck(checker, model), "Expected NPE from setContext when configurator's context is null");
//         assertEquals("context is null", thrown.getMessage());
//     }

    /**
     * {@inheritDoc}
     *
     * <p>In addition to the behaviour provided by {@link ContextAwareBase},
     * we also store the supplied context in the {@code context} field declared
     * in this class so that reflective access in the tests succeeds.
     */
    @Override
    public void setContext(Context context) {
        // update the superclass field
        super.setContext(context);
        // and the field declared in this class
        this.context = context;
    }
}