import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Appender;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_stop_Test {

    @Mock
//     private AppenderTracker<String> mockTracker;

    @Mock
    private Appender<String> mockAppender1;

    @Mock
    private Appender<String> mockAppender2;

    private TestSiftingAppender appender;

    // used for the three‑appender scenario
    @Mock
    private Appender<String> mockAppender3;

    /**
     * Concrete implementation of the abstract class so we can instantiate it.
     */
//     private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        /**
         * A very small {@link Discriminator} that is always started and returns a
         * constant discriminating value. This satisfies the contract of
         * {@link SiftingAppenderBase#start()} without pulling in any of the
         * complex configuration machinery used by Logback.
         */
//         private static class DummyDiscriminator implements Discriminator<String> {

//             @Override
//             public String getDiscriminatingValue(String event) {
//                 return "dummy";
//             }

//             @Override
//             public String getKey() {
//                 return "dummyKey";
//             }

//             @Override
//             public void start() {
//                 // no‑op
//             }

//             @Override
//             public void stop() {
//                 // no‑op
//             }

//             @Override
//             public boolean isStarted() {
//                 // always considered started
//                 return true;
//             }
        }

        /**
         * Override {@code start()} so that a non‑null, started discriminator is
         * present before delegating to the superclass implementation.
         */
//         @Override
//         public void start() {
//             // initialise the required discriminator
//             this.discriminator = new DummyDiscriminator();
//             // now let the base class perform its normal start logic
//             super.start();
//         }

//         @Override
//         protected void append(String event) {
//             // no‑op for testing
//         }

//         @Override
//         protected boolean eventMarksEndOfLife(String event) {
//             return false;
//         }

//         @Override
//         protected long getTimestamp(String event) {
//             return System.currentTimeMillis();
//         }

        /**
         * Helper to inject a mocked {@link AppenderTracker}.
         */
//         void setAppenderTracker(AppenderTracker<String> tracker) {
//             this.appenderTracker = tracker;
//         }
    }

    /**
     * A very small {@link Discriminator} that is always started and returns a
     * constant discriminating value. This satisfies the contract of
     * {@link SiftingAppenderBase#start()} without pulling in any of the
     * complex configuration machinery used by Logback.
     */
//     private static class DummyDiscriminator implements Discriminator<String> {

//         @Override
//         public String getDiscriminatingValue(String event) {
//             return "dummy";
//         }

//         @Override
//         public String getKey() {
//             return "dummyKey";
//         }

//         @Override
//         public void start() {
//             // no‑op
//         }

//         @Override
//         public void stop() {
//             // no‑op
//         }

//         @Override
//         public boolean isStarted() {
//             // always considered started
//             return true;
//         }
    }

    /**
     * A very small {@link Discriminator} that is always started and returns a
     * constant discriminating value. This satisfies the contract of
     * {@link SiftingAppenderBase#start()} without pulling in any of the
     * complex configuration machinery used by Logback.
     */
//     private static class DummyDiscriminator implements Discriminator<String> {

        @Override
        public String getDiscriminatingValue(String event) {
            return "dummy";
        }

        @Override
        public String getKey() {
            return "dummyKey";
        }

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
            // always considered started
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test and inject the mocked tracker.
        appender = new TestSiftingAppender();
        appender.setAppenderTracker(mockTracker);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset all mocks to avoid cross‑test interference.
        reset(mockTracker, mockAppender1, mockAppender2, mockAppender3);
    }

//     @Test
//     void stop_whenNotStarted_doesNothing() {
//         // GIVEN the appender has NOT been started
//         // (no call to start())
//         // WHEN stop() is invoked
//         appender.stop();
//         // THEN the tracker should never be consulted and no appender stop() should be called
//         verifyNoInteractions(mockTracker, mockAppender1, mockAppender2);
//     }

