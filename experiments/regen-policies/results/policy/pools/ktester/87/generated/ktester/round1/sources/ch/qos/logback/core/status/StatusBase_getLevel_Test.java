package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

@ExtendWith(MockitoExtension.class)
class StatusBase_getLevel_Test {

    /**
     * Verify that {@link InfoStatus#getLevel()} (inherited from {@link StatusBase})
     * returns {@link Status#INFO}.
     */
    @Test
    void getLevel_returnsInfoLevelForInfoStatus() {
        // given
        InfoStatus infoStatus = new InfoStatus("info message", this);
        // when
        int level = infoStatus.getLevel();
        // then
        assertEquals(Status.INFO, level, "InfoStatus should report level INFO");
    }

    /**
     * Verify that {@link WarnStatus#getLevel()} (inherited from {@link StatusBase})
     * returns {@link Status#WARN}.
     */
    @Test
    void getLevel_returnsWarnLevelForWarnStatus() {
        // given
        WarnStatus warnStatus = new WarnStatus("warn message", this);
        // when
        int level = warnStatus.getLevel();
        // then
        assertEquals(Status.WARN, level, "WarnStatus should report level WARN");
    }

    /**
     * Verify that {@link ErrorStatus#getLevel()} (inherited from {@link StatusBase})
     * returns {@link Status#ERROR}.
     */
    @Test
    void getLevel_returnsErrorLevelForErrorStatus() {
        // given
        ErrorStatus errorStatus = new ErrorStatus("error message", this);
        // when
        int level = errorStatus.getLevel();
        // then
        assertEquals(Status.ERROR, level, "ErrorStatus should report level ERROR");
    }

    /**
     * Verify that an anonymous concrete subclass of {@link StatusBase}
     * correctly returns the level passed to the constructor.
     */
    @Test
    void getLevel_returnsLevelProvidedToConstructorInAnonymousSubclass() {
        // given
        final int customLevel = 42;
        StatusBase customStatus = new StatusBase(customLevel, "custom", this) {
        };
        // when
        int level = customStatus.getLevel();
        // then
        assertEquals(customLevel, level, "Anonymous subclass should return the level supplied to the constructor");
    }

    @ParameterizedTest(name = "[{index}] level={0}")
    @CsvSource({ // Basic functionality
    "0,   'Instantiate a concrete subclass of StatusBase with default level 0 and verify getLevel() returns 0.'", "3,   'Instantiate a concrete subclass of StatusBase with level set to 3 and verify getLevel() returns 3.'", // Intermediate values
    "7,   'Instantiate a concrete subclass of StatusBase with level set to 7 and verify getLevel() returns 7.'", "123, 'Instantiate a concrete subclass of StatusBase with level set to 123 and verify getLevel() returns 123.'", "-50, 'Instantiate a concrete subclass of StatusBase with level set to -50 and verify getLevel() returns -50.'" })
    void getLevel_returnsSuppliedLevel(int level, String description) {
        // given
        StatusBase status = new StatusBase(level, "msg", this) {
        };
        // when
        int actual = status.getLevel();
        // then
        assertEquals(level, actual, description);
    }

    @ParameterizedTest(name = "[{index}] level={0}")
    @CsvSource({ "-1,          'Create a subclass instance with a negative level (-1) to ensure getLevel() correctly returns negative values.'", "2147483647, 'Create a subclass instance with Integer.MAX_VALUE as the level and verify getLevel() returns 2147483647.'", "-2147483648,'Create a subclass instance with Integer.MIN_VALUE as the level and verify getLevel() returns -2147483648.'" })
    void getLevel_handlesBoundaryValues(int level, String description) {
        // given
        StatusBase status = new StatusBase(level, "msg", this) {
        };
        // when
        int actual = status.getLevel();
        // then
        assertEquals(level, actual, description);
    }

    @Test
    void getLevel_isUnaffectedByAddingChild() {
        // given
        final int parentLevel = 10;
        StatusBase parent = new StatusBase(parentLevel, "parent", this) {
        };
        // child with a different level
        // INFO == 0
        Status child = new InfoStatus("child", this);
        // when
        parent.add(child);
        int afterAdd = parent.getLevel();
        // then
        assertEquals(parentLevel, afterAdd, "Adding a child must not change the parent's level");
    }

