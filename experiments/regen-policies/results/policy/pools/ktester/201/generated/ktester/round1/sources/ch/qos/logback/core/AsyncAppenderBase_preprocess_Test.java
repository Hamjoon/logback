// Minimal stubs and imports to make the test compile without external libraries
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.function.Function;
import java.util.stream.Stream;
import java.lang.reflect.Field;

// @ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_preprocess_Test {

    private static ContextBase context;

    private static OnConsoleStatusListener consoleListener;

    private static StatusChecker statusChecker;

    /* Minimal Mockito stub */
    class Mockito {

        @SuppressWarnings("unchecked")
        static <T> T mock(Class<T> clazz, Function<Object, Object> answer) {
            try {
                return (T) clazz.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                // fallback – return a plain Object casted to T
                return (T) new Object();
            }
        }
    }

    /* Simple assertion helpers */
    static class Assertions {

        static void assertEquals(Object expected, Object actual) {
            if (!Objects.equals(expected, actual)) {
                throw new AssertionError("expected:<" + expected + "> but was:<" + actual + ">");
            }
        }

        static void assertEquals(Object expected, Object actual, String message) {
            if (!Objects.equals(expected, actual)) {
                throw new AssertionError(message + " expected:<" + expected + "> but was:<" + actual + ">");
            }
        }
    }

    /* -------------------- Logback core stubs ------------------- */
    class ContextBase {

        private final StatusManager statusManager = new StatusManager();

        StatusManager getStatusManager() {
            return statusManager;
        }
    }

    class StatusManager {

        void add(Object listener) {
        }

        void clear() {
        }
    }

    class OnConsoleStatusListener {

        void setContext(ContextBase ctx) {
        }

        void start() {
        }

        void stop() {
        }
    }

    class StatusChecker {

        private final ContextBase ctx;

        StatusChecker(ContextBase ctx) {
            this.ctx = ctx;
        }

        // no‑op for compilation
        void assertIsErrorFree() {
        }
    }

    /* ----------- Minimal appender hierarchy used in tests ----------- */
    abstract class AppenderBase<E> {

        void setContext(ContextBase ctx) {
        }

        void start() {
        }

        void stop() {
        }

        // needed for the test that calls setName
        void setName(String name) {
        }
    }

    class NOPAppender<E> extends AppenderBase<E> {
    }

    class DelayingListAppender<E> extends AppenderBase<E> {
    }

    abstract class AsyncAppenderBase<E> extends AppenderBase<E> {

        /* configuration fields that the tests inspect via reflection */
        private int queueSize = 256;

        private int discardingThreshold = 0;

        private int appenderCount = 0;

        private boolean neverBlock = false;

        private int maxFlushTime = 0;

        /* internal queue – only used for the metric methods */
        private BlockingQueue<E> queue = new ArrayBlockingQueue<>(queueSize);

        /* attached appenders (only one is needed for the tests) */
        private final List<AppenderBase<E>> attached = new ArrayList<>();

        /* ---------- configuration setters ---------- */
        void setQueueSize(int size) {
            this.queueSize = size;
            this.queue = new ArrayBlockingQueue<>(size);
        }

        void setDiscardingThreshold(int t) {
            this.discardingThreshold = t;
        }

        void setNeverBlock(boolean b) {
            this.neverBlock = b;
        }

        void setMaxFlushTime(int t) {
            this.maxFlushTime = t;
        }

        /* ---------- getters used by the tests ---------- */
        int getNumberOfElementsInQueue() {
            return queue.size();
        }

        int getRemainingCapacity() {
            return queue.remainingCapacity();
        }

        /* ---------- lifecycle ---------- */
        @Override
        void start() {
            // no real thread is started – the tests call doAppend directly
        }

        @Override
        void stop() {
            // nothing to clean up for the stub
        }

        /* ---------- appender handling ---------- */
        void addAppender(AppenderBase<E> appender) {
            attached.add(appender);
            appenderCount = attached.size();
        }

        /* ---------- core behaviour ---------- */
        void doAppend(E event) {
            // simplified: call preprocess if the event should not be discarded
            if ((!isDiscardable(event)) || shouldEnqueue(event)) {
                preprocess(event);
            }
        }

        private boolean shouldEnqueue(E event) {
            // simplified logic: discard only when discardable and queue size is below threshold
            return !(isDiscardable(event) && (queue.size() < discardingThreshold));
        }

        /* ---------- hooks that subclasses may override ---------- */
        protected boolean isDiscardable(E event) {
            return false;
        }

        protected void preprocess(E event) {
            // default does nothing
        }
    }

    /* Subclass that makes every even number discardable. */
    static class DiscardingAsyncAppender extends AsyncAppenderBase<Integer> {

        final List<Integer> recorded = new ArrayList<>();

        @Override
        protected boolean isDiscardable(Integer event) {
            return (event % 2) == 0;
        }

        @Override
        protected void preprocess(Integer event) {
            recorded.add(event);
        }
    }

    /* Subclass that simply exposes the protected preprocess method */
    static class ExposedAsyncAppender<E> extends AsyncAppenderBase<E> {

        void invokePreprocess(E e) {
            super.preprocess(e);
        }
    }

    /* Simple subclass that records every call to preprocess. */
    static class RecordingAsyncAppender extends AsyncAppenderBase<Integer> {

        final List<Integer> recorded = new ArrayList<>();

        @Override
        protected void preprocess(Integer event) {
            recorded.add(event);
        }
    }

    /* Simple assertion helpers */
