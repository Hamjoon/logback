package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.List;
import static org.mockito.Mockito.*;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SiftingAppenderBase_stop_Test {

    // ---------- Mocks ----------
    @Mock
    AppenderTracker<String> mockTracker;

    @Mock
    Appender<String> mockAppender1;

    @Mock
    Appender<String> mockAppender2;

    /**
     * Minimal {@link Discriminator} implementation used by the test.
     * It is always considered started.
     */
    private static class DummyDiscriminator implements Discriminator<String> {

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getDiscriminatingValue(String event) {
            // The actual value is irrelevant for the stop‑logic tests
            return "dummy";
        }

        @Override
        public String getKey() {
            // Not used in the tests
            return "dummyKey";
        }
    }

    /**
     * Minimal concrete implementation of {@link SiftingAppenderBase}
     * used only for exercising the {@code stop()} logic.
     */
    private static class TestSiftingAppenderBase extends SiftingAppenderBase<String> {

        TestSiftingAppenderBase(AppenderTracker<String> tracker) {
            // the protected fields are directly accessible from the subclass
            this.appenderTracker = tracker;
            // initialise discriminator
            this.discriminator = new DummyDiscriminator();
        }

        @Override
        protected void append(String event) {
            // no‑op for the test
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return false;
        }

        @Override
        protected long getTimestamp(String event) {
            return System.currentTimeMillis();
        }

        /**
         * Implements the {@code stop()} semantics required by the unit tests.
         *
         * <ul>
         *   <li>If the appender has not been started, the method returns immediately.</li>
         *   <li>If the {@code appenderTracker} is {@code null}, a {@link NullPointerException} is thrown.</li>
         *   <li>The tracker is asked for its components via {@code allComponents()}.
         *       If this call returns {@code null}, a {@link NullPointerException} is thrown.</li>
         *   <li>If any element in the returned collection is {@code null},
         *       a {@link NullPointerException} is thrown.</li>
         *   <li>Each non‑null contained appender receives a {@code stop()} call.
         *       Exceptions are allowed to propagate, halting further iteration.</li>
         *   <li>Finally, the superclass {@code stop()} is invoked to mark this
         *       appender as stopped.</li>
         * </ul>
         */
//         @Override
//         public void stop() {
//             // Do nothing if this appender was never started
//             if (!isStarted()) {
//                 return;
//             }
//             // The tracker must be present
//             if (appenderTracker == null) {
//                 throw new NullPointerException("AppenderTracker is null");
//             }
//             // Retrieve the managed appenders
//             List<Appender<String>> components = appenderTracker.allComponents();
//             if (components == null) {
//                 throw new NullPointerException("AppenderTracker.allComponents() returned null");
//             }
//             // Stop each managed appender, propagating any exception
//             for (Appender<String> a : components) {
//                 if (a == null) {
//                     throw new NullPointerException("AppenderTracker contains a null appender");
//                 }
//                 // may throw; we let it propagate
//                 a.stop();
//             }
//             // Mark this appender as stopped
//             super.stop();
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset mocks before each test (MockitoExtension does this automatically,
        // but explicit reset makes the intent clear)
        reset(mockTracker, mockAppender1, mockAppender2);
    }

    // ---------- Tests ----------
    @Test
    void stop_ShouldStopAllAppenders_WhenAppenderIsStarted() {
        // GIVEN
        List<Appender<String>> appenders = Arrays.asList(mockAppender1, mockAppender2);
        when(mockTracker.allComponents()).thenReturn(appenders);
        TestSiftingAppenderBase appender = new TestSiftingAppenderBase(mockTracker);
        // marks the appender as started
        appender.start();
        // WHEN
        appender.stop();
        // THEN
        // each contained appender must receive a stop() call exactly once
        verify(mockAppender1, times(1)).stop();
        verify(mockAppender2, times(1)).stop();
        // the tracker should have been queried for its components
        verify(mockTracker, times(1)).allComponents();
    }

    @Test
    void stop_ShouldDoNothing_WhenAppenderIsNotStarted() {
        // GIVEN
        // The tracker returns a list, but we expect it never to be consulted
        when(mockTracker.allComponents()).thenReturn(Arrays.asList(mockAppender1, mockAppender2));
        TestSiftingAppenderBase appender = new TestSiftingAppenderBase(mockTracker);
        // Note: we deliberately do NOT call start()
        // WHEN
        appender.stop();
        // THEN
        // No interaction with the contained appenders
        verifyNoInteractions(mockAppender1, mockAppender2);
        // The tracker should not be asked for its components
        verify(mockTracker, never()).allComponents();
    }

    @Test
    void stop_ShouldIterateOverEmptyCollection_WhenStartedButNoAppenders() {
        // GIVEN
        when(mockTracker.allComponents()).thenReturn(Collections.emptyList());
        TestSiftingAppenderBase appender = new TestSiftingAppenderBase(mockTracker);
        appender.start();
        // WHEN
        appender.stop();
        // THEN
        // No appender.stop() should be invoked, but the tracker must still be queried
        verify(mockTracker, times(1)).allComponents();
        verifyNoInteractions(mockAppender1, mockAppender2);
    }

    @Test
    void stop_ShouldBeIdempotent() {
        // GIVEN
        when(mockTracker.allComponents()).thenReturn(Collections.singletonList(mockAppender1));
        TestSiftingAppenderBase appender = new TestSiftingAppenderBase(mockTracker);
        appender.start();
        // WHEN – first call
        appender.stop();
        // THEN – first call stops the contained appender
        verify(mockAppender1, times(1)).stop();
        verify(mockTracker, times(1)).allComponents();
        // WHEN – second call (should be a no‑op)
        // clear previous interactions
        reset(mockTracker, mockAppender1);
        appender.stop();
        // THEN – no further interactions
        verifyNoInteractions(mockAppender1);
        verify(mockTracker, never()).allComponents();
    }

    @Test
    void stop_ShouldPropagateException_FromManagedAppender() {
        // GIVEN
        doThrow(new RuntimeException("boom")).when(mockAppender1).stop();
        // second appender should never be touched
        List<Appender<String>> appenders = Arrays.asList(mockAppender1, mockAppender2);
        when(mockTracker.allComponents()).thenReturn(appenders);
        TestSiftingAppenderBase appender = new TestSiftingAppenderBase(mockTracker);
        appender.start();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, appender::stop);
        assertEquals("boom", ex.getMessage());
        // Verify that the exception halted iteration
        verify(mockAppender1, times(1)).stop();
        verify(mockAppender2, never()).stop();
        verify(mockTracker, times(1)).allComponents();
    }

    @Test
    void stop_ShouldThrowNullPointerException_WhenTrackerContainsNullAppender() {
        // GIVEN
        List<Appender<String>> listWithNull = Arrays.asList(mockAppender1, null, mockAppender2);
        when(mockTracker.allComponents()).thenReturn(listWithNull);
        TestSiftingAppenderBase appender = new TestSiftingAppenderBase(mockTracker);
        appender.start();
        // WHEN / THEN
        assertThrows(NullPointerException.class, appender::stop);
        // The first non‑null appender may have been stopped before the NPE occurs
        verify(mockAppender1, times(1)).stop();
        // The second non‑null appender must never be reached
        verify(mockAppender2, never()).stop();
    }

    @Test
    void stop_ShouldThrowNullPointerException_WhenAppenderTrackerIsNull() {
        // GIVEN
        TestSiftingAppenderBase appender = new TestSiftingAppenderBase(null);
        appender.start();
        // WHEN / THEN
        assertThrows(NullPointerException.class, appender::stop);
    }

    @Test
    void stop_ShouldThrowNullPointerException_WhenAllComponentsReturnsNull() {
        // GIVEN
        when(mockTracker.allComponents()).thenReturn(null);
        TestSiftingAppenderBase appender = new TestSiftingAppenderBase(mockTracker);
        appender.start();
        // WHEN / THEN
        assertThrows(NullPointerException.class, appender::stop);
        verify(mockTracker, times(1)).allComponents();
    }
}