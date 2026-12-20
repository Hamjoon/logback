package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class AbstractDiscriminator_start_Test {

    /**
     * Concrete instance used in the tests.
     */
    private AbstractDiscriminator<String> discriminator;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of AbstractDiscriminator.
        discriminator = new AbstractDiscriminator<String>() {

            @Override
            public String getDiscriminatingValue(String event) {
                // For the purpose of these lifecycle tests the implementation is irrelevant.
                return null;
            }

            @Override
            public String getKey() {
                // The key is also irrelevant for lifecycle testing; return a dummy value.
                return "dummyKey";
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference; not strictly required but keeps the pattern consistent.
        discriminator = null;
    }

    @Test
    void start_shouldMarkDiscriminatorAsStarted() {
        // Given: a freshly created discriminator (not started)
        assertFalse(discriminator.isStarted(), "Discriminator should be not started before start()");
        // When: start() is invoked
        discriminator.start();
        // Then: isStarted() must return true
        assertTrue(discriminator.isStarted(), "Discriminator should be started after start()");
    }

    @Test
    void start_calledMultipleTimes_shouldRemainStarted() {
        // Given: start() called once
        discriminator.start();
        assertTrue(discriminator.isStarted(), "Discriminator should be started after first start()");
        // When: start() is called again
        discriminator.start();
        // Then: the state must still be started (idempotent)
        assertTrue(discriminator.isStarted(), "Discriminator should remain started after subsequent start()");
    }

    @Test
    void start_shouldNotThrowAnyException() {
        // When/Then: start() must complete without throwing
        assertDoesNotThrow(() -> discriminator.start(), "Calling start() should not throw any exception");
    }

    @Test
    void isStarted_beforeStart_returnsFalse() {
        // Verify the default state of a newly created discriminator.
        assertFalse(discriminator.isStarted(), "Newly instantiated discriminator must report isStarted() == false");
    }

    @Test
    void isStarted_afterStart_returnsTrue() {
        // When start() is invoked
        discriminator.start();
        // Then isStarted() should reflect the updated state.
        assertTrue(discriminator.isStarted(), "After start() is called, isStarted() must return true");
    }
}