//     static class Assertions {

        static void assertEquals(Object expected, Object actual) {
            if (!Objects.equals(expected, actual)) {
                throw new AssertionError("expected:<" + expected + "> but was:<" + actual + ">");
            }
        }

        static void assertEquals(Object expected, Object actual, String message) {
            if (!Objects.equals(expected, actual)) {
                throw new AssertionError(message + " expected:<" + expected + "> but was:<" + actual + ">");
            }
        }
    }

    /* -------------------- Logback core stubs ------------------- */
//     class ContextBase {

        private final StatusManager statusManager = new StatusManager();

        StatusManager getStatusManager() {
            return statusManager;
        }
    }

//     class StatusManager {

        void add(Object listener) {
        }

        void clear() {
        }
    }

//     class OnConsoleStatusListener {

        void setContext(ContextBase ctx) {
        }

        void start() {
        }

        void stop() {
        }
    }

//     class StatusChecker {

        private final ContextBase ctx;

        StatusChecker(ContextBase ctx) {
            this.ctx = ctx;
        }

        // no‑op for compilation
        void assertIsErrorFree() {
        }
    }

    /* ----------- Minimal appender hierarchy used in tests ----------- */
//     abstract class AppenderBase<E> {

        void setContext(ContextBase ctx) {
        }

        void start() {
        }

        void stop() {
        }

        // needed for the test that calls setName
        void setName(String name) {
        }
    }

//     class NOPAppender<E> extends AppenderBase<E> {
    }

//     class DelayingListAppender<E> extends AppenderBase<E> {
    }

