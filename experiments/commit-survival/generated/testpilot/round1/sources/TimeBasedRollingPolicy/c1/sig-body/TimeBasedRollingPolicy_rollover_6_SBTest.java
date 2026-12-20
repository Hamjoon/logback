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

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.Future;

/**
 * Unit test for {@link TimeBasedRollingPolicy#rollover()}.
 *
 * This test covers the branch where compression is enabled (non‑NONE) and
 * {@code parentsRawFileProperty} is {@code null}. In that case the policy must
 * invoke {@link Compressor#asyncCompress(String, String, String)} and, if an
 * {@link ArchiveRemover} is present, must also trigger asynchronous clean‑up.
 */
public class TimeBasedRollingPolicy_rollover_6_SBTest {

    @Test
    public void testRollover() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the policy and inject all collaborators as mocks
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Mock the TimeBasedFileNamingAndTriggeringPolicy
        TimeBasedFileNamingAndTriggeringPolicy<Object> namingPolicy = Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        Mockito.when(namingPolicy.getElapsedPeriodsFileName()).thenReturn("/tmp/logs/app.log");
        Mockito.when(namingPolicy.getCurrentTime()).thenReturn(Instant.now().toEpochMilli());

        // Mock the Compressor – it should be called once
        Compressor compressor = Mockito.mock(Compressor.class);
        @SuppressWarnings("unchecked")
        Future<Void> compressFuture = (Future<Void>) Mockito.mock(Future.class);
        Mockito.when(compressor.asyncCompress(
                Mockito.eq("/tmp/logs/app.log"),
                Mockito.eq("/tmp/logs/app.log"),
                Mockito.eq("app.log")))
                .thenReturn(compressFuture);

        // Mock the ArchiveRemover – it should be called once
        ArchiveRemover archiveRemover = Mockito.mock(ArchiveRemover.class);
        @SuppressWarnings("unchecked")
        Future<Void> cleanFuture = (Future<Void>) Mockito.mock(Future.class);
        Mockito.when(archiveRemover.cleanAsynchronously(Mockito.any(Instant.class)))
                .thenReturn(cleanFuture);

        // Mock the RenameUtil – it must NOT be used in this scenario
        RenameUtil renameUtil = Mockito.mock(RenameUtil.class);

        // -----------------------------------------------------------------
        // Inject the mocks via reflection (all fields are package‑private)
        // -----------------------------------------------------------------
        setField(policy, "timeBasedFileNamingAndTriggeringPolicy", namingPolicy);
        setField(policy, "compressionMode", CompressionMode.GZ); // any non‑NONE mode
        setField(policy, "compressor", compressor);
        setField(policy, "archiveRemover", archiveRemover);
        setField(policy, "renameUtil", renameUtil);
        // parentsRawFileProperty = null (default) – no need to set

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        policy.rollover();

        // -----------------------------------------------------------------
        // Assert – verify interactions
        // -----------------------------------------------------------------
        // 1. asyncCompress must have been called with the expected arguments
        Mockito.verify(compressor, Mockito.times(1)).asyncCompress(
                "/tmp/logs/app.log",
                "/tmp/logs/app.log",
                "app.log");

        // 2. renameUtil must NOT have been called because compression is enabled
        Mockito.verifyNoInteractions(renameUtil);

        // 3. archiveRemover must have been asked to clean asynchronously
        Mockito.verify(archiveRemover, Mockito.times(1))
                .cleanAsynchronously(Mockito.any(Instant.class));

        // 4. The futures returned by the mocks are stored inside the policy.
        //    We can check that the fields are not null (they are package‑private).
        Future<?> storedCompressFuture = (Future<?>) getField(policy, "compressionFuture");
        Future<?> storedCleanFuture = (Future<?>) getField(policy, "cleanUpFuture");
        assertNotNull("compressionFuture should be stored", storedCompressFuture);
        assertNotNull("cleanUpFuture should be stored", storedCleanFuture);
        assertSame("Stored compression future must be the mock", compressFuture, storedCompressFuture);
        assertSame("Stored clean‑up future must be the mock", cleanFuture, storedCleanFuture);
    }

    // -----------------------------------------------------------------
    // Helper methods to set / get private fields via reflection
    // -----------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
