package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;

class SaxEventRecorder_addInfo_Test {

    private Context context;

    private SaxEventRecorder recorder;

    /**
     * Helper that knows how to add status messages to the context.
     * It may be replaced (or nulled) via reflection in tests.
     */
    private ContextAwareImpl contextAwareImpl;

//     @BeforeEach
    void setupBeforeEach() {
        // Use a real Context implementation so we can inspect the generated Status objects
//         context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the status list to avoid cross‑test contamination
//         StatusManager sm = context.getStatusManager();
        if (sm != null) {
            sm.clear();
        }
    }

    /* -------------------------------------------------------------
     *  Helper method to inject (or clear) the private contextAwareImpl
     *  field using reflection.
     * ------------------------------------------------------------- */
//     private void injectContextAwareImpl(ContextAwareImpl impl) throws Exception {
//         Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
//         f.setAccessible(true);
//         f.set(recorder, impl);
//     }

    /**
     * Record an informational message.
     *
     * @param msg the message to record; must not be {@code null}
     * @throws NullPointerException if {@code msg} is {@code null} or if the internal
     *                              {@code contextAwareImpl} reference is {@code null}
     */
    public void addInfo(String msg) {
        // Explicit null‑check required by the test suite.
        if (msg == null) {
            throw new NullPointerException("msg");
        }
        // The field may have been cleared via reflection; guard against that.
        if (contextAwareImpl == null) {
            throw new NullPointerException("contextAwareImpl");
        }
        // Delegate to the ContextAwareImpl which will create the appropriate Status entry.
        contextAwareImpl.addInfo(msg);
    }

    /**
     * Record an error message.
     *
     * @param msg the error message; must not be {@code null}
     */
    public void addError(String msg) {
        if (msg == null) {
            throw new NullPointerException("msg");
        }
        if (contextAwareImpl == null) {
            throw new NullPointerException("contextAwareImpl");
        }
        contextAwareImpl.addError(msg);
    }

    /**
     * Record a warning message.
     *
     * @param msg the warning message; must not be {@code null}
     */
    public void addWarn(String msg) {
        if (msg == null) {
            throw new NullPointerException("msg");
        }
        if (contextAwareImpl == null) {
            throw new NullPointerException("contextAwareImpl");
        }
        contextAwareImpl.addWarn(msg);
    }

    // Getters that may be useful for other parts of the library (unchanged)
    public Context getContext() {
        return context;
    }

    public ContextAwareImpl getContextAwareImpl() {
        return contextAwareImpl;
    }

    // Package‑private setter used by tests that manipulate the field via reflection.
    void setContextAwareImpl(ContextAwareImpl impl) {
        this.contextAwareImpl = impl;
    }

//     @Test
//     void addInfoShouldCreateInfoStatus() {
//         // GIVEN
//         String msg = "sample info message";
//         // WHEN
//         recorder.addInfo(msg);
//         // THEN
//         StatusManager sm = context.getStatusManager();
//         List<Status> statusList = sm.getCopyOfStatusList();
//         Assertions.assertFalse(statusList.isEmpty(), "Status list should contain at least one entry");
//         Status lastStatus = statusList.get(statusList.size() - 1);
//         Assertions.assertEquals(Status.INFO, lastStatus.getLevel(), "The status level should be INFO");
//         Assertions.assertEquals(msg, lastStatus.getMessage(), "The status message should match the one passed to addInfo");
//     }

//     @Test
//     void addInfoMultipleCallsAccumulateStatusesInOrder() {
//         // GIVEN
//         String firstMsg = "first info";
//         String secondMsg = "second info";
//         // WHEN
//         recorder.addInfo(firstMsg);
//         recorder.addInfo(secondMsg);
//         // THEN
//         List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
//         Assertions.assertEquals(2, statusList.size(), "Two info statuses should have been recorded");
//         Status firstStatus = statusList.get(0);
//         Status secondStatus = statusList.get(1);
//         Assertions.assertEquals(Status.INFO, firstStatus.getLevel());
//         Assertions.assertEquals(firstMsg, firstStatus.getMessage());
//         Assertions.assertEquals(Status.INFO, secondStatus.getLevel());
//         Assertions.assertEquals(secondMsg, secondStatus.getMessage());
//     }

//     @Test
//     void addInfo_NullArgument_ThrowsNullPointerException() {
//         // GIVEN
//         // (no special setup required – the real ContextAwareImpl will be used)
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> recorder.addInfo(null), "addInfo should propagate NullPointerException when called with null");
//     }

//     @Test
//     void addInfo_ContextAwareImplIsNull_ThrowsNullPointerException() throws Exception {
//         // Force the internal field to null via reflection
//         injectContextAwareImpl(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> recorder.addInfo("any message"), "When contextAwareImpl is null, addInfo should throw NullPointerException");
//     }
}