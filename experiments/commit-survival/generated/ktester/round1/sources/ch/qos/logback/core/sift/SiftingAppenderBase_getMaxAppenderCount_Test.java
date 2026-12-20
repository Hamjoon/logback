package ch.qos.logback.core.sift;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.sift.AppenderTracker;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getMaxAppenderCount_Test {

    private TestSiftingAppenderBase appender;

    /**
     * Concrete implementation of the abstract class used for testing.
     */
    private static class TestSiftingAppenderBase extends SiftingAppenderBase<String> {

        @Override
        protected void append(String event) {
            // no‑op – not needed for these tests
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return false;
        }

        @Override
        protected long getTimestamp(String event) {
            return System.currentTimeMillis();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSiftingAppenderBase();
        appender = new TestSiftingAppenderBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        appender = null;
        appender = null;
    }

    /**
     * Supplies a stream of arguments representing each test case.
     *
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>the value to set via {@code setMaxAppenderCount}</li>
     *   <li>a flag indicating whether {@code start()} should be invoked</li>
     *   <li>a flag indicating whether {@code stop()} should be invoked</li>
     *   <li>a flag indicating whether {@code setTimeout()} should be invoked</li>
     *   <li>a flag indicating whether {@code setDiscriminator()} should be invoked</li>
     *   <li>the expected value returned by {@code getMaxAppenderCount()}</li>
     * </ul>
     */
    private static Stream<Arguments> maxAppenderCountScenarios() {
        return Stream.of(// basic setter / getter
        Arguments.of(5, false, false, false, false, 5), // edge cases
        Arguments.of(0, false, false, false, false, 0), Arguments.of(-3, false, false, false, false, -3), Arguments.of(Integer.MAX_VALUE, false, false, false, false, Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE, false, false, false, false, Integer.MIN_VALUE), // lifecycle interactions
        // start()
        Arguments.of(15, true, false, false, false, 15), // stop()
        Arguments.of(7, false, true, false, false, 7), // unrelated configuration changes
        // setTimeout()
        Arguments.of(12, false, false, true, false, 12), // setDiscriminator()
        Arguments.of(3, false, false, false, true, 3));
    }

    @Test
    void defaultMaxAppenderCount_ShouldBeAppenderTrackerDefault() {
        // given – a freshly created appender (handled in @BeforeEach)
        // when
        int actual = appender.getMaxAppenderCount();
        // then
        assertEquals(AppenderTracker.DEFAULT_MAX_COMPONENTS, actual, "The default max appender count should match AppenderTracker.DEFAULT_MAX_COMPONENTS");
    }

    @Test
    void setMaxAppenderCount_ShouldReturnConfiguredValue() {
        // given
        int customMax = 42;
        appender.setMaxAppenderCount(customMax);
        // when
        int actual = appender.getMaxAppenderCount();
        // then
        assertEquals(customMax, actual, "getMaxAppenderCount() should return the value set via setMaxAppenderCount()");
    }

    @ParameterizedTest(name = "[{index}] setMaxAppenderCount({0}) → expected {5}")
    @MethodSource("maxAppenderCountScenarios")
    void setMaxAppenderCount_VariousScenarios_ShouldReturnConfiguredValue(int maxValue, boolean invokeStart, boolean invokeStop, boolean invokeSetTimeout, boolean invokeSetDiscriminator, int expected) {
        // given – configure the max count
        appender.setMaxAppenderCount(maxValue);
        // optional side‑effects that must NOT change the stored value
        if (invokeStart) {
            appender.start();
        }
        if (invokeStop) {
            appender.stop();
        }
        if (invokeSetTimeout) {
            // 5‑second timeout (the actual value is irrelevant for this test)
            appender.setTimeout(new Duration(5_000));
        }
        if (invokeSetDiscriminator) {
            @SuppressWarnings("unchecked")
            Discriminator<String> dummyDiscriminator = mock(Discriminator.class);
            appender.setDiscriminator(dummyDiscriminator);
        }
        // when
        int actual = appender.getMaxAppenderCount();
        // then
        assertEquals(expected, actual, "getMaxAppenderCount() should return the value set via setMaxAppenderCount() " + "and remain unchanged by unrelated method calls.");
    }
}