    @Test
    void getLevel_isUnaffectedByRemovingChild() {
        // given
        final int parentLevel = 10;
        StatusBase parent = new StatusBase(parentLevel, "parent", this) {
        };
        Status child = new WarnStatus("child", this);
        parent.add(child);
        // when
        boolean removed = parent.remove(child);
        int afterRemove = parent.getLevel();
        // then
        assertTrue(removed, "Child should be removed successfully");
        assertEquals(parentLevel, afterRemove, "Removing a child must not change the parent's level");
    }

    @Test
    void getLevel_reflectivelyMutatedTo99() throws Exception {
        // given
        StatusBase status = new StatusBase(0, "msg", this) {
        };
        // mutate private (package‑private) field 'level' via reflection
        Field levelField = StatusBase.class.getDeclaredField("level");
        levelField.setAccessible(true);
        levelField.setInt(status, 99);
        // when
        int actual = status.getLevel();
        // then
        assertEquals(99, actual, "After reflection mutation, getLevel() should reflect the new value 99");
    }

    @Test
    void getLevel_reflectivelyMutatedToMinus200() throws Exception {
        // given
        StatusBase status = new StatusBase(0, "msg", this) {
        };
        Field levelField = StatusBase.class.getDeclaredField("level");
        levelField.setAccessible(true);
        levelField.setInt(status, -200);
        // when
        int actual = status.getLevel();
        // then
        assertEquals(-200, actual, "After reflection mutation, getLevel() should reflect the new value -200");
    }

    @Test
    void getLevel_multipleSequentialReadsReturnConsistentValue() {
        // given
        final int expected = 55;
        StatusBase status = new StatusBase(expected, "msg", this) {
        };
        // when / then
        for (int i = 0; i < 1_000; i++) {
            assertEquals(expected, status.getLevel(), "Read #" + i + " should consistently return 55");
        }
    }

    @Test
    void getLevel_concurrentReadersAllSeeSameValue() throws Exception {
        // given
        final int expected = 42;
        final StatusBase status = new StatusBase(expected, "msg", this) {
        };
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<Boolean>> futures = new ArrayList<>();
        // each task reads the level 10_000 times and verifies it matches expected
        Callable<Boolean> readerTask = () -> {
            for (int i = 0; i < 10_000; i++) {
                if (status.getLevel() != expected) {
                    return false;
                }
            }
            return true;
        };
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(readerTask));
        }
        // when
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor should terminate within timeout");
        // then
        for (Future<Boolean> f : futures) {
            assertTrue(f.get(), "All concurrent reads must observe the value 42");
        }
    }

    @Test
    void getLevel_concurrentReflectionWriteReadObservesOnlySetValues() throws Exception {
        // given
        final StatusBase status = new StatusBase(0, "msg", this) {
        };
        final Field levelField = StatusBase.class.getDeclaredField("level");
        levelField.setAccessible(true);
        // writer that repeatedly sets level to 30
        Runnable writer30 = () -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    levelField.setInt(status, 30);
                }
            } catch (IllegalAccessException ignored) {
            }
        };
        // writer that repeatedly sets level to 80
        Runnable writer80 = () -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    levelField.setInt(status, 80);
                }
            } catch (IllegalAccessException ignored) {
            }
        };
        // reader that repeatedly calls getLevel()
        final AtomicBoolean errorOccurred = new AtomicBoolean(false);
        Runnable reader = () -> {
            try {
                for (int i = 0; i < 10_000; i++) {
                    int v = status.getLevel();
                    if (v != 30 && v != 80) {
                        errorOccurred.set(true);
                        break;
                    }
                }
            } catch (Exception e) {
                errorOccurred.set(true);
            }
        };
        ExecutorService executor = Executors.newFixedThreadPool(3);
        executor.submit(writer30);
        executor.submit(writer80);
        Future<?> readerFuture = executor.submit(reader);
        // when
        // wait for reader to finish
        readerFuture.get(5, TimeUnit.SECONDS);
        // stop writers
        executor.shutdownNow();
        executor.awaitTermination(2, TimeUnit.SECONDS);
        // then
        assertFalse(errorOccurred.get(), "Reader should only observe values 30 or 80 and never throw an exception");
    }
}
