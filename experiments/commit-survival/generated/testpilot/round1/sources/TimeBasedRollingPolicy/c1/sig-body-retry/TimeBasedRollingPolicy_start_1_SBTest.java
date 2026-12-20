package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_start_1_SBTest {

    /**
     * A thin wrapper around {@link TimeBasedRollingPolicy} that exposes the
     * protected members required by the test.
     */
    private static class TestableTimeBasedRollingPolicy<E> extends TimeBasedRollingPolicy<E> {
        public FileNamePattern getFileNamePatternWithoutCompSuffixPublic() {
            return super.getFileNamePatternWithoutCompSuffix();
        }

        public ArchiveRemover getArchiveRemoverPublic() {
            return super.getArchiveRemover();
        }
    }

    @Test
    public void testStart() {
        // Create a policy instance – the generic type is irrelevant for the test
        TestableTimeBasedRollingPolicy<Object> policy = new TestableTimeBasedRollingPolicy<>();

        // Minimal required configuration
        policy.setContext(new ContextBase());
        // a simple pattern that does not contain a compression suffix
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");
        // set a bounded maxHistory so that an ArchiveRemover will be created
        policy.setMaxHistory(2);
        // also set a total size cap to verify that it is propagated to the ArchiveRemover
        policy.setTotalSizeCap(FileSize.valueOf("10MB"));
        // we do not request cleaning on start – the default (false) is fine

        // Invoke the method under test
        policy.start();

        // ---- Assertions -----------------------------------------------------

        // The policy should be marked as started
        assertTrue("Policy should be started after start()", policy.isStarted());

        // The file name pattern should have been parsed and stored
        assertNotNull("FileNamePattern should be initialized", policy.getFileNamePattern());

        // The pattern without compression suffix should be the same as the original
        // because we did not request compression
        assertEquals(
                "Pattern without compression suffix must match original when no compression",
                policy.getFileNamePattern().toString(),
                policy.getFileNamePatternWithoutCompSuffixPublic().toString()
        );

        // Compression mode should be NONE (the default)
        assertEquals(
                "Default compression mode must be NONE",
                CompressionMode.NONE,
                policy.getCompressionMode()
        );

        // An ArchiveRemover must have been created because maxHistory is bounded
        ArchiveRemover remover = policy.getArchiveRemoverPublic();
        assertNotNull("ArchiveRemover should be created when maxHistory is set", remover);

        // The ArchiveRemover must have received the maxHistory value
        assertEquals(
                "ArchiveRemover must have the same maxHistory as the policy",
                2,
                remover.getMaxHistory()
        );

        // The ArchiveRemover must have received the totalSizeCap value
        assertEquals(
                "ArchiveRemover must have the same totalSizeCap as the policy",
                FileSize.valueOf("10MB").getSize(),
                remover.getTotalSizeCap()
        );

        // No warning about missing file name pattern should have been logged
        // (the policy would have thrown IllegalStateException otherwise)
        // So reaching this point is itself a verification.
    }
}
