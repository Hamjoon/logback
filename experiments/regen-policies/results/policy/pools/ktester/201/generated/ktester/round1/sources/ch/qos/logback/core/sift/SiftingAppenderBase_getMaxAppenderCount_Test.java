import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
// import ch.qos.logback.core.spi.AppenderTracker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getMaxAppenderCount_Test {

    private TestSiftingAppender appender;

    /**
     * Concrete implementation used only for testing the base class behaviour.
     * It supplies minimal, no‑op {@link Discriminator} and {@link AppenderFactory}
     * implementations so that {@link SiftingAppenderBase#start()} can be called
     * safely.
     */
//     private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        /**
         * Simple discriminator that is always started and always returns a constant key.
         */
//         private static class DummyDiscriminator implements Discriminator<String> {

//             @Override
//             public String getDiscriminatingValue(String event) {
//                 return "default";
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
         * Simple appender factory that creates a no‑op {@link Appender}.
         */
//         private static class DummyAppenderFactory implements AppenderFactory<String> {

//             @Override
//             public Appender<String> buildAppender(String discriminatingValue) {
//                 return new AppenderBase<String>() {
// 
//                     @Override
//                     protected void append(String event) {
//                         // no‑op
//                     }
//                 };
//             }
        }

        public TestSiftingAppender() {
            // Provide the required components so that start() does not NPE.
//             setDiscriminator(new DummyDiscriminator());
//             setAppenderFactory(new DummyAppenderFactory());
            // A zero timeout is acceptable for these tests.
//             setTimeout(Duration.ZERO);
        }

//         @Override
//         protected void append(String event) {
//             // no‑op for tests
//         }

//         @Override
//         protected boolean eventMarksEndOfLife(String event) {
//             return false;
//         }

//         @Override
//         protected long getTimestamp(String event) {
//             return System.currentTimeMillis();
//         }
    }

    /**
     * Simple discriminator that is always started and always returns a constant key.
     */
//     private static class DummyDiscriminator implements Discriminator<String> {

//         @Override
//         public String getDiscriminatingValue(String event) {
//             return "default";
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
     * Simple appender factory that creates a no‑op {@link Appender}.
     */
//     private static class DummyAppenderFactory implements AppenderFactory<String> {

//         @Override
//         public Appender<String> buildAppender(String discriminatingValue) {
//             return new AppenderBase<String>() {
// 
//                 @Override
//                 protected void append(String event) {
//                     // no‑op
//                 }
//             };
//         }
    }

    /**
     * Simple discriminator that is always started and always returns a constant key.
     */
