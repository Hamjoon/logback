package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_getInterpretationContext_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    SaxEventInterpreter mockInterpreter;

    @Mock
    SaxEventInterpretationContext mockInterpretationContext;

    // ----- Object under test ------------------------------------------------
    TestJoranConfiguratorBase configurator;

    /**
     * Minimal concrete subclass of {@link JoranConfiguratorBase} that allows us
     * to inject a {@link SaxEventInterpreter} mock.
     */
    static class TestJoranConfiguratorBase extends JoranConfiguratorBase<Object> {

        TestJoranConfiguratorBase(SaxEventInterpreter interpreter) {
            // The field {@code saxEventInterpreter} is protected in the
            // superclass hierarchy, so we can assign it directly.
            this.saxEventInterpreter = interpreter;
        }

        // The abstract methods from the super‑class hierarchy are implemented
        // with no‑op bodies because they are not relevant for this test.
        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // no‑op
        }

        @Override
        public void buildModelInterpretationContext() {
            // no‑op
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op
        }
        // The remaining protected methods (performCheck, sanityCheck, etc.)
        // are inherited unchanged.
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default create a configurator with a non‑null interpreter mock.
        configurator = new TestJoranConfiguratorBase(mockInterpreter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interference between tests.
        clearInvocations(mockInterpreter, mockInterpretationContext);
    }

    // ----- Tests -------------------------------------------------------------
    @Test
    void getInterpretationContext_returnsContextFromInterpreter() {
        // GIVEN – the interpreter is stubbed to return a specific context
        when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockInterpretationContext);
        // WHEN – the method under test is invoked
        SaxEventInterpretationContext result = configurator.getInterpretationContext();
        // THEN – the returned object is exactly the one supplied by the mock
        assertSame(mockInterpretationContext, result, "The interpretation context should be delegated from the SaxEventInterpreter");
        // Verify interaction
        verify(mockInterpreter, times(1)).getSaxEventInterpretationContext();
        verifyNoMoreInteractions(mockInterpreter);
    }

    /**
     * Error handling – the protected field {@code saxEventInterpreter} is null.
     * Expect a {@link NullPointerException} because the method dereferences the
     * field.
     */
    @Test
    void getInterpretationContext_nullInterpreter_throwsNPE() {
        // GIVEN a configurator whose interpreter field is deliberately left null
        configurator = new TestJoranConfiguratorBase(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, configurator::getInterpretationContext, "Calling getInterpretationContext() with a null interpreter should throw NPE");
    }

    /**
     * Edge case – interpreter returns {@code null}. The getter should simply
     * propagate the null value.
     */
    @Test
    void getInterpretationContext_interpreterReturnsNull_returnsNull() {
        // GIVEN
        when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(null);
        // WHEN
        SaxEventInterpretationContext result = configurator.getInterpretationContext();
        // THEN
        assertNull(result, "The method should return null when the interpreter returns null");
        verify(mockInterpreter, times(1)).getSaxEventInterpretationContext();
    }

    /**
     * Multiple invocations – the same instance must be returned each time.
     */
    @Test
    void getInterpretationContext_multipleCalls_returnSameInstance() {
        // GIVEN
        when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockInterpretationContext);
        // WHEN
        SaxEventInterpretationContext first = configurator.getInterpretationContext();
        SaxEventInterpretationContext second = configurator.getInterpretationContext();
        // THEN
        assertSame(first, second, "Both calls should return the identical context instance");
        verify(mockInterpreter, times(2)).getSaxEventInterpretationContext();
    }

    /**
     * Exception propagation – the interpreter throws a generic {@link RuntimeException}.
     */
    @Test
    void getInterpretationContext_interpreterThrowsRuntimeException_propagates() {
        // GIVEN
        RuntimeException ex = new RuntimeException("boom");
        when(mockInterpreter.getSaxEventInterpretationContext()).thenThrow(ex);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, configurator::getInterpretationContext);
        assertSame(ex, thrown, "The original RuntimeException should be propagated unchanged");
    }

    /**
     * Exception propagation – the interpreter throws {@link IllegalStateException}.
     */
    @Test
    void getInterpretationContext_interpreterThrowsIllegalStateException_propagates() {
        // GIVEN
        IllegalStateException ex = new IllegalStateException("illegal state");
        when(mockInterpreter.getSaxEventInterpretationContext()).thenThrow(ex);
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, configurator::getInterpretationContext);
        assertSame(ex, thrown);
    }

    /**
     * Exception propagation – the interpreter throws {@link IllegalArgumentException}.
     */
    @Test
    void getInterpretationContext_interpreterThrowsIllegalArgumentException_propagates() {
        // GIVEN
        IllegalArgumentException ex = new IllegalArgumentException("bad argument");
        when(mockInterpreter.getSaxEventInterpretationContext()).thenThrow(ex);
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, configurator::getInterpretationContext);
        assertSame(ex, thrown);
    }

    /**
     * Exception propagation – the interpreter throws an {@link AssertionError}
     * (an {@link Error}, not an {@link Exception}).
     */
    @Test
    void getInterpretationContext_interpreterThrowsAssertionError_propagates() {
        // GIVEN
        AssertionError err = new AssertionError("assertion failed");
        when(mockInterpreter.getSaxEventInterpretationContext()).thenThrow(err);
        // WHEN / THEN
        AssertionError thrown = assertThrows(AssertionError.class, configurator::getInterpretationContext);
        assertSame(err, thrown);
    }

    /**
     * Exception propagation – the interpreter throws {@link UnsupportedOperationException}.
     */
    @Test
    void getInterpretationContext_interpreterThrowsUnsupportedOperationException_propagates() {
        // GIVEN
        UnsupportedOperationException ex = new UnsupportedOperationException("unsupported");
        when(mockInterpreter.getSaxEventInterpretationContext()).thenThrow(ex);
        // WHEN / THEN
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, configurator::getInterpretationContext);
        assertSame(ex, thrown);
    }

    /**
     * Exception propagation – the interpreter throws {@link NullPointerException}
     * from inside its method (different from the NPE caused by a null field).
     */
    @Test
    void getInterpretationContext_interpreterThrowsInnerNPE_propagates() {
        // GIVEN
        NullPointerException ex = new NullPointerException("inner NPE");
        when(mockInterpreter.getSaxEventInterpretationContext()).thenThrow(ex);
        // WHEN / THEN
        NullPointerException thrown = assertThrows(NullPointerException.class, configurator::getInterpretationContext);
        assertSame(ex, thrown);
    }

    /**
     * Concurrent access – multiple threads invoke the getter simultaneously.
     * All threads must receive the same non‑null context instance and no
     * exceptions should be thrown.
     */
    @Test
    void getInterpretationContext_concurrentAccess_allThreadsReceiveSameInstance() throws Exception {
        // GIVEN
        when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockInterpretationContext);
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Callable<SaxEventInterpretationContext>> tasks = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            tasks.add(() -> configurator.getInterpretationContext());
        }
        // WHEN
        List<Future<SaxEventInterpretationContext>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        // THEN
        for (Future<SaxEventInterpretationContext> f : futures) {
            assertSame(mockInterpretationContext, f.get(), "Each thread should receive the identical context instance");
        }
        // The interpreter should have been called at most once per thread, but we
        // cannot guarantee ordering; we only verify that it was called at least once.
        verify(mockInterpreter, atLeastOnce()).getSaxEventInterpretationContext();
    }

    /**
     * Lazy initialization – the interpreter is set after the configurator has been
     * constructed. The getter should use the newly assigned interpreter.
     */
    @Test
    void getInterpretationContext_lazyInterpreterAssignment_returnsContext() throws Exception {
        // GIVEN a configurator created without an interpreter
        configurator = new TestJoranConfiguratorBase(null);
        // Use reflection (or direct protected access) to set the interpreter later
        Field field = JoranConfiguratorBase.class.getDeclaredField("saxEventInterpreter");
        field.setAccessible(true);
        field.set(configurator, mockInterpreter);
        when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockInterpretationContext);
        // WHEN
        SaxEventInterpretationContext result = configurator.getInterpretationContext();
        // THEN
        assertSame(mockInterpretationContext, result, "After lazy assignment, the getter should return the context from the new interpreter");
        verify(mockInterpreter, times(1)).getSaxEventInterpretationContext();
    }
}