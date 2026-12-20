package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimeBasedRollingPolicy_renameRawAndAsyncCompress_7_SBTest {

    @Test
    public void testRenameRawAndAsyncCompress() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mocks for collaborators
        RenameUtil mockRenameUtil = Mockito.mock(RenameUtil.class);
        Compressor mockCompressor = Mockito.mock(Compressor.class);
        @SuppressWarnings("unchecked")
        Future<Object> mockFuture = (Future<Object>) Mockito.mock(Future.class);

        // stub compressor to return the mock future
        Mockito.when(mockCompressor.asyncCompress(Mockito.anyString(),
                                                  Mockito.anyString(),
                                                  Mockito.anyString()))
               .thenReturn(mockFuture);

        // create a real policy instance and spy it so we can stub getParentsRawFileProperty()
        TimeBasedRollingPolicy policy = new TimeBasedRollingPolicy();
        TimeBasedRollingPolicy spyPolicy = Mockito.spy(policy);
        Mockito.doReturn("raw.log").when(spyPolicy).getParentsRawFileProperty();

        // inject the mocked RenameUtil and Compressor via reflection
        Field renameUtilField = TimeBasedRollingPolicy.class.getDeclaredField("renameUtil");
        renameUtilField.setAccessible(true);
        renameUtilField.set(spyPolicy, mockRenameUtil);

        Field compressorField = TimeBasedRollingPolicy.class.getDeclaredField("compressor");
        compressorField.setAccessible(true);
        compressorField.set(spyPolicy, mockCompressor);

        // ----- act -----------------------------------------------------------
        String nameOfCompressedFile = "compressed.log";
        String innerEntryName = "innerEntry";
        Future<?> result = spyPolicy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName);

        // ----- assert ---------------------------------------------------------
        // verify rename was called with the expected source and a correctly built temp target
        ArgumentCaptor<String> srcCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> targetCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(mockRenameUtil).rename(srcCaptor.capture(), targetCaptor.capture());

        assertEquals("raw.log", srcCaptor.getValue());

        String tmpTarget = targetCaptor.getValue();
        // the temp file must start with the compressed file name, contain a numeric nanoTime and end with ".tmp"
        assertThat(tmpTarget, startsWith(nameOfCompressedFile));
        assertThat(tmpTarget, endsWith(".tmp"));
        // ensure there is at least one digit between the name and the ".tmp"
        String middle = tmpTarget.substring(nameOfCompressedFile.length(),
                                            tmpTarget.length() - ".tmp".length());
        assertThat(middle, matchesPattern("\\d+"));

        // verify compressor.asyncCompress was called with the temp target and the original arguments
        Mockito.verify(mockCompressor).asyncCompress(eq(tmpTarget),
                                                     eq(nameOfCompressedFile),
                                                     eq(innerEntryName));

        // the method should return the future supplied by the compressor
        assertSame(mockFuture, result);
    }
}
