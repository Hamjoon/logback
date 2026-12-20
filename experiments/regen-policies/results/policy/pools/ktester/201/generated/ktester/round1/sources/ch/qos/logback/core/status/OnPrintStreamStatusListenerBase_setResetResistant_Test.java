package ch.qos.logback.core.status;

import java.io.PrintStream;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_setResetResistant_Test {

    /**
     * Mocked PrintStream – required by the abstract method implementation.
     */
    @Mock
    PrintStream mockPrintStream;

    /**
     * Instance under test.
     */
    private TestListener listener;

    /**
     * Concrete implementation of the abstract base class used for testing.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream printStream;

        TestListener(PrintStream printStream) {
            this.printStream = printStream;
        }

        @Override
        protected PrintStream getPrintStream() {
            return this.printStream;
        }
    }

    /**
     * Simple DTO used by the parameterised test to keep the code readable.
     */
    private static class ResetResistantTestCase {

        final boolean input;

        final boolean expected;

        final boolean checkOtherFields;

        final String description;

        ResetResistantTestCase(boolean input, boolean expected, boolean checkOtherFields, String description) {
            this.input = input;
            this.expected = expected;
            this.checkOtherFields = checkOtherFields;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh listener for each test case.
        listener = new TestListener(mockPrintStream);
    }

    /**
     * Supplies the different test scenarios extracted from the JSON definition.
     */
    private static Stream<Arguments> resetResistantTestCases() {
        return Stream.of(// 1. default unchanged – calling with false should keep the flag false
        Arguments.of(new ResetResistantTestCase(false, false, false, "Verify that the default value of resetResistant is false and calling setResetResistant(false) leaves it unchanged.")), // 2. set to true – basic positive case
        Arguments.of(new ResetResistantTestCase(true, true, false, "Set resetResistant to true and confirm that the getter reflects the new value.")), // 3. idempotent true – repeated true should stay true
        Arguments.of(new ResetResistantTestCase(true, true, false, "Repeatedly set resetResistant to true to ensure idempotent behavior.")), // 4. flip back to false after true
        Arguments.of(new ResetResistantTestCase(false, false, false, "After having set the flag to true, set it back to false and verify the change.")), // 5. ensure other fields unchanged when setting true
        Arguments.of(new ResetResistantTestCase(true, true, true, "Confirm that setResetResistant only affects the resetResistant flag and does not modify other stateful fields.")));
    }

    @Test
    void setResetResistant_shouldUpdateIsResetResistantFlag() {
        // Given: the default state (resetResistant is false)
        assertFalse(listener.isResetResistant(), "resetResistant should be false by default");
        // When: we enable reset resistance
        listener.setResetResistant(true);
        // Then: the flag should be true
        assertTrue(listener.isResetResistant(), "resetResistant should be true after setting to true");
        // When: we disable reset resistance again
        listener.setResetResistant(false);
        // Then: the flag should be false
        assertFalse(listener.isResetResistant(), "resetResistant should be false after setting to false");
    }

    /**
     * Parameterised test that covers all scenarios described in the JSON test case
     * definition. Each {@link ResetResistantTestCase} encodes:
     * <ul>
     *   <li>the value passed to {@code setResetResistant}</li>
     *   <li>the expected result of {@code isResetResistant()}</li>
     *   <li>whether we need to verify that unrelated fields stay unchanged</li>
     *   <li>a textual description for easier debugging</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("resetResistantTestCases")
    void setResetResistant_behaviour(ResetResistantTestCase tc) {
        // Arrange – optionally set other mutable fields so we can later verify they stay the same
        long beforeRetrospective = listener.getRetrospective();
        String beforePrefix = listener.getPrefix();
        if (tc.checkOtherFields) {
            listener.setRetrospective(12345L);
            listener.setPrefix("customPrefix");
            beforeRetrospective = listener.getRetrospective();
            beforePrefix = listener.getPrefix();
        }
        // Act
        listener.setResetResistant(tc.input);
        // Assert – the flag reflects the value we set
        assertEquals(tc.expected, listener.isResetResistant(), tc.description + " – flag mismatch");
        // Assert – other fields must remain untouched when the test demands it
        if (tc.checkOtherFields) {
            assertEquals(beforeRetrospective, listener.getRetrospective(), tc.description + " – retrospectiveThresold changed unexpectedly");
            assertEquals(beforePrefix, listener.getPrefix(), tc.description + " – prefix changed unexpectedly");
        }
    }
}