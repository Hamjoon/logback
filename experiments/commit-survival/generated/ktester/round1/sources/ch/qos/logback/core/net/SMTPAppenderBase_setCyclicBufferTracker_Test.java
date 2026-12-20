package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setCyclicBufferTracker_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation of the abstract {@link SMTPAppenderBase}.
     * The generic type is {@code Object} because the concrete type used by the
     * {@code SMTPAppenderBase} in this test environment is not fixed.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for the test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for the test
        }
    }

    /**
     * Simple concrete {@link CyclicBufferTracker} used for verification.
     */
    private static class TestCyclicBufferTracker extends CyclicBufferTracker<Object> {
        // All methods inherit the default (no‑op) behaviour; no overrides are required.
    }

    /**
     * Another concrete subclass to ensure that any subclass works.
     */
    private static class CustomCyclicBufferTracker extends CyclicBufferTracker<Object> {
        // All methods inherit the default (no‑op) behaviour; no overrides are required.
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // No resources to clean up for this simple test
        appender = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideReplacementScenarios() {
        TestCyclicBufferTracker first = new TestCyclicBufferTracker();
        TestCyclicBufferTracker second = new TestCyclicBufferTracker();
        // same instance for the “identical” case
        TestCyclicBufferTracker same = first;
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(first, second), org.junit.jupiter.params.provider.Arguments.of(same, same));
    }

    @Test
    void testSetCyclicBufferTracker_assignsTracker() {
        // given
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> mockTracker = mock(CyclicBufferTracker.class);
        // when
        appender.setCyclicBufferTracker(mockTracker);
        // then
        assertSame(mockTracker, appender.getCyclicBufferTracker(), "The tracker set via setCyclicBufferTracker should be returned by getCyclicBufferTracker");
    }

    @Test
    void testSetCyclicBufferTracker_allowsNull() {
        // given
        appender.setCyclicBufferTracker(null);
        // when
        CyclicBufferTracker<Object> result = appender.getCyclicBufferTracker();
        // then
        assertNull(result, "getCyclicBufferTracker should return null after setting a null tracker");
    }

    @Test
    void testSetCyclicBufferTracker_withConcreteTestTracker() {
        TestCyclicBufferTracker tracker = new TestCyclicBufferTracker();
        appender.setCyclicBufferTracker(tracker);
        assertSame(tracker, appender.getCyclicBufferTracker(), "A concrete TestCyclicBufferTracker should be stored and returned unchanged");
    }

    @Test
    void testSetCyclicBufferTracker_withCustomSubclass() {
        CustomCyclicBufferTracker tracker = new CustomCyclicBufferTracker();
        appender.setCyclicBufferTracker(tracker);
        assertSame(tracker, appender.getCyclicBufferTracker(), "A custom subclass of CyclicBufferTracker should be stored correctly");
    }

    @Test
    void testSetCyclicBufferTracker_withMockitoMock_noInteraction() {
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> mockTracker = mock(CyclicBufferTracker.class);
        appender.setCyclicBufferTracker(mockTracker);
        assertSame(mockTracker, appender.getCyclicBufferTracker(), "The mock tracker must be returned by the getter");
        // Verify that the setter did not invoke any method on the mock.
        verifyNoInteractions(mockTracker);
    }

//     @ParameterizedTest(name = "{index}: replace with {1}")
//     @MethodSource("provideReplacementScenarios")
//     void testSetCyclicBufferTracker_replacementSemantics(CyclicBufferTracker<String> first, CyclicBufferTracker<String> second) {
//         // set the first tracker
//         appender.setCyclicBufferTracker(first);
//         assertSame(first, appender.getCyclicBufferTracker(), "First tracker should be stored after the first call");
//         // replace with the second tracker
//         appender.setCyclicBufferTracker(second);
//         assertSame(second, appender.getCyclicBufferTracker(), "Second tracker should replace the first one");
//     }

    @Test
    void testSetCyclicBufferTracker_sameInstanceTwice() {
        TestCyclicBufferTracker tracker = new TestCyclicBufferTracker();
        appender.setCyclicBufferTracker(tracker);
        // second call with the identical instance
        appender.setCyclicBufferTracker(tracker);
        assertSame(tracker, appender.getCyclicBufferTracker(), "Setting the same instance twice must leave the reference unchanged and not throw");
    }

    @Test
    void testSetCyclicBufferTracker_afterAppenderStarted() {
        // Minimal configuration required for start() to succeed.
        appender.setSMTPHost("localhost");
        appender.setFrom("from@example.com");
        appender.setSubject("test");
        appender.setLayout(new LayoutBase<Object>() {

            @Override
            public String doLayout(Object event) {
                return event == null ? "" : event.toString();
            }
        });
        // Start the appender – any exception would cause the test to fail.
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        // Now set a new tracker and verify it is stored correctly.
        TestCyclicBufferTracker tracker = new TestCyclicBufferTracker();
        appender.setCyclicBufferTracker(tracker);
        assertSame(tracker, appender.getCyclicBufferTracker(), "Tracker should be settable even after the appender has been started");
    }
}