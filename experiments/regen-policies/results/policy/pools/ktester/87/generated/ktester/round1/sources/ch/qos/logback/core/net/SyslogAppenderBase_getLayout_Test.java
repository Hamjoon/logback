package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.LayoutBase;
import java.net.SocketException;
import java.net.UnknownHostException;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getLayout_Test {

    private TestSyslogAppender appender;

    @Mock
    private Layout<String> mockLayout;

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase}.
     * <p>
     * The only responsibility here is to supply a non‑null {@link SyslogOutputStream}
     * so that {@code start()} and {@code stop()} can be invoked safely.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        /**
         * A dummy {@link SyslogOutputStream} that does nothing.
         */
        private static class DummySyslogOutputStream extends SyslogOutputStream {

            DummySyslogOutputStream() throws UnknownHostException, SocketException {
                // “localhost” and an arbitrary port are sufficient – the stream is never used.
                super("localhost", 0);
            }

            @Override
            public void write(int b) {
                // no‑op
            }

            @Override
            public void write(byte[] b) {
                // no‑op
            }

            @Override
            public int getSendBufferSize() {
                return 0;
            }

//             @Override
//             public void setSendBufferSize(int size) {
//                 // no‑op
//             }

            @Override
            public void close() {
                // no‑op
            }
        }

        @Override
        public Layout<String> buildLayout() {
            // Not used in the tests that focus on getLayout()
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            // Return a harmless, non‑null stream so that start() does not NPE.
            try {
                return new DummySyslogOutputStream();
            } catch (Exception e) {
                // If something unexpected happens, fail fast – the tests would otherwise
                // mask the real problem.
                throw new IllegalStateException(e);
            }
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Not used in the tests that focus on getLayout()
            return 0;
        }
    }

    /**
     * A dummy {@link SyslogOutputStream} that does nothing.
     */
    private static class DummySyslogOutputStream extends SyslogOutputStream {

        DummySyslogOutputStream() throws UnknownHostException, SocketException {
            // “localhost” and an arbitrary port are sufficient – the stream is never used.
            super("localhost", 0);
        }

        @Override
        public void write(int b) {
            // no‑op
        }

        @Override
        public void write(byte[] b) {
            // no‑op
        }

        @Override
        public int getSendBufferSize() {
            return 0;
        }

//         @Override
//         public void setSendBufferSize(int size) {
//             // no‑op
//         }

        @Override
        public void close() {
            // no‑op
        }
    }

    /**
     * A dummy {@link SyslogOutputStream} that does nothing.
     */
