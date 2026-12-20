package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ConfigurationWatchListUtil_addStatus_Test {

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    @Mock
    Status mockStatus;

    /* --------------------------------------------------------------
     *  Helper class for parameterised early‑exit scenarios
     * -------------------------------------------------------------- */
    private static class AddStatusScenario {

        final Context context;

        final Status status;

        final String description;

        final java.util.function.BiConsumer<Context, Status> assertions;

        // unused in current scenarios
        final java.util.function.Consumer<String> outputVerifier;

        AddStatusScenario(Context context, Status status, String description, java.util.function.BiConsumer<Context, Status> assertions, java.util.function.Consumer<String> outputVerifier) {
            this.context = context;
            this.status = status;
            this.description = description;
            this.assertions = assertions;
            this.outputVerifier = outputVerifier;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default, let the context return a non‑null StatusManager.
        // Individual tests can override this behaviour.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test to keep them isolated.
        reset(mockContext, mockStatusManager, mockStatus);
    }

    /* --------------------------------------------------------------
     *  Simple early‑exit / happy‑path scenarios (parameterised)
     * -------------------------------------------------------------- */
//     private static Stream<AddStatusScenario> earlyExitScenarios() {
//         return Stream.of(new AddStatusScenario(null, new InfoStatus("msg", null), "Null context – method should return without touching any mock", (ctx, status) -> {
//             // No interactions expected with the mocked status
//             verifyNoInteractions(mockStatus);
//         }, null), new AddStatusScenario(// placeholder, will be overridden in test
//         mock(Context.class), new WarnStatus("warn", null), "Context returns null StatusManager – method should return silently", (ctx, status) -> {
//             verify(ctx, times(1)).getStatusManager();
//             verifyNoInteractions(mockStatusManager);
//         }, null));
//     }

    @Test
    void addStatus_withNullContext_doesNothing() {
        // Act & Assert – method should simply return without throwing.
        Assertions.assertDoesNotThrow(() -> ConfigurationWatchListUtil.addStatus(null, mockStatus));
        // No interactions with the mocked Status (or any other mock) should occur.
        verifyNoInteractions(mockStatus);
    }

    @Test
    void addStatus_withNullStatusManager_doesNotAddStatus() {
        // Arrange: context returns null StatusManager
        when(mockContext.getStatusManager()).thenReturn(null);
        // Act
        ConfigurationWatchListUtil.addStatus(mockContext, mockStatus);
        // Assert: StatusManager.add must never be called.
        verify(mockContext, times(1)).getStatusManager();
        verifyNoInteractions(mockStatusManager);
        // Also verify that the status itself is not used.
        verifyNoInteractions(mockStatus);
    }

    @Test
    void addStatus_withValidContext_addsStatusToManager() {
        // Act
        ConfigurationWatchListUtil.addStatus(mockContext, mockStatus);
        // Assert: the status manager should receive exactly one add(...) call.
        verify(mockContext, times(1)).getStatusManager();
        verify(mockStatusManager, times(1)).add(mockStatus);
        // No other interactions should happen.
        verifyNoMoreInteractions(mockContext, mockStatusManager, mockStatus);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("earlyExitScenarios")
    void addStatus_earlyExit_andHappyPath(AddStatusScenario scenario) {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        Context context = scenario.context;
        Status status = scenario.status;
        // Special handling for the second scenario where we need the mock
        // Context to return a null StatusManager.
        if (context == null) {
            // null context – nothing to stub
        } else if (scenario.description.contains("null StatusManager")) {
            // use the @Mock field mockContext and make it return null
            context = mockContext;
            when(mockContext.getStatusManager()).thenReturn(null);
        }
        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        assertDoesNotThrow(() -> ConfigurationWatchListUtil.addStatus(context, status));
        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        scenario.assertions.accept(context, status);
    }

    /* --------------------------------------------------------------
     *  Null status forwarding
     * -------------------------------------------------------------- */
    @Test
    void addStatus_withNullStatus_forwardsNullToManager() {
        // Arrange: context already returns a non‑null manager (default stub)
        // Act
        ConfigurationWatchListUtil.addStatus(mockContext, null);
        // Assert: manager receives exactly one call with a null argument
        verify(mockContext, times(1)).getStatusManager();
        verify(mockStatusManager, times(1)).add((Status) isNull());
        verifyNoMoreInteractions(mockContext, mockStatusManager);
    }

    /* --------------------------------------------------------------
     *  Exception propagation from StatusManager
     * -------------------------------------------------------------- */
    @Test
    void addStatus_whenStatusManagerThrows_propagatesException() {
        // Arrange: make the manager throw on add(...)
        doThrow(new RuntimeException("boom")).when(mockStatusManager).add(any(Status.class));
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.addStatus(mockContext, mockStatus));
        assertEquals("boom", ex.getMessage());
        // Verify that getStatusManager() was indeed invoked before the exception
        verify(mockContext, times(1)).getStatusManager();
        verify(mockStatusManager, times(1)).add(mockStatus);
    }

    /* --------------------------------------------------------------
     *  Real ContextBase integration test
     * -------------------------------------------------------------- */
    @Test
    void addStatus_withRealContext_addsStatusToRealManager() {
        // Arrange: a real ContextBase (uses an internal BasicStatusManager)
        ContextBase realContext = new ContextBase();
        WarnStatus warnStatus = new WarnStatus("warn", null);
        // Capture System.out to ensure the method does not print anything
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));
        try {
            // Act
            ConfigurationWatchListUtil.addStatus(realContext, warnStatus);
        } finally {
            // Restore original System.out irrespective of test outcome
            System.setOut(originalOut);
        }
        // Assert: the status manager now contains exactly one status – the one we added
        StatusManager sm = realContext.getStatusManager();
        assertNotNull(sm, "Real ContextBase should provide a non‑null StatusManager");
        assertEquals(1, sm.getCopyOfStatusList().size(), "Exactly one status should have been recorded");
        Status recorded = sm.getCopyOfStatusList().get(0);
        assertTrue(recorded instanceof WarnStatus, "Recorded status should be a WarnStatus");
        assertEquals("warn", recorded.getMessage());
        // No unexpected console output
        assertEquals(0, baos.size(), "addStatus should not write to System.out for a valid context");
    }

    /* --------------------------------------------------------------
     *  Exception propagation from Context#getStatusManager()
     * -------------------------------------------------------------- */
    @Test
    void addStatus_whenContextThrows_propagatesException() {
        // Arrange: make the context throw when getStatusManager() is called
        when(mockContext.getStatusManager()).thenThrow(new RuntimeException("context failure"));
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.addStatus(mockContext, mockStatus));
        assertEquals("context failure", ex.getMessage());
        // Verify that the manager was never touched
        verify(mockContext, times(1)).getStatusManager();
        verifyNoInteractions(mockStatusManager);
    }
}