//     private static class DummyDiscriminator implements Discriminator<String> {

        @Override
        public String getDiscriminatingValue(String event) {
            return "default";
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

    /**
     * Simple appender factory that creates a no‑op {@link Appender}.
     */
//     private static class DummyAppenderFactory implements AppenderFactory<String> {

        @Override
        public Appender<String> buildAppender(String discriminatingValue) {
            return new AppenderBase<String>() {

                @Override
                protected void append(String event) {
                    // no‑op
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestSiftingAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test – mimics normal lifecycle.
//         if (appender != null && appender.isStarted()) {
//             appender.stop();
        }
    }

//     private static Stream<Integer> maxAppenderCountProvider() {
//         return Stream.of(5, 0, -1, Integer.MAX_VALUE, Integer.MIN_VALUE, AppenderTracker.DEFAULT_MAX_COMPONENTS);
//     }

//     @Test
//     void defaultMaxAppenderCount_isAppenderTrackerDefault() {
//         // The SiftingAppenderBase constructor initializes maxAppenderCount with
//         // AppenderTracker.DEFAULT_MAX_COMPONENTS.
//         int expected = AppenderTracker.DEFAULT_MAX_COMPONENTS;
//         int actual = appender.getMaxAppenderCount();
//         assertEquals(expected, actual, "Default maxAppenderCount should match AppenderTracker.DEFAULT_MAX_COMPONENTS");
//     }

//     @Test
//     void setMaxAppenderCount_updatesReturnedValue() {
//         int newLimit = 42;
//         appender.setMaxAppenderCount(newLimit);
//         int actual = appender.getMaxAppenderCount();
//         assertEquals(newLimit, actual, "After calling setMaxAppenderCount the getter should return the new value");
//     }

//     @ParameterizedTest
//     @MethodSource("maxAppenderCountProvider")
//     void setMaxAppenderCount_variousValues_reflectedInGetter(int value) {
//         appender.setMaxAppenderCount(value);
//         assertEquals(value, appender.getMaxAppenderCount(), "Getter should return the value set via setMaxAppenderCount");
//     }

//     @Test
//     void startAndStop_doNotChangeMaxAppenderCount() {
//         int initial = 7;
//         appender.setMaxAppenderCount(initial);
//         // lifecycle start
//         appender.start();
//         assertTrue(appender.isStarted(), "Appender should be started after start()");
//         assertEquals(initial, appender.getMaxAppenderCount(), "maxAppenderCount must stay unchanged after start()");
//         // lifecycle stop
//         appender.stop();
//         assertFalse(appender.isStarted(), "Appender should be stopped after stop()");
//         assertEquals(initial, appender.getMaxAppenderCount(), "maxAppenderCount must stay unchanged after stop()");
//     }

//     @Test
//     void sequentialSetMaxAppenderCount_lastCallWins() {
//         appender.setMaxAppenderCount(10);
//         appender.setMaxAppenderCount(20);
//         assertEquals(20, appender.getMaxAppenderCount(), "The last call to setMaxAppenderCount should determine the returned value");
//     }

//     @Test
//     void setAfterStart_updatesValue() {
//         appender.setMaxAppenderCount(5);
//         // start first
//         appender.start();
//         // then change
//         appender.setMaxAppenderCount(7);
//         assertEquals(7, appender.getMaxAppenderCount(), "Calling setMaxAppenderCount after start() must update the stored value");
//     }

//     @Test
//     void setAfterStop_updatesValue() {
//         appender.setMaxAppenderCount(5);
//         // stop first (no‑op if not started, but we still test)
//         appender.stop();
//         appender.setMaxAppenderCount(9);
//         assertEquals(9, appender.getMaxAppenderCount(), "Calling setMaxAppenderCount after stop() must update the stored value");
//     }

//     @Test
//     void setTimeout_doesNotAffectMaxAppenderCount(@Mock Duration mockDuration) {
//         int expected = 3;
//         appender.setMaxAppenderCount(expected);
//         appender.setTimeout(mockDuration);
//         assertEquals(expected, appender.getMaxAppenderCount(), "setTimeout should not modify maxAppenderCount");
//     }

//     @Test
//     void setAppenderFactory_doesNotAffectMaxAppenderCount(@Mock AppenderFactory<String> mockFactory) {
//         int expected = 4;
//         appender.setMaxAppenderCount(expected);
//         appender.setAppenderFactory(mockFactory);
//         assertEquals(expected, appender.getMaxAppenderCount(), "setAppenderFactory should not modify maxAppenderCount");
//     }

//     @Test
//     void setDiscriminator_doesNotAffectMaxAppenderCount(@Mock Discriminator<String> mockDiscriminator) {
//         int expected = 6;
//         appender.setMaxAppenderCount(expected);
//         appender.setDiscriminator(mockDiscriminator);
//         assertEquals(expected, appender.getMaxAppenderCount(), "setDiscriminator should not modify maxAppenderCount");
//     }

//     @Test
//     void setSiftModel_doesNotAffectMaxAppenderCount(@Mock SiftModel mockSiftModel) {
//         int expected = 2;
//         appender.setMaxAppenderCount(expected);
//         appender.setSiftModel(mockSiftModel);
//         assertEquals(expected, appender.getMaxAppenderCount(), "setSiftModel should not modify maxAppenderCount");
//     }

//     @Test
//     void setToConstant_DEFAULT_MAX_COMPONENTS_isReturnedUnchanged() {
//         int constant = AppenderTracker.DEFAULT_MAX_COMPONENTS;
//         appender.setMaxAppenderCount(constant);
//         assertEquals(constant, appender.getMaxAppenderCount(), "Setting maxAppenderCount to AppenderTracker.DEFAULT_MAX_COMPONENTS should be reflected exactly");
//     }
}