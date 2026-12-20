package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimeBasedRollingPolicy_renameRawAndAsyncCompress_7_STest {

    @Test
    public void testRenameRawAndAsyncCompress() throws Exception {
        // Create a spy of the policy so we can stub out the parts that touch the file‑system.
        TimeBasedRollingPolicy policy = Mockito.spy(new TimeBasedRollingPolicy());

        // The policy needs a minimal context; otherwise start() will fail.
        policy.setContext(ContextUtil.getContextBase());

        // Stub the compression mode to NONE – the code path we want to test.
        Mockito.doReturn(CompressionMode.NONE).when(policy).getCompressionMode();

        // Stub out the rename operation – we only care that it is *invoked*,
        // not that it actually touches the file‑system.
        Mockito.doNothing().when(policy).renameRawFile(Mockito.anyString());

        // Stub out the async compression method – it must NOT be called when the
        // compression mode is NONE. If it is called the test will fail.
        Mockito.doAnswer(invocation -> {
            fail("asyncCompressFile should not be invoked when compression mode is NONE");
            return null; // unreachable
        }).when(policy).asyncCompressFile(Mockito.anyString(), Mockito.anyString());

        // The method under test returns a Future when compression is performed,
        // otherwise it returns null.
        String nameOfCompressedFile = "dummyCompressed.log";
        String innerEntryName = null; // not used for NONE mode

        // Invoke the method.
        Object result = policy.renameRawAndAsyncCompress(nameOfCompressedFile, innerEntryName);

        // Verify the contract for the NONE compression mode.
        assertThat("Result should be null when no compression is performed", result, nullValue());

        // Verify that renameRawFile was indeed called exactly once with the expected argument.
        Mockito.verify(policy, Mockito.times(1)).renameRawFile(nameOfCompressedFile);

        // Verify that asyncCompressFile was never called.
        Mockito.verify(policy, Mockito.never()).asyncCompressFile(Mockito.anyString(), Mockito.anyString());
    }
}
