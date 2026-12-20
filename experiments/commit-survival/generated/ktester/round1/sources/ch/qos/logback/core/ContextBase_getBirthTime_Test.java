package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ContextBase_getBirthTime_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ContextBase instance before each test
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        context = null;
    }

    @Test
    void birthTimeIsInitializedAtConstruction() {
        // Capture the system time immediately before creating a new ContextBase
        long before = System.currentTimeMillis();
        // Create a new instance (already done in @BeforeEach, but we repeat here for clarity)
        ContextBase freshContext = new ContextBase();
        // Capture the system time immediately after construction
        long after = System.currentTimeMillis();
        long birthTime = freshContext.getBirthTime();
        // The birth time should be within the window bounded by before and after
        assertTrue(birthTime >= before && birthTime <= after, "birthTime should be set during construction and lie between the captured timestamps");
    }

    @Test
    void birthTimeRemainsConstant() throws InterruptedException {
        long first = context.getBirthTime();
        // Wait a short period to ensure system time would have advanced if it were recomputed
        Thread.sleep(50);
        long second = context.getBirthTime();
        assertEquals(first, second, "birthTime should remain constant for the lifetime of the ContextBase instance");
    }

    @Test
    void distinctInstancesHaveDistinctBirthTimes() throws InterruptedException {
        // First instance
        ContextBase firstContext = new ContextBase();
        long firstBirth = firstContext.getBirthTime();
        // Ensure a measurable time gap so that the second instance gets a later timestamp
        Thread.sleep(2);
        // Second instance
        ContextBase secondContext = new ContextBase();
        long secondBirth = secondContext.getBirthTime();
        assertNotEquals(firstBirth, secondBirth, "Two different ContextBase instances should have different birthTime values");
    }

    @Test
    void multipleCallsReturnSameValue() {
        long firstCall = context.getBirthTime();
        long secondCall = context.getBirthTime();
        long thirdCall = context.getBirthTime();
        assertAll(() -> assertEquals(firstCall, secondCall, "Second call should return the same value as the first"), () -> assertEquals(firstCall, thirdCall, "Third call should return the same value as the first"));
    }

    @Test
    void birthTimeUnchangedAfterStart() {
        long beforeStart = context.getBirthTime();
        // Lifecycle operation
        context.start();
        long afterStart = context.getBirthTime();
        assertEquals(beforeStart, afterStart, "Calling start() must not modify the birthTime value");
    }

    @Test
    void birthTimeUnchangedAfterStop() {
        long beforeStop = context.getBirthTime();
        // Lifecycle operation
        context.stop();
        long afterStop = context.getBirthTime();
        assertEquals(beforeStop, afterStop, "Calling stop() must not modify the birthTime value");
    }

    @Test
    void birthTimeUnchangedAfterReset() {
        long beforeReset = context.getBirthTime();
        // Reset operation – according to the contract it should not affect birthTime
        context.reset();
        long afterReset = context.getBirthTime();
        assertEquals(beforeReset, afterReset, "Calling reset() must not modify the birthTime value");
    }
}
