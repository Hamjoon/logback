package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_getAppenderTracker_Test {

    /**
     * Minimal concrete implementation of the abstract {@code SiftingAppenderBase}
     *  used only for testing the {@code getAppenderTracker()} method.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected void append(String event) {
            // No‑op – not required for the getter test.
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

    /**
     * Parameter source that provides two scenarios:
     * <ol>
     *   <li>the {@code appenderTracker} field left {@code null}</li>
     *   <li>a mocked {@link AppenderTracker} instance</li>
     * </ol>
     */
    private static Stream<AppenderTracker<String>> trackerProvider() {
        @SuppressWarnings("unchecked")
        AppenderTracker<String> mockTracker = mock(AppenderTracker.class);
        return Stream.of(null, mockTracker);
    }

    @Test
    void getAppenderTracker_returnsSameInstanceThatWasSet() {
        // given: a concrete appender and a mocked AppenderTracker
        TestSiftingAppender appender = new TestSiftingAppender();
        @SuppressWarnings("unchecked")
        AppenderTracker<String> mockedTracker = mock(AppenderTracker.class);
        // the protected field can be accessed directly from the subclass
        appender.appenderTracker = mockedTracker;
        // when: the getter is invoked
        AppenderTracker<String> result = appender.getAppenderTracker();
        // then: the returned reference must be the same instance that was set
        assertSame(mockedTracker, result, "getAppenderTracker() should return the AppenderTracker that was assigned to the appender");
    }

    /**
     * Verifies that {@link SiftingAppenderBase#getAppenderTracker()} returns the
     * exact instance that is stored in the protected {@code appenderTracker}
     * field, including the {@code null} case.
     *
     * @param expectedTracker the tracker that will be assigned to the appender
     *                        before invoking the getter.
     */
    @ParameterizedTest
    @MethodSource("trackerProvider")
    void getAppenderTracker_returnsAssignedInstance(AppenderTracker<String> expectedTracker) {
        // given: a concrete appender instance
        TestSiftingAppender appender = new TestSiftingAppender();
        // directly assign the protected field (allowed because we are in a subclass)
        appender.appenderTracker = expectedTracker;
        // when: the getter is invoked
        AppenderTracker<String> actual = appender.getAppenderTracker();
        // then: the result must be the same reference that was set (or null)
        if (expectedTracker == null) {
            assertNull(actual, "Getter should return null when no tracker has been assigned");
        } else {
            assertSame(expectedTracker, actual, "Getter should return the exact AppenderTracker instance that was assigned");
        }
    }
}
