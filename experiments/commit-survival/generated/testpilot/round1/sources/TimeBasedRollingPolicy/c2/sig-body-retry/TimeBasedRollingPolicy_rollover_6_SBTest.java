package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.lang.reflect.Field;

/**
 * Unit test for {@link TimeBasedRollingPolicy#rollover()}.
 *
 * The test verifies the branch where compression is enabled (i.e. {@link CompressionMode#GZ})
 * and no {@code parentsRawFileProperty} is defined. In this situation the policy must
 * invoke {@link Compressor#asyncCompress(String, String, String)} and, if an
 * {@link ArchiveRemover} is present, trigger asynchronous cleanup.
 */
public class TimeBasedRollingPolicy_rollover_6_SBTest {

    @Test
    public void testRollover() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create the policy instance and inject all collaborators as mocks
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Mock the TimeBasedFileNamingAndTriggeringPolicy (inner interface of the policy)
        TimeBasedFileNamingAndTriggeringPolicy<Object> namingPolicy = Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        // Mock the Compressor
        Compressor compressor = Mockito.mock(Compressor.class);
        // Mock the ArchiveRemover
        ArchiveRemover archiveRemover = Mockito.mock(ArchiveRemover.class);
        // Mock the RenameUtil (used only when parentsRawFileProperty != null)
        RenameUtil renameUtil = Mockito.mock(RenameUtil.class);

        // -----------------------------------------------------------------
        // 2. Configure the mocks
        // -----------------------------------------------------------------
        final String elapsedFileName = "/tmp/logs/app-2023-01-01.log";
        final long currentTime = 1_640_995_200_000L; // some epoch millis

        Mockito.when(namingPolicy.getElapsedPeriodsFileName()).thenReturn(elapsedFileName);
        Mockito.when(namingPolicy.getCurrentTime()).thenReturn(currentTime);

        // asyncCompress should return a dummy Future
        Future<Void> dummyFuture = CompletableFuture.completedFuture(null);
        Mockito.when(compressor.asyncCompress(
                Mockito.eq(elapsedFileName),
                Mockito.eq(elapsedFileName),
                Mockito.eq(FileFilterUtil.afterLastSlash(elapsedFileName))
        )).thenReturn((Future) dummyFuture); // cast to silence generic mismatch

        // cleanAsynchronously should also return a dummy Future
        Future<Void> cleanFuture = CompletableFuture.completedFuture(null);
        Mockito.when(archiveRemover.cleanAsynchronously(Mockito.any(Instant.class)))
                .thenReturn((Future) cleanFuture); // cast to silence generic mismatch

        // -----------------------------------------------------------------
        // 3. Inject the mocks into the policy via reflection (fields are private)
        // -----------------------------------------------------------------
        setField(policy, "timeBasedFileNamingAndTriggeringPolicy", namingPolicy);
        setField(policy, "compressionMode", CompressionMode.GZ); // any non‑NONE mode
        setField(policy, "compressor", compressor);
        setField(policy, "archiveRemover", archiveRemover);
        setField(policy, "renameUtil", renameUtil);
        // parentsRawFileProperty is left null to hit the branch we want to test
        setField(policy, "parentsRawFileProperty", null);

        // -----------------------------------------------------------------
        // 4. Execute the method under test
        // -----------------------------------------------------------------
        policy.rollover();

        // -----------------------------------------------------------------
        // 5. Verify interactions
        // -----------------------------------------------------------------
        // a) asyncCompress must have been called once with the expected arguments
        Mockito.verify(compressor, Mockito.times(1)).asyncCompress(
                Mockito.eq(elapsedFileName),
                Mockito.eq(elapsedFileName),
                Mockito.eq(FileFilterUtil.afterLastSlash(elapsedFileName))
        );

        // b) renameUtil must NOT be used because parentsRawFileProperty is null
        Mockito.verifyNoInteractions(renameUtil);

        // c) archiveRemover must have been asked to clean asynchronously with the correct Instant
        Mockito.verify(archiveRemover, Mockito.times(1)).cleanAsynchronously(
                Mockito.eq(Instant.ofEpochMilli(currentTime))
        );

        // d) The futures returned by the policy are stored (optional sanity check)
        Future<?> compressionFuture = (Future<?>) getField(policy, "compressionFuture");
        Future<?> cleanUpFuture = (Future<?>) getField(policy, "cleanUpFuture");
        assertSame(dummyFuture, compressionFuture);
        assertSame(cleanFuture, cleanUpFuture);
    }

    // -----------------------------------------------------------------
    // Helper reflection utilities (kept private to avoid polluting the test API)
    // -----------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> c = clazz;
        while (c != null) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
