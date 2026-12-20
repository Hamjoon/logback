package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link TimeBasedRollingPolicy#rollover()} method.
 *
 * The scenario exercised is:
 * <ul>
 *   <li>Compression mode is not {@code NONE} (GZ in this test).</li>
 *   <li>{@code parentsRawFileProperty} is {@code null} – the policy must invoke
 *       {@link Compressor#asyncCompress(String, String, String)} directly.</li>
 *   <li>An {@link ArchiveRemover} is present – the policy must trigger an asynchronous clean‑up.</li>
 * </ul>
 */
public class TimeBasedRollingPolicy_rollover_6_SBTest {

    @Test
    public void testRollover() throws Exception {
        // -----------------------------------------------------------------
        // Mocks & test data
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> namingPolicy =
                mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        RenameUtil renameUtil = mock(RenameUtil.class);
        Compressor compressor = mock(Compressor.class);
        ArchiveRemover archiveRemover = mock(ArchiveRemover.class);

        // The file that has just been closed by the triggering policy
        final String elapsedFile = "/var/log/app-2023-01-01.log";
        // The stem used for compression (part after the last slash)
        final String elapsedStem = FileFilterUtil.afterLastSlash(elapsedFile);
        // Simulated current time (epoch millis)
        final long currentTime = 1_640_995_200_000L; // 2022‑12‑31T00:00:00Z

        when(namingPolicy.getElapsedPeriodsFileName()).thenReturn(elapsedFile);
        when(namingPolicy.getCurrentTime()).thenReturn(currentTime);

        // asyncCompress returns a dummy completed future
        Future<Void> compressFuture = CompletableFuture.completedFuture(null);
        when(compressor.asyncCompress(eq(elapsedFile), eq(elapsedFile), eq(elapsedStem)))
                .thenReturn((Future<Void>) compressFuture);

        // cleanAsynchronously also returns a dummy completed future
        Future<Void> cleanFuture = CompletableFuture.completedFuture(null);
        when(archiveRemover.cleanAsynchronously(Mockito.<Instant>any()))
                .thenReturn((Future<Void>) cleanFuture);

        // -----------------------------------------------------------------
        // Policy under test
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // -----------------------------------------------------------------
        // Inject mocks / set private fields via reflection
        // -----------------------------------------------------------------
        // timeBasedFileNamingAndTriggeringPolicy
        Field namingField = TimeBasedRollingPolicy.class
                .getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        namingField.setAccessible(true);
        namingField.set(policy, namingPolicy);

        // renameUtil
        Field renameField = TimeBasedRollingPolicy.class.getDeclaredField("renameUtil");
        renameField.setAccessible(true);
        renameField.set(policy, renameUtil);

        // compressor
        Field compressorField = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
        compressorField.setAccessible(true);
        compressorField.set(policy, compressor);

        // archiveRemover
        Field removerField = TimeBasedRollingPolicy.class.getDeclaredField("archiveRemover");
        removerField.setAccessible(true);
        removerField.set(policy, archiveRemover);

        // compressionMode
        Field modeField = TimeBasedRollingPolicy.class.getDeclaredField("compressionMode");
        modeField.setAccessible(true);
        modeField.set(policy, CompressionMode.GZ);

        // parentsRawFileProperty must be null – set explicitly for clarity
        Field rawProp = TimeBasedRollingPolicy.class.getDeclaredField("parentsRawFileProperty");
        rawProp.setAccessible(true);
        rawProp.set(policy, null);

        // -----------------------------------------------------------------
        // Exercise
        // -----------------------------------------------------------------
        policy.rollover();

        // -----------------------------------------------------------------
        // Verify interactions
        // -----------------------------------------------------------------
        // 1. Compressor.asyncCompress must be called with the correct arguments
        verify(compressor, times(1))
                .asyncCompress(eq(elapsedFile), eq(elapsedFile), eq(elapsedStem));

        // 2. No rename should happen because parentsRawFileProperty is null
        verify(renameUtil, never()).rename(anyString(), anyString());

        // 3. ArchiveRemover.cleanAsynchronously must be called with the proper Instant
        verify(archiveRemover, times(1))
                .cleanAsynchronously(eq(Instant.ofEpochMilli(currentTime)));

        // 4. The futures returned by the mocks are stored inside the policy
        //    (accessed via reflection because the fields are private)
        Field compressionFutureField = TimeBasedRollingPolicy.class.getDeclaredField("compressionFuture");
        compressionFutureField.setAccessible(true);
        Object storedCompressionFuture = compressionFutureField.get(policy);
        assertThat(storedCompressionFuture, sameInstance(compressFuture));

        Field cleanUpFutureField = TimeBasedRollingPolicy.class.getDeclaredField("cleanUpFuture");
        cleanUpFutureField.setAccessible(true);
        Object storedCleanFuture = cleanUpFutureField.get(policy);
        assertThat(storedCleanFuture, sameInstance(cleanFuture));
    }
}
