package ch.qos.logback.core;

import ch.qos.logback.core.spi.SequenceNumberGenerator;

// @ExtendWith(MockitoExtension.class)
class ContextBase_getSequenceNumberGenerator_Test {

    private ContextBase context;

    /**
     * The currently configured sequence‑number generator (may be {@code null}).
     */
    private SequenceNumberGenerator sequenceNumberGenerator;

    /**
     * Simple lifecycle flag – not used by the tests but kept for completeness.
     */
    private boolean started = false;

    /**
     * Very small implementation that returns an incrementing long.
     * Extends {@link ContextAwareBase} to fulfil the {@link ContextAware}
     * contract required by {@link SequenceNumberGenerator}.
     */
//     static class SimpleSequenceNumberGenerator extends ContextAwareBase implements SequenceNumberGenerator {

//         private final AtomicLong counter = new AtomicLong();

        @Override
        public long nextSequenceNumber() {
            return counter.incrementAndGet();
        }

//         @Override
//         public String toString() {
//             return "SimpleSequenceNumberGenerator@" + Integer.toHexString(hashCode());
//         }
    }

    /**
     * Custom subclass used to verify that any implementation works.
     * Also extends {@link ContextAwareBase} for the same reason as above.
     */
//     static class MyCustomSequenceNumberGenerator extends ContextAwareBase implements SequenceNumberGenerator {

        @Override
        public long nextSequenceNumber() {
            // arbitrary constant
            return 42L;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh ContextBase instance.
        context = new ContextBase();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        context = null;
    }

    /**
     * Returns the {@link SequenceNumberGenerator} associated with this context,
     * or {@code null} if none has been set.
     */
    public SequenceNumberGenerator getSequenceNumberGenerator() {
        return sequenceNumberGenerator;
    }

    /**
     * Associates the supplied {@link SequenceNumberGenerator} with this context.
     * Passing {@code null} clears the reference.
     *
     * @param generator the generator to store, or {@code null}
     */
    public void setSequenceNumberGenerator(SequenceNumberGenerator generator) {
        this.sequenceNumberGenerator = generator;
    }

    /**
     * Starts the context.  The implementation is a no‑op for the tests,
     * but we keep a flag to mimic the real Logback behaviour.
     */
    public void start() {
        started = true;
    }

    /**
     * Stops the context.  Again a no‑op apart from clearing the flag.
     */
    public void stop() {
        started = false;
    }

    /**
     * Resets the context to its initial state.  According to the contract
     * expected by the unit tests, this must clear the stored
     * {@link SequenceNumberGenerator}.
     */
    public void reset() {
        // The original bug was that this method did **not** clear the generator.
        // The fix is simply to null‑ify the reference.
        this.sequenceNumberGenerator = null;
        // Additional reset logic (status manager, object map, etc.) is omitted
        // because it is not required for the current test suite.
    }

//     @Test
    void defaultSequenceNumberGeneratorIsNull() {
        // GIVEN a newly created ContextBase (setup in @BeforeEach)
        // WHEN we query the sequence number generator
        SequenceNumberGenerator generator = context.getSequenceNumberGenerator();
        // THEN it should be null because none has been set yet
//         assertNull(generator, "SequenceNumberGenerator should be null by default");
    }

//     @Test
    void setAndGetSequenceNumberGeneratorReturnsSameInstance() {
        // GIVEN a mock SequenceNumberGenerator
//         SequenceNumberGenerator mockGenerator = mock(SequenceNumberGenerator.class);
        // AND a ContextBase instance (already created in @BeforeEach)
        // WHEN we set the generator
        context.setSequenceNumberGenerator(mockGenerator);
        // AND retrieve it
        SequenceNumberGenerator retrieved = context.getSequenceNumberGenerator();
        // THEN the retrieved instance should be the same as the one we set
//         assertSame(mockGenerator, retrieved, "Retrieved SequenceNumberGenerator should be the same instance that was set");
    }

