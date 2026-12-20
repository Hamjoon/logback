package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addInfo_2_Test {

    private TestDynamicConverter converter;

    @Mock
    private ContextAwareBase // mock for the internal ContextAwareBase instance
    mockCab;

    /**
     * A minimal concrete implementation of the abstract {@link DynamicConverter}.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // No conversion needed for the addInfo test.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh converter instance before each test.
        converter = new TestDynamicConverter();
        // Replace the default ContextAwareBase with a Mockito mock.
        // The field `cab` has package‑private visibility, therefore it is directly accessible
        // from this test class (which resides in the same package).
        converter.cab = mockCab;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental cross‑test interference.
        converter = null;
    }

    /**
     * All cases where the converter is in its default (not‑started) state.
     */
    private static Stream<Arguments> provideStandardCases() {
        return Stream.of(// normal non‑null message & throwable
        Arguments.of("Normal operation message", new IllegalArgumentException("invalid argument")), // message with null throwable
        Arguments.of("Message with null throwable", null), // null message with non‑null throwable
        Arguments.of(null, new RuntimeException("runtime error")), // both parameters null
        Arguments.of(null, null), // empty string message
        Arguments.of("", null), // very long message (5 KB)
        Arguments.of("A".repeat(5000), null), // message containing newline and tab characters
        Arguments.of("Line1\n\tLine2", new Exception("cause")), // Unicode emoji in the message
        Arguments.of("Unicode test \uD83D\uDE00", null), // chained exception (outer with inner cause)
        Arguments.of("Chained exception", new IllegalArgumentException("outer", new NullPointerException("inner"))), // raw format‑specifier string
        Arguments.of("%d items processed", null), // message when the converter has never been started
        Arguments.of("Not started message", null));
    }

    /**
     * Case where {@code stop()} is called before {@code addInfo}.
     */
    private static Stream<Arguments> provideAfterStopCases() {
        return Stream.of(Arguments.of("Message after stop", new IllegalStateException("stopped")));
    }

    @Test
    void addInfo_delegatesToContextAwareBase() {
        // GIVEN
        String expectedMessage = "test message";
        RuntimeException expectedException = new RuntimeException("test exception");
        // WHEN
        converter.addInfo(expectedMessage, expectedException);
        // THEN
        // Verify that the call was delegated to the mocked ContextAwareBase instance.
        verify(mockCab, times(1)).addInfo(expectedMessage, expectedException);
        // Ensure no other interactions occurred.
        verifyNoMoreInteractions(mockCab);
    }

    /**
     * Verify that {@code addInfo} forwards the exact arguments to the mocked
     * {@link ContextAwareBase} instance for a wide range of input combinations.
     */
    @ParameterizedTest(name = "[{index}] msg={0}, ex={1}")
    @MethodSource("provideStandardCases")
    void addInfo_delegatesCorrectly(String msg, Throwable ex) {
        // Reset mock to ensure a clean verification for each invocation.
        reset(mockCab);
        // WHEN
        converter.addInfo(msg, ex);
        // THEN
        verify(mockCab, times(1)).addInfo(msg, ex);
        verifyNoMoreInteractions(mockCab);
    }

    /**
     * Ensure that the delegation still occurs after the converter has been stopped.
     * The {@code started} flag does not guard {@code addInfo}, so the call must be
     * delegated unchanged.
     */
    @ParameterizedTest(name = "[{index}] (after stop) msg={0}, ex={1}")
    @MethodSource("provideAfterStopCases")
    void addInfo_delegatesAfterStop(String msg, Throwable ex) {
        // put the converter into the stopped state
        converter.stop();
        reset(mockCab);
        converter.addInfo(msg, ex);
        verify(mockCab, times(1)).addInfo(msg, ex);
        verifyNoMoreInteractions(mockCab);
    }
}
