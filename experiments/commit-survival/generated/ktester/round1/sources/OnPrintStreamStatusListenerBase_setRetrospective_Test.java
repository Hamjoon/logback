package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.OutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_setRetrospective_Test {

    private OnPrintStreamStatusListenerBase listener;

    /**
     * Simple concrete implementation of the abstract base class for testing purposes.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        @Override
        protected PrintStream getPrintStream() {
            // Use a no‑op PrintStream so that no real I/O occurs during the test.
            return new PrintStream(OutputStream.nullOutputStream());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        listener = new TestListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        listener = null;
    }

    /**
     * Supplies the different retrospective values together with a short description.
     * The description is not used directly in the test method but helps documentation
     * and future maintenance.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> retrospectiveValuesProvider() {
        return Stream.of(// default value
        org.junit.jupiter.params.provider.Arguments.of(300L), // zero is allowed
        org.junit.jupiter.params.provider.Arguments.of(0L), // negative value
        org.junit.jupiter.params.provider.Arguments.of(-10L), // large positive value
        org.junit.jupiter.params.provider.Arguments.of(1234567890123L), // small positive value
        org.junit.jupiter.params.provider.Arguments.of(1L));
    }

    @Test
    void setRetrospective_updatesRetrospectiveThreshold() {
        // given: the default retrospective threshold defined in the base class
        assertEquals(300L, listener.getRetrospective(), "Default retrospective threshold should be 300");
        // when: a new retrospective value is set
        long newThreshold = 1_234L;
        listener.setRetrospective(newThreshold);
        // then: the listener reports the updated value via the public getter
        assertEquals(newThreshold, listener.getRetrospective(), "Retrospective threshold should be updated to the value supplied to setRetrospective");
    }

    /**
     * Verify that the default retrospective threshold is correctly reported before any
     * call to {@code setRetrospective}.
     */
    @Test
    void defaultRetrospective_is300() {
        assertEquals(300L, listener.getRetrospective(), "Default retrospective threshold should be 300");
    }
}
