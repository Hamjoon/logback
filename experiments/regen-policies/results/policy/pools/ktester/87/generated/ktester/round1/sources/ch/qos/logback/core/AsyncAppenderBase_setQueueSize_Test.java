package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_setQueueSize_Test {

    private static ContextBase context;

    private AsyncAppenderBase<Integer> asyncAppender;

    @BeforeAll
    static void setupBeforeAll() {
        // a shared Context for all tests
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the worker thread is stopped even if a test fails.
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
    }

    /**
     * Supplies the test data extracted from the JSON description.
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> provideQueueSizeScenarios() {
        return Stream.of(// Set queue size to default value (256)
        Arguments.of("Set queue size to default constant (256)", List.of(256), 256), // Set queue size to a typical positive value (1024)
        Arguments.of("Set queue size to a typical positive value (1024)", List.of(1024), 1024), // Set queue size to zero (boundary condition)
        Arguments.of("Set queue size to zero", List.of(0), 0), // Set queue size to a negative value (no validation in setter)
        Arguments.of("Set queue size to a negative value (-5)", List.of(-5), -5), // Multiple sequential calls; final value should win
        Arguments.of("Multiple sequential calls: 50 → 200 → 400", List.of(50, 200, 400), 400));
    }

    @Test
    void setQueueSize_updatesInternalField() {
        // GIVEN
        int newSize = 512;
        // WHEN
        asyncAppender.setQueueSize(newSize);
        // THEN
        assertEquals(newSize, asyncAppender.getQueueSize(), "getQueueSize() should reflect the value set via setQueueSize()");
    }

    @Test
    void queueSize_isReflectedInRemainingCapacityAfterStart() {
        // GIVEN
        int configuredSize = 10;
        asyncAppender.setQueueSize(configuredSize);
        // an appender is required for the async appender to start successfully
        ListAppender<Integer> listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        listAppender.start();
        asyncAppender.addAppender(listAppender);
        // WHEN
        asyncAppender.start();
        // THEN
        // No events have been appended yet, therefore the remaining capacity must equal the configured size.
        assertEquals(configuredSize, asyncAppender.getRemainingCapacity(), "Remaining capacity should equal the configured queue size before any events are queued");
        // clean up
        asyncAppender.stop();
        listAppender.stop();
    }

    @Test
    void setQueueSize_afterStart_doesNotAffectExistingQueue() {
        // GIVEN
        int initialSize = 8;
        asyncAppender.setQueueSize(initialSize);
        ListAppender<Integer> listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        listAppender.start();
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();
        int remainingBefore = asyncAppender.getRemainingCapacity();
        // WHEN
        // attempt to change size after start
        asyncAppender.setQueueSize(64);
        // THEN
        // The internal queue was created with the original size; changing the field
        // does not affect the already‑created queue, therefore the remaining capacity stays the same.
        assertEquals(64, asyncAppender.getQueueSize(), "Queue size field may be updated after start, but it does not affect the existing queue");
        assertEquals(remainingBefore, asyncAppender.getRemainingCapacity(), "Remaining capacity should stay unchanged after attempting to modify queue size post‑start");
        // clean up
        asyncAppender.stop();
        listAppender.stop();
    }

    /**
     * Executes a series of {@code setQueueSize} calls (one or many) and
     * asserts that the final value returned by {@code getQueueSize()}
     * matches the expected result.
     *
     * @param description human‑readable description of the scenario
     * @param inputs      list of queueSize values to feed into the setter
     * @param expected    the value that {@code getQueueSize()} must return
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("provideQueueSizeScenarios")
    void setQueueSize_variousScenarios(String description, List<Integer> inputs, int expected) {
        // Apply each input sequentially
        inputs.forEach(asyncAppender::setQueueSize);
        // Verify the getter reflects the last (or only) value set
        assertEquals(expected, asyncAppender.getQueueSize(), () -> "Failed scenario: " + description);
    }
}
