package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StatusUtil_addStatus_Test {

    /**
     * Mocked collaborator that receives the status.
     */
    @Mock
    StatusManager mockStatusManager;

    /**
     * Instance under test – created in {@link #setupBeforeEach()}.
     */
    StatusUtil statusUtil;

    /**
     * Simple data holder for a single test scenario of {@code addStatus}.
     */
    private static final class AddStatusScenario {

        final String description;

        final Status status;

        final boolean shouldThrow;

        final RuntimeException exceptionToThrow;

        AddStatusScenario(String description, Status status, boolean shouldThrow, RuntimeException exceptionToThrow) {
            this.description = description;
            this.status = status;
            this.shouldThrow = shouldThrow;
            this.exceptionToThrow = exceptionToThrow;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The default scenario: a non‑null StatusManager.
        // The real {@code StatusUtil} class provides a constructor that accepts a StatusManager.
        statusUtil = new StatusUtil(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep tests independent.
        reset(mockStatusManager);
    }

    /**
     * Parameter source for the three “non‑null manager” scenarios:
     * <ul>
     *   <li>normal status</li>
     *   <li>null status</li>
     *   <li>status manager throws an exception</li>
     * </ul>
     */
    private static Stream<AddStatusScenario> nonNullManagerScenarios() {
        return Stream.of(new AddStatusScenario("normal status", // Use a concrete subclass of Status; ErrorStatus is suitable.
        new ErrorStatus("normal message", null), false, null), new AddStatusScenario("null status", null, false, null), new AddStatusScenario("manager throws RuntimeException", new ErrorStatus("exception test", null), true, new RuntimeException("boom")));
    }

    @Test
    void addStatus_ForwardsToStatusManager() {
        // GIVEN
        Status dummyStatus = mock(Status.class);
        // WHEN
        statusUtil.addStatus(dummyStatus);
        // THEN
        verify(mockStatusManager, times(1)).add(dummyStatus);
    }

    @Test
    void addStatus_WithNullStatusManagerDoesNothing() {
        // GIVEN a StatusUtil whose internal manager is null
        StatusUtil utilWithNullManager = new StatusUtil((StatusManager) null);
        Status dummyStatus = mock(Status.class);
        // WHEN – the method is invoked (should not throw)
        assertDoesNotThrow(() -> utilWithNullManager.addStatus(dummyStatus), "addStatus must not throw even when the internal StatusManager is null");
        // THEN – there is no interaction with any mock (the mock we have is unrelated)
        verifyNoInteractions(mockStatusManager);
    }

    /**
     * Verifies that, when a {@link StatusManager} is present, {@code addStatus}
     * forwards the call exactly once. The scenario also covers the case where the
     * supplied {@link Status} is {@code null}.
     *
     * @param scenario description of the test case
     */
    @ParameterizedTest(name = "[{index}] addStatus with non‑null manager – {0}")
    @MethodSource("nonNullManagerScenarios")
    void addStatus_WithNonNullManager_VariousInputs(AddStatusScenario scenario) {
        // Arrange – configure the mock to throw if the scenario demands it.
        if (scenario.shouldThrow) {
            doThrow(scenario.exceptionToThrow).when(mockStatusManager).add(scenario.status);
        }
        // Act & Assert
        if (scenario.shouldThrow) {
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> statusUtil.addStatus(scenario.status), "Expected the exception from StatusManager to be propagated");
            assertSame(scenario.exceptionToThrow, thrown, "The propagated exception must be the exact one thrown by the mock");
        } else {
            assertDoesNotThrow(() -> statusUtil.addStatus(scenario.status), "addStatus should not throw for scenario: " + scenario.description);
            // Verify interaction with the mock
            verify(mockStatusManager, times(1)).add(scenario.status);
        }
        // No other interactions should have occurred.
        verifyNoMoreInteractions(mockStatusManager);
    }
}
