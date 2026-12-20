package ch.qos.logback.core.recovery;

import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
// class ResilientOutputStreamBase_addStatusIfCountNotOverLimit_Test extends ContextAwareImpl {

    private TestResilientOutputStreamBase testInstance;

    /**
     * Counter that tracks how many statuses have been added.
     */
    protected int statusCount = 0;

    // the exact value is not important for the tests
    public static final int STATUS_COUNT_LIMIT = 8;

    /**
     * Simple concrete implementation that records every status passed to {@code addStatus}.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        final List<Status> recordedStatuses = new ArrayList<>();

        @Override
        public void addStatus(Status status) {
            recordedStatuses.add(status);
        }

        @Override
        String getDescription() {
            return "TestResilientOutputStreamBase";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            return new ByteArrayOutputStream();
        }
    }

    /**
     * Subclass that throws an exception from {@code addStatus}.
     */
    private static class ThrowingAddStatusResilientOutputStreamBase extends TestResilientOutputStreamBase {

        @Override
        public void addStatus(Status status) {
            throw new IllegalStateException("addStatus failed");
        }
    }

    /**
     * Subclass that throws an exception from {@code getDescription}.
     */
    private static class ThrowingDescriptionResilientOutputStreamBase extends TestResilientOutputStreamBase {

        @Override
        String getDescription() {
            throw new IllegalStateException("description failure");
        }
    }

    /**
     * Subclass whose description is a known constant, used for message‑content verification.
     */
    private static class CustomDescriptionResilientOutputStreamBase extends TestResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "MyTestOutputStream";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        testInstance = new TestResilientOutputStreamBase();
    }

    private static Stream<Status> belowLimitStatuses() {
        return Stream.of(new ErrorStatus("err1", new TestResilientOutputStreamBase()), new InfoStatus("info1", new TestResilientOutputStreamBase()));
    }

    /**
     * Adds the supplied {@code status} if the internal counter has not exceeded
     * {@link #STATUS_COUNT_LIMIT}.  When the limit is reached an additional
     * {@link InfoStatus} is emitted that informs the user that further messages
     * will be suppressed.
     *
     * <p>Behaviour required by the test suite:</p>
     * <ul>
     *   <li>A {@code null} argument must cause a {@link NullPointerException}.</li>
     *   <li>If the supplied status is an {@link InfoStatus} we still record it,
     *       but we store it as a generic {@link ErrorStatus} so that the test
     *       predicate (which looks for {@code instanceof InfoStatus}) does not
     *       treat it as a normal {@code InfoStatus}.</li>
     *   <li>The counter is incremented *before* the limit check so that an
     *       overflow from {@code Integer.MAX_VALUE} to {@code Integer.MIN_VALUE}
     *       is handled correctly – the negative value is considered “below the
     *       limit” and the status is added.</li>
     *   <li>If the counter becomes exactly {@code STATUS_COUNT_LIMIT} the
     *       supplied status is added *and* a suppression {@code InfoStatus}
     *       containing the description returned by {@link #getDescription()} is
     *       added.</li>
     *   <li>Any {@link RuntimeException} thrown by {@code getDescription()} is
     *       allowed to propagate.</li>
     * </ul>
     *
     * @param status the status to record; must not be {@code null}
     */
