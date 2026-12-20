package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimeBasedRollingPolicy_rollover_6_SBTest {

    @Test
    public void testRollover() throws Exception {
        // -----------------------------------------------------------------
        // Mocks for collaborators
        // -----------------------------------------------------------------
        TimeBasedFileNamingAndTriggeringPolicy<?> namingPolicy = Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        RenameUtil renameUtil = Mockito.mock(RenameUtil.class);
        Compressor compressor = Mockito.mock(Compressor.class);
        ArchiveRemover archiveRemover = Mockito.mock(ArchiveRemover.class);
        Future<?> dummyFuture = Mockito.mock(Future.class);

        // -----------------------------------------------------------------
        // Stubbing behaviour of the naming policy
        // -----------------------------------------------------------------
        final String elapsedFile = "/tmp/logs/app.log.2023-01-01";
        final long currentTime = 1_640_995_200_000L; // 2022‑01‑01T00:00:00Z

        Mockito.when(namingPolicy.getElapsedPeriodsFileName()).thenReturn(elapsedFile);
        Mockito.when(namingPolicy.getCurrentTime()).thenReturn(currentTime);

        // asyncCompress returns a Future – we just return a dummy mock
        Mockito.<Future<?>>when(
                compressor.asyncCompress(Mockito.eq(elapsedFile), Mockito.eq(elapsedFile), Mockito.anyString())
        ).thenReturn(dummyFuture);

        // cleanAsynchronously returns a Future – we just return a dummy mock
        Mockito.<Future<?>>when(
                archiveRemover.cleanAsynchronously(Mockito.any(Instant.class))
        ).thenReturn(dummyFuture);

        // -----------------------------------------------------------------
        // Create the policy under test and inject the mocks via reflection
        // -----------------------------------------------------------------
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // The fields we need to set are private; use reflection to avoid depending on
        // package‑private setters that may change across versions.
        java.lang.reflect.Field f;

        f = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        f.setAccessible(true);
        f.set(policy, namingPolicy);

        f = TimeBasedRollingPolicy.class.getDeclaredField("renameUtil");
        f.setAccessible(true);
        f.set(policy, renameUtil);

        f = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
        f.setAccessible(true);
        f.set(policy, compressor);

        f = TimeBasedRollingPolicy.class.getDeclaredField("archiveRemover");
        f.setAccessible(true);
        f.set(policy, archiveRemover);

        // compressionMode = GZ (any non‑NONE value)
        f = TimeBasedRollingPolicy.class.getDeclaredField("compressionMode");
        f.setAccessible(true);
        f.set(policy, CompressionMode.GZ);

        // parentsRawFileProperty = null (the default for this test)
        f = TimeBasedRollingPolicy.class.getDeclaredField("parentsRawFileProperty");
        f.setAccessible(true);
        f.set(policy, null);

        // -----------------------------------------------------------------
        // Execute the method under test
        // -----------------------------------------------------------------
        policy.rollover();

        // -----------------------------------------------------------------
        // Verify interactions
        // -----------------------------------------------------------------
        // 1. asyncCompress must have been called with source == target == elapsedFile
        //    and the stem must be the part after the last slash.
        String expectedStem = FileFilterUtil.afterLastSlash(elapsedFile);
        Mockito.verify(compressor).asyncCompress(eq(elapsedFile), eq(elapsedFile), eq(expectedStem));

        // 2. Since parentsRawFileProperty is null, renameUtil must NOT be used.
        Mockito.verifyNoInteractions(renameUtil);

        // 3. ArchiveRemover must have been asked to clean asynchronously with the
        //    correct Instant (derived from currentTime).
        ArgumentCaptor<Instant> instantCaptor = ArgumentCaptor.forClass(Instant.class);
        Mockito.verify(archiveRemover).cleanAsynchronously(instantCaptor.capture());
        assertThat(instantCaptor.getValue(), is(Instant.ofEpochMilli(currentTime)));

        // 4. The futures returned by asyncCompress and cleanAsynchronously are stored
        //    inside the policy (not directly observable, but we can at least assert
        //    that the fields are not null after the call).
        f = TimeBasedRollingPolicy.class.getDeclaredField("compressionFuture");
        f.setAccessible(true);
        Object compressionFuture = f.get(policy);
        assertNotNull("compressionFuture should have been set", compressionFuture);

        f = TimeBasedRollingPolicy.class.getDeclaredField("cleanUpFuture");
        f.setAccessible(true);
        Object cleanUpFuture = f.get(policy);
        assertNotNull("cleanUpFuture should have been set", cleanUpFuture);
    }

    // Helper to avoid static import clash with Mockito.eq
    private static <T> T eq(T value) {
        return Mockito.eq(value);
    }
}
