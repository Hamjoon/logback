package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.Compressor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code renameRawAndAsyncCompress} method of {@link TimeBasedRollingPolicy}.
 * The test replaces the internal {@link Compressor} with a mock and verifies that
 * the method delegates to the compressor correctly and returns the expected {@link Future}.
 */
public class TimeBasedRollingPolicy_renameRawAndAsyncCompress_7_STest {

    @Test
    public void testRenameRawAndAsyncCompress() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a real TimeBasedRollingPolicy instance (no need for a full
        //    rolling configuration – we only exercise the rename/compress path).
        // --------------------------------------------------------------------
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // The policy expects a context; a simple ContextBase works fine.
        policy.setContext(new ch.qos.logback.core.ContextBase());

        // --------------------------------------------------------------------
        // 2. Prepare a mock Compressor that will return a pre‑completed Future.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Compressor<Object> mockCompressor = (Compressor<Object>) Mockito.mock(Compressor.class);
        CompletableFuture<Void> completedFuture = CompletableFuture.completedFuture(null);
        when(mockCompressor.compress(eq("targetCompressedFile.gz"), eq("innerEntryName")))
                .thenReturn(completedFuture);

        // --------------------------------------------------------------------
        // 3. Inject the mock Compressor into the policy via reflection.
        //    The field name in Logback 1.4.x is "compressor".
        // --------------------------------------------------------------------
        Field compressorField = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
        compressorField.setAccessible(true);
        compressorField.set(policy, mockCompressor);

        // --------------------------------------------------------------------
        // 4. Invoke the method under test.
        // --------------------------------------------------------------------
        Future<?> resultFuture = policy.renameRawAndAsyncCompress("targetCompressedFile.gz", "innerEntryName");

        // --------------------------------------------------------------------
        // 5. Verify interaction with the mock and the returned Future.
        // --------------------------------------------------------------------
        verify(mockCompressor, times(1))
                .compress(eq("targetCompressedFile.gz"), eq("innerEntryName"));

        assertNotNull("The method should return a non‑null Future", resultFuture);
        assertSame("The returned Future should be the one supplied by the mock compressor",
                completedFuture, resultFuture);
    }
}
