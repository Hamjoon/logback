package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_renameRawAndAsyncCompress_7_SBTest {

    /**
     * A thin subclass that allows us to inject mocks and control the value returned by
     * {@code getParentsRawFileProperty()}.
     */
    private static class TestableTimeBasedRollingPolicy extends TimeBasedRollingPolicy<Object> {
        private final String parentsRawFile;

        TestableTimeBasedRollingPolicy(RenameUtil renameUtil,
                                      Compressor compressor,
                                      String parentsRawFile) {
            this.renameUtil = renameUtil;
            this.compressor = compressor;
            this.parentsRawFile = parentsRawFile;
        }

        @Override
        protected String getParentsRawFileProperty() {
            return parentsRawFile;
        }
    }

    @Test
    public void testRenameRawAndAsyncCompress() throws Exception {
        // Arrange
        String rawFile = "/tmp/raw.log";
        String compressedFile = "/tmp/compressed.log.gz";
        String innerEntry = "innerEntry";

        RenameUtil renameUtilMock = Mockito.mock(RenameUtil.class);
        Compressor compressorMock = Mockito.mock(Compressor.class);
        @SuppressWarnings("unchecked")
        Future<Object> dummyFuture = (Future<Object>) Mockito.mock(Future.class);

        // The compressor should return the dummy future for any tmp target we pass.
        Mockito.when(compressorMock.asyncCompress(Mockito.anyString(),
                                                  Mockito.eq(compressedFile),
                                                  Mockito.eq(innerEntry)))
               .thenReturn(dummyFuture);

        TestableTimeBasedRollingPolicy policy =
                new TestableTimeBasedRollingPolicy(renameUtilMock, compressorMock, rawFile);

        // Act
        Future<?> result = policy.renameRawAndAsyncCompress(compressedFile, innerEntry);

        // Assert – verify renameUtil.rename was called with the raw file and a tmp target ending with ".tmp"
        ArgumentCaptor<String> targetCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(renameUtilMock).rename(Mockito.eq(rawFile), targetCaptor.capture());
        String tmpTarget = targetCaptor.getValue();

        assertNotNull("Temporary target file name must not be null", tmpTarget);
        assertTrue("Temporary target must start with the compressed file name",
                tmpTarget.startsWith(compressedFile));
        assertTrue("Temporary target must end with .tmp", tmpTarget.endsWith(".tmp"));

        // Verify that compressor.asyncCompress was invoked with the same temporary file name
        Mockito.verify(compressorMock).asyncCompress(tmpTarget, compressedFile, innerEntry);

        // The method should return the Future supplied by the compressor
        assertSame("Returned Future should be the one from compressor.asyncCompress", dummyFuture, result);
    }
}
