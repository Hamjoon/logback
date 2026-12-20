package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_addWarn_Test {

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    @BeforeEach
    void setupBeforeEach() {
        // Default behaviour – return a mock StatusManager.
        // Individual tests that need a real manager will override this stubbing.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mocks to keep each test isolated
        clearInvocations(mockContext, mockStatusManager);
    }

    private static Stream<Arguments> basicMessageProvider() {
        return Stream.of(Arguments.of("Configuration file not found"), Arguments.of(""), Arguments.of((String) null));
    }

    @Test
    void addWarnAddsWarnStatusToContextStatusManager() {
        // GIVEN
        String warningMessage = "test warning";
        // WHEN
        ConfigurationWatchListUtil.addWarn(mockContext, warningMessage);
        // THEN
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertNotNull(capturedStatus, "A Status should have been added");
        assertTrue(capturedStatus instanceof WarnStatus, "The added Status should be an instance of WarnStatus");
        assertEquals(warningMessage, capturedStatus.getMessage(), "The WarnStatus message should match the supplied message");
        assertSame(ConfigurationWatchListUtil.ORIGIN, capturedStatus.getOrigin(), "The origin of the WarnStatus should be ConfigurationWatchListUtil.ORIGIN");
    }

    /* ------------------------------------------------------------
     *  Parameterised tests for basic functionality (normal, empty, null messages)
     * ------------------------------------------------------------ */
//     @ParameterizedTest(name = "[{index}] addWarn with message=''{0}''")
//     @MethodSource("basicMessageProvider")
//     void addWarnCreatesWarnStatusWithVariousMessages(String message) {
//         // Use a real StatusManager that records added Status objects.
//         BasicStatusManager realStatusManager = new BasicStatusManager();
//         when(mockContext.getStatusManager()).thenReturn(realStatusManager);
//         // WHEN
//         ConfigurationWatchListUtil.addWarn(mockContext, message);
//         // THEN
//         List<Status> statusList = realStatusManager.getCopyOfStatusList();
//         assertEquals(1, statusList.size(), "Exactly one Status should have been recorded");
//         Status status = statusList.get(0);
//         assertTrue(status instanceof WarnStatus, "Recorded Status must be a WarnStatus");
//         assertEquals(message, status.getMessage(), "WarnStatus message must match the supplied argument (including null/empty)");
//         assertSame(ConfigurationWatchListUtil.ORIGIN, status.getOrigin(), "Origin must be ConfigurationWatchListUtil.ORIGIN");
//     }

    /* ------------------------------------------------------------
     *  Null Context handling – should throw NullPointerException
     * ------------------------------------------------------------ */
    @Test
    void addWarnWithNullContextThrowsNPE() {
        // GIVEN
        Context nullContext = null;
        String anyMessage = "any";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addWarn(nullContext, anyMessage), "Calling addWarn with a null Context must raise NullPointerException");
    }

    /* ------------------------------------------------------------
     *  Multiple sequential warnings – ensure accumulation and order
     * ------------------------------------------------------------ */
//     @Test
//     void addWarnAccumulatesMultipleWarningsInOrder() {
//         // Real manager to capture the sequence.
//         BasicStatusManager realStatusManager = new BasicStatusManager();
//         when(mockContext.getStatusManager()).thenReturn(realStatusManager);
//         // First warning
//         String firstMsg = "First warning";
//         ConfigurationWatchListUtil.addWarn(mockContext, firstMsg);
//         // Second warning
//         String secondMsg = "Second warning";
//         ConfigurationWatchListUtil.addWarn(mockContext, secondMsg);
//         // Verify both are present and in insertion order.
//         List<Status> statusList = realStatusManager.getCopyOfStatusList();
//         assertEquals(2, statusList.size(), "Two WarnStatus objects should be present after two calls");
//         // First entry assertions
//         Status firstStatus = statusList.get(0);
//         assertTrue(firstStatus instanceof WarnStatus, "First entry must be WarnStatus");
//         assertEquals(firstMsg, firstStatus.getMessage(), "First WarnStatus message must match the first call");
//         assertSame(ConfigurationWatchListUtil.ORIGIN, firstStatus.getOrigin(), "First WarnStatus origin must be ConfigurationWatchListUtil.ORIGIN");
//         // Second entry assertions
//         Status secondStatus = statusList.get(1);
//         assertTrue(secondStatus instanceof WarnStatus, "Second entry must be WarnStatus");
//         assertEquals(secondMsg, secondStatus.getMessage(), "Second WarnStatus message must match the second call");
//         assertSame(ConfigurationWatchListUtil.ORIGIN, secondStatus.getOrigin(), "Second WarnStatus origin must be ConfigurationWatchListUtil.ORIGIN");
//     }
}