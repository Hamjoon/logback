package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class TimeBasedRollingPolicy_renameRawAndAsyncCompress_7_SBTest {

    @Test
    public void testRenameRawAndAsyncCompress() throws Exception {
        // Arrange
        String rawFile = "raw.log";
        String nameOfCompressedFile = "compressed.log.gz";
        String innerEntryName = "innerEntry";

        // Mock collaborators
        RenameUtil mockRenameUtil = mock(RenameUtil.class);
        Compressor mockCompressor = mock(Compressor.class);
        @SuppressWarnings("unchecked")
        Future<?> mockFuture = mock(Future.class);

        // Stub compressor to return the mock future
        when(mockCompressor.asyncCompress(anyString(),
                                          eq(nameOfCompressedFile),
                                          eq(innerEntryName)))
                .thenReturn((Future) mockFuture);

        // Create a spy of TimeBasedRollingPolicy so we can stub getParentsRawFileProperty()
        TimeBasedRollingPolicy<Object> policy = spy(new TimeBasedRollingPolicy<>());
        // Stub the protected method that provides the raw file name
        doReturn(rawFile).when(policy).getParentsRawFileProperty();

        // Inject the mocks into the policy instance via reflection
        java.lang.reflect.Field renameUtilField = TimeBasedRollingPolicy.class.getDeclaredField("renameUtil");
        renameUtilField.setAccessible(true);
        renameUtilField.set(policy, mockRenameUtil);

        java.lang.reflect.Field compressorField = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
        compressorField.setAccessible(true);
        compressorField.set(policy, mockCompressor);

        // Act
        Future<?> result = policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName);

        // Assert that the returned Future is the one from the compressor
        assertSame("The returned Future should be the one supplied by Compressor", mockFuture, result);

        // Capture the arguments passed to renameUtil.rename
        ArgumentCaptor<String> srcCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> dstCaptor = ArgumentCaptor.forClass(String.class);
        verify(mockRenameUtil, times(1)).rename(srcCaptor.capture(), dstCaptor.capture());

        // Verify source file is the raw file
        assertEquals("Source file for rename should be the raw file", rawFile, srcCaptor.getValue());

        // Verify destination file follows the expected pattern: <compressedFile><nanoTime>.tmp
        String dst = dstCaptor.getValue();
        assertThat(dst, Matchers.startsWith(nameOfCompressedFile));
        assertThat(dst, Matchers.endsWith(".tmp"));
        // The part between the name and ".tmp" should be a numeric nanoTime
        String middle = dst.substring(nameOfCompressedFile.length(),
                                      dst.length() - ".tmp".length());
        assertThat("Middle part should be a numeric nanoTime", middle, matchesPattern("\\d+"));

        // Verify compressor.asyncCompress was called with the same temporary target
        verify(mockCompressor, times(1)).asyncCompress(eq(dst),
                                                      eq(nameOfCompressedFile),
                                                      eq(innerEntryName));
    }
}
