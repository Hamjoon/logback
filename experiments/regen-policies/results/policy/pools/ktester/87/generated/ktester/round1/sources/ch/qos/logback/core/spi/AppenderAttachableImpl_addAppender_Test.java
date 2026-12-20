package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_addAppender_Test {

    private AppenderAttachableImpl<TestEvent> aai;

    // -----------------------------------------------------------------------
    private static class TestEvent {
        // No payload required for NOPAppender.
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        aai = null;
    }

    /**
     * Supplies the scenarios described in the JSON file.
     */
    private static Stream<Arguments> addAppenderScenarios() {
        // Mock appender "A"
        Appender<TestEvent> appenderA = mock(Appender.class);
        when(appenderA.getName()).thenReturn("A");
        // Mock appender "B"
        Appender<TestEvent> appenderB = mock(Appender.class);
        when(appenderB.getName()).thenReturn("B");
        // 1) First addition of appender A
        Arguments firstA = Arguments.of("Add first non‑null appender A", appenderA, 1, Collections.singletonList(appenderA));
        // 2) Add distinct appender B when A is already attached.
        // The test will first add A (implicitly via expectedContents) and then B.
        Arguments addB = Arguments.of("Add distinct appender B when A is already attached", appenderB, // both A and B should be present
        2, Arrays.asList(appenderA, appenderB));
        return Stream.of(firstA, addB);
    }

    /**
     * Verify that a valid appender can be added and is later invoked by
     * {@code appendLoopOnAppenders}.
     */
    @Test
    void testAddAppenderSuccessfully() {
        TestEvent event = new TestEvent();
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        // start so that isStarted() would be true
        appender.start();
        aai.addAppender(appender);
        int count = aai.appendLoopOnAppenders(event);
        assertEquals(1, count, "Appender should have been invoked exactly once");
    }

    /**
     * Adding a {@code null} appender must result in an {@link IllegalArgumentException}.
     */
    @Test
    void testAddAppenderRejectsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> aai.addAppender(null));
        assertEquals("Null argument disallowed", ex.getMessage(), "Exception message should match contract");
    }

    /**
     * Adding the same appender instance twice must not create a duplicate entry.
     * The underlying {@code COWArrayList.addIfAbsent} guarantees this behaviour.
     */
    @Test
    void testAddAppenderDoesNotDuplicate() {
        TestEvent event = new TestEvent();
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.start();
        aai.addAppender(appender);
        // Attempt to add the same instance again
        aai.addAppender(appender);
        int count = aai.appendLoopOnAppenders(event);
        assertEquals(1, count, "Duplicate appender should not be added");
    }

    /**
     * Adding two distinct appenders should result in both being invoked.
     */
    @Test
    void testAddTwoDistinctAppenders() {
        TestEvent event = new TestEvent();
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.start();
        aai.addAppender(first);
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("second");
        second.start();
        aai.addAppender(second);
        int count = aai.appendLoopOnAppenders(event);
        assertEquals(2, count, "Both appenders should have been invoked");
    }

    /**
     * JSON case: passing {@code null} must throw {@link IllegalArgumentException}.
     */
    @Test
    void jsonCase_nullAppenderThrows() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> aai.addAppender(null));
        assertEquals("Null argument disallowed", ex.getMessage(), "Exception message must follow the contract");
    }

    /**
     * Parameterised test that covers:
     * <ul>
     *   <li>first addition of a non‑null appender (A)</li>
     *   <li>addition of a different appender (B) when another appender is already attached</li>
     * </ul>
     *
     * The duplicate‑addition scenario is exercised in a dedicated test
     * {@link #jsonCase_duplicateAppenderIsIgnored()} because it requires a
     * pre‑populated state.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("addAppenderScenarios")
    void jsonCase_addAppenderScenarios(String description, Appender<TestEvent> appenderToAdd, int expectedSizeAfterAdd, List<Appender<TestEvent>> expectedContents) {
        // Pre‑populate the attachable with any expected appender that is not the one
        // we are about to add. This ensures that the "add B when A already attached"
        // scenario works with a fresh AppenderAttachableImpl instance.
        for (Appender<TestEvent> existing : expectedContents) {
            if (existing != appenderToAdd) {
                aai.addAppender(existing);
            }
        }
        // Act – add the appender under test
        aai.addAppender(appenderToAdd);
        // Collect the current iterator contents
        List<Appender<TestEvent>> actual = new ArrayList<>();
        aai.iteratorForAppenders().forEachRemaining(actual::add);
        // Verify size
        assertEquals(expectedSizeAfterAdd, actual.size(), "Appender list size should match expected after addition");
        // Verify that the expected instances are present (order is irrelevant)
        assertTrue(actual.containsAll(expectedContents), "Iterator must contain the expected appender instances");
    }

    /**
     * JSON case: adding the same appender twice must not increase the list size.
     */
    @Test
    void jsonCase_duplicateAppenderIsIgnored() {
        Appender<TestEvent> appenderA = mock(Appender.class);
        // No need to stub getName(); it is not used by the code under test.
        // First addition
        aai.addAppender(appenderA);
        // Duplicate addition
        aai.addAppender(appenderA);
        List<Appender<TestEvent>> actual = new ArrayList<>();
        aai.iteratorForAppenders().forEachRemaining(actual::add);
        assertEquals(1, actual.size(), "List size must stay 1 after duplicate addition");
        assertTrue(actual.contains(appenderA), "Original appender must still be present");
    }
}
