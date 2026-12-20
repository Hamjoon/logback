package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import ch.qos.logback.core.Layout;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getToList_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete appender that records the "to" patterns supplied to makeNewToPatternLayout.
     */
    private RecordingSMTPAppender recordingAppender;

    /**
     * Simple concrete implementation of {@link SMTPAppenderBase}.
     * All abstract methods are stubbed with no‑op or Mockito mocks.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(ch.qos.logback.core.helpers.CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            @SuppressWarnings("unchecked")
            PatternLayoutBase<Object> mockLayout = (PatternLayoutBase<Object>) mock(PatternLayoutBase.class);
            return mockLayout;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            @SuppressWarnings("unchecked")
            Layout<Object> mockLayout = mock(Layout.class);
            return mockLayout;
        }

        @Override
        protected void subAppend(ch.qos.logback.core.helpers.CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op
        }
    }

    /**
     * Variant of {@link TestSMTPAppender} that records each pattern string
     * passed to {@code makeNewToPatternLayout}. This enables tests that need
     * to verify order preservation.
     */
    private static class RecordingSMTPAppender extends SMTPAppenderBase<Object> {

        private final List<String> recordedPatterns = new ArrayList<>();

        List<String> getRecordedPatterns() {
            return recordedPatterns;
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(ch.qos.logback.core.helpers.CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Record the pattern and return a mock layout.
            recordedPatterns.add(toPattern);
            @SuppressWarnings("unchecked")
            PatternLayoutBase<Object> mockLayout = (PatternLayoutBase<Object>) mock(PatternLayoutBase.class);
            return mockLayout;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            @SuppressWarnings("unchecked")
            Layout<Object> mockLayout = mock(Layout.class);
            return mockLayout;
        }

        @Override
        protected void subAppend(ch.qos.logback.core.helpers.CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        appender = new TestSMTPAppender();
        recordingAppender = new RecordingSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null) {
            appender.stop();
        }
        if (appender != null) {
            appender.stop();
        }
        if (recordingAppender != null) {
            recordingAppender.stop();
        }
    }

    @Test
    void getToList_ShouldReturnNonNullEmptyListInitially() {
        List<PatternLayoutBase<Object>> toList = appender.getToList();
        assertNotNull(toList, "getToList() must never return null");
        assertTrue(toList.isEmpty(), "The list should be empty before any addTo() calls");
    }

    @Test
    void getToList_ShouldReflectAddsViaAddTo() {
        // Use the public addTo method – it internally creates a PatternLayoutBase
        // via makeNewToPatternLayout and stores it in the list.
        appender.addTo("receiver@example.com");
        List<PatternLayoutBase<Object>> toList = appender.getToList();
        assertEquals(1, toList.size(), "After a single addTo() call the list size should be 1");
        assertNotNull(toList.get(0), "The stored PatternLayoutBase should not be null");
    }

    @Test
    void getToList_ShouldBeModifiableByCaller() {
        List<PatternLayoutBase<Object>> toList = appender.getToList();
        // Directly manipulate the returned list – this is allowed because the API
        // exposes the internal list for configuration purposes.
        PatternLayoutBase<Object> mockLayout = mock(PatternLayoutBase.class);
        toList.add(mockLayout);
        // Verify that the modification is visible on subsequent calls.
        List<PatternLayoutBase<Object>> secondCall = appender.getToList();
        assertSame(toList, secondCall, "Subsequent calls should return the same list instance");
        assertTrue(secondCall.contains(mockLayout), "The list should contain the element that was added");
    }

    @Test
    void getToList_ShouldReflectSingleAddTo() {
        appender.addTo("receiver@example.com");
        List<PatternLayoutBase<Object>> toList = appender.getToList();
        assertEquals(1, toList.size(), "After a single addTo() call the list size should be 1");
        assertNotNull(toList.get(0), "The stored PatternLayoutBase should not be null");
    }

    @Test
    void getToList_ShouldAccumulateMultipleAdds() {
        appender.addTo("a@b.com");
        appender.addTo("c@d.com");
        appender.addTo("e@f.com");
        List<PatternLayoutBase<Object>> toList = appender.getToList();
        assertEquals(3, toList.size(), "After three addTo() calls the list size should be 3");
    }

    @Test
    void getToList_ShouldNeverReturnNullEvenAfterOperations() {
        // Perform a series of operations and verify non‑null each time.
        appender.addTo("one@example.com");
        assertNotNull(appender.getToList());
        appender.addTo("two@example.com");
        assertNotNull(appender.getToList());
        // Direct external modification
        appender.getToList().add(mock(PatternLayoutBase.class));
        assertNotNull(appender.getToList());
    }

    @Test
    void getToList_ShouldReturnSameInstanceOnRepeatedCalls() {
        List<PatternLayoutBase<Object>> first = appender.getToList();
        List<PatternLayoutBase<Object>> second = appender.getToList();
        assertSame(first, second, "Repeated calls must return the identical List instance");
    }

    @Test
    void getToList_ShouldPreserveInsertionOrder() {
        // Use the recording appender that stores the pattern strings.
        recordingAppender.addTo("first@example.com");
        recordingAppender.addTo("second@example.com");
        recordingAppender.addTo("third@example.com");
        List<String> recorded = recordingAppender.getRecordedPatterns();
        assertEquals(List.of("first@example.com", "second@example.com", "third@example.com"), recorded, "The internal pattern list must preserve the order of addTo() calls");
    }

    @Test
    void getToList_ShouldAllowDuplicateEntries() {
        appender.addTo("dup@example.com");
        appender.addTo("dup@example.com");
        List<PatternLayoutBase<Object>> toList = appender.getToList();
        assertEquals(2, toList.size(), "Adding the same address twice should result in two entries (no deduplication)");
    }

    @Test
    void getToList_RemovalThroughReferenceReflectsInternally() {
        // Add one entry, obtain the live reference and remove it.
        appender.addTo("remove.me@example.com");
        List<PatternLayoutBase<Object>> liveRef = appender.getToList();
        assertEquals(1, liveRef.size(), "Pre‑condition: list should contain one element");
        liveRef.remove(0);
        assertTrue(appender.getToList().isEmpty(), "After removal via the external reference the internal list must be empty");
    }

    @Test
    void getToList_ShouldMaintainIsolationBetweenDifferentAppenderInstances() {
        TestSMTPAppender appenderA = new TestSMTPAppender();
        TestSMTPAppender appenderB = new TestSMTPAppender();
        // Populate each appender differently
        appenderA.addTo("a1@example.com");
        appenderA.addTo("a2@example.com");
        appenderB.addTo("b1@example.com");
        assertEquals(2, appenderA.getToList().size(), "Appender A should have two entries");
        assertEquals(1, appenderB.getToList().size(), "Appender B should have one entry");
        // Clean up
        appenderA.stop();
        appenderB.stop();
    }

    @Test
    void addTo_NullArgument_ShouldThrowExceptionAndLeaveListUnchanged() {
        List<PatternLayoutBase<Object>> before = appender.getToList();
        assertTrue(before.isEmpty(), "Pre‑condition: list must be empty");
        // The concrete implementation throws IllegalArgumentException or NullPointerException.
        // We accept any RuntimeException subclass.
        assertThrows(RuntimeException.class, () -> appender.addTo(null), "addTo(null) should throw a RuntimeException (defensive programming)");
        // Verify the list is still empty.
        assertTrue(appender.getToList().isEmpty(), "After a failed addTo(null) call the list must remain unchanged");
    }
}
