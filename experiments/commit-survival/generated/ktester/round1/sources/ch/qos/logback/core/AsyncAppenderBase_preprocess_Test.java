import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_preprocess_Test {

    /**
     * The concrete AsyncAppenderBase used in the default‑implementation test.
     */
//     private AsyncAppenderBase<Integer> defaultAppender;

    private TestAppender testAppender;

    class ToStringCountingObject {

        int callCount = 0;

        @Override
        public String toString() {
            callCount++;
            return "test";
        }
    }

    /**
     * A test subclass that records whether {@code preprocess} was called.
     */
//     private static class TestAppender extends AsyncAppenderBase<Integer> {

        private boolean preprocessCalled = false;

        private Integer receivedEvent = null;

        /**
         * Expose {@code append} as a public method for the test.
         */
//         public void publicAppend(Integer i) {
//             super.append(i);
//         }

//         @Override
//         protected void preprocess(Integer eventObject) {
//             preprocessCalled = true;
//             receivedEvent = eventObject;
//         }

        boolean wasPreprocessCalled() {
            return preprocessCalled;
        }

        Integer getReceivedEvent() {
            return receivedEvent;
        }

        /**
         * Reset the flags between test runs.
         */
        void reset() {
            preprocessCalled = false;
            receivedEvent = null;
        }
    }

    /**
     * Helper class used to verify that {@code preprocess} does not invoke any
     * method on the supplied event object.
     */
    static class SideEffectObject {

        static int sideEffectCount = 0;

        void trigger() {
            sideEffectCount++;
        }
    }

    /**
     * Simple snapshot of the configuration‑relevant fields of an
     * {@link AsyncAppenderBase}. Used to verify that {@code preprocess}
     * does not modify the appender's configuration.
     */
    private static final class ConfigSnapshot {

        final int queueSize;

        final int discardingThreshold;

        final boolean neverBlock;

        final long maxFlushTime;

        private ConfigSnapshot(int queueSize, int discardingThreshold, boolean neverBlock, long maxFlushTime) {
            this.queueSize = queueSize;
            this.discardingThreshold = discardingThreshold;
            this.neverBlock = neverBlock;
            this.maxFlushTime = maxFlushTime;
        }

//         static ConfigSnapshot of(AsyncAppenderBase<?> appender) {
//             return new ConfigSnapshot(appender.getQueueSize(), appender.getDiscardingThreshold(), appender.isNeverBlock(), appender.getMaxFlushTime());
//         }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ConfigSnapshot))
                return false;
            ConfigSnapshot that = (ConfigSnapshot) o;
            return queueSize == that.queueSize && discardingThreshold == that.discardingThreshold && neverBlock == that.neverBlock && maxFlushTime == that.maxFlushTime;
        }

        @Override
        public int hashCode() {
            int result = Integer.hashCode(queueSize);
            result = 31 * result + Integer.hashCode(discardingThreshold);
            result = 31 * result + Boolean.hashCode(neverBlock);
            result = 31 * result + Long.hashCode(maxFlushTime);
            return result;
        }
    }

//     class ToStringCountingObject {

        int callCount = 0;

        @Override
        public String toString() {
            callCount++;
            return "test";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the default appender (uses the real implementation of preprocess).
//         defaultAppender = new AsyncAppenderBase<>();
        // Initialise the subclass AsyncAppenderBase_preprocess_Testpreprocess.
        testAppender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure any started threads are stopped to avoid interference with other tests.
        if (defaultAppender.isStarted()) {
            defaultAppender.stop();
        }
//         if (testAppender.isStarted()) {
//             testAppender.stop();
        }
    }

    /**
     * Invokes the protected {@code preprocess} method via reflection.
     *
     * @param appender
     * 		the appender instance
     * @param event
     * 		the event to pass (may be {@code null})
     */
//     private static void invokePreprocess(AsyncAppenderBase<?> appender, Object event) throws Exception {
//         Method m = AsyncAppenderBase.class.getDeclaredMethod("preprocess", Object.class);
//         m.setAccessible(true);
//         m.invoke(appender, event);
//     }

    private static Stream<Object> basicPreprocessProvider() {
        // null event
        Object nullEvent = null;
        // regular non‑null event (String)
        Object stringEvent = "sample log message";
        // event whose toString throws
        Object throwingToString = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("unexpected");
            }
        };
        return Stream.of(nullEvent, stringEvent, throwingToString);
    }

    /**
     * The base implementation of {@code preprocess} is empty; invoking it should not
     * throw any exception and must leave the appender state unchanged.
     */
