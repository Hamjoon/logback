package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;

@ExtendWith(MockitoExtension.class)
class TriggeringPolicyBase_isStarted_Test {

    // -----------------------------------------------------------------------
    private TestTriggeringPolicy policy;

    @Mock
    private Context // dependency of ContextAwareBase
    mockContext;

    /**
     * Minimal concrete implementation of {@link TriggeringPolicyBase}
     * required for the isStarted() tests.
     */
    private static class TestTriggeringPolicy extends TriggeringPolicyBase<Object> {

        /**
         * The triggering policy in Logback expects both the file being written
         * and the logging event. For the purpose of these tests the actual
         * logic is irrelevant, so we simply return {@code false}.
         *
         * @param file  the file currently being written (ignored)
         * @param event the logging event (ignored)
         * @return {@code false} always
         */
        @Override
        public boolean isTriggeringEvent(File file, Object event) {
            // Minimal implementation – not relevant for the isStarted() tests
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and inject the mocked Context
        policy = new TestTriggeringPolicy();
        policy.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        policy = null;
    }

    // -----------------------------------------------------------------------
    @Test
    void isStarted_ShouldBeFalse_ByDefault() {
        // GIVEN – a freshly constructed policy (handled in @BeforeEach)
        // WHEN
        boolean started = policy.isStarted();
        // THEN
        assertFalse(started, "Policy should not be started before start() is invoked");
    }

    @Test
    void isStarted_ShouldReturnTrue_AfterStart() {
        // GIVEN
        // policy is freshly constructed
        // WHEN
        policy.start();
        // THEN
        assertTrue(policy.isStarted(), "Policy should be started after invoking start()");
    }

    @Test
    void isStarted_ShouldReturnFalse_AfterStop() {
        // GIVEN
        // ensure it is started first
        policy.start();
        // WHEN
        policy.stop();
        // THEN
        assertFalse(policy.isStarted(), "Policy should not be started after invoking stop()");
    }
}
