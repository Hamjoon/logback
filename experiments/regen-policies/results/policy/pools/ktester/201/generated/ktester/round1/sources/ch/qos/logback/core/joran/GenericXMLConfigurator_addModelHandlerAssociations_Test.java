package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_addModelHandlerAssociations_Test {

    /**
     * A mock {@link Context} required by {@link DefaultProcessor}.
     */
    @Mock
    Context mockContext;

    /**
     * A mock {@link ModelInterpretationContext} required by {@link DefaultProcessor}.
     */
    @Mock
    ModelInterpretationContext mockMic;

    /**
     * Instance of the concrete test configurator.
     */
    TestConfigurator configurator;

    /**
     * A dummy {@link DefaultProcessor} used as the method argument.
     */
    DefaultProcessor defaultProcessor;

    /**
     * Minimal concrete implementation of {@link GenericXMLConfigurator} required for testing.
     *
     * <p>The abstract methods are implemented as no‑ops because the behaviour under test
     * does not depend on them.</p>
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op for test purposes.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op for test purposes.
        }

        /**
         * Public wrapper that forwards to the protected method under test.
         *
         * @param processor the {@link DefaultProcessor} to be passed to the protected method
         */
        void callAddModelHandlerAssociations(DefaultProcessor processor) {
            addModelHandlerAssociations(processor);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete configurator and the DefaultProcessor.
        configurator = new TestConfigurator();
        // required by ContextAwareBase
        configurator.setContext(mockContext);
        defaultProcessor = new DefaultProcessor(mockContext, mockMic);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset references to help GC and avoid cross‑test contamination.
        configurator = null;
        defaultProcessor = null;
    }

    @Test
    void addModelHandlerAssociations_executesWithoutException() {
        // The method under test is protected; we call the public wrapper defined in TestConfigurator.
        assertDoesNotThrow(() -> configurator.callAddModelHandlerAssociations(defaultProcessor));
    }

    @Test
    void addModelHandlerAssociations_doesNotAlterProcessorContext() {
        // Capture the context before the call.
        Context before = defaultProcessor.getContext();
        configurator.callAddModelHandlerAssociations(defaultProcessor);
        // The method should not replace the context; it must remain the same instance.
        assertSame(before, defaultProcessor.getContext(), "DefaultProcessor's context should remain unchanged after addModelHandlerAssociations");
    }

    @Test
    void addModelHandlerAssociations_nullArgument_completesSilently() {
        // Verify that a null argument does not cause a NullPointerException or any other exception.
        assertDoesNotThrow(() -> configurator.callAddModelHandlerAssociations(null));
    }

    @Test
    void addModelHandlerAssociations_mockProcessor_noInteraction() {
        // Create a Mockito mock of DefaultProcessor.
        DefaultProcessor mockProcessor = Mockito.mock(DefaultProcessor.class);
        // Invoke the method.
        assertDoesNotThrow(() -> configurator.callAddModelHandlerAssociations(mockProcessor));
        // Verify that the mock was not interacted with (empty implementation).
        Mockito.verifyNoInteractions(mockProcessor);
    }

    @Test
    void addModelHandlerAssociations_repeatedInvocations_areIdempotent() {
        // Call the method twice with the same non‑null processor.
        assertDoesNotThrow(() -> configurator.callAddModelHandlerAssociations(defaultProcessor));
        assertDoesNotThrow(() -> configurator.callAddModelHandlerAssociations(defaultProcessor));
    }

    @Test
    void addModelHandlerAssociations_concurrentInvocations_doNotThrow() throws InterruptedException {
        // Number of parallel threads.
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(() -> {
                try {
                    // Each thread gets its own DefaultProcessor instance.
                    DefaultProcessor threadProcessor = new DefaultProcessor(mockContext, mockMic);
                    // wait for the go‑signal
                    startLatch.await();
                    configurator.callAddModelHandlerAssociations(threadProcessor);
                } catch (Throwable t) {
                    // Propagate any exception so the test can fail.
                    throw new RuntimeException(t);
                } finally {
                    doneLatch.countDown();
                }
            }));
        }
        // Release all threads at once.
        startLatch.countDown();
        // Wait for all to finish (with a reasonable timeout).
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
        // Ensure no future completed exceptionally.
        for (Future<?> f : futures) {
            assertDoesNotThrow(() -> f.get(), "A thread threw an exception during concurrent execution");
        }
        executor.shutdownNow();
    }

    @Test
    void addModelHandlerAssociations_subclassOfDefaultProcessor_isHandled() {
        // Anonymous subclass that overrides toString() – just to prove subclassing works.
        DefaultProcessor subclassProcessor = new DefaultProcessor(mockContext, mockMic) {

            @Override
            public String toString() {
                return "custom";
            }
        };
        // Verify that the method accepts the subclass without throwing.
        assertDoesNotThrow(() -> configurator.callAddModelHandlerAssociations(subclassProcessor));
        // Ensure the overridden behavior is still observable after the call.
        assertEquals("custom", subclassProcessor.toString(), "Subclass behavior (toString) must remain unchanged after invocation");
    }
}