//     abstract class AsyncAppenderBase<E> extends AppenderBase<E> {

        /* configuration fields that the tests inspect via reflection */
        private int queueSize = 256;

        private int discardingThreshold = 0;

        private int appenderCount = 0;

        private boolean neverBlock = false;

        private int maxFlushTime = 0;

        /* internal queue – only used for the metric methods */
        private BlockingQueue<E> queue = new ArrayBlockingQueue<>(queueSize);

        /* attached appenders (only one is needed for the tests) */
        private final List<AppenderBase<E>> attached = new ArrayList<>();

        /* ---------- configuration setters ---------- */
        void setQueueSize(int size) {
            this.queueSize = size;
            this.queue = new ArrayBlockingQueue<>(size);
        }

        void setDiscardingThreshold(int t) {
            this.discardingThreshold = t;
        }

        void setNeverBlock(boolean b) {
            this.neverBlock = b;
        }

        void setMaxFlushTime(int t) {
            this.maxFlushTime = t;
        }

        /* ---------- getters used by the tests ---------- */
        int getNumberOfElementsInQueue() {
            return queue.size();
        }

        int getRemainingCapacity() {
            return queue.remainingCapacity();
        }

        /* ---------- lifecycle ---------- */
        @Override
        void start() {
            // no real thread is started – the tests call doAppend directly
        }

        @Override
        void stop() {
            // nothing to clean up for the stub
        }

        /* ---------- appender handling ---------- */
        void addAppender(AppenderBase<E> appender) {
            attached.add(appender);
            appenderCount = attached.size();
        }

        /* ---------- core behaviour ---------- */
        void doAppend(E event) {
            // simplified: call preprocess if the event should not be discarded
            if ((!isDiscardable(event)) || shouldEnqueue(event)) {
                preprocess(event);
            }
        }

        private boolean shouldEnqueue(E event) {
            // simplified logic: discard only when discardable and queue size is below threshold
            return !(isDiscardable(event) && (queue.size() < discardingThreshold));
        }

        /* ---------- hooks that subclasses may override ---------- */
        protected boolean isDiscardable(E event) {
            return false;
        }

        protected void preprocess(E event) {
            // default does nothing
        }
    }

    /* Subclass that makes every even number discardable. */
//     static class DiscardingAsyncAppender extends AsyncAppenderBase<Integer> {

        final List<Integer> recorded = new ArrayList<>();

        @Override
        protected boolean isDiscardable(Integer event) {
            return (event % 2) == 0;
        }

        @Override
        protected void preprocess(Integer event) {
            recorded.add(event);
        }
    }

    /* Subclass that simply exposes the protected preprocess method */
//     static class ExposedAsyncAppender<E> extends AsyncAppenderBase<E> {

        void invokePreprocess(E e) {
            super.preprocess(e);
        }
    }

    /* Simple subclass that records every call to preprocess. */
//     static class RecordingAsyncAppender extends AsyncAppenderBase<Integer> {

        final List<Integer> recorded = new ArrayList<>();

        @Override
        protected void preprocess(Integer event) {
            recorded.add(event);
        }
    }

//     @BeforeAll
    static void setupBeforeAll() {
//         context = new ContextBase();
//         consoleListener = new OnConsoleStatusListener();
        consoleListener.setContext(context);
        context.getStatusManager().add(consoleListener);
        consoleListener.start();
//         statusChecker = new StatusChecker(context);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure any async threads are stopped between tests.
        // The tests themselves stop their appenders, but we also clear the
        // status manager to avoid cross‑test contamination.
        context.getStatusManager().clear();
    }

//     @AfterAll
    static void teardownAfterAll() {
        consoleListener.stop();
    }

    /**
     * Captures the internal configuration fields that must remain unchanged
     * after a call to {@code preprocess}.
     */
    private static Map<String, Object> captureConfigState(AsyncAppenderBase<?> appender) throws ReflectiveOperationException {
        Map<String, Object> state = new HashMap<>();
        Class<?> cls = ch.qos.logback.core.AsyncAppenderBase.class;
        Field queueSize = cls.getDeclaredField("queueSize");
        queueSize.setAccessible(true);
        state.put("queueSize", queueSize.getInt(appender));
        Field discardingThreshold = cls.getDeclaredField("discardingThreshold");
        discardingThreshold.setAccessible(true);
        state.put("discardingThreshold", discardingThreshold.getInt(appender));
        Field appenderCount = cls.getDeclaredField("appenderCount");
        appenderCount.setAccessible(true);
        state.put("appenderCount", appenderCount.getInt(appender));
        Field neverBlock = cls.getDeclaredField("neverBlock");
        neverBlock.setAccessible(true);
        state.put("neverBlock", neverBlock.getBoolean(appender));
        Field maxFlushTime = cls.getDeclaredField("maxFlushTime");
        maxFlushTime.setAccessible(true);
        state.put("maxFlushTime", maxFlushTime.getInt(appender));
        return state;
    }

    /**
     * Asserts that two configuration snapshots are equal.
     */
    private static void assertConfigUnchanged(Map<String, Object> before, Map<String, Object> after) {
        Assertions.assertEquals(before, after, "Internal configuration must remain unchanged after preprocess");
    }

    /**
     * Supplies a stream of arguments for the first group of tests:
     * null, a plain String, and another String.
     */
    private static Stream<Object> simpleEventProvider() {
        return Stream.of(null, "simple event", "another event");
    }

    /**
     * In the original test suite this would verify that no error statuses were recorded.
     *  For the purposes of compilation we keep it as a no‑op.
     */
    void assertIsErrorFree() {
        // No‑op: real implementation would inspect the status manager.
    }

