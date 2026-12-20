package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_setRetrospective_Test {

    private TestListener listener;

    private ByteArrayOutputStream baos;

    /**
     * Simple concrete implementation used only for testing.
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

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a dummy PrintStream – the listener does not write in these tests,
        // but the abstract contract requires a non‑null stream.
        baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        listener = new TestListener(ps);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the stream to release the underlying byte array.
        // in case the listener started any lifecycle resources
        listener.stop();
        listener = null;
        try {
            baos.close();
        } catch (Exception ignored) {
        }
    }

    /**
     * Supplies arguments for {@link #setRetrospectiveSingleCall(long, long)}.
     */
    private static Stream<Arguments> singleCallRetrospectiveProvider() {
        return Stream.of(// boundary case at lower limit
        Arguments.of(0L, 0L), // typical positive value
        Arguments.of(12345L, 12345L), // negative value – method does not validate, should be stored as‑is
        Arguments.of(-1L, -1L), // maximum long value – ensure no overflow occurs
        Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE));
    }

    @Test
    void defaultRetrospectiveIsDefinedByConstant() {
        // The default value is defined in the abstract class as DEFAULT_RETROSPECTIVE = 300.
        long expectedDefault = OnPrintStreamStatusListenerBase.DEFAULT_RETROSPECTIVE;
        assertEquals(expectedDefault, listener.getRetrospective(), "The default retrospective threshold should match the constant value.");
    }

    @Test
    void setRetrospectiveUpdatesInternalThreshold() {
        long newThreshold = 1_234L;
        listener.setRetrospective(newThreshold);
        assertEquals(newThreshold, listener.getRetrospective(), "After invoking setRetrospective, getRetrospective should return the new value.");
    }

    /**
     * Parameterized test that covers the single‑call scenarios:
     * <ul>
     *   <li>zero (lower boundary)</li>
     *   <li>typical positive value</li>
     *   <li>negative value (no validation performed)</li>
     *   <li>Long.MAX_VALUE (upper boundary)</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] setRetrospective({0}) → expect {1}")
    @MethodSource("singleCallRetrospectiveProvider")
    void setRetrospectiveSingleCall(long input, long expected) {
        listener.setRetrospective(input);
        assertEquals(expected, listener.getRetrospective(), () -> "After setRetrospective(" + input + "), getRetrospective should return " + expected);
    }

    /**
     * Verify that multiple invocations overwrite the previous value.
     * The test mimics the JSON case where two different values are set sequentially.
     */
    @Test
    void setRetrospectiveMultipleCalls_LastValueWins() {
        // first call
        listener.setRetrospective(100L);
        assertEquals(100L, listener.getRetrospective(), "After first setRetrospective(100), getter should return 100.");
        // second call – should overwrite the first
        listener.setRetrospective(200L);
        assertEquals(200L, listener.getRetrospective(), "After second setRetrospective(200), getter should return 200 (last value wins).");
    }
}
