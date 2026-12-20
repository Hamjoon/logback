package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusUtil_addStatus_Test {

    // Mocked dependency
    @Mock
    StatusManager mockStatusManager;

    // Class under test
    StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked StatusManager
        statusUtil = new StatusUtil(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test to keep tests independent
        reset(mockStatusManager);
    }

    @Test
    void addStatus_delegatesToStatusManager_whenStatusManagerIsPresent() {
        // GIVEN
        Status dummyStatus = mock(Status.class);
        // WHEN
        statusUtil.addStatus(dummyStatus);
        // THEN
        verify(mockStatusManager, times(1)).add(dummyStatus);
    }

    @Test
    void addStatus_isNoOp_whenStatusManagerIsNull() {
        // GIVEN
        // Create a StatusUtil instance with a null StatusManager
        StatusUtil utilWithNullSm = new StatusUtil((StatusManager) null);
        Status dummyStatus = mock(Status.class);
        // WHEN / THEN
        // No exception should be thrown and no interaction with a mock (since there is none)
        Assertions.assertDoesNotThrow(() -> utilWithNullSm.addStatus(dummyStatus));
        // Verify that the mockStatusManager (which is not used in this instance) was never called
        verifyNoInteractions(mockStatusManager);
    }

    /**
     * Additional explicit test derived from the JSON test case:
     * <p>
     * The {@link StatusUtil} instance is created with a {@code null}
     * {@link StatusManager}. Adding a concrete {@link Status} (INFO level) must
     * be a no‑op – the method should complete without throwing and must not
     * invoke {@code sm.add(...)}.
     * </p>
     */
    @Test
    void addStatus_whenStatusManagerIsNull() {
        // GIVEN
        StatusUtil utilWithNullSm = new StatusUtil((StatusManager) null);
        // Create a real Status instance (INFO level, message "msg", no throwable)
        // InfoStatus is a concrete subclass of Status.
        Status status = new InfoStatus("msg", null);
        // WHEN / THEN
        assertDoesNotThrow(() -> utilWithNullSm.addStatus(status));
        // Verify that the mocked StatusManager (which is not part of this instance) was never used
        verifyNoInteractions(mockStatusManager);
    }
}
