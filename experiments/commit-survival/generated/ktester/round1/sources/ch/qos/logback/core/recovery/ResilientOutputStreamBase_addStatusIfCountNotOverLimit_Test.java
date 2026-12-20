package ch.qos.logback.core.recovery;

import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collections;
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_addStatusIfCountNotOverLimit_Test {

    private TestResilientOutputStreamBase testInstance;

    /**
     * Simple {@link Status} implementation used throughout the tests.
     */
//     private static class DummyStatus implements Status {

        private final String message;

        DummyStatus(String message) {
            this.message = message;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public int getLevel() {
            return 0;
        }

        @Override
        public Throwable getThrowable() {
            return null;
        }

        @Override
        public Object getOrigin() {
            return null;
        }

        // The following methods are required by the {@link Status} interface but are not needed for the tests.
        @Override
        public void add(Status status) {
            // no‑op
        }

        @Override
        public boolean remove(Status status) {
            // no‑op – return false to indicate nothing was removed
            return false;
        }

//         @Override
//         public List<Status> getStatusList() {
//             return Collections.emptyList();
//         }

//         @Override
//         public int compareTo(Status o) {
//             // ordering is irrelevant for the tests
//             return 0;
//         }

        @Override
        public Iterator<Status> iterator() {
            // No child statuses – return an empty iterator
            return Collections.emptyIterator();
        }
    }

    /**
     * Concrete implementation used only for testing the protected behaviour.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        final List<Status> recordedStatuses = new ArrayList<>();

        @Override
        public void addStatus(Status status) {
            // Mimic the real implementation: reject null arguments.
            if (status == null) {
                throw new NullPointerException("status is null");
            }
            recordedStatuses.add(status);
        }

        @Override
        String getDescription() {
            return "TestResilientOutputStreamBase";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // A harmless in‑memory stream; not used by the tests that target addStatusIfCountNotOverLimit
            return new ByteArrayOutputStream();
        }
    }

    private static class PreLimitScenario {

        final int expectedCount;

        final String name;

        PreLimitScenario(int expectedCount, String name) {
            this.expectedCount = expectedCount;
            this.name = name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        testInstance = new TestResilientOutputStreamBase();
    }

    /**
     * Helper that reads the private {@code statusCount} field via reflection.
     */
    private int getStatusCount() throws Exception {
        Field f = ResilientOutputStreamBase.class.getDeclaredField("statusCount");
        f.setAccessible(true);
        return (int) f.get(testInstance);
    }

    private static Stream<PreLimitScenario> preLimitScenarios() {
        return Stream.of(new PreLimitScenario(1, "mockStatus1"), new PreLimitScenario(2, "mockStatus2"), new PreLimitScenario(3, "mockStatus3"), new PreLimitScenario(4, "mockStatus4"), new PreLimitScenario(5, "mockStatus5"));
    }

    @Test
    void addsStatusWhenBelowLimit() {
        // GIVEN
        Status dummy = new DummyStatus("dummy");
        // WHEN
        testInstance.addStatusIfCountNotOverLimit(dummy);
        // THEN
        assertEquals(1, testInstance.recordedStatuses.size(), "Exactly one status should be recorded when under the limit");
        assertSame(dummy, testInstance.recordedStatuses.get(0), "The recorded status must be the one supplied");
    }

    @Test
    void addsInfoStatusWhenLimitReached() {
        // GIVEN
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        // fill up to limit‑1
        for (int i = 0; i < limit - 1; i++) {
            testInstance.addStatusIfCountNotOverLimit(new DummyStatus("pre‑limit-" + i));
        }
        assertEquals(limit - 1, testInstance.recordedStatuses.size(), "Pre‑condition: we should have limit‑1 statuses recorded");
        // WHEN – the call that hits the exact limit
        Status last = new DummyStatus("limit‑hit");
        testInstance.addStatusIfCountNotOverLimit(last);
        // THEN – the supplied status **and** an InfoStatus are added
        assertEquals(limit + 1, testInstance.recordedStatuses.size(), "When the limit is reached two statuses must be recorded");
        // the status supplied in the limit‑th call
        assertSame(last, testInstance.recordedStatuses.get(limit - 1));
        // the automatically generated InfoStatus
        Status info = testInstance.recordedStatuses.get(limit);
        assertTrue(info instanceof InfoStatus, "The extra status after reaching the limit must be an InfoStatus");
        assertTrue(info.getMessage().contains("Will supress future messages regarding"), "InfoStatus message should contain the suppression notice");
        assertTrue(info.getMessage().contains(testInstance.getDescription()), "InfoStatus message should contain the description of the stream");
    }

    @Test
    void doesNotAddAfterLimitExceeded() {
        // GIVEN – reach the limit (including the InfoStatus)
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        for (int i = 0; i < limit; i++) {
            testInstance.addStatusIfCountNotOverLimit(new DummyStatus("fill-" + i));
        }
        // should be limit + 1
        int sizeAfterLimit = testInstance.recordedStatuses.size();
        // WHEN – invoke once more after the limit has been passed
        testInstance.addStatusIfCountNotOverLimit(new DummyStatus("post‑limit"));
        // THEN – no additional status should be recorded
        assertEquals(sizeAfterLimit, testInstance.recordedStatuses.size(), "No status must be added after the limit has been exceeded");
    }

    @Test
    void firstInvocation_incrementsCounterAndAddsExactlyOneStatus() throws Exception {
        // GIVEN – a fresh instance (statusCount == 0)
        assertEquals(0, getStatusCount(), "Pre‑condition: counter must start at 0");
        Status mockStatusA = new DummyStatus("A");
        // WHEN
        testInstance.addStatusIfCountNotOverLimit(mockStatusA);
        // THEN
        assertEquals(1, getStatusCount(), "Counter should be incremented to 1");
        assertEquals(1, testInstance.recordedStatuses.size(), "Exactly one status should be recorded");
        assertSame(mockStatusA, testInstance.recordedStatuses.get(0));
    }

    @Test
    void reachingLimit_addsOriginalAndInfoStatus_andCounterEqualsLimit() throws Exception {
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        // Fill up to limit‑1 (the method adds a status each time)
        for (int i = 0; i < limit - 1; i++) {
            testInstance.addStatusIfCountNotOverLimit(new DummyStatus("pre-" + i));
        }
        // Verify pre‑condition
        assertEquals(limit - 1, getStatusCount(), "Counter should be limit‑1 before the final call");
        Status mockStatusB = new DummyStatus("B");
        // WHEN – call that hits the limit
        testInstance.addStatusIfCountNotOverLimit(mockStatusB);
        // THEN
        assertEquals(limit, getStatusCount(), "Counter must be exactly the limit after the call");
        // two new entries: the supplied status and the InfoStatus
        assertEquals(limit + 1, testInstance.recordedStatuses.size(), "Total recorded statuses should be limit + 1 (original + InfoStatus)");
        assertSame(mockStatusB, testInstance.recordedStatuses.get(limit - 1));
        assertTrue(testInstance.recordedStatuses.get(limit) instanceof InfoStatus, "The extra status must be an InfoStatus");
    }

    @Test
    void afterLimitExceeded_counterContinuesToGrowButNoStatusIsAdded() throws Exception {
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        // Reach the limit (including the InfoStatus)
        for (int i = 0; i < limit; i++) {
            testInstance.addStatusIfCountNotOverLimit(new DummyStatus("fill-" + i));
        }
        int counterAfterLimit = getStatusCount();
        int recordedAfterLimit = testInstance.recordedStatuses.size();
        // WHEN – invoke once more (now counter > limit)
        testInstance.addStatusIfCountNotOverLimit(new DummyStatus("post-limit"));
        // THEN
        assertEquals(counterAfterLimit + 1, getStatusCount(), "Counter should still be incremented even after the limit");
        assertEquals(recordedAfterLimit, testInstance.recordedStatuses.size(), "No additional status should be recorded after the limit");
    }

    @Test
    void fullSequenceVerification_cumulativeBehaviourIsCorrect() throws Exception {
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        // 1‑7: normal adds
        for (int i = 1; i <= limit - 1; i++) {
            final int idx = i;
            testInstance.addStatusIfCountNotOverLimit(new DummyStatus("status-" + idx));
        }
        // 8th call – hits the limit
        Status eighth = new DummyStatus("status-8");
        testInstance.addStatusIfCountNotOverLimit(eighth);
        // 9th call – beyond limit
        Status ninth = new DummyStatus("status-9");
        testInstance.addStatusIfCountNotOverLimit(ninth);
        // ---- assertions ----
        // Expected recorded statuses:
        // 1‑7: the 7 original statuses
        // 8: original + InfoStatus
        // 9: nothing
        assertEquals(limit + 1, testInstance.recordedStatuses.size(), "Total recorded statuses should be limit + 1 after 9 invocations");
        // verify order of the first seven
        for (int i = 0; i < limit - 1; i++) {
            Status s = testInstance.recordedStatuses.get(i);
            assertEquals("status-" + (i + 1), s.getMessage(), "Status at position " + i + " should match the supplied one");
        }
        // 8th original status
        assertEquals("status-8", testInstance.recordedStatuses.get(limit - 1).getMessage(), "The 8th original status must be present");
        // InfoStatus after the limit
        Status info = testInstance.recordedStatuses.get(limit);
        assertTrue(info instanceof InfoStatus, "The last recorded status must be an InfoStatus");
        assertTrue(info.getMessage().contains("Will supress future messages regarding"), "InfoStatus message must contain the suppression notice");
        // counter must be 9 now
        assertEquals(9, getStatusCount(), "Internal statusCount should be 9 after nine calls");
    }

    @ParameterizedTest(name = "[{index}] after invoking with {0}.name counter should be {0}.expectedCount")
    @MethodSource("preLimitScenarios")
    void multiplePreLimitInvocations(PreLimitScenario scenario) throws Exception {
        // GIVEN – invoke the method repeatedly up to the scenario's expected count
        for (int i = 1; i <= scenario.expectedCount; i++) {
            testInstance.addStatusIfCountNotOverLimit(new DummyStatus(scenario.name + "-" + i));
        }
        // WHEN – read the internal counter
        int actualCount = getStatusCount();
        // THEN
        assertEquals(scenario.expectedCount, actualCount, "statusCount must reflect the number of invocations");
        // also verify that exactly the same number of statuses were recorded
        assertEquals(scenario.expectedCount, testInstance.recordedStatuses.size(), "One status should be recorded per pre‑limit invocation");
        // and that the last recorded status matches the last supplied one
        Status last = testInstance.recordedStatuses.get(scenario.expectedCount - 1);
        assertEquals(scenario.name + "-" + scenario.expectedCount, last.getMessage(), "The last recorded status should correspond to the last call");
    }

    @Test
    void nullStatusArgument_throwsNullPointerException() {
        // GIVEN
        Status nullStatus = null;
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> testInstance.addStatusIfCountNotOverLimit(nullStatus), "Passing a null status must result in NPE");
        assertEquals("status is null", npe.getMessage());
    }
}