//     @Test
//     void defaultPreprocessDoesNothing() throws Exception {
//         Method m = AsyncAppenderBase.class.getDeclaredMethod("preprocess", Object.class);
//         m.setAccessible(true);
//         assertDoesNotThrow(() -> m.invoke(defaultAppender, Integer.valueOf(42)));
//         assertFalse(defaultAppender.isStarted(), "Calling preprocess on a freshly constructed appender must not start it");
//     }

    /**
     * When a subclass overrides {@code preprocess}, the overridden method must be
     * invoked from {@code append}.
     */
    @Test
    void overriddenPreprocessIsInvokedFromAppend() {
        testAppender.reset();
        testAppender.publicAppend(123);
        assertTrue(testAppender.wasPreprocessCalled(), "The overridden preprocess method should have been called");
        assertEquals(Integer.valueOf(123), testAppender.getReceivedEvent(), "The event passed to preprocess should be the same as the one supplied to append");
    }

    @ParameterizedTest(name = "{index}: preprocess with event = {0}")
    @MethodSource("basicPreprocessProvider")
    void preprocessDoesNotThrowAndLeavesStateUntouched(Object event) throws Exception {
        ConfigSnapshot before = ConfigSnapshot.of(defaultAppender);
        assertDoesNotThrow(() -> invokePreprocess(defaultAppender, event));
        ConfigSnapshot after = ConfigSnapshot.of(defaultAppender);
        assertEquals(before, after, "Configuration fields must remain unchanged after preprocess");
    }

    @Test
    void preprocessDoesNotTriggerSideEffectObject() throws Exception {
        SideEffectObject.sideEffectCount = 0;
        Object event = new SideEffectObject();
        invokePreprocess(defaultAppender, event);
        assertEquals(0, SideEffectObject.sideEffectCount, "preprocess must not invoke any method on the event object");
    }

//     @Test
//     void preprocessDoesNotInteractWithMockitoMock() throws Exception {
//         Object mock = mock(Object.class);
//         doAnswer(invocation -> {
//             throw new AssertionError("preprocess should not call any method on the mock");
//         }).when(mock).toString();
//         invokePreprocess(defaultAppender, mock);
//         verifyZeroInteractions(mock);
//     }

    @Test
    void preprocessDoesNotCallOverriddenToString() throws Exception {
        class ToStringCountingObject {

            int callCount = 0;

            @Override
            public String toString() {
                callCount++;
                return "test";
            }
        }
        ToStringCountingObject event = new ToStringCountingObject();
        invokePreprocess(defaultAppender, event);
        assertEquals(0, event.callCount, "preprocess must not invoke toString() on the supplied event");
    }

    @Test
    void multiplePreprocessCallsDoNotAlterState() throws Exception {
        ConfigSnapshot before = ConfigSnapshot.of(defaultAppender);
        Object[] events = new Object[] { "first event", 12345, new Date() };
        for (Object ev : events) {
            invokePreprocess(defaultAppender, ev);
        }
        ConfigSnapshot after = ConfigSnapshot.of(defaultAppender);
        assertEquals(before, after, "State must stay unchanged after multiple preprocess invocations");
    }

    @Test
    void repeatedNullPreprocessCallsDoNotAlterState() throws Exception {
        ConfigSnapshot before = ConfigSnapshot.of(defaultAppender);
        invokePreprocess(defaultAppender, null);
        invokePreprocess(defaultAppender, null);
        ConfigSnapshot after = ConfigSnapshot.of(defaultAppender);
        assertEquals(before, after, "State must stay unchanged after repeated null preprocess calls");
    }

    @Test
    void nullPreprocessLeavesCustomConfigurationIntact() throws Exception {
        defaultAppender.setQueueSize(10);
        defaultAppender.setDiscardingThreshold(5);
        defaultAppender.setNeverBlock(true);
        defaultAppender.setMaxFlushTime(2000);
        assertEquals(10, defaultAppender.getQueueSize());
        assertEquals(5, defaultAppender.getDiscardingThreshold());
        assertTrue(defaultAppender.isNeverBlock());
        assertEquals(2000, defaultAppender.getMaxFlushTime());
        invokePreprocess(defaultAppender, null);
        assertEquals(10, defaultAppender.getQueueSize(), "queueSize must remain unchanged after null preprocess");
        assertEquals(5, defaultAppender.getDiscardingThreshold(), "discardingThreshold must remain unchanged after null preprocess");
        assertTrue(defaultAppender.isNeverBlock(), "neverBlock must remain unchanged after null preprocess");
        assertEquals(2000, defaultAppender.getMaxFlushTime(), "maxFlushTime must remain unchanged after null preprocess");
    }

    @Test
    void preprocessWithLargeArrayDoesNotThrow() throws Exception {
        int[] largeArray = new int[1024];
        assertDoesNotThrow(() -> invokePreprocess(defaultAppender, largeArray));
    }

    @Test
    void preprocessWithUnmodifiableListDoesNotThrow() throws Exception {
        List<String> unmodifiable = Collections.unmodifiableList(Arrays.asList("a", "b", "c"));
        assertDoesNotThrow(() -> invokePreprocess(defaultAppender, unmodifiable));
    }
}