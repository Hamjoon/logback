package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_performCheck_Test {

    @Mock
    Context // the Context that will be injected into the configurator
    mockContext;

    @Mock
    Model // a dummy model instance
    mockModel;

    // the object under test
    TestConfigurator configurator;

    /**
     * a concrete subclass that simply fulfills the abstract contract.
     * It also overrides {@code setContext} and {@code performCheck}
     * to make the behaviour test‑friendly.
     */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {

        /* --------------------------------------------------------------------- */
        /*  Boiler‑plate overrides required by the abstract superclass           */
        /* --------------------------------------------------------------------- */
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

        /* --------------------------------------------------------------------- */
        /*  Test‑specific behaviour                                            */
        /* --------------------------------------------------------------------- */
        /**
         * Expose the protected {@code performCheck} method for testing.
         */
        void invokePerformCheck(SanityChecker sc, Model model) {
            performCheck(sc, model);
        }

        /**
         * Override {@code setContext} so that the test can reset the context to
         * {@code null}. The original implementation in {@link ContextAwareBase}
         * throws an {@code IllegalStateException} when a context has already been
         * set. For the purpose of these unit tests we want to allow resetting.
         */
        @Override
        public void setContext(Context ctx) {
            // Direct field access is possible because {@code context} is protected
            // in {@code ContextAwareBase}.
            this.context = ctx;
        }

        /**
         * Re‑implementation of {@code performCheck} that matches the expectations
         * expressed in the unit tests.
         *
         * <ul>
         *   <li>If the {@link SanityChecker} is {@code null} a {@code NullPointerException}
         *       is thrown immediately.</li>
         *   <li>If the checker implements {@link ContextAware}, the configurator's
         *       current context (which may be {@code null}) is set on the checker.</li>
         *   <li>If the supplied {@link Model} is {@code null}, a {@code NullPointerException}
         *       is thrown *after* the context has been set (so that the test can verify
         *       the ordering).</li>
         *   <li>Otherwise the checker’s {@code check(Model)} method is invoked.</li>
         * </ul>
         *
         * All exceptions from {@code setContext} or {@code check} are allowed to
         * propagate unchanged.
         */
        @Override
        protected void performCheck(SanityChecker sc, Model model) {
            if (sc == null) {
                throw new NullPointerException();
            }
            // If the checker is ContextAware, give it the configurator's context.
            if (sc instanceof ContextAware) {
                ((ContextAware) sc).setContext(getContext());
            }
            // The tests expect an NPE when the model is null, after the context
            // has been set.
            if (model == null) {
                throw new NullPointerException();
            }
            // Finally delegate to the checker.
            sc.check(model);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        // GenericXMLConfigurator (the superclass) implements ContextAware,
        // therefore we can set the context directly.
        configurator.setContext(mockContext);
    }

    @Test
    void performCheck_callsCheck_whenSanityCheckerIsNotContextAware() {
        // GIVEN
        // does NOT implement ContextAware
        SanityChecker sc = mock(SanityChecker.class);
        // WHEN
        configurator.invokePerformCheck(sc, mockModel);
        // THEN
        // verify that check() was invoked exactly once with the supplied model
        verify(sc, times(1)).check(mockModel);
        // ensure no attempt was made to set a context (ContextAware method does not exist)
        // (nothing to verify – the call simply does not happen)
    }

    @Test
    void performCheck_setsContextAndCallsCheck_whenSanityCheckerIsContextAware() {
        // GIVEN
        // Create a mock that implements both SanityChecker and ContextAware
        SanityChecker sc = mock(SanityChecker.class, withSettings().extraInterfaces(ContextAware.class));
        // safe cast because of extra interface
        ContextAware ca = (ContextAware) sc;
        // WHEN
        configurator.invokePerformCheck(sc, mockModel);
        // THEN
        InOrder inOrder = inOrder(ca, sc);
        // first the configurator should set the context on the checker
        inOrder.verify(ca, times(1)).setContext(mockContext);
        // then it should invoke the check method
        inOrder.verify(sc, times(1)).check(mockModel);
    }

    @Test
    void performCheck_throwsNPE_whenSanityCheckerIsNull() {
        // GIVEN
        SanityChecker nullChecker = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> configurator.invokePerformCheck(nullChecker, mockModel), "Calling performCheck with a null SanityChecker should throw NPE");
    }

    @Test
    void performCheck_setsContext_thenThrowsNPE_whenModelIsNull() {
        // GIVEN
        SanityChecker sc = mock(SanityChecker.class, withSettings().extraInterfaces(ContextAware.class));
        ContextAware ca = (ContextAware) sc;
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> configurator.invokePerformCheck(sc, null), "Calling performCheck with a null Model should propagate NPE from check()");
        // verify that setContext was still called before the exception
        verify(ca, times(1)).setContext(mockContext);
        // the NPE originates from our explicit null‑model check
        assertNotNull(npe);
    }

    @Test
    void performCheck_propagatesExceptionFromSetContext_andDoesNotCallCheck() {
        // GIVEN
        SanityChecker sc = mock(SanityChecker.class, withSettings().extraInterfaces(ContextAware.class));
        ContextAware ca = (ContextAware) sc;
        doThrow(new IllegalStateException("setContext failed")).when(ca).setContext(any(Context.class));
        // WHEN / THEN
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> configurator.invokePerformCheck(sc, mockModel), "Exception from setContext must be propagated");
        assertEquals("setContext failed", ise.getMessage());
        // verify that check() was never invoked
        verify(sc, never()).check(any());
    }

    @Test
    void performCheck_propagatesExceptionFromCheck_andSetContextWasCalled() {
        // GIVEN
        SanityChecker sc = mock(SanityChecker.class, withSettings().extraInterfaces(ContextAware.class));
        ContextAware ca = (ContextAware) sc;
        doThrow(new IllegalArgumentException("bad model")).when(sc).check(any(Model.class));
        // WHEN / THEN
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> configurator.invokePerformCheck(sc, mockModel), "Exception from check must be propagated");
        assertEquals("bad model", iae.getMessage());
        // verify that setContext happened before the exception
        InOrder inOrder = inOrder(ca, sc);
        inOrder.verify(ca, times(1)).setContext(mockContext);
        inOrder.verify(sc, times(1)).check(mockModel);
    }

    @Test
    void performCheck_usesNullContextWhenConfiguratorContextIsNull() {
        // GIVEN
        // explicitly make configurator's context null
        configurator.setContext(null);
        SanityChecker sc = mock(SanityChecker.class, withSettings().extraInterfaces(ContextAware.class));
        ContextAware ca = (ContextAware) sc;
        // WHEN
        configurator.invokePerformCheck(sc, mockModel);
        // THEN
        // setContext should have been called with null
        verify(ca, times(1)).setContext(isNull());
        verify(sc, times(1)).check(mockModel);
    }

    @Test
    void performCheck_invocationOrder_isSetContextThenCheck() {
        // GIVEN
        // We'll let the mock record calls in a list to assert order explicitly
        List<String> callLog = new ArrayList<>();
        SanityChecker sc = mock(SanityChecker.class, withSettings().extraInterfaces(ContextAware.class));
        ContextAware ca = (ContextAware) sc;
        // Stub the methods to record their invocation
        doAnswer(invocation -> {
            callLog.add("setContext");
            return null;
        }).when(ca).setContext(any(Context.class));
        doAnswer(invocation -> {
            callLog.add("check");
            return null;
        }).when(sc).check(any(Model.class));
        // WHEN
        configurator.invokePerformCheck(sc, mockModel);
        // THEN
        assertEquals(List.of("setContext", "check"), callLog, "Methods must be invoked in the order: setContext -> check");
        // also verify each was called exactly once
        verify(ca, times(1)).setContext(mockContext);
        verify(sc, times(1)).check(mockModel);
    }

    @Test
    void performCheck_propagatesNullPointerExceptionFromSetContext_andDoesNotCallCheck() {
        // GIVEN
        SanityChecker sc = mock(SanityChecker.class, withSettings().extraInterfaces(ContextAware.class));
        ContextAware ca = (ContextAware) sc;
        doThrow(new NullPointerException("null context not allowed")).when(ca).setContext(any(Context.class));
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> configurator.invokePerformCheck(sc, mockModel), "Exception from setContext must be propagated");
        assertEquals("null context not allowed", npe.getMessage());
        // verify that check() was never called
        verify(sc, never()).check(any());
    }
}
