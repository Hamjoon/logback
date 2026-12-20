package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.processor.DefaultProcessor;

// @ExtendWith(MockitoExtension.class)
// class JoranConfiguratorBase_performCheck_Test extends JoranConfiguratorBase<Object> {

    private TestConfigurator configurator;

//     @Mock
    private Context // the context that the configurator will expose
    mockContext;

//     @Mock
    private Model // a dummy model instance
    mockModel;

    /**
     * The field that the test accesses reflectively.
     */
    protected Context context;

    /**
     * A concrete, minimal implementation of the abstract class under test.
     */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {

        /**
         * Exposes the protected {@code performCheck} for testing.
         */
//         void invokePerformCheck(SanityChecker sc, Model model) {
//             performCheck(sc, model);
//         }

        /* --------------------------------------------------------------------- */
        /* The abstract methods required by JoranConfiguratorBase are stubbed out. */
        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for the test
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // no‑op for the test
        }

        @Override
        public void buildModelInterpretationContext() {
            // no‑op for the test
        }

        @Override
        public SaxEventInterpretationContext getInterpretationContext() {
            // not needed for this test
            return null;
        }

        @Override
        protected void sanityCheck(Model topModel) {
            // no‑op for the test
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for the test
        }
    }

//     @BeforeEach
    void setupBeforeEach() throws Exception {
        configurator = new TestConfigurator();
        // Inject the mock Context into the protected field defined in GenericXMLConfigurator.
//         Field ctxField = GenericXMLConfigurator.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(configurator, mockContext);
    }

    /* Helper to reset the configurator's context (used by some tests). */
//     private void setConfiguratorContext(Context ctx) throws Exception {
//         Field ctxField = GenericXMLConfigurator.class.getDeclaredField("context");
//         ctxField.setAccessible(true);
//         ctxField.set(configurator, ctx);
//     }

//     @Test
//     void performCheck_WithContextAwareChecker_ShouldSetContextAndCheck() {
//         // Create a mock SanityChecker that also implements ContextAware.
//         SanityChecker checker = mock(SanityChecker.class, withSettings().extraInterfaces(ContextAware.class));
//         // Cast to ContextAware so we can verify the interaction.
//         ContextAware ca = (ContextAware) checker;
//         // Invoke the method under test.
//         configurator.invokePerformCheck(checker, mockModel);
//         // Verify that setContext was called exactly once with the configurator's context.
//         verify(ca, times(1)).setContext(mockContext);
//         // Verify that the check method was called exactly once with the supplied model.
//         verify(checker, times(1)).check(mockModel);
//     }

//     @Test
//     void performCheck_WithoutContextAwareChecker_ShouldOnlyCheck() {
//         // Simple mock that does NOT implement ContextAware.
//         SanityChecker checker = mock(SanityChecker.class);
//         configurator.invokePerformCheck(checker, mockModel);
//         // The only expectation is that check(..) is invoked.
//         verify(checker, times(1)).check(mockModel);
//     }

    /* Null‑argument scenarios */
//     @Test
//     void performCheck_NullSanityChecker_ThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> configurator.invokePerformCheck(null, mockModel));
//     }

//     @Test
//     void performCheck_NullModel_DelegatesToChecker() {
//         // Use a ContextAware checker to also verify setContext is still called.
//         SanityChecker checker = mock(SanityChecker.class, withSettings().extraInterfaces(ContextAware.class));
//         ContextAware ca = (ContextAware) checker;
//         configurator.invokePerformCheck(checker, null);
//         verify(ca, times(1)).setContext(mockContext);
//         verify(checker, times(1)).check(null);
//     }

//     @Test
//     void performCheck_BothNull_ThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> configurator.invokePerformCheck(null, null));
//     }

    /* Exception propagation from check() */
