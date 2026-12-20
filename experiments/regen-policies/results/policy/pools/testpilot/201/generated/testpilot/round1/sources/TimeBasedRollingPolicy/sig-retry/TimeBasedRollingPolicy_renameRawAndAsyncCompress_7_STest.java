package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimeBasedRollingPolicy_renameRawAndAsyncCompress_7_STest {

    /**
     * A thin wrapper around {@link TimeBasedRollingPolicy} that makes the
     * {@code renameRawFile} and {@code asyncCompressFile} methods {@code public}
     * so that they can be stubbed / verified with Mockito.
     */
    public static class TestableTimeBasedRollingPolicy extends TimeBasedRollingPolicy {
        @Override
        public void renameRawFile(String fileName) {
            super.renameRawFile(fileName);
        }

        @Override
        public void asyncCompressFile(String src, String dest) {
            super.asyncCompressFile(src, dest);
        }
    }

    @Test
    public void testRenameRawAndAsyncCompress() throws Exception {
        // Create a spy of the testable policy so we can stub out the parts that touch the file‑system.
        TestableTimeBasedRollingPolicy policy = Mockito.spy(new TestableTimeBasedRollingPolicy());

        // The policy needs a minimal context; otherwise start() will fail.
        policy.setContext(new ContextBase());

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