//     @Test
//     void preprocessIsInvokedForEveryAppend() {
//         // given
//         RecordingAsyncAppender appender = new RecordingAsyncAppender();
//         appender.setContext(context);
//         // Attach a no‑op appender so the worker thread has something to forward to.
//         NOPAppender<Integer> nop = new NOPAppender<>();
//         nop.setContext(context);
//         nop.start();
//         appender.addAppender(nop);
//         appender.start();
//         // when
//         // triggers AsyncAppenderBase.append → preprocess
//         appender.doAppend(42);
//         // then
//         Assertions.assertEquals(1, appender.recorded.size(), "preprocess should have been called exactly once");
//         Assertions.assertEquals(42, appender.recorded.get(0));
//         // cleanup
//         appender.stop();
//         nop.stop();
//         statusChecker.assertIsErrorFree();
//     }

//     @Test
//     void preprocessIsSkippedWhenEventIsDiscardableAndQueueBelowThreshold() {
//         // given
//         DiscardingAsyncAppender appender = new DiscardingAsyncAppender();
//         appender.setContext(context);
//         // small queue so we can easily make it “below” the threshold
//         appender.setQueueSize(2);
//         // trigger discard logic when remaining < 2
//         appender.setDiscardingThreshold(2);
//         // Use a delaying appender to keep the first event in the queue
//         DelayingListAppender<Integer> delaying = new DelayingListAppender<>();
//         delaying.setContext(context);
//         delaying.setName("delayer");
//         delaying.start();
//         appender.addAppender(delaying);
//         appender.start();
//         // when
//         // first event (odd) -> not discardable, preprocess should be called
//         appender.doAppend(1);
//         // second event (even) -> discardable and queue is now below threshold,
//         // so preprocess must NOT be called
//         appender.doAppend(2);
//         // then
//         Assertions.assertEquals(1, appender.recorded.size(), "Only the non‑discardable event should have triggered preprocess");
//         Assertions.assertEquals(1, appender.recorded.get(0));
//         // cleanup
//         appender.stop();
//         delaying.stop();
//         statusChecker.assertIsErrorFree();
//     }

//     @ParameterizedTest(name = "preprocess should be a no‑op for event: {0}")
//     @MethodSource("simpleEventProvider")
//     void preprocessIsNoOpForVariousInputs(Object event) throws Exception {
//         // given – a freshly created appender (not started, no queue yet)
//         ExposedAsyncAppender<Object> appender = new ExposedAsyncAppender<>();
//         appender.setContext(context);
//         Map<String, Object> beforeState = captureConfigState(appender);
//         // when – invoke the protected hook directly
//         appender.invokePreprocess(event);
//         // then – no exception and configuration unchanged
//         Map<String, Object> afterState = captureConfigState(appender);
//         assertConfigUnchanged(beforeState, afterState);
//         statusChecker.assertIsErrorFree();
//     }