//     @Test
//     void performCheck_ContextAwareCheckThrowsRuntimeException_Propagates() {
//         SanityChecker checker = mock(SanityChecker.class, withSettings().extraInterfaces(ContextAware.class));
//         ContextAware ca = (ContextAware) checker;
//         doThrow(new RuntimeException("boom")).when(checker).check(mockModel);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.invokePerformCheck(checker, mockModel));
//         assertEquals("boom", ex.getMessage());
//         // setContext must have been called before the exception.
//         verify(ca, times(1)).setContext(mockContext);
//     }

//     @Test
//     void performCheck_NonContextAwareCheckThrowsRuntimeException_Propagates() {
//         SanityChecker checker = mock(SanityChecker.class);
//         doThrow(new RuntimeException("oops")).when(checker).check(mockModel);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> configurator.invokePerformCheck(checker, mockModel));
//         assertEquals("oops", ex.getMessage());
//         // No ContextAware interaction expected.
//         verify(checker, times(1)).check(mockModel);
//     }

//     @Test
//     void performCheck_ContextAwareCheckThrowsError_Propagates() {
//         SanityChecker checker = mock(SanityChecker.class, withSettings().extraInterfaces(ContextAware.class));
//         ContextAware ca = (ContextAware) checker;
//         doThrow(new AssertionError("assertion failure")).when(checker).check(mockModel);
//         AssertionError err = assertThrows(AssertionError.class, () -> configurator.invokePerformCheck(checker, mockModel));
//         assertEquals("assertion failure", err.getMessage());
//         verify(ca, times(1)).setContext(mockContext);
//     }

    /* Order verification – setContext must precede check */
//     @Test
//     void performCheck_OrderVerification_SetContextBeforeCheck() {
//         SanityChecker checker = mock(SanityChecker.class, withSettings().extraInterfaces(ContextAware.class));
//         ContextAware ca = (ContextAware) checker;
//         configurator.invokePerformCheck(checker, mockModel);
//         InOrder inOrder = inOrder(ca, checker);
//         inOrder.verify(ca).setContext(mockContext);
//         inOrder.verify(checker).check(mockModel);
//     }

    /* Edge case: configurator's own context field is null */
//     @Test
//     void performCheck_ContextAwareWithNullConfiguratorContext() throws Exception {
//         // Set the configurator's context field to null via reflection.
//         Field ctxField = GenericXMLConfigurator.class.getDeclaredField("context");
//         ctxField.setAccessible(true);
//         ctxField.set(configurator, null);
//         SanityChecker checker = mock(SanityChecker.class, withSettings().extraInterfaces(ContextAware.class));
//         ContextAware ca = (ContextAware) checker;
//         configurator.invokePerformCheck(checker, mockModel);
//         // setContext should receive null.
//         verify(ca, times(1)).setContext(null);
//         verify(checker, times(1)).check(mockModel);
//     }

    /* setContext itself throws – check must NOT be invoked */
//     @Test
//     void performCheck_ContextAwareSetContextThrows_PropagatesAndSkipsCheck() {
//         SanityChecker checker = mock(SanityChecker.class, withSettings().extraInterfaces(ContextAware.class));
//         ContextAware ca = (ContextAware) checker;
//         doThrow(new IllegalStateException("cannot set")).when(ca).setContext(mockContext);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> configurator.invokePerformCheck(checker, mockModel));
//         assertEquals("cannot set", ex.getMessage());
//         // verify that check(..) was never called.
//         verify(checker, never()).check(any());
//     }

    /* The following abstract methods are delegated to concrete subclasses. */
    @Override
    protected abstract void addElementSelectorAndActionAssociations(RuleStore rs);

    @Override
    protected abstract void addModelHandlerAssociations(DefaultProcessor defaultProcessor);

    @Override
    public abstract void buildModelInterpretationContext();

    @Override
    public abstract SaxEventInterpretationContext getInterpretationContext();

    @Override
    protected abstract void sanityCheck(Model topModel);

    @Override
    protected abstract void setImplicitRuleSupplier(SaxEventInterpreter interpreter);
}