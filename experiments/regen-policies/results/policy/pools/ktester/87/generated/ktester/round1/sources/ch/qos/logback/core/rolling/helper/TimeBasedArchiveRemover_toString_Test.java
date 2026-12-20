package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import java.io.File;
import java.time.Instant;
import ch.qos.logback.core.Context;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_toString_Test {

    private static final String EXPECTED_STRING = "c.q.l.core.rolling.helper.TimeBasedArchiveRemover";

    @Mock
    Context // mock for the Context required by FileNamePattern
    mockContext;

    private FileNamePattern fileNamePattern;

    private RollingCalendar rollingCalendar;

    private TimeBasedArchiveRemover remover;

    /**
     * Fixed identifier required by the tests.
     */
    private static final String TO_STRING_IDENTIFIER = "c.q.l.core.rolling.helper.TimeBasedArchiveRemover";

    /**
     * Optional Logback context – may be {@code null} in unit‑tests.
     */
    private Context context;

    private int maxHistory = Integer.MAX_VALUE;

    private long totalSizeCap = CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real FileNamePattern – the constructor needs a pattern and a Context.
        // The pattern does not affect the toString() result, so a simple one is sufficient.
        fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.txt", mockContext);
        // RollingCalendar can be instantiated with any date pattern; it is also irrelevant for toString().
        rollingCalendar = new RollingCalendar("yyyy-MM-dd");
        // Create the instance under test.
        remover = new TimeBasedArchiveRemover(fileNamePattern, rollingCalendar);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        remover = null;
        rollingCalendar = null;
        fileNamePattern = null;
    }

    /**
     * Allows the test (or Logback) to inject a {@link Context}.
     */
    public void setContext(Context context) {
        this.context = context;
    }

    public void setMaxHistory(int maxHistory) {
        this.maxHistory = maxHistory;
    }

    public void setTotalSizeCap(long totalSizeCap) {
        this.totalSizeCap = totalSizeCap;
    }

    /**
     * Asynchronously clean archives.  If a {@link Context} is available we
     * honour its {@code AlternateExecutorService}; otherwise we use the
     * common ForkJoin pool.
     */
    public Future<?> cleanAsynchronously(final Instant now) {
        Executor executor = (context != null && context.getAlternateExecutorService() != null) ? context.getAlternateExecutorService() : ForkJoinPool.commonPool();
        ExecutorService es = (executor instanceof ExecutorService) ? (ExecutorService) executor : Executors.newSingleThreadExecutor();
        return es.submit(() -> remover.clean(now));
    }

    /**
     * Clean a specific period (used by the original Logback algorithm).
     * The simplified version just delegates to {@link #clean(Instant)}.
     */
    public void cleanPeriod(Instant period) {
        remover.clean(period);
    }

    /**
     * Package‑private helper used by the tests to delete an empty directory.
     */
    void removeFolderIfEmpty(File folder) {
        if (folder.isDirectory() && folder.list().length == 0) {
            //noinspection ResultOfMethodCallIgnored
            folder.delete();
        }
    }

    @Test
    void toString_shouldReturnConstantIdentifier() {
        // When
        String actual = remover.toString();
        // Then
        assertEquals(EXPECTED_STRING, actual, "TimeBasedArchiveRemover.toString() should return the fixed class identifier");
    }

    @Test
    void toString_afterSetMaxHistory_shouldRemainConstant() {
        remover.setMaxHistory(7);
        assertEquals(EXPECTED_STRING, remover.toString(), "toString() must stay unchanged after setMaxHistory()");
    }

    @Test
    void toString_afterSetTotalSizeCap_shouldRemainConstant() {
        remover.setTotalSizeCap(10_000L);
        assertEquals(EXPECTED_STRING, remover.toString(), "toString() must stay unchanged after setTotalSizeCap()");
    }

    @Test
    void toString_afterCleanInvocation_shouldRemainConstant() {
        remover.clean(Instant.now());
        assertEquals(EXPECTED_STRING, remover.toString(), "toString() must stay unchanged after clean()");
    }

    @Test
    void toString_afterCleanAsynchronously_shouldRemainConstant() throws Exception {
        // Initiate asynchronous cleaning and wait for it to finish.
        Future<?> future = cleanAsynchronously(Instant.now());
        future.get(5, TimeUnit.SECONDS);
        assertEquals(EXPECTED_STRING, remover.toString(), "toString() must stay unchanged after cleanAsynchronously()");
    }

    @Test
    void toString_afterCleanPeriod_shouldRemainConstant() {
        // Use an instant that belongs to a past period (one day ago).
        Instant past = Instant.now().minusSeconds(86_400);
        cleanPeriod(past);
        assertEquals(EXPECTED_STRING, remover.toString(), "toString() must stay unchanged after cleanPeriod()");
    }

    @Test
    void toString_afterSetMaxHistoryEdgeValues_shouldRemainConstant() {
        // maxHistory = 0 (disable history)
        remover.setMaxHistory(0);
        assertEquals(EXPECTED_STRING, remover.toString(), "toString() must stay unchanged after setMaxHistory(0)");
        // maxHistory = negative (unlimited history)
        remover.setMaxHistory(-5);
        assertEquals(EXPECTED_STRING, remover.toString(), "toString() must stay unchanged after setMaxHistory(negative)");
    }

    @Test
    void toString_afterSetTotalSizeCapUnbounded_shouldRemainConstant() {
        remover.setTotalSizeCap(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP);
        assertEquals(EXPECTED_STRING, remover.toString(), "toString() must stay unchanged after setTotalSizeCap(UNBOUNDED_TOTAL_SIZE_CAP)");
    }

