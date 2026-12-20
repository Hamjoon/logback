package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.CompletableFuture;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // ----- arrange -------------------------------------------------------
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // mock the Logback context (not used directly in this test)
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // a pattern that triggers GZIP compression
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log.gz");

        // configure history handling
        int maxHistory = 7;
        policy.setMaxHistory(maxHistory);
        FileSize totalSizeCap = new FileSize(10_000L);
        policy.setTotalSizeCap(totalSizeCap);
        policy.setCleanHistoryOnStart(true);

        // mock the sub‑policy that TimeBasedRollingPolicy delegates to
        @SuppressWarnings("unchecked")
        TimeBasedFileNamingAndTriggeringPolicy<Object> mockSubPolicy =
                (TimeBasedFileNamingAndTriggeringPolicy<Object>) Mockito.mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        ArchiveRemover mockArchiveRemover = Mockito.mock(ArchiveRemover.class);

        // sub‑policy must report that it started successfully
        Mockito.when(mockSubPolicy.isStarted()).thenReturn(true);
        // it must return the mocked ArchiveRemover
        Mockito.when(mockSubPolicy.getArchiveRemover()).thenReturn(mockArchiveRemover);
        // current time used for the clean‑up task
        long now = System.currentTimeMillis();
        Mockito.when(mockSubPolicy.getCurrentTime()).thenReturn(now);
        // cleanAsynchronously should return a completed future
        Mockito.when(mockArchiveRemover.cleanAsynchronously(Mockito.any()))
                .thenReturn(CompletableFuture.completedFuture(null));

        // inject the mocked sub‑policy
        policy.setTimeBasedFileNamingAndTriggeringPolicy(mockSubPolicy);

        // ----- act -----------------------------------------------------------
        policy.start();

        // ----- assert --------------------------------------------------------
        // the policy itself must be started
        assertTrue("Policy should be started", policy.isStarted());

        // compressor must have been created with the correct compression mode
        Field compressorField = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
        compressorField.setAccessible(true);
        Compressor compressor = (Compressor) compressorField.get(policy);
        assertNotNull("Compressor should not be null", compressor);
        Field modeField = Compressor.class.getDeclaredField("compressionMode");
        modeField.setAccessible(true);
        CompressionMode mode = (CompressionMode) modeField.get(compressor);
        assertEquals("Compression mode should be GZ", CompressionMode.GZ, mode);

        // archive remover must have received the configured limits
        Mockito.verify(mockArchiveRemover, Mockito.times(1)).setMaxHistory(maxHistory);
        Mockito.verify(mockArchiveRemover, Mockito.times(1)).setTotalSizeCap(totalSizeCap.getSize());

        // clean‑up must have been scheduled because cleanHistoryOnStart = true
        Mockito.verify(mockArchiveRemover, Mockito.times(1)).cleanAsynchronously(Mockito.any());

        // ensure no warning about missing file name pattern was logged
        // (the policy would have thrown IllegalStateException otherwise)
    }
}
