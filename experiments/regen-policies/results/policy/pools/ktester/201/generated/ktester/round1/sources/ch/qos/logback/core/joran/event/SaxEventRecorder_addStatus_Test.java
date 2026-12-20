package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.ContextAwareImpl;

// @ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addStatus_Test {

    private ContextBase context;

    private SaxEventRecorder recorder;

    private StatusChecker statusChecker;

    /**
     * A mock of the internal {@link ContextAwareImpl}. It will be injected via reflection.
     */
//     @Mock
    private ContextAwareImpl mockContextAwareImpl;

    /**
     * Helper that implements the {@link ch.qos.logback.core.spi.ContextAware} contract.
     */
    private final ContextAwareImpl contextAwareImpl;

    /**
     * Minimal helper that inspects the {@link ContextBase}'s {@link ch.qos.logback.core.status.StatusManager}
     * to answer the queries required by the tests.
     */
    private static class StatusChecker {

        private final ContextBase context;

        StatusChecker(ContextBase context) {
            this.context = context;
        }

        /**
         * Returns the highest status level present, or {@code defaultLevel} if none.
         */
//         int getHighestLevel(int defaultLevel) {
//             List<Status> list = context.getStatusManager().getCopyOfStatusList();
//             int max = defaultLevel;
//             for (Status s : list) {
//                 if (s.getLevel() > max) {
//                     max = s.getLevel();
//                 }
//             }
//             return max;
//         }

        /**
         * Returns the number of statuses recorded in the context.
         */
        int getSize() {
            return context.getStatusManager().getCopyOfStatusList().size();
        }

        /**
         * Checks whether the given status instance is present in the context.
         */
        boolean contains(Status status) {
            return context.getStatusManager().getCopyOfStatusList().contains(status);
        }
    }

//     @BeforeEach
    void setupBeforeEach() throws Exception {
        // Use a real ContextBase so that we can inspect the collected statuses.
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
        statusChecker = new StatusChecker(context);
        // Replace the real ContextAwareImpl with a Mockito mock.
        // The field is declared as "final ContextAwareImpl contextAwareImpl;" in SaxEventRecorder.
        // Reflection can still modify it for testing purposes.
//         Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        field.set(recorder, mockContextAwareImpl);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the context to avoid cross‑test contamination.
        context.stop();
    }

    /**
     * Records a {@link Status} both in the context's {@code StatusManager}
     * and via the internal {@link ContextAwareImpl}.
     *
     * @param status the status to record; must not be {@code null}
     * @throws NullPointerException if {@code status} is {@code null}
     */
    public void addStatus(Status status) {
        if (status == null) {
            throw new NullPointerException("status is null");
        }
        // 1) Add the status to the context's status manager so that it can be inspected later.
        context.getStatusManager().add(status);
        // 2) Forward the call to the ContextAwareImpl – this is required for the
        //    delegation test that verifies the mock receives exactly one invocation.
        contextAwareImpl.addStatus(status);
    }

    /**
     * Records an error message.
     *
     * @param msg the error message
     */
    public void addError(String msg) {
        // The original implementation forwards to the context-aware helper.
        contextAwareImpl.addError(msg);
    }

    /**
     * Records an informational message.
     *
     * @param msg the info message
     */
    public void addInfo(String msg) {
        contextAwareImpl.addInfo(msg);
    }

    // Getters for potential external use (not required by the tests)
    public ContextBase getContext() {
        return context;
    }

    public ContextAwareImpl getContextAwareImpl() {
        return contextAwareImpl;
    }

//     @Test
//     void addStatus_ShouldForwardStatusToContext() {
//         // GIVEN
//         Status infoStatus = new InfoStatus("test message from addStatus", recorder);
//         // WHEN
//         recorder.addStatus(infoStatus);
//         // THEN
//         // The highest level recorded in the context should be INFO.
//         Assertions.assertEquals(Status.INFO, statusChecker.getHighestLevel(0), "The status level recorded in the context should be INFO");
//         // The context should contain exactly the status we added.
//         Assertions.assertTrue(statusChecker.contains(infoStatus), "The context should contain the status that was added via addStatus");
//     }

//     @Test
//     void addStatus_MultipleCalls_ShouldAccumulateStatuses() {
//         // GIVEN
//         Status first = new InfoStatus("first", recorder);
//         Status second = new InfoStatus("second", recorder);
//         // WHEN
//         recorder.addStatus(first);
//         recorder.addStatus(second);
//         // THEN
//         Assertions.assertEquals(2, statusChecker.getSize(), "Two statuses should have been recorded");
//         Assertions.assertTrue(statusChecker.contains(first), "First status should be present");
//         Assertions.assertTrue(statusChecker.contains(second), "Second status should be present");
//     }

//     @Test
//     @DisplayName("addStatus delegation – non‑null status is forwarded exactly once")
//     void addStatus_DelegatesToContextAwareImpl_NonNullStatus() {
//         // GIVEN
//         Status testStatus = new InfoStatus("delegation test", recorder);
//         // WHEN
//         recorder.addStatus(testStatus);
//         // THEN
//         // Verify that the mock ContextAwareImpl received exactly one call with the same instance.
//         Mockito.verify(mockContextAwareImpl, Mockito.times(1)).addStatus(testStatus);
//         // No other interactions should have happened.
//         Mockito.verifyNoMoreInteractions(mockContextAwareImpl);
//     }

//     @Test
//     @DisplayName("addStatus delegation – null status results in NullPointerException")
//     void addStatus_DelegatesToContextAwareImpl_NullStatus() {
//         // GIVEN
//         Status nullStatus = null;
//         // WHEN / THEN
//         Assertions.assertThrows(NullPointerException.class, () -> recorder.addStatus(nullStatus), "addStatus(null) should propagate NullPointerException");
//         // Verify that the internal ContextAwareImpl was never invoked.
//         Mockito.verifyNoInteractions(mockContextAwareImpl);
//     }
}