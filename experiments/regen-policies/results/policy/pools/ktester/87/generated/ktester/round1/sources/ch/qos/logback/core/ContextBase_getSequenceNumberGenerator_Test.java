package ch.qos.logback.core;

import ch.qos.logback.core.spi.SequenceNumberGenerator;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class ContextBase_getSequenceNumberGenerator_Test {

    private ContextBase context;

    /**
     * The optional {@link SequenceNumberGenerator} supplied by the user.
     */
    private SequenceNumberGenerator sequenceNumberGenerator;

    /**
     * Holds arbitrary objects stored in the context.
     */
    private final Map<String, Object> objectMap = new HashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initializes internal maps.
        context = new ContextBase();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC; not strictly required.
        context = null;
    }

    public Object getObject(String key) {
        return objectMap.get(key);
    }

    public void putObject(String key, Object value) {
        objectMap.put(key, value);
    }

    public void removeObject(String key) {
        objectMap.remove(key);
    }

    public Map<String, Object> getCopyOfObjectMap() {
        // Return an unmodifiable snapshot – useful for callers that need a safe view.
        return Collections.unmodifiableMap(new HashMap<>(objectMap));
    }

    /**
     * Returns the {@link SequenceNumberGenerator} currently associated with
     * this context, or {@code null} if none has been set.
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
     * Clears all stored objects and also resets the {@link SequenceNumberGenerator}
     * to {@code null}.  The real Logback implementation also clears other
     * internal state (status manager, life‑cycle listeners, etc.), but those
     * are irrelevant for the current test suite.
     */
    public void reset() {
        objectMap.clear();
        sequenceNumberGenerator = null;
        // Additional state clearing would happen here in the full implementation.
    }

//     @Test
//     void defaultSequenceNumberGeneratorIsNull() {
//         // GIVEN a freshly created ContextBase
//         // WHEN we query the generator
//         SequenceNumberGenerator generator = context.getSequenceNumberGenerator();
//         // THEN it should be null because none has been set yet
//         assertNull(generator, "SequenceNumberGenerator should be null by default");
//     }

//     @Test
//     void setAndGetSequenceNumberGenerator(@Mock SequenceNumberGenerator mockGenerator) {
//         // GIVEN a mock SequenceNumberGenerator
//         // WHEN we set it on the context
//         context.setSequenceNumberGenerator(mockGenerator);
//         // AND retrieve it back
//         SequenceNumberGenerator retrieved = context.getSequenceNumberGenerator();
//         // THEN the retrieved instance should be the same mock we set
//         assertSame(mockGenerator, retrieved, "Retrieved generator should be the same instance that was set");
//     }

    /**
     * --------------------------------------------------------------
     *  Group: after resetting to null
     *  --------------------------------------------------------------
     */
//     @Test
//     void setGeneratorToNullResultsInNullReturn(@Mock SequenceNumberGenerator mockGenerator) {
//         // GIVEN a previously set generator
//         context.setSequenceNumberGenerator(mockGenerator);
//         assertNotNull(context.getSequenceNumberGenerator(), "Pre‑condition: generator must be non‑null after setting");
//         // WHEN we set the generator to null
//         context.setSequenceNumberGenerator(null);
//         // THEN getSequenceNumberGenerator() must return null
//         assertNull(context.getSequenceNumberGenerator(), "Generator should be null after being set to null");
//     }

    /**
     * --------------------------------------------------------------
     *  Group: multiple calls consistency
     *  --------------------------------------------------------------
     */
//     @Test
//     void repeatedCallsReturnSameInstance(@Mock SequenceNumberGenerator mockGenerator) {
//         // GIVEN a generator set once
//         context.setSequenceNumberGenerator(mockGenerator);
//         // WHEN we call getSequenceNumberGenerator() multiple times
//         SequenceNumberGenerator firstCall = context.getSequenceNumberGenerator();
//         SequenceNumberGenerator secondCall = context.getSequenceNumberGenerator();
//         SequenceNumberGenerator thirdCall = context.getSequenceNumberGenerator();
//         // THEN each call returns the identical object (reference equality)
//         assertAll(() -> assertSame(mockGenerator, firstCall, "First call should return the set instance"), () -> assertSame(firstCall, secondCall, "Second call should return the same instance as first"), () -> assertSame(secondCall, thirdCall, "Third call should return the same instance as second"));
//     }

    /**
     * --------------------------------------------------------------
     *  Group: overwrite existing generator
     *  --------------------------------------------------------------
     */
//     @Test
//     void overwriteGeneratorReturnsMostRecent(@Mock SequenceNumberGenerator firstGenerator, @Mock SequenceNumberGenerator secondGenerator) {
//         // GIVEN a first generator
//         context.setSequenceNumberGenerator(firstGenerator);
//         assertSame(firstGenerator, context.getSequenceNumberGenerator(), "Pre‑condition: first generator must be stored");
//         // WHEN a second generator is set
//         context.setSequenceNumberGenerator(secondGenerator);
//         // THEN the context should now return the second generator
//         assertSame(secondGenerator, context.getSequenceNumberGenerator(), "Context must return the most recently set generator");
//     }

    /**
     * --------------------------------------------------------------
     *  Group: interaction with reset()
     *  --------------------------------------------------------------
     */
//     @Test
//     void resetClearsSequenceNumberGenerator(@Mock SequenceNumberGenerator mockGenerator) {
//         // GIVEN a generator set on the context
//         context.setSequenceNumberGenerator(mockGenerator);
//         assertNotNull(context.getSequenceNumberGenerator(), "Pre‑condition: generator must be present before reset");
//         // WHEN reset() is invoked
//         context.reset();
//         // THEN the generator should be cleared (null)
//         assertNull(context.getSequenceNumberGenerator(), "SequenceNumberGenerator should be null after reset()");
//     }
}