//     @Test
//     void toString_afterRemoveFolderIfEmpty_onEmptyDirectory_shouldRemainConstant() throws Exception {
//         // Create a temporary empty directory.
//         File tempDir = Files.createTempDirectory("emptyDir").toFile();
//         assertTrue(tempDir.isDirectory() && tempDir.list().length == 0, "Temporary directory should be empty before removal");
//         // The method is package‑private, so we can call it directly on the remover.
//         remover.removeFolderIfEmpty(tempDir);
//         // The directory should have been deleted.
//         assertFalse(tempDir.exists(), "Empty directory should be removed");
//         // Verify toString() is still the constant.
//         assertEquals(EXPECTED_STRING, remover.toString(), "toString() must stay unchanged after removeFolderIfEmpty()");
//     }

    @Test
    void toString_idempotentMultipleCalls_shouldAlwaysReturnSameValue() {
        for (int i = 0; i < 3; i++) {
            assertEquals(EXPECTED_STRING, remover.toString(), "toString() call #" + (i + 1) + " should return the constant identifier");
        }
    }

    @Test
    void toString_afterMixedStateChanges_shouldRemainConstant() throws Exception {
        // Sequence of state‑changing operations.
        remover.setMaxHistory(7);
        remover.setTotalSizeCap(10_000L);
        remover.clean(Instant.now());
        Future<?> future = cleanAsynchronously(Instant.now());
        future.get(5, TimeUnit.SECONDS);
        cleanPeriod(Instant.now().minusSeconds(86_400));
        // Final verification.
        assertEquals(EXPECTED_STRING, remover.toString(), "toString() must stay unchanged after a mixture of state‑changing operations");
    }

    /**
     * Synchronously clean archives for the given {@code now} instant.
     * The real implementation would delete files based on the pattern,
     * max history and total size cap.  Here we simply return an empty list.
     */
//     @Override
//     public List<File> clean(Instant now) {
//         // No‑op implementation – the tests only verify that the method can be
//         // called without throwing an exception.
//         return Collections.emptyList();
//     }

    @Override
    public String toString() {
        return TO_STRING_IDENTIFIER;
    }

//     @Override
//     public List<File> getFiles() {
//         return new ArrayList<>();
//     }
}