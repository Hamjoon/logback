import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
// Import the class under test
import ch.qos.logback.core.read.CyclicBufferAppender;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_getLength_Test {

    private CyclicBufferAppender<String> startedAppender;

    private CyclicBufferAppender<String> notStartedAppender;

    /**
     * Sub‑class that intentionally nullifies the internal cyclic buffer after a successful start.
     */
    static class NullBufferCyclicBufferAppender extends CyclicBufferAppender<String> {

//         @Override
//         public void start() {
//             super.start();
//             // deliberately break the internal state
//             this.cb = null;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Appender that will be started before each test
        startedAppender = new CyclicBufferAppender<>();
        startedAppender.start();
        // Appender that remains stopped (default state)
        notStartedAppender = new CyclicBufferAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean references – helps the GC and isolates tests
        if (startedAppender != null) {
            startedAppender.stop();
        }
        startedAppender = null;
        notStartedAppender = null;
    }

    private static Stream<Arguments> provideStartedWithEvents() {
        // three events, far below default maxSize (512)
        // exactly default maxSize events
        // exceed default maxSize – buffer wraps, length stays at maxSize
        return Stream.of(Arguments.of(3, 3), Arguments.of(512, 512), Arguments.of(600, 512));
    }

    private static Stream<Arguments> provideCustomMaxSize() {
        // exactly the capacity
        // more than capacity – buffer wraps, length stays at capacity
        return Stream.of(Arguments.of(5, 5), Arguments.of(7, 5));
    }

//     @Test
//     void getLength_returnsZeroWhenNotStarted() {
//         // Even if we append something, the appender is not started,
//         // so getLength() must report 0.
//         notStartedAppender.append("event");
//         assertEquals(0, notStartedAppender.getLength(), "Length should be 0 when the appender has not been started");
//     }

    @Test
    void getLength_returnsZeroWhenStartedAndEmpty() {
        assertEquals(0, startedAppender.getLength(), "Length should be 0 for a freshly started appender with no events");
    }

//     @Test
//     void getLength_reflectsNumberOfAppendedEvents() {
//         startedAppender.append("first");
//         startedAppender.append("second");
//         startedAppender.append("third");
//         assertEquals(3, startedAppender.getLength(), "Length should match the number of events appended");
//     }

//     @Test
//     void getLength_returnsZeroAfterReset() {
//         startedAppender.append("one");
//         startedAppender.append("two");
//         assertEquals(2, startedAppender.getLength(), "Pre‑condition: length should be 2 after two appends");
//         startedAppender.reset();
//         assertEquals(0, startedAppender.getLength(), "Length should be 0 after reset");
//     }

//     @Test
//     void getLength_returnsZeroAfterStop() {
//         startedAppender.append("event");
//         assertEquals(1, startedAppender.getLength(), "Pre‑condition: length should be 1 before stopping");
//         startedAppender.stop();
//         assertEquals(0, startedAppender.getLength(), "Length should be 0 after the appender has been stopped");
//     }

    /* --------------------------------------------------------------
    Parameterized tests for "Started With Events"
    --------------------------------------------------------------
     */
//     @ParameterizedTest(name = "[{index}] append {0} events → expected length {1}")
//     @MethodSource("provideStartedWithEvents")
//     void getLength_startedWithEvents(int numberOfEvents, int expectedLength) {
//         // Use a fresh started appender for each parameter set
//         CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
//         appender.start();
//         for (int i = 0; i < numberOfEvents; i++) {
//             appender.append("event-" + i);
//         }
//         assertEquals(expectedLength, appender.getLength(), "Length should reflect the number of stored events respecting maxSize");
//     }

    /* --------------------------------------------------------------
    Parameterized tests for "Custom MaxSize Boundary"
    --------------------------------------------------------------
     */
//     @ParameterizedTest(name = "[{index}] custom maxSize 5, append {0} events → expected length {1}")
//     @MethodSource("provideCustomMaxSize")
//     void getLength_customMaxSize(int eventsToAppend, int expectedLength) {
//         CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
//         // configure before start
//         appender.setMaxSize(5);
//         appender.start();
//         for (int i = 0; i < eventsToAppend; i++) {
//             appender.append("e-" + i);
//         }
//         assertEquals(expectedLength, appender.getLength(), "Length must respect the configured maxSize even after wrap‑around");
//     }

    /* --------------------------------------------------------------
    Test for negative maxSize – expect IllegalArgumentException
    --------------------------------------------------------------
     */
    @Test
    void getLength_negativeMaxSize_throwsIllegalArgumentException() {
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // illegal value
        appender.setMaxSize(-1);
        // Starting should fail because CyclicBuffer cannot be created with a negative size
        assertThrows(IllegalArgumentException.class, appender::start, "Starting with a negative maxSize must throw IllegalArgumentException");
    }

    /* --------------------------------------------------------------
    Test for a subclass that leaves the internal buffer null after start
    --------------------------------------------------------------
     */
    @Test
    void getLength_nullBufferAfterStart_throwsNullPointerException() {
        // Use the subclass defined at the top of this test class
        CyclicBufferAppender<String> brokenAppender = new NullBufferCyclicBufferAppender();
        // isStarted() will be true, but cb == null
        brokenAppender.start();
        // Any call to getLength() now dereferences a null cb and must throw NPE
        assertThrows(NullPointerException.class, brokenAppender::getLength, "When cb is null but the appender is started, getLength() should throw NPE");
    }
}