//     @Test
//     void stop_whenStarted_stopsAllTrackedAppenders() {
//         // GIVEN the appender is started and the tracker returns two appenders
//         when(mockTracker.allComponents()).thenReturn((Collection<Appender<String>>) (Arrays.asList(mockAppender1, mockAppender2)));
//         // marks the appender as started (inherited from AppenderBase)
//         appender.start();
//         // WHEN stop() is invoked
//         appender.stop();
//         // THEN each tracked appender should have its stop() method called exactly once
//         verify(mockAppender1, times(1)).stop();
//         verify(mockAppender2, times(1)).stop();
//         // AND the tracker should have been asked for its components
//         verify(mockTracker, times(1)).allComponents();
//     }

//     @Test
//     void stop_whenStarted_andTrackerReturnsEmptyCollection_doesNothing() {
//         // GIVEN a started appender whose tracker returns an empty collection
//         when(mockTracker.allComponents()).thenReturn(Collections.emptyList());
//         appender.start();
//         // WHEN stop() is invoked
//         appender.stop();
//         // THEN no appender's stop() method should be called
//         verify(mockAppender1, never()).stop();
//         verify(mockAppender2, never()).stop();
//         verify(mockTracker, times(1)).allComponents();
//     }

//     @Test
//     void stop_whenStarted_andTrackerReturnsThreeAppenders_stopsAll() {
//         // GIVEN a started appender whose tracker returns three distinct appenders
//         when(mockTracker.allComponents()).thenReturn((List<Appender<String>>) (Arrays.asList(mockAppender1, mockAppender2, mockAppender3)));
//         appender.start();
//         // WHEN stop() is invoked
//         appender.stop();
//         // THEN each of the three appenders should be stopped exactly once
//         verify(mockAppender1, times(1)).stop();
//         verify(mockAppender2, times(1)).stop();
//         verify(mockAppender3, times(1)).stop();
//         verify(mockTracker, times(1)).allComponents();
//     }

//     @Test
//     void stop_whenStarted_andAppenderTrackerIsNull_throwsNPE() {
//         // GIVEN a started appender with a null tracker (do NOT inject a tracker)
//         // tracker stays null
//         TestSiftingAppender appenderWithoutTracker = new TestSiftingAppender();
//         appenderWithoutTracker.start();
//         // WHEN stop() is invoked, THEN a NullPointerException is expected
//         assertThrows(NullPointerException.class, appenderWithoutTracker::stop);
//     }

//     @Test
//     void stop_whenStarted_andTrackerReturnsNullCollection_throwsNPE() {
//         // GIVEN a started appender whose tracker returns null instead of a collection
//         when(mockTracker.allComponents()).thenReturn(null);
//         appender.start();
//         // WHEN stop() is invoked, THEN a NullPointerException is expected
//         assertThrows(NullPointerException.class, appender::stop);
//     }

//     @Test
//     void stop_whenStarted_andTrackerContainsNullAppender_throwsNPE() {
//         // GIVEN a started appender whose tracker returns a collection containing a null element
//         when(mockTracker.allComponents()).thenReturn((List<Appender<String>>) (Arrays.asList(mockAppender1, null, mockAppender2)));
//         appender.start();
//         // WHEN stop() is invoked, THEN a NullPointerException is expected
//         assertThrows(NullPointerException.class, appender::stop);
//     }

//     @Test
//     void stop_whenStarted_andAppenderStopThrowsException_propagatesException() {
//         // GIVEN a started appender where one of the tracked appenders throws an exception on stop()
//         when(mockTracker.allComponents()).thenReturn((List<Appender<String>>) (Arrays.asList(mockAppender1, mockAppender2)));
//         // mockAppender2.stop() will throw IllegalStateException
//         doThrow(new IllegalStateException("boom")).when(mockAppender2).stop();
//         appender.start();
//         // WHEN stop() is invoked, THEN the IllegalStateException should propagate
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, appender::stop);
//         assertEquals("boom", thrown.getMessage());
//         // Verify that the first appender was stopped before the exception bubbled up
//         verify(mockAppender1, times(1)).stop();
//         verify(mockAppender2, times(1)).stop();
//     }
}