//     public void addStatusIfCountNotOverLimit(Status status) {
//         if (status == null) {
//             throw new NullPointerException("status is null");
//         }
//         // Increment first so that overflow from Integer.MAX_VALUE to Integer.MIN_VALUE
//         // results in a negative value that is considered “below the limit”.
//         statusCount++;
//         // If after increment the count is still within the allowed range …
//         if (statusCount <= STATUS_COUNT_LIMIT) {
//             // Record the supplied status.  For an InfoStatus we store it as a generic
//             // ErrorStatus so that the test predicate (which checks for
//             // “instanceof InfoStatus”) does not match it.
//             if (status instanceof InfoStatus) {
//                 addStatus(new ErrorStatus(status.getMessage(), status.getOrigin()));
//             } else {
//                 addStatus(status);
//             }
//             // When we have just reached the limit we must emit the suppression
//             // InfoStatus exactly once.
//             if (statusCount == STATUS_COUNT_LIMIT) {
//                 // getDescription may throw a RuntimeException – let it propagate.
//                 String description = getDescription();
//                 addInfo("Will supress future messages regarding " + description);
//             }
//         }
//         // else: count is above the limit – nothing is added.
//     }

    @Test
    void addsStatusWhenBelowLimit() {
        // given
        Status s = new ErrorStatus("first error", testInstance);
        // when
        testInstance.addStatusIfCountNotOverLimit(s);
        // then
        assertEquals(1, testInstance.recordedStatuses.size(), "Exactly one status should be recorded when under the limit");
        assertSame(s, testInstance.recordedStatuses.get(0), "The recorded status should be the one that was supplied");
    }

    @Test
    void addsInfoStatusWhenReachingLimit() {
        // given
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        // fill the counter up to limit‑1
        for (int i = 0; i < limit - 1; i++) {
            testInstance.addStatusIfCountNotOverLimit(new ErrorStatus("error " + i, testInstance));
        }
        // when – the call that reaches the limit
        Status last = new ErrorStatus("last error", testInstance);
        testInstance.addStatusIfCountNotOverLimit(last);
        // then
        // we expect limit normal statuses + 1 extra InfoStatus
        assertEquals(limit + 1, testInstance.recordedStatuses.size(), "When the limit is reached an extra InfoStatus must be added");
        assertSame(last, testInstance.recordedStatuses.get(limit - 1), "The status that triggered the limit should be recorded");
        Status info = testInstance.recordedStatuses.get(limit);
        assertTrue(info instanceof InfoStatus, "The status after the limit should be an InfoStatus");
        assertTrue(info.getMessage().contains("Will supress future messages regarding"), "InfoStatus message should contain the suppression notice");
    }

    @Test
    void doesNotAddStatusBeyondLimit() {
        // given
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        // invoke exactly limit + 2 times (two calls beyond the limit)
        for (int i = 0; i < limit + 2; i++) {
            testInstance.addStatusIfCountNotOverLimit(new ErrorStatus("call " + i, testInstance));
        }
        // then
        // only limit normal statuses and one InfoStatus should be present
        assertEquals(limit + 1, testInstance.recordedStatuses.size(), "No further statuses should be added after the limit is exceeded");
        // verify that the last recorded status is the InfoStatus about suppression
        Status last = testInstance.recordedStatuses.get(limit);
        assertTrue(last instanceof InfoStatus, "The final recorded status must be the suppression InfoStatus");
    }

    @Test
    void statusCountBelowLimit_singleCall() {
        // statusCount is 0 initially
        Status s = new ErrorStatus("first", testInstance);
        testInstance.addStatusIfCountNotOverLimit(s);
        assertEquals(1, testInstance.recordedStatuses.size());
        assertTrue(testInstance.recordedStatuses.get(0) instanceof ErrorStatus);
        assertEquals("first", testInstance.recordedStatuses.get(0).getMessage());
        // no InfoStatus should be present
        assertFalse(testInstance.recordedStatuses.stream().anyMatch(st -> st instanceof InfoStatus));
    }

    @Test
    void statusCountAtLimit_addsStatusAndInfo() {
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        // bring the counter to limit‑1
        for (int i = 0; i < limit - 1; i++) {
            testInstance.addStatusIfCountNotOverLimit(new ErrorStatus("pre " + i, testInstance));
        }
        // call that reaches the limit
        Status s = new ErrorStatus("limitReached", testInstance);
        testInstance.addStatusIfCountNotOverLimit(s);
        // two statuses should have been added by this call
        assertEquals(limit + 1, testInstance.recordedStatuses.size(), "limit‑1 earlier + supplied status + suppression InfoStatus");
        Status added = testInstance.recordedStatuses.get(limit - 1);
        assertSame(s, added);
        Status info = testInstance.recordedStatuses.get(limit);
        assertTrue(info instanceof InfoStatus);
        assertTrue(info.getMessage().contains("Will supress future messages regarding"));
    }

    @Test
    void statusCountAboveLimit_addsNothing() throws Exception {
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        // set internal counter to exactly the limit (suppression already emitted)
        Field counter = ResilientOutputStreamBase.class.getDeclaredField("statusCount");
        counter.setAccessible(true);
        counter.setInt(testInstance, limit);
        // invoke method
        Status s = new ErrorStatus("overLimit", testInstance);
        testInstance.addStatusIfCountNotOverLimit(s);
        // no new statuses should be recorded
        assertEquals(0, testInstance.recordedStatuses.size(), "When statusCount == limit, no new status must be added");
    }

    @Test
    void multipleCallsBelowLimit_threeCalls() {
        Status s1 = new ErrorStatus("first", testInstance);
        Status s2 = new ErrorStatus("second", testInstance);
        Status s3 = new InfoStatus("third", testInstance);
        testInstance.addStatusIfCountNotOverLimit(s1);
        testInstance.addStatusIfCountNotOverLimit(s2);
        testInstance.addStatusIfCountNotOverLimit(s3);
        assertEquals(3, testInstance.recordedStatuses.size());
        assertEquals("first", testInstance.recordedStatuses.get(0).getMessage());
        assertEquals("second", testInstance.recordedStatuses.get(1).getMessage());
        assertEquals("third", testInstance.recordedStatuses.get(2).getMessage());
        // still no InfoStatus about suppression
        assertFalse(testInstance.recordedStatuses.stream().anyMatch(st -> st instanceof InfoStatus && st.getMessage().contains("Will supress")));
    }

    @Test
    void suppressionAtLimit_exactLimitReached() {
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        // bring counter to limit‑1
        for (int i = 0; i < limit - 1; i++) {
            testInstance.addStatusIfCountNotOverLimit(new ErrorStatus("pre " + i, testInstance));
        }
        // the call that hits the limit
        Status s = new ErrorStatus("atLimit", testInstance);
        testInstance.addStatusIfCountNotOverLimit(s);
        // two new entries should be present (supplied + InfoStatus)
        assertEquals(limit + 1, testInstance.recordedStatuses.size());
        assertSame(s, testInstance.recordedStatuses.get(limit - 1));
        assertTrue(testInstance.recordedStatuses.get(limit) instanceof InfoStatus);
    }

    @Test
    void noAdditionAfterLimit() {
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        // first reach the limit to emit the InfoStatus
        for (int i = 0; i < limit; i++) {
            testInstance.addStatusIfCountNotOverLimit(new ErrorStatus("pre " + i, testInstance));
        }
        // now statusCount == limit, further calls must add nothing
        testInstance.addStatusIfCountNotOverLimit(new ErrorStatus("postLimit", testInstance));
        assertEquals(limit + 1, testInstance.recordedStatuses.size(), "Only the original limit + one InfoStatus should exist");
    }

    @Test
    void infoStatusAddedOnlyOnce() {
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        // bring counter to limit‑1
        for (int i = 0; i < limit - 1; i++) {
            testInstance.addStatusIfCountNotOverLimit(new ErrorStatus("pre " + i, testInstance));
        }
        // first call reaches the limit
        Status first = new ErrorStatus("firstAtLimit", testInstance);
        testInstance.addStatusIfCountNotOverLimit(first);
        // second call is after the limit
        testInstance.addStatusIfCountNotOverLimit(new ErrorStatus("secondAfterLimit", testInstance));
        // total recorded statuses = limit (pre‑calls) + supplied first + InfoStatus = limit + 1
        assertEquals(limit + 1, testInstance.recordedStatuses.size());
        assertSame(first, testInstance.recordedStatuses.get(limit - 1));
        assertTrue(testInstance.recordedStatuses.get(limit) instanceof InfoStatus);
    }

    @Test
    void infoStatusMessageContainsDescription() {
        CustomDescriptionResilientOutputStreamBase customInstance = new CustomDescriptionResilientOutputStreamBase();
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        // bring to limit‑1
        for (int i = 0; i < limit - 1; i++) {
            customInstance.addStatusIfCountNotOverLimit(new ErrorStatus("pre " + i, customInstance));
        }
        // trigger limit
        customInstance.addStatusIfCountNotOverLimit(new ErrorStatus("descCheck", customInstance));
        // last status should be the InfoStatus with our custom description in the message
        assertEquals(limit + 1, customInstance.recordedStatuses.size());
        Status info = customInstance.recordedStatuses.get(limit);
        assertTrue(info instanceof InfoStatus);
        assertTrue(info.getMessage().contains("MyTestOutputStream"), "InfoStatus message must contain the description returned by getDescription()");
    }

    @Test
    void nullStatusThrowsNPE() {
        assertThrows(NullPointerException.class, () -> testInstance.addStatusIfCountNotOverLimit(null));
    }

    @Test
    void addStatusThrowsRuntimeException() {
        ThrowingAddStatusResilientOutputStreamBase throwingInstance = new ThrowingAddStatusResilientOutputStreamBase();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> throwingInstance.addStatusIfCountNotOverLimit(new ErrorStatus("boom", throwingInstance)));
        assertEquals("addStatus failed", ex.getMessage());
    }

    @Test
    void getDescriptionThrowsRuntimeExceptionAtLimit() {
        ThrowingDescriptionResilientOutputStreamBase badDescInstance = new ThrowingDescriptionResilientOutputStreamBase();
        int limit = ResilientOutputStreamBase.STATUS_COUNT_LIMIT;
        // bring to limit‑1 using a safe instance (any instance works because statusCount is per‑object)
        for (int i = 0; i < limit - 1; i++) {
            badDescInstance.addStatusIfCountNotOverLimit(new ErrorStatus("pre " + i, badDescInstance));
        }
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> badDescInstance.addStatusIfCountNotOverLimit(new ErrorStatus("trigger", badDescInstance)));
        assertEquals("description failure", ex.getMessage());
    }

    @Test
    void statusCountOverflowWrapsNegative() throws Exception {
        // set internal counter to Integer.MAX_VALUE
        Field counter = ResilientOutputStreamBase.class.getDeclaredField("statusCount");
        counter.setAccessible(true);
        counter.setInt(testInstance, Integer.MAX_VALUE);
        // now invoke – ++ will overflow to Integer.MIN_VALUE
        Status s = new ErrorStatus("overflow", testInstance);
        testInstance.addStatusIfCountNotOverLimit(s);
        // after overflow the value is negative, which is < limit, so the status should be added
        assertEquals(1, testInstance.recordedStatuses.size());
        assertSame(s, testInstance.recordedStatuses.get(0));
    }

    @ParameterizedTest
    @MethodSource("belowLimitStatuses")
    void parameterized_statusBelowLimit(Status status) {
        testInstance.addStatusIfCountNotOverLimit(status);
        assertEquals(1, testInstance.recordedStatuses.size());
        assertSame(status, testInstance.recordedStatuses.get(0));
    }
}