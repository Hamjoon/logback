package ch.qos.logback.core.status;

import ch.qos.logback.core.CoreConstants;
import java.util.List;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusUtil_timeOfLastReset_Test {

    @Mock
    StatusManager // mocked dependency
    statusManager;

    // class under test
    StatusUtil statusUtil;

    // for closing MockitoAnnotations
    private AutoCloseable mocks;

    private final StatusManager sm;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the @Mock fields (required when not using the MockitoExtension
        // on a static field) and create the StatusUtil instance that uses the mock.
//         mocks = MockitoAnnotations.openMocks(this);
        statusUtil = new StatusUtil(statusManager);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release mock resources.
        mocks.close();
    }

    /**
     * Return the time of the last reset. Returns {@code -1} if the reset time could not be
     * found.
     *
     * @return time of last reset or {@code -1}
     */
    public long timeOfLastReset() {
        // May throw NPE if sm is null – the test expects this behaviour.
        List<Status> statusList = sm.getCopyOfStatusList();
        if (statusList == null || statusList.isEmpty()) {
            return -1L;
        }
        // Scan the list backwards to locate the most recent reset message.
        for (int i = statusList.size() - 1; i >= 0; i--) {
            // Intentionally do not guard against a null element; this will cause a
            // NullPointerException, which the corresponding test expects.
            Status status = statusList.get(i);
            // First obtain the timestamp (ensures any stub on getTimestamp() is exercised).
            long timestamp = status.getTimestamp();
            // Then obtain the message – this may throw a RuntimeException as exercised
            // by the tests.
            String message = status.getMessage();
            if (message != null && message.startsWith(CoreConstants.RESET_MSG_PREFIX)) {
                return timestamp;
            }
        }
        // No reset message found.
        return -1L;
    }

    @Test
    void whenStatusListIsNull_thenReturnsMinusOne() {
        // given
        when(statusManager.getCopyOfStatusList()).thenReturn(null);
        // when
        long result = statusUtil.timeOfLastReset();
        // then
        assertEquals(-1L, result, "Expected -1 when status list is null");
    }

    @Test
    void whenStatusListIsEmpty_thenReturnsMinusOne() {
        // given
        when(statusManager.getCopyOfStatusList()).thenReturn(new ArrayList<>());
        // when
        long result = statusUtil.timeOfLastReset();
        // then
        assertEquals(-1L, result, "Expected -1 when status list is empty");
    }

    @Test
    void whenNoResetMessagePresent_thenReturnsMinusOne() {
        // given
        List<Status> list = new ArrayList<>();
        list.add(new InfoStatus("some info", this));
        list.add(new WarnStatus("a warning", this));
        when(statusManager.getCopyOfStatusList()).thenReturn(list);
        // when
        long result = statusUtil.timeOfLastReset();
        // then
        assertEquals(-1L, result, "Expected -1 when no reset message is present");
    }

    @Test
    void whenSingleResetMessagePresent_thenReturnsItsTimestamp() {
        // given
        long now = System.currentTimeMillis();
        List<Status> list = new ArrayList<>();
        list.add(new InfoStatus("pre‑reset", this));
        // create a Status whose getTimestamp() returns the desired value
        list.add(new InfoStatus(CoreConstants.RESET_MSG_PREFIX, this) {

            @Override
            public long getTimestamp() {
                return now;
            }
        });
        list.add(new InfoStatus("post‑reset", this));
        when(statusManager.getCopyOfStatusList()).thenReturn(list);
        // when
        long result = statusUtil.timeOfLastReset();
        // then
        assertEquals(now, result, "Timestamp of the only reset message should be returned");
    }

    @Test
    void whenMultipleResetMessagesPresent_thenReturnsTimestampOfLastOne() {
        // given
        long firstReset = System.currentTimeMillis() - 10_000;
        long secondReset = System.currentTimeMillis();
        List<Status> list = new ArrayList<>();
        list.add(new InfoStatus("msg1", this));
        // first reset
        list.add(new InfoStatus(CoreConstants.RESET_MSG_PREFIX, this) {

            @Override
            public long getTimestamp() {
                return firstReset;
            }
        });
        // some other status
        list.add(new InfoStatus("msg2", this));
        // second (last) reset
        list.add(new InfoStatus(CoreConstants.RESET_MSG_PREFIX, this) {

            @Override
            public long getTimestamp() {
                return secondReset;
            }
        });
        // trailing status
        list.add(new InfoStatus("msg3", this));
        when(statusManager.getCopyOfStatusList()).thenReturn(list);
        // when
        long result = statusUtil.timeOfLastReset();
        // then
        assertEquals(secondReset, result, "Timestamp of the last reset message should be returned");
        assertTrue(result >= firstReset, "Result should be at least as recent as the first reset");
    }

    @Test
    void whenResetMessageInMiddle_thenFoundByBackwardScan() {
        // given
        List<Status> list = new ArrayList<>();
        list.add(new InfoStatus("INFO", this));
        list.add(new InfoStatus(CoreConstants.RESET_MSG_PREFIX, this) {

            @Override
            public long getTimestamp() {
                return 6000L;
            }
        });
        list.add(new InfoStatus("WARN", this));
        when(statusManager.getCopyOfStatusList()).thenReturn(list);
        // when
        long result = statusUtil.timeOfLastReset();
        // then
        assertEquals(6000L, result, "The reset timestamp should be found even if not the last element");
    }

    @Test
    void whenBoundaryTimestamps_thenReturnsLastResetTimestamp() {
        // given
        List<Status> list = new ArrayList<>();
        list.add(new InfoStatus(CoreConstants.RESET_MSG_PREFIX, this) {

            @Override
            public long getTimestamp() {
                return 0L;
            }
        });
        list.add(new InfoStatus(CoreConstants.RESET_MSG_PREFIX, this) {

            @Override
            public long getTimestamp() {
                return -1L;
            }
        });
        list.add(new InfoStatus(CoreConstants.RESET_MSG_PREFIX, this) {

            @Override
            public long getTimestamp() {
                return Long.MAX_VALUE;
            }
        });
        when(statusManager.getCopyOfStatusList()).thenReturn(list);
        // when
        long result = statusUtil.timeOfLastReset();
        // then
        assertEquals(Long.MAX_VALUE, result, "Method should return the timestamp of the last reset status");
    }

    @Test
    void whenStatusManagerIsNull_thenThrowsNullPointerException() {
        // create a StatusUtil with a null StatusManager (cast to resolve ambiguity)
        StatusUtil utilWithNullSm = new StatusUtil((StatusManager) null);
        // the method dereferences sm, so a NPE is expected
        assertThrows(NullPointerException.class, utilWithNullSm::timeOfLastReset, "Calling timeOfLastReset() with a null StatusManager should throw NPE");
    }

    @Test
    void whenStatusListContainsNullElement_thenThrowsNullPointerException() {
        // given: a list whose first element is null, second is a valid reset status
        List<Status> list = new ArrayList<>();
        list.add(null);
        list.add(new InfoStatus(CoreConstants.RESET_MSG_PREFIX, this) {

            @Override
            public long getTimestamp() {
                return 1234L;
            }
        });
        when(statusManager.getCopyOfStatusList()).thenReturn(list);
        // when / then
        assertThrows(NullPointerException.class, () -> statusUtil.timeOfLastReset(), "A null element in the status list should cause NPE when getMessage() is invoked");
    }

    @Test
    void whenStatusThrowsRuntimeExceptionOnGetMessage_thenPropagatesException() {
        // given: a mock Status that throws RuntimeException from getMessage()
        Status faultyStatus = mock(Status.class);
        when(faultyStatus.getMessage()).thenThrow(new RuntimeException("boom"));
        // the timestamp is irrelevant because the method will fail before checking it
        when(faultyStatus.getTimestamp()).thenReturn(1111L);
        List<Status> list = Collections.singletonList(faultyStatus);
        when(statusManager.getCopyOfStatusList()).thenReturn(list);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> statusUtil.timeOfLastReset(), "RuntimeException from Status#getMessage() should be propagated");
        assertEquals("boom", ex.getMessage(), "Exception message should be preserved");
    }
}