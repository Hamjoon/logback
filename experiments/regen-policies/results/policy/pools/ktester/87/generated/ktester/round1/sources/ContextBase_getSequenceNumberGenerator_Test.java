package ch.qos.logback.core;

import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_getSequenceNumberGenerator_Test {

    private ContextBase context;

    /**
     * Holds arbitrary objects stored in the context.
     */
//     private final Map<String, Object> objectMap = new HashMap<>();

    /**
     * The optional {@link SequenceNumberGenerator} supplied by the user.
     */
    private SequenceNumberGenerator sequenceNumberGenerator;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initializes internal maps.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC; not strictly required.
        context = null;
    }

    @Test
    void defaultSequenceNumberGeneratorIsNull() {
        // GIVEN a freshly created ContextBase
        // WHEN we query the generator
        SequenceNumberGenerator generator = context.getSequenceNumberGenerator();
        // THEN it should be null because none has been set yet
        assertNull(generator, "SequenceNumberGenerator should be null by default");
    }

    @Test
    void setAndGetSequenceNumberGenerator(@Mock SequenceNumberGenerator mockGenerator) {
        // GIVEN a mock SequenceNumberGenerator
        // WHEN we set it on the context
        context.setSequenceNumberGenerator(mockGenerator);
        // AND retrieve it back
        SequenceNumberGenerator retrieved = context.getSequenceNumberGenerator();
        // THEN the retrieved instance should be the same mock we set
        assertSame(mockGenerator, retrieved, "Retrieved generator should be the same instance that was set");
    }

    /**
     * --------------------------------------------------------------
     *  Group: after resetting to null
     *  --------------------------------------------------------------
     */
    @Test
    void setGeneratorToNullResultsInNullReturn(@Mock SequenceNumberGenerator mockGenerator) {
        // GIVEN a previously set generator
        context.setSequenceNumberGenerator(mockGenerator);
        assertNotNull(context.getSequenceNumberGenerator(), "Pre‑condition: generator must be non‑null after setting");
        // WHEN we set the generator to null
        context.setSequenceNumberGenerator(null);
        // THEN getSequenceNumberGenerator() must return null
        assertNull(context.getSequenceNumberGenerator(), "Generator should be null after being set to null");
    }

    /**
     * --------------------------------------------------------------
     *  Group: multiple calls consistency
     *  --------------------------------------------------------------
     */
    @Test
    void repeatedCallsReturnSameInstance(@Mock SequenceNumberGenerator mockGenerator) {
        // GIVEN a generator set once
        context.setSequenceNumberGenerator(mockGenerator);
        // WHEN we call getSequenceNumberGenerator() multiple times
        SequenceNumberGenerator firstCall = context.getSequenceNumberGenerator();
        SequenceNumberGenerator secondCall = context.getSequenceNumberGenerator();
        SequenceNumberGenerator thirdCall = context.getSequenceNumberGenerator();
        // THEN each call returns the identical object (reference equality)
        assertAll(() -> assertSame(mockGenerator, firstCall, "First call should return the set instance"), () -> assertSame(firstCall, secondCall, "Second call should return the same instance as first"), () -> assertSame(secondCall, thirdCall, "Third call should return the same instance as second"));
    }

    /**
     * --------------------------------------------------------------
     *  Group: overwrite existing generator
     *  --------------------------------------------------------------
     */
    @Test
    void overwriteGeneratorReturnsMostRecent(@Mock SequenceNumberGenerator firstGenerator, @Mock SequenceNumberGenerator secondGenerator) {
        // GIVEN a first generator
        context.setSequenceNumberGenerator(firstGenerator);
        assertSame(firstGenerator, context.getSequenceNumberGenerator(), "Pre‑condition: first generator must be stored");
        // WHEN a second generator is set
        context.setSequenceNumberGenerator(secondGenerator);
        // THEN the context should now return the second generator
        assertSame(secondGenerator, context.getSequenceNumberGenerator(), "Context must return the most recently set generator");
    }

    /**
     * --------------------------------------------------------------
     *  Group: interaction with reset()
     *  --------------------------------------------------------------
     */
    @Test
    void resetClearsSequenceNumberGenerator(@Mock SequenceNumberGenerator mockGenerator) {
        // GIVEN a generator set on the context
        context.setSequenceNumberGenerator(mockGenerator);
        assertNotNull(context.getSequenceNumberGenerator(), "Pre‑condition: generator must be present before reset");
        // WHEN reset() is invoked
        context.reset();
        // THEN the generator should be cleared (null)
        assertNull(context.getSequenceNumberGenerator(), "SequenceNumberGenerator should be null after reset()");
    }

//     @Override
//     public Object getObject(String key) {
//         return objectMap.get(key);
//     }

//     @Override
//     public void putObject(String key, Object value) {
//         objectMap.put(key, value);
//     }

//     @Override
//     public void removeObject(String key) {
//         objectMap.remove(key);
//     }

//     @Override
//     public Map<String, Object> getCopyOfObjectMap() {
//         // Return an unmodifiable snapshot – useful for callers that need a safe view.
//         return Collections.unmodifiableMap(new HashMap<>(objectMap));
//     }

//     @Override
//     public SequenceNumberGenerator getSequenceNumberGenerator() {
//         return sequenceNumberGenerator;
//     }

//     @Override
//     public void setSequenceNumberGenerator(SequenceNumberGenerator generator) {
//         this.sequenceNumberGenerator = generator;
//     }

    /**
     * Clears all stored objects and also resets the {@link SequenceNumberGenerator}
     * to {@code null}.  The original Logback implementation also clears other
     * internal state (status manager, life‑cycle listeners, etc.), but those
     * are irrelevant for the current test suite.
     */
//     @Override
//     public void reset() {
//         objectMap.clear();
//         sequenceNumberGenerator = null;
//         // If the real implementation had more state to clear, it would be done here.
//     }
}