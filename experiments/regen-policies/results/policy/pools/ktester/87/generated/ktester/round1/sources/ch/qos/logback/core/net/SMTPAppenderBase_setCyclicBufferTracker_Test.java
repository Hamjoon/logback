package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setCyclicBufferTracker_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used only for testing the protected members of SMTPAppenderBase.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op for test
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // not needed for this test
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to avoid side‑effects if start() were called in future tests.
        appender.stop();
    }

    /**
     * Supplies the argument sets for {@link #setCyclicBufferTracker_variousScenarios}.
     *
     * @return a stream of arguments, each representing one test case.
     */
    private static Stream<Arguments> provideSetCyclicBufferTrackerCases() {
        // Create distinct mock trackers for clarity.
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<String> mockTracker = mock(CyclicBufferTracker.class);
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<String> trackerA = mock(CyclicBufferTracker.class);
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<String> trackerB = mock(CyclicBufferTracker.class);
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<String> sameTracker = mock(CyclicBufferTracker.class);
        return Stream.of(// 1. Passing null clears any existing reference.
        Arguments.of("null input clears tracker", // no initial tracker
        null, // set null
        null, // expected result
        null), // 2. Setting a fresh mock tracker stores the instance.
        Arguments.of("new MockCyclicBufferTracker is stored", null, mockTracker, mockTracker), // 3. First‑time assignment with trackerA.
        Arguments.of("trackerA first set", null, trackerA, trackerA), // 4. Replacing an existing trackerA with trackerB.
        Arguments.of("trackerB replaces existing trackerA", // pre‑set trackerA
        trackerA, trackerB, trackerB), // 5. Setting the same instance again should leave the reference unchanged.
        Arguments.of("sameTracker set when already present", sameTracker, sameTracker, sameTracker));
    }

    @Test
    void setCyclicBufferTracker_assignsTracker() {
        // GIVEN
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<String> mockTracker = org.mockito.Mockito.mock(CyclicBufferTracker.class);
        // WHEN
        appender.setCyclicBufferTracker(mockTracker);
        // THEN
        assertSame(mockTracker, appender.getCyclicBufferTracker(), "The CyclicBufferTracker set via setCyclicBufferTracker should be returned by getCyclicBufferTracker");
    }

    @Test
    void setCyclicBufferTracker_allowsNull() {
        // GIVEN
        appender.setCyclicBufferTracker(null);
        // WHEN / THEN
        assertNull(appender.getCyclicBufferTracker(), "Setting a null CyclicBufferTracker should result in a null value from the getter");
    }

    /**
     * Parameterized test that exercises all scenarios described in the JSON test case
     * group “setCyclicBufferTracker”. Each argument set represents one scenario.
     *
     * @param description   Human‑readable description of the scenario (used as test name).
     * @param initialTracker Tracker that should be present before the call (may be {@code null}).
     * @param newTracker     Tracker passed to {@code setCyclicBufferTracker}.
     * @param expectedTracker Tracker expected to be returned by {@code getCyclicBufferTracker}
     *                        after the call.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideSetCyclicBufferTrackerCases")
    void setCyclicBufferTracker_variousScenarios(String description, CyclicBufferTracker<String> initialTracker, CyclicBufferTracker<String> newTracker, CyclicBufferTracker<String> expectedTracker) {
        // Arrange: optionally set an initial tracker to simulate a pre‑existing state.
        if (initialTracker != null) {
            appender.setCyclicBufferTracker(initialTracker);
            assertSame(initialTracker, appender.getCyclicBufferTracker(), "Pre‑condition failed: initial tracker should be set correctly.");
        }
        // Act: set the new tracker (may be null).
        appender.setCyclicBufferTracker(newTracker);
        // Assert: the getter must return the expected instance (or null).
        assertSame(expectedTracker, appender.getCyclicBufferTracker(), () -> "After " + description + ", the stored tracker does not match the expectation.");
    }
}
