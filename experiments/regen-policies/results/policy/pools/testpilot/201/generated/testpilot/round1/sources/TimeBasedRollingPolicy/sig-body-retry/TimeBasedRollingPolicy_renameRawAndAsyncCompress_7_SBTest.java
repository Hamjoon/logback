package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class TimeBasedRollingPolicy_renameRawAndAsyncCompress_7_SBTest {

    @Test
    public void testRenameRawAndAsyncCompress() throws Exception {
        // Arrange
        final String nameOfCompressedFile = "log-2023-01-01.zip";
        final String innerEntryName = "log-2023-01-01.log";
        final String parentsRawFile = "/tmp/parent.raw";

        // Mocks for collaborators
        RenameUtil renameUtil = mock(RenameUtil.class);
        Compressor compressor = mock(Compressor.class);
        @SuppressWarnings("unchecked")
        Future<?> future = (Future<?>) mock(Future.class);

        // Stub compressor to return the mocked future
        when(compressor.asyncCompress(anyString(),
                                      eq(nameOfCompressedFile),
                                      eq(innerEntryName)))
                .thenReturn(future);

        // Spy the policy to stub getParentsRawFileProperty()
        TimeBasedRollingPolicy policy = spy(new TimeBasedRollingPolicy());

        // inject mocks (fields are package‑private in the real class)
        java.lang.reflect.Field renameUtilField = TimeBasedRollingPolicy.class.getDeclaredField("renameUtil");
        renameUtilField.setAccessible(true);
        renameUtilField.set(policy, renameUtil);

        java.lang.reflect.Field compressorField = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
        compressorField.setAccessible(true);
        compressorField.set(policy, compressor);

        // stub the method that provides the raw file name
        doReturn(parentsRawFile).when(policy).getParentsRawFileProperty();

        // Act
        Future<?> result = policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName);

        // Assert
        // capture arguments passed to renameUtil.rename
        ArgumentCaptor<String> srcCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> destCaptor = ArgumentCaptor.forClass(String.class);
        verify(renameUtil, times(1)).rename(srcCaptor.capture(), destCaptor.capture());

        assertEquals("Source file passed to renameUtil is incorrect", parentsRawFile, srcCaptor.getValue());

        String tmpTarget = destCaptor.getValue();
        assertThat("Temporary target file name should start with the compressed file name",
                tmpTarget, startsWith(nameOfCompressedFile));
        assertThat("Temporary target file name should end with .tmp",
                tmpTarget, endsWith(".tmp"));

        // ensure there is something (the nano time) between the base name and the suffix
        String middle = tmpTarget.substring(nameOfCompressedFile.length(),
                                            tmpTarget.length() - ".tmp".length());
        assertThat("Middle part of temporary name should be numeric (nano time)",
                middle, matchesPattern("\\d+"));

        // verify compressor.asyncCompress called with the same temporary name
        verify(compressor, times(1))
                .asyncCompress(eq(tmpTarget), eq(nameOfCompressedFile), eq(innerEntryName));

        // verify the returned future is the one from compressor
        assertSame("Returned Future should be the one supplied by Compressor", future, result);
    }
}
