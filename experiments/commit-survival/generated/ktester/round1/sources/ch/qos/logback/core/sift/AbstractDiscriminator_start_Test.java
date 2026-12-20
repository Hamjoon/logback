package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AbstractDiscriminator_start_Test {

    /**
     * Concrete instance of the abstract class under test.
     */
    private AbstractDiscriminator<Object> discriminator;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass; only the abstract methods are implemented.
        discriminator = new AbstractDiscriminator<Object>() {

            /**
             * The discriminator key – not relevant for these lifecycle tests,
             * but the method must return a {@code String}.
             */
            @Override
            public String getKey() {
                return "dummy-key";
            }

            /**
             * Returns the discriminating value for the supplied event.
             * For the purpose of these tests the value is irrelevant, so we
             * simply return {@code null}.
             *
             * @return {@code null} (a {@code String} value)
             */
            @Override
            public String getDiscriminatingValue(Object event) {
                return null;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        discriminator = null;
    }

    @Test
    @DisplayName("start() should set started flag to true")
    void start_setsStartedFlag() {
        // Given: a freshly created discriminator (started flag defaults to false)
        assertFalse(discriminator.isStarted(), "Pre‑condition: discriminator should not be started before calling start()");
        // When: start() is invoked
        discriminator.start();
        // Then: the started flag must be true
        assertTrue(discriminator.isStarted(), "After calling start(), discriminator must be marked as started");
    }

    /**
     * Verify that a freshly created discriminator reports not started.
     */
    @Test
    @DisplayName("isStarted() returns false before start()")
    void shouldNotBeStartedInitially() {
        // Pre‑condition: the discriminator must be in the not‑started state.
        assertFalse(discriminator.isStarted(), "A newly instantiated discriminator should report isStarted() == false");
    }

    /**
     * Verify that calling {@code start()} repeatedly does not unset the flag.
     *
     * @param repetitions how many times to invoke {@code start()}
     */
    @ParameterizedTest(name = "start() called {0} times should leave isStarted() == true")
    @ValueSource(ints = { 2, 3, 5, 10 })
    @DisplayName("start() is idempotent")
    void start_isIdempotent(int repetitions) {
        // Call start() the requested number of times.
        for (int i = 0; i < repetitions; i++) {
            discriminator.start();
        }
        // The flag must be true after any number of calls.
        assertTrue(discriminator.isStarted(), "After calling start() " + repetitions + " times, isStarted() must remain true");
    }
}