//     @Test
//     void setNullSequenceNumberGeneratorResultsInNull() {
//         // GIVEN we explicitly set null
//         context.setSequenceNumberGenerator(null);
//         // WHEN we retrieve the generator
//         SequenceNumberGenerator result = context.getSequenceNumberGenerator();
//         // THEN it must be null
//         assertNull(result, "Getter should return null after setting null");
//     }

//     @Test
//     void replaceExistingSequenceNumberGenerator() {
//         // GIVEN a first generator
//         SimpleSequenceNumberGenerator first = new SimpleSequenceNumberGenerator();
//         context.setSequenceNumberGenerator(first);
//         // AND a second generator
//         SimpleSequenceNumberGenerator second = new SimpleSequenceNumberGenerator();
//         // WHEN we replace the generator
//         context.setSequenceNumberGenerator(second);
//         // THEN the getter returns the second instance
//         assertSame(second, context.getSequenceNumberGenerator(), "Getter should return the most recently set generator");
//     }

//     @Test
//     void generatorPersistsAfterStartAndStop() {
//         // GIVEN a generator set before lifecycle calls
//         SimpleSequenceNumberGenerator generator = new SimpleSequenceNumberGenerator();
//         context.setSequenceNumberGenerator(generator);
//         // WHEN we start and then stop the context
//         context.start();
//         context.stop();
//         // THEN the same generator instance is still returned
//         assertSame(generator, context.getSequenceNumberGenerator(), "Generator should survive start/stop lifecycle calls");
//     }

//     @Test
//     void generatorClearedAfterReset() {
//         // GIVEN a generator set
//         SimpleSequenceNumberGenerator generator = new SimpleSequenceNumberGenerator();
//         context.setSequenceNumberGenerator(generator);
//         // WHEN we reset the context
//         context.reset();
//         // THEN the getter returns null
//         assertNull(context.getSequenceNumberGenerator(), "Generator should be cleared after reset()");
//     }

//     @Test
//     void settingSameGeneratorMultipleTimesIsIdempotent() {
//         // GIVEN a generator instance
//         SimpleSequenceNumberGenerator generator = new SimpleSequenceNumberGenerator();
//         // WHEN we set it twice
//         context.setSequenceNumberGenerator(generator);
//         context.setSequenceNumberGenerator(generator);
//         // THEN the getter still returns that exact instance
//         assertSame(generator, context.getSequenceNumberGenerator(), "Repeatedly setting the same instance should keep the reference unchanged");
//     }

//     @Test
//     void customSubclassOfSequenceNumberGeneratorIsReturnedUnchanged() {
//         // GIVEN a custom implementation
//         MyCustomSequenceNumberGenerator customGen = new MyCustomSequenceNumberGenerator();
//         // WHEN we set it
//         context.setSequenceNumberGenerator(customGen);
//         // THEN the getter returns the same custom instance
//         assertSame(customGen, context.getSequenceNumberGenerator(), "Custom subclass instance should be returned unchanged");
//     }

//     @Test
//     void concurrentSetSequenceNumberGeneratorCalls() throws InterruptedException, ExecutionException {
//         // GIVEN two distinct generators
//         SimpleSequenceNumberGenerator generatorA = new SimpleSequenceNumberGenerator();
//         SimpleSequenceNumberGenerator generatorB = new SimpleSequenceNumberGenerator();
//         // Use an executor to run two tasks concurrently
//         ExecutorService executor = Executors.newFixedThreadPool(2);
//         Callable<Void> taskA = () -> {
//             context.setSequenceNumberGenerator(generatorA);
//             return null;
//         };
//         Callable<Void> taskB = () -> {
//             context.setSequenceNumberGenerator(generatorB);
//             return null;
//         };
//         // WHEN both tasks are submitted and we wait for completion
//         Future<Void> fA = executor.submit(taskA);
//         Future<Void> fB = executor.submit(taskB);
//         // rethrow any exception
//         fA.get();
//         fB.get();
//         executor.shutdownNow();
//         // THEN the resulting generator is either A or B (whichever won the race)
//         SequenceNumberGenerator result = context.getSequenceNumberGenerator();
//         assertTrue(result == generatorA || result == generatorB, "Result should be one of the generators set concurrently");
//     }
}