//     private static class DummySyslogOutputStream extends SyslogOutputStream {

        DummySyslogOutputStream() throws UnknownHostException, SocketException {
            // “localhost” and an arbitrary port are sufficient – the stream is never used.
            super("localhost", 0);
        }

        @Override
        public void write(int b) {
            // no‑op
        }

        @Override
        public void write(byte[] b) {
            // no‑op
        }

        @Override
        public int getSendBufferSize() {
            return 0;
        }

        @Override
        public void setSendBufferSize(int size) {
            // no‑op
        }

        @Override
        public void close() {
            // no‑op
        }
    }

    /**
     * Simple mutable Layout implementation used for the immutability test.
     */
    private static class MutableLayout extends LayoutBase<String> {

        private String state = "initial";

        void setState(String newState) {
            this.state = newState;
        }

        String getState() {
            return state;
        }

        @Override
        public String doLayout(String event) {
            // The actual layout content is irrelevant for the test.
            return null;
        }
    }

    /**
     * Custom Layout that records whether its methods have been invoked.
     */
    private static class RecordingLayout extends LayoutBase<String> {

        final List<String> calls = new ArrayList<>();

        @Override
        public String doLayout(String event) {
            calls.add("doLayout");
            return event;
        }
    }

    /**
     * Runs before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSyslogAppender();
    }

    /**
     * Runs after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender does not hold onto resources between tests.
        if (appender != null) {
            // safe to call even if never started
            appender.stop();
        }
        appender = null;
    }

    /**
     * Verifies that {@code getLayout()} returns the layout that was set via {@code setLayout()}.
     */
    @Test
    void getLayout_returnsLayoutSetBySetter() {
        // given
        appender.setLayout(mockLayout);
        // when
        Layout<String> result = appender.getLayout();
        // then
        assertSame(mockLayout, result, "getLayout() should return the Layout instance previously supplied to setLayout()");
    }

    /**
     * Verifies that the default layout is {@code null} when no layout has been configured.
     */
    @Test
    void getLayout_returnsNullWhenNotConfigured() {
        // given – no layout is set on the freshly created appender
        // when
        Layout<String> result = appender.getLayout();
        // then
        assertNull(result, "The default layout should be null before any call to setLayout()");
    }

    /**
     * {@code GetLayout_ImmutabilityCheck}: the returned reference is the same internal one.
     */
    @Test
    void getLayout_returnsSameReferenceAndReflectsExternalMutation() {
        // given
        MutableLayout mutableLayout = new MutableLayout();
        appender.setLayout(mutableLayout);
        // when
        Layout<String> returned = appender.getLayout();
        assertSame(mutableLayout, returned, "Returned layout must be the same instance stored internally");
        // mutate the layout via its own API
        mutableLayout.setState("changed");
        // then
        assertEquals("changed", ((MutableLayout) appender.getLayout()).getState(), "Internal state should reflect external mutation because the reference is shared");
    }

    /**
     * {@code GetLayout_SetNullAfterNonNull}: clearing the layout via {@code setLayout(null)}.
     */
    @Test
    void getLayout_returnsNullAfterClearingLayout() {
        // given
        appender.setLayout(mockLayout);
        assertNotNull(appender.getLayout(), "Pre‑condition: layout should be non‑null after first setLayout");
        // when
        appender.setLayout(null);
        // then
        assertNull(appender.getLayout(), "After setLayout(null) the layout must be null");
    }

    /**
     * {@code GetLayout_MultipleSetCalls}: the last call wins.
     */
    @Test
    void getLayout_returnsLastLayoutWhenSetMultipleTimes() {
        // given three distinct mock layouts
        Layout<String> first = mock(Layout.class, "first");
        Layout<String> second = mock(Layout.class, "second");
        Layout<String> third = mock(Layout.class, "third");
        // when
        appender.setLayout(first);
        appender.setLayout(second);
        appender.setLayout(third);
        // then
        assertSame(third, appender.getLayout(), "The layout returned should be the one supplied by the last setLayout call");
    }

    /**
     * {@code GetLayout_AfterStartStop}: lifecycle methods must not alter the stored layout.
     */
    @Test
    void getLayout_isUnaffectedByStartAndStop() {
        // given
        Layout<String> startStopLayout = mock(Layout.class, "startStop");
        appender.setLayout(startStopLayout);
        // when
        // uses the dummy SyslogOutputStream – no NPE now
        appender.start();
        appender.stop();
        // then
        assertSame(startStopLayout, appender.getLayout(), "Layout should remain unchanged after start() and stop() calls");
    }

    /**
     * {@code GetLayout_WithCustomLayoutImplementation}: the appender stores the exact instance supplied.
     */
    @Test
    void getLayout_returnsCustomLayoutInstanceWithoutWrapping() {
        // given
        RecordingLayout customLayout = new RecordingLayout();
        appender.setLayout(customLayout);
        // when
        Layout<String> result = appender.getLayout();
        // then
        assertSame(customLayout, result, "SyslogAppenderBase must not wrap or replace the supplied Layout implementation");
        // sanity check that the custom layout works (optional)
        result.doLayout("test");
        assertTrue(customLayout.calls.contains("doLayout"), "Custom layout should have been invoked directly, confirming the stored reference");
    }

    /**
     * {@code GetLayout_ThreadSafety}: concurrent setLayout calls should not corrupt the internal reference.
     */
    @Test
    void getLayout_isThreadSafeUnderConcurrentSetLayoutCalls() throws Exception {
        // given three distinct layout instances
        Layout<String> layoutA = mock(Layout.class, "A");
        Layout<String> layoutB = mock(Layout.class, "B");
        Layout<String> layoutC = mock(Layout.class, "C");
        List<Layout<String>> layouts = Arrays.asList(layoutA, layoutB, layoutC);
        ExecutorService executor = Executors.newFixedThreadPool(3);
        CountDownLatch ready = new CountDownLatch(3);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        // each thread will wait on the start latch, then set a distinct layout
        for (Layout<String> l : layouts) {
            futures.add(executor.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                } catch (InterruptedException ignored) {
                }
                appender.setLayout(l);
                return null;
            }));
        }
        // wait until all threads are ready
        assertTrue(ready.await(2, TimeUnit.SECONDS), "All worker threads should be ready");
        // let them race
        start.countDown();
        // wait for completion
        for (Future<?> f : futures) {
            f.get(2, TimeUnit.SECONDS);
        }
        executor.shutdownNow();
        // when
        Layout<String> finalLayout = appender.getLayout();
        // then
        assertNotNull(finalLayout, "Final layout must not be null after concurrent updates");
        assertTrue(layouts.contains(finalLayout), "Final layout should be one of the layouts that were set concurrently");
    }
}