package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_getRetrospective_Test {

    private static final long CUSTOM_RETROSPECTIVE = 1_234L;

    // Mocked PrintStream required by the abstract method getPrintStream()
    @Mock
    private PrintStream mockPrintStream;

    // Concrete implementation of the abstract class for testing
    private TestListener listener;

    /**
     * Simple concrete subclass providing the abstract {@code getPrintStream()} implementation.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream printStream;

        TestListener(PrintStream printStream) {
            this.printStream = printStream;
        }

        @Override
        protected PrintStream getPrintStream() {
            return printStream;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        listener = new TestListener(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – helps GC in long test suites.
        listener = null;
    }

    @Test
    void getRetrospective_returnsDefaultValue() {
        // given – a freshly constructed listener (setup in @BeforeEach)
        // when
        long retrospective = listener.getRetrospective();
        // then
        assertEquals(OnPrintStreamStatusListenerBase.DEFAULT_RETROSPECTIVE, retrospective, "The default retrospective threshold should match the constant defined in the class.");
    }

    @Test
    void getRetrospective_returnsValueAfterSetRetrospective() {
        // given
        listener.setRetrospective(CUSTOM_RETROSPECTIVE);
        // when
        long retrospective = listener.getRetrospective();
        // then
        assertEquals(CUSTOM_RETROSPECTIVE, retrospective, "After invoking setRetrospective, getRetrospective should return the newly set value.");
    }

    /**
     * Parameterized test covering edge‑case values for the retrospective threshold:
     * <ul>
     *   <li>zero – a legitimate value that should be returned unchanged.</li>
     *   <li>negative – the class does not validate input, so the negative value must be returned as‑is.</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] setRetrospective({0}) → expected {0}")
    @CsvSource({ "0,   0", "-500, -500" })
    void getRetrospective_returnsConfiguredEdgeValues(long setValue, long expected) {
        // given
        listener.setRetrospective(setValue);
        // when
        long actual = listener.getRetrospective();
        // then
        assertEquals(expected, actual, () -> "After setRetrospective(" + setValue + "), getRetrospective should return " + expected);
    }
}
