package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import java.util.List;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;

class SaxEventRecorder_addInfo_Test {

    private Context context;

    private SaxEventRecorder recorder;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real Context implementation so we can inspect the generated Status objects
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the status list to avoid cross‑test contamination
        StatusManager sm = context.getStatusManager();
        if (sm != null) {
            sm.clear();
        }
    }

    /* -------------------------------------------------------------
     *  Helper method to inject (or clear) the private contextAwareImpl
     *  field using reflection.
     * ------------------------------------------------------------- */
    private void injectContextAwareImpl(ContextAwareImpl impl) throws Exception {
        Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        f.setAccessible(true);
        f.set(recorder, impl);
    }

    @Test
    void addInfoShouldCreateInfoStatus() {
        // GIVEN
        String msg = "sample info message";
        // WHEN
        recorder.addInfo(msg);
        // THEN
        StatusManager sm = context.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();
        Assertions.assertFalse(statusList.isEmpty(), "Status list should contain at least one entry");
        Status lastStatus = statusList.get(statusList.size() - 1);
        Assertions.assertEquals(Status.INFO, lastStatus.getLevel(), "The status level should be INFO");
        Assertions.assertEquals(msg, lastStatus.getMessage(), "The status message should match the one passed to addInfo");
    }

    @Test
    void addInfoMultipleCallsAccumulateStatusesInOrder() {
        // GIVEN
        String firstMsg = "first info";
        String secondMsg = "second info";
        // WHEN
        recorder.addInfo(firstMsg);
        recorder.addInfo(secondMsg);
        // THEN
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        Assertions.assertEquals(2, statusList.size(), "Two info statuses should have been recorded");
        Status firstStatus = statusList.get(0);
        Status secondStatus = statusList.get(1);
        Assertions.assertEquals(Status.INFO, firstStatus.getLevel());
        Assertions.assertEquals(firstMsg, firstStatus.getMessage());
        Assertions.assertEquals(Status.INFO, secondStatus.getLevel());
        Assertions.assertEquals(secondMsg, secondStatus.getMessage());
    }

//     @ParameterizedTest(name = "[{index}] addInfo forwards message: {0}")
//     @CsvSource({ // empty string
//     // Unicode characters
//     "'Test message'", // Unicode characters
//     "''", "'Info with special chars !@#$%^&*()'", "'Unicode – 測試中文'" })
//     void addInfo_ForwardsMessageToContextAwareImpl(String msg) throws Exception {
//         // Replace the real ContextAwareImpl with a Mockito mock
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         injectContextAwareImpl(mockImpl);
//         // WHEN
//         recorder.addInfo(msg);
//         // THEN – verify that the mock received exactly the same argument
//         verify(mockImpl, times(1)).addInfo(eq(msg));
//     }

    @Test
    void addInfo_NullArgument_ThrowsNullPointerException() {
        // GIVEN
        // (no special setup required – the real ContextAwareImpl will be used)
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> recorder.addInfo(null), "addInfo should propagate NullPointerException when called with null");
    }

    @Test
    void addInfo_ContextAwareImplIsNull_ThrowsNullPointerException() throws Exception {
        // Force the internal field to null via reflection
        injectContextAwareImpl(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> recorder.addInfo("any message"), "When contextAwareImpl is null, addInfo should throw NullPointerException");
    }

//     @Test
//     void addInfo_DelegateThrowsUncheckedException_PropagatesIt() throws Exception {
//         // Mock that throws IllegalStateException
//         ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
//         doThrow(new IllegalStateException("boom")).when(mockImpl).addInfo(anyString());
//         injectContextAwareImpl(mockImpl);
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> recorder.addInfo("trigger exception"), "addInfo should propagate unchecked exceptions from the delegate");
//         assertEquals("boom", ex.getMessage());
//     }
}