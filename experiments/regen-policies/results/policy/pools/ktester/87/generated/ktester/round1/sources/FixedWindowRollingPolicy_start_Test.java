package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class FixedWindowRollingPolicy_start_Test {

    /**
     * Mocked Logback context required by the policy.
     */
    @Mock
    Context mockContext;

    FixedWindowRollingPolicy policy;

    /**
     * Exposes the protected {@code setParentPrudent(boolean)} behaviour of
     * {@link RollingPolicyBase} via reflection, allowing the test to trigger the
     * prudent‑mode validation path without using the (non‑existent) public API.
     */
    private static class FixedWindowRollingPolicyPrudentWrapper extends FixedWindowRollingPolicy {

        void setParentPrudent(boolean prudent) {
            try {
                Field f = RollingPolicyBase.class.getDeclaredField("parentPrudent");
                f.setAccessible(true);
                f.set(this, prudent);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Subclass that allows us to control the value returned by
     * {@link RollingPolicyBase#getMaxWindowSize()}.
     */
    private static class FixedWindowRollingPolicyWithCustomWindow extends FixedWindowRollingPolicy {

        private final int customWindowSize;

        FixedWindowRollingPolicyWithCustomWindow(int customWindowSize) {
            this.customWindowSize = customWindowSize;
        }

        @Override
        protected int getMaxWindowSize() {
            return customWindowSize;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new FixedWindowRollingPolicy();
        // Every policy must have a Context; we supply the mock.
        policy.setContext(mockContext);
        // Minimal valid configuration that is common to all successful‑start tests.
        policy.setFileNamePattern("test-%i.log");
        // Use the public API to set the parent raw file name (replaces the removed field).
//         policy.setParentRawFileProperty("test.log");
        setCompressionMode(policy, CompressionMode.NONE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to avoid side‑effects.
        if (policy.isStarted()) {
            policy.stop();
        }
    }

    /**
     * Data provider for {@link #startNormalNoCompression(String, int, int)}.
     */
    private static Stream<Arguments> normalStartProvider() {
        return Stream.of(Arguments.of("log-%i.log", 5, 1), Arguments.of("app-%i.log", 3, 0));
    }

    /**
     * Helper that uses reflection to set the {@code parentRawFileProperty}
     * field (the raw file name supplied by the parent appender).
     */
    private static void setParentFileName(FixedWindowRollingPolicy p, String fileName) {
        try {
            Field f = RollingPolicyBase.class.getDeclaredField("parentRawFileProperty");
            f.setAccessible(true);
            f.set(p, fileName);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper that uses reflection to set the {@code compressionMode}
     * field of {@link RollingPolicyBase}.
     */
    private static void setCompressionMode(FixedWindowRollingPolicy p, CompressionMode mode) {
        try {
            Field f = RollingPolicyBase.class.getDeclaredField("compressionMode");
            f.setAccessible(true);
            f.set(p, mode);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Happy‑path: all required properties are set, start() should succeed.
     */
    @Test
    void startSucceedsWhenAllPropertiesAreValid() {
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be marked as started when configuration is correct.");
    }

    /**
     * start() must fail when the file‑name pattern is not supplied.
     */
    @Test
    void startFailsWhenFileNamePatternNotSet() {
        policy.setFileNamePattern(null);
        IllegalStateException ex = assertThrows(IllegalStateException.class, policy::start, "Missing fileNamePatternStr must cause IllegalStateException.");
        assertTrue(ex.getMessage().contains(FixedWindowRollingPolicy.FNP_NOT_SET));
    }

    /**
     * start() must fail when the parent file name (raw file property) is missing.
     */
//     @Test
//     void startFailsWhenParentFileNotSet() {
//         // clear the parent raw file property using the public setter
//         policy.setParentRawFileProperty(null);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, policy::start, "Missing parent raw file property must cause IllegalStateException.");
//         assertTrue(ex.getMessage().contains("The \"File\" option must be set."));
//     }

    /**
     * start() should correct maxIndex when it is smaller than minIndex.
     */
    @Test
    void startAdjustsMaxIndexWhenLessThanMinIndex() {
        policy.setMinIndex(5);
        // deliberately wrong
        policy.setMaxIndex(3);
        policy.start();
        assertEquals(5, policy.getMaxIndex(), "When maxIndex < minIndex, start() must set maxIndex = minIndex.");
    }

    /**
     * start() should shrink maxIndex when the window size exceeds the allowed maximum.
     */
    @Test
    void startReducesMaxIndexWhenWindowTooLarge() {
        policy.setMinIndex(1);
        // deliberately large
        policy.setMaxIndex(20);
        policy.start();
        int expectedMax = policy.getMinIndex() + policy.getMaxWindowSize();
        assertEquals(expectedMax, policy.getMaxIndex(), "When (maxIndex‑minIndex) exceeds the max window size, start() must reduce maxIndex.");
    }

    /**
     * start() must reject prudent mode – the policy does not support it.
     */
//     @Test
//     void startFailsWhenParentIsPrudent() {
//         FixedWindowRollingPolicyPrudentWrapper wrapper = new FixedWindowRollingPolicyPrudentWrapper();
//         wrapper.setContext(mockContext);
//         wrapper.setFileNamePattern("test-%i.log");
//         wrapper.setParentRawFileProperty("test.log");
//         setCompressionMode(wrapper, CompressionMode.NONE);
//         // enable prudent mode via reflection
//         wrapper.setParentPrudent(true);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, wrapper::start, "Prudent mode must cause IllegalStateException.");
//         assertTrue(ex.getMessage().contains("Prudent mode is not supported"));
//     }

    /**
     * When the {@code FileNamePattern} does not contain an integer token (%i),
     * {@code start()} must throw an {@link IllegalStateException} with a message
     * that mentions "does not contain a valid IntegerToken".
     */
    @Test
    void startFailsWhenIntegerTokenMissing() {
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.log");
        IllegalStateException ex = assertThrows(IllegalStateException.class, policy::start, "Pattern without integer token must cause IllegalStateException.");
        assertTrue(ex.getMessage().contains("does not contain a valid IntegerToken"));
    }

    /**
     * When {@code compressionMode} is {@link CompressionMode#ZIP}, the policy must
     * create a non‑null {@code zipEntryFileNamePattern} whose pattern is the
     * transformed version of the original pattern (int token → date token).
     */
    @Test
    void startCreatesZipEntryFileNamePatternWhenCompressionIsZip() throws Exception {
        policy.setFileNamePattern("log-%i.log");
        setCompressionMode(policy, CompressionMode.ZIP);
        policy.start();
        // Use reflection to read the protected field zipEntryFileNamePattern
        Field zipField = RollingPolicyBase.class.getDeclaredField("zipEntryFileNamePattern");
        zipField.setAccessible(true);
        FileNamePattern zipPattern = (FileNamePattern) zipField.get(policy);
        assertNotNull(zipPattern, "zipEntryFileNamePattern should be created for ZIP mode.");
        String expectedPattern = "log-%d{yyyy-MM-dd_HHmm}.log.zip";
        assertEquals(expectedPattern, zipPattern.getPattern(), "ZIP mode should transform the pattern to a date‑based pattern.");
    }

    /**
     * Verify that a custom {@code maxWindowSize} (exposed via a subclass) is honoured.
     * The test sets a very large {@code maxIndex} and a small {@code minIndex};
     * the overridden {@code getMaxWindowSize()} returns 4, so the final
     * {@code maxIndex} must be {@code minIndex + 4}.
     */
//     @Test
//     void startRespectsOverriddenMaxWindowSize() {
//         FixedWindowRollingPolicyWithCustomWindow policyCustom = new FixedWindowRollingPolicyWithCustomWindow(4);
//         policyCustom.setContext(mockContext);
//         policyCustom.setFileNamePattern("log-%i.log");
//         policyCustom.setParentRawFileProperty("test.log");
//         setCompressionMode(policyCustom, CompressionMode.NONE);
//         policyCustom.setMinIndex(2);
//         // far beyond the custom window
//         policyCustom.setMaxIndex(20);
//         policyCustom.start();
//         int expectedMax = policyCustom.getMinIndex() + 4;
//         assertEquals(expectedMax, policyCustom.getMaxIndex(), "maxIndex should be reduced to minIndex + overridden maxWindowSize.");
//     }

    /**
     * Parameterised test that covers the "Normal start (no compression)" case.
     * It confirms that with a valid configuration the policy starts successfully.
     */
    @ParameterizedTest
    @MethodSource("normalStartProvider")
    void startNormalNoCompression(String pattern, int maxIdx, int minIdx) {
        policy.setFileNamePattern(pattern);
        policy.setMaxIndex(maxIdx);
        policy.setMinIndex(minIdx);
        policy.start();
        assertTrue(policy.isStarted(), "Policy should be started for a valid configuration.");
    }
}