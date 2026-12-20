package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_stop_Test {

    // ---------------------------------------------------------------------
    @Mock
    private AppenderTracker<String> mockTracker;

    @Mock
    private Appender<String> mockAppender1;

    @Mock
    private Appender<String> mockAppender2;

    // ---------------------------------------------------------------------
    private TestSiftingAppender appender;

    // ---------------------------------------------------------------------
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected void append(String event) {
            // no‑op for the purpose of these tests
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return false;
        }

        @Override
        protected long getTimestamp(String event) {
            return System.currentTimeMillis();
        }

        // expose protected fields for the test
        void setAppenderTracker(AppenderTracker<String> tracker) {
            this.appenderTracker = tracker;
        }

        void setStarted(boolean started) {
            // 'started' is a protected field in AppenderBase
            this.started = started;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSiftingAppender();
        appender.setAppenderTracker(mockTracker);
        // By default we consider the appender not started; individual tests
        // will set the desired state.
    }

    // ---------------------------------------------------------------------
    @Test
    void stopStopsAllAppendersWhenStarted() {
        // GIVEN
        when(mockTracker.allComponents()).thenReturn(Arrays.asList(mockAppender1, mockAppender2));
        appender.setStarted(true);
        // WHEN
        appender.stop();
        // THEN
        verify(mockAppender1, times(1)).stop();
        verify(mockAppender2, times(1)).stop();
        verifyNoMoreInteractions(mockAppender1, mockAppender2);
    }

    @Test
    void stopDoesNothingWhenNotStarted() {
        // GIVEN
        // The appender is left in the default not‑started state (started == false)
        // WHEN
        appender.stop();
        // THEN
        verifyNoInteractions(mockTracker, mockAppender1, mockAppender2);
    }

    /**
     * stopWhenStartedNoAppenders:
     *  The appender is started but the tracker reports an empty collection.
     *  No Appender.stop() should be invoked and the method should complete normally.
     */
    @Test
    void stopWhenStartedNoAppenders() {
        // GIVEN
        when(mockTracker.allComponents()).thenReturn(Collections.emptyList());
        appender.setStarted(true);
        // WHEN
        appender.stop();
        // THEN
        // No stop() calls because there are no components
        verify(mockTracker, times(1)).allComponents();
        verifyNoInteractions(mockAppender1, mockAppender2);
    }

    /**
     * stopWhenStartedSingleAppender:
     *  The tracker holds exactly one appender. After stop() it must receive a single invocation.
     */
    @Test
    void stopWhenStartedSingleAppender() {
        // GIVEN
        when(mockTracker.allComponents()).thenReturn(Collections.singletonList(mockAppender1));
        appender.setStarted(true);
        // WHEN
        appender.stop();
        // THEN
        verify(mockAppender1, times(1)).stop();
        verifyNoMoreInteractions(mockAppender1);
        verifyNoInteractions(mockAppender2);
    }

    /**
     * stopWhenStartedMultipleAppenders:
     *  The tracker contains three distinct appenders; each must be stopped exactly once.
     */
    @Test
    void stopWhenStartedMultipleAppenders() {
        // GIVEN
        Appender<String> mockAppender3 = mock(Appender.class);
        List<Appender<String>> components = Arrays.asList(mockAppender1, mockAppender2, mockAppender3);
        when(mockTracker.allComponents()).thenReturn(components);
        appender.setStarted(true);
        // WHEN
        appender.stop();
        // THEN
        verify(mockAppender1, times(1)).stop();
        verify(mockAppender2, times(1)).stop();
        verify(mockAppender3, times(1)).stop();
        verifyNoMoreInteractions(mockAppender1, mockAppender2, mockAppender3);
    }

    /**
     * stopWhenStartedAppenderStopThrowsException:
     *  If any tracked appender throws during stop(), the exception propagates.
     */
    @Test
    void stopWhenStartedAppenderStopThrowsException() {
        // GIVEN
        RuntimeException boom = new RuntimeException("boom");
        when(mockTracker.allComponents()).thenReturn(Collections.singletonList(mockAppender1));
        doThrow(boom).when(mockAppender1).stop();
        appender.setStarted(true);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.stop());
        assertSame(boom, thrown, "Exception should propagate unchanged");
    }

    /**
     * stopIdempotentAfterFirstCall:
     *  Calling stop() multiple times should simply forward the call each time.
     *  Verify that each underlying appender receives a stop() invocation per call.
     */
    @Test
    void stopIdempotentAfterFirstCall() {
        // GIVEN
        when(mockTracker.allComponents()).thenReturn(Arrays.asList(mockAppender1, mockAppender2));
        appender.setStarted(true);
        // WHEN – first call
        appender.stop();
        // WHEN – second call
        appender.stop();
        // THEN – each appender should have been stopped twice
        verify(mockAppender1, times(2)).stop();
        verify(mockAppender2, times(2)).stop();
        verifyNoMoreInteractions(mockAppender1, mockAppender2);
    }

    /**
     * stopWhenTrackerIsNull:
     *  If the internal appenderTracker is null, a NullPointerException is expected.
     */
    @Test
    void stopWhenTrackerIsNull() {
        // GIVEN
        appender.setAppenderTracker(null);
        appender.setStarted(true);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.stop(), "Calling stop() with a null tracker should throw NPE");
    }
}
