package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_getRetrospective_Test {

    // -----------------------------------------------------------------------
    private TestListener listener;

    @Mock
    private PrintStream // used only to satisfy the abstract method
    mockPrintStream;

    /**
     * Minimal concrete implementation of {@link OnPrintStreamStatusListenerBase}
     * required for testing the non‑abstract behaviour.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream ps;

        TestListener(PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }
    }

    private static final class CustomCase {

        final long value;

        final String description;

        CustomCase(long value, String description) {
            this.value = value;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh listener for each test.
        listener = new TestListener(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the listener is stopped after each test to avoid side‑effects.
        if (listener.isStarted()) {
            listener.stop();
        }
    }

    // -----------------------------------------------------------------------
    private static Stream<CustomCase> customRetrospectiveProvider() {
        return Stream.of(new CustomCase(0L, "zero is accepted and returned correctly"), new CustomCase(-12345L, "negative values are accepted and returned correctly"), new CustomCase(Long.MAX_VALUE, "Long.MAX_VALUE is accepted and returned correctly"));
    }

    @Test
    void getRetrospective_returnsDefaultValue_whenNotChanged() {
        // given – listener created in set‑up
        // when
        long retrospective = listener.getRetrospective();
        // then
        assertEquals(OnPrintStreamStatusListenerBase.DEFAULT_RETROSPECTIVE, retrospective, "The default retrospective threshold should match the constant defined in the class.");
    }

    @Test
    void getRetrospective_returnsUpdatedValue_afterSetRetrospective() {
        // given
        long newThreshold = 500L;
        listener.setRetrospective(newThreshold);
        // when
        long retrospective = listener.getRetrospective();
        // then
        assertEquals(newThreshold, retrospective, "After calling setRetrospective the getter must return the newly set value.");
    }

    @ParameterizedTest(name = "[{index}] setRetrospective({0}) → {0} ({1})")
    @MethodSource("customRetrospectiveProvider")
    void getRetrospective_returnsCustomValues(CustomCase tc) {
        // given
        listener.setRetrospective(tc.value);
        // when
        long result = listener.getRetrospective();
        // then
        assertEquals(tc.value, result, "After setRetrospective(" + tc.value + ") the getter must return the same value. (" + tc.description + ")");
    }

    // -----------------------------------------------------------------------
    @Test
    void getRetrospective_unchangedAfterStartAndStop() {
        // given – set a non‑default value
        long expected = 500L;
        listener.setRetrospective(expected);
        // when – invoke lifecycle methods
        // may print status messages, but should not modify the field
        listener.start();
        listener.stop();
        // then – the retrospective value must stay the same
        long actual = listener.getRetrospective();
        assertEquals(expected, actual, "Lifecycle methods start() and stop() must not alter the retrospective threshold.");
    }
}
