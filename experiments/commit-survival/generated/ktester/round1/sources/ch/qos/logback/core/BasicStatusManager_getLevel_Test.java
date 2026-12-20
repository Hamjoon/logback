package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.status.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_getLevel_Test {

    private BasicStatusManager bsm;

    @BeforeEach
    void setupBeforeEach() {
        bsm = new BasicStatusManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        bsm = null;
    }

    /**
     * Helper that uses reflection to set the private `level` field.
     */
    private void setLevelViaReflection(int newLevel) throws Exception {
        Field levelField = BasicStatusManager.class.getDeclaredField("level");
        levelField.setAccessible(true);
        levelField.setInt(bsm, newLevel);
    }

    /* ---------- BasicLevelRetrieval (parameterized) ---------- */
    private static Stream<Arguments> basicLevelRetrievalProvider() {
        // DEBUG is represented by the literal value 0
        return Stream.of(Arguments.of(0, "After changing the private field 'level' to DEBUG (0) using reflection, getLevel() should return DEBUG (0)."), Arguments.of(Status.WARN, "After changing the private field 'level' to Status.WARN using reflection, getLevel() should return Status.WARN."), Arguments.of(Status.ERROR, "After changing the private field 'level' to Status.ERROR using reflection, getLevel() should return Status.ERROR."));
    }

    /* ---------- InvalidLevelReflection (parameterized) ---------- */
    private static Stream<Arguments> invalidLevelReflectionProvider() {
        return Stream.of(Arguments.of(-1, "Using reflection, set the private field 'level' to -1 (an undefined/invalid level)."), Arguments.of(0, "Using reflection, set the private field 'level' to 0."), Arguments.of(Integer.MAX_VALUE, "Using reflection, set the private field 'level' to Integer.MAX_VALUE."));
    }

    @Test
    void defaultLevel_isInfo() {
        // given a freshly created manager (setupBeforeEach)
        // when we query the level
        int lvl = bsm.getLevel();
        // then it should be INFO
        assertEquals(Status.INFO, lvl, "Default level should be INFO");
    }

    @Test
    void levelUpdatesToError_whenErrorStatusAdded() {
        // given
        ErrorStatus err = new ErrorStatus("error occurred", this);
        // when
        bsm.add(err);
        // then
        assertEquals(Status.ERROR, bsm.getLevel(), "Level should be upgraded to ERROR after adding an ErrorStatus");
    }

    @Test
    void levelUpdatesToWarn_whenWarnStatusAdded() {
        // given
        WarnStatus warn = new WarnStatus("something warned", this);
        // when
        bsm.add(warn);
        // then
        assertEquals(Status.WARN, bsm.getLevel(), "Level should be upgraded to WARN after adding a WarnStatus");
    }

    @Test
    void levelDoesNotDecrease_afterHigherSeverityAddedFirst() {
        // given
        ErrorStatus err = new ErrorStatus("first error", this);
        InfoStatus info = new InfoStatus("later info", this);
        // when
        bsm.add(err);
        bsm.add(info);
        // then
        assertEquals(Status.ERROR, bsm.getLevel(), "Level should remain ERROR even after adding a lower‑severity status");
    }

    @Test
    void levelReflectsHighestSeverityAmongMultipleAdds() {
        // given a sequence of statuses with increasing severity
        InfoStatus info = new InfoStatus("info", this);
        WarnStatus warn = new WarnStatus("warn", this);
        ErrorStatus err = new ErrorStatus("error", this);
        // when
        bsm.add(info);
        assertEquals(Status.INFO, bsm.getLevel(), "After INFO should be INFO");
        bsm.add(warn);
        assertEquals(Status.WARN, bsm.getLevel(), "After WARN should be WARN");
        bsm.add(err);
        assertEquals(Status.ERROR, bsm.getLevel(), "After ERROR should be ERROR");
    }

    @ParameterizedTest(name = "{index}: set level to {0}")
    @MethodSource("basicLevelRetrievalProvider")
    void levelReflectsReflectionChange(int reflectedLevel, String description) throws Exception {
        // given: level is changed via reflection
        setLevelViaReflection(reflectedLevel);
        // when
        int actual = bsm.getLevel();
        // then
        assertEquals(reflectedLevel, actual, description);
    }

    /* ---------- LevelUnchangedAfterOperations ---------- */
    @Test
    void levelUnchangedAfterClear() {
        // clear on a fresh manager should not affect level
        bsm.clear();
        assertEquals(Status.INFO, bsm.getLevel(), "Calling clear() must not modify the logging level.");
    }

    @Test
    void levelUnchangedAfterAddingListener() {
        // add a dummy listener; level must stay INFO
        StatusListener dummy = new OnConsoleStatusListener();
        bsm.add(dummy);
        assertEquals(Status.INFO, bsm.getLevel(), "Adding a StatusListener must not affect the logging level.");
    }

    @Test
    void levelUnchangedAfterRemovingNonexistentListener() {
        // remove(null) – should be a no‑op regarding level
        bsm.remove(null);
        assertEquals(Status.INFO, bsm.getLevel(), "Removing a non‑existent listener must not change the logging level.");
    }

    @Test
    void levelUnchangedAfterAddingArbitraryStatus() {
        // According to the specification for this group, adding a status does NOT change level.
        // We use an ErrorStatus (high severity) but expect the level to stay at its current value.
        ErrorStatus err = new ErrorStatus("error that should NOT affect level", this);
        bsm.add(err);
        assertEquals(Status.INFO, bsm.getLevel(), "Adding a Status object should not automatically update the manager's level (per test spec).");
    }

    @Test
    void multipleCallsToGetLevelYieldSameResult() {
        int first = bsm.getLevel();
        int second = bsm.getLevel();
        int third = bsm.getLevel();
        assertAll(() -> assertEquals(first, second, "Second call should return same value as first"), () -> assertEquals(second, third, "Third call should return same value as second"));
    }

    @ParameterizedTest(name = "{index}: set level to {0}")
    @MethodSource("invalidLevelReflectionProvider")
    void getLevelReturnsArbitraryIntValues(int reflectedLevel, String description) throws Exception {
        setLevelViaReflection(reflectedLevel);
        assertEquals(reflectedLevel, bsm.getLevel(), description + " getLevel() should return the stored value unchanged.");
    }

    /* ---------- ConcurrentAccessConsistency ---------- */
    @Test
    void concurrentReadsReturnSameDefaultLevel() throws Exception {
        final int threadCount = 8;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        try {
            List<Future<Integer>> futures = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                futures.add(exec.submit(() -> bsm.getLevel()));
            }
            for (Future<Integer> f : futures) {
                assertEquals(Status.INFO, f.get(), "All concurrent reads must see the default INFO level.");
            }
        } finally {
            exec.shutdownNow();
        }
    }

    @Test
    void concurrentReadsObserveUpdatedLevelAfterReflectionChange() throws Exception {
        final int threadCount = 6;
        final CyclicBarrier startBarrier = new CyclicBarrier(threadCount + 1);
        final CyclicBarrier readBarrier = new CyclicBarrier(threadCount + 1);
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        List<Future<Integer>> futures = new ArrayList<>();
        // launch reader threads
        for (int i = 0; i < threadCount; i++) {
            futures.add(exec.submit(() -> {
                try {
                    // wait for all threads to be ready
                    startBarrier.await();
                    // wait until main thread changes the level
                    readBarrier.await();
                    // read after the change
                    return bsm.getLevel();
                } catch (InterruptedException | BrokenBarrierException e) {
                    throw new RuntimeException(e);
                }
            }));
        }
        // ensure all readers are waiting at the start barrier
        startBarrier.await();
        // change the level via reflection while readers are blocked on readBarrier
        // DEBUG level = 0
        setLevelViaReflection(0);
        // let readers proceed
        readBarrier.await();
        // verify every thread observed the new level
        for (Future<Integer> f : futures) {
            assertEquals(0, f.get(), "After the reflective change, all threads must see DEBUG level (0).");
        }
        exec.shutdownNow();
    }
}