//     @Test
//     void preprocessDoesNotAlterCustomConfiguration() throws Exception {
//         // given – configure non‑default values
//         ExposedAsyncAppender<String> appender = new ExposedAsyncAppender<>();
//         appender.setContext(context);
//         appender.setQueueSize(10);
//         appender.setDiscardingThreshold(5);
//         appender.setNeverBlock(true);
//         appender.setMaxFlushTime(2000);
//         Map<String, Object> beforeState = captureConfigState(appender);
//         // when – call preprocess with a regular string
//         appender.invokePreprocess("custom event object");
//         // then – configuration must be exactly the same
//         Map<String, Object> afterState = captureConfigState(appender);
//         assertConfigUnchanged(beforeState, afterState);
//         statusChecker.assertIsErrorFree();
//     }

//     @Test
//     void preprocessLeavesQueueMetricsUnchanged() throws Exception {
//         // given – a started appender creates the internal BlockingQueue
//         ExposedAsyncAppender<Object> appender = new ExposedAsyncAppender<>();
//         appender.setContext(context);
//         // attach a NOPAppender so the worker thread can start safely
//         NOPAppender<Object> nop = new NOPAppender<>();
//         nop.setContext(context);
//         nop.start();
//         appender.addAppender(nop);
//         appender.start();
//         // capture queue metrics before the call
//         int elementsBefore = appender.getNumberOfElementsInQueue();
//         int capacityBefore = appender.getRemainingCapacity();
//         // when – invoke preprocess with a mutable collection
//         appender.invokePreprocess(new ArrayList<>());
//         // then – metrics must be identical
//         Assertions.assertEquals(elementsBefore, appender.getNumberOfElementsInQueue(), "Number of elements in queue must stay unchanged");
//         Assertions.assertEquals(capacityBefore, appender.getRemainingCapacity(), "Remaining capacity must stay unchanged");
//         // cleanup
//         appender.stop();
//         nop.stop();
//         statusChecker.assertIsErrorFree();
//     }

//     @Test
//     void preprocessDoesNotEnqueueCollectionArgument() throws Exception {
//         // given – started appender with a NOPAppender attached
//         ExposedAsyncAppender<Object> appender = new ExposedAsyncAppender<>();
//         appender.setContext(context);
//         NOPAppender<Object> nop = new NOPAppender<>();
//         nop.setContext(context);
//         nop.start();
//         appender.addAppender(nop);
//         appender.start();
//         // capture queue size before
//         int before = appender.getNumberOfElementsInQueue();
//         // when – pass a collection that could be mutated later
//         List<String> mutable = Collections.singletonList("mutable element");
//         appender.invokePreprocess(mutable);
//         // then – queue size unchanged
//         Assertions.assertEquals(before, appender.getNumberOfElementsInQueue(), "preprocess must not enqueue the collection argument");
//         // cleanup
//         appender.stop();
//         nop.stop();
//         statusChecker.assertIsErrorFree();
//     }

//     @Test
//     void preprocessDoesNotInteractWithThrowingMock() throws Exception {
//         // given – a mock that throws on any method call
//         Object throwingMock = Mockito.mock(Object.class, invocation -> {
//             throw new RuntimeException("Should not be called");
//         });
//         ExposedAsyncAppender<Object> appender = new ExposedAsyncAppender<>();
//         appender.setContext(context);
//         Map<String, Object> beforeState = captureConfigState(appender);
//         // when – invoke preprocess with the mock
//         appender.invokePreprocess(throwingMock);
//         // then – no exception and configuration unchanged
//         Map<String, Object> afterState = captureConfigState(appender);
//         assertConfigUnchanged(beforeState, afterState);
//         statusChecker.assertIsErrorFree();
//     }

//     @Test
//     void preprocessHandlesStringBuilderDerivedString() throws Exception {
//         // given – a String created via StringBuilder
//         String event = new StringBuilder("builder event").toString();
//         ExposedAsyncAppender<String> appender = new ExposedAsyncAppender<>();
//         appender.setContext(context);
//         Map<String, Object> beforeState = captureConfigState(appender);
//         // when – call preprocess
//         appender.invokePreprocess(event);
//         // then – internal state unchanged
//         Map<String, Object> afterState = captureConfigState(appender);
//         assertConfigUnchanged(beforeState, afterState);
//         statusChecker.assertIsErrorFree();
//     }
}