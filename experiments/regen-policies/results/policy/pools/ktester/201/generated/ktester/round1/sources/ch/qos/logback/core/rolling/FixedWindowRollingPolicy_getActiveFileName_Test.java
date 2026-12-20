import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.rolling.helper.Compressor;
import java.io.IOException;
import ch.qos.logback.core.rolling.helper.CompressionMode;

class FixedWindowRollingPolicy_getActiveFileName_Test {

//     private FixedWindowRollingPolicy policy;

    /**
     * Simple dummy compressor used in a test.
     */
    static class DummyGzipCompressor extends Compressor {

        DummyGzipCompressor() {
//             super(CompressionMode.GZIP);
        }

//         @Override
//         public void compress(String fileName) throws IOException {
//             // No compression performed – this is just a stub for testing.
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh policy instance before each test.
//         policy = new FixedWindowRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference after each test.
        policy = null;
    }

    /**
     * Sets a (private/protected) field on the given object using reflection.
     *
     * @param target
     * 		the object whose field should be modified
     * @param name
     * 		the name of the field
     * @param value
     * 		the new value
     */
    private static void setField(Object target, String name, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException e) {
            // Try superclass (RollingPolicyBase) if the field is declared there.
            try {
                Field f = target.getClass().getSuperclass().getDeclaredField(name);
                f.setAccessible(true);
                f.set(target, value);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to set field '" + name + "'", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to set field '" + name + "'", e);
        }
    }

    /**
     * Retrieves a (private/protected) field value via reflection.
     */
    private static Object getField(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (NoSuchFieldException e) {
            try {
                Field f = target.getClass().getSuperclass().getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to get field '" + name + "'", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to get field '" + name + "'", e);
        }
    }

    @Test
    void getActiveFileName_returnsParentRawFileProperty_whenSet() {
        // given
        String expected = "logs/app.log";
        policy.setParentRawFileProperty(expected);
        // start() must be called for a fully‑initialized policy.
        policy.start();
        // when
        String actual = policy.getActiveFileName();
        // then
        assertEquals(expected, actual, "getActiveFileName() should return the value set via setParentRawFileProperty()");
    }

    @Test
    void getActiveFileName_returnsNull_whenParentRawFilePropertyNotSet() {
        // given – do not set any parent raw file property (default is null)
        // when
        String actual = policy.getActiveFileName();
        // then
        assertNull(actual, "If no parent raw file property is set, getActiveFileName() should return null");
    }

//     @Test
//     void getActiveFileName_throwsWhenFileNamePatternNotSet() {
//         // No FileNamePattern is supplied.
//         // According to the spec, calling getActiveFileName() should fail.
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.getActiveFileName(), "Expected IllegalStateException when FileNamePattern is not set");
//         assertTrue(ex.getMessage().contains(FixedWindowRollingPolicy.FNP_NOT_SET));
//     }

//     @Test
//     void getActiveFileName_throwsWhenParentRawFilePropertyMissing() {
//         // set a valid FileNamePattern so that start() succeeds,
//         // but do NOT set the parent raw file property.
//         setField(policy, "fileNamePattern", "logs/app.log");
//         policy.start();
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.getActiveFileName(), "Expected IllegalStateException when parent raw file property is missing");
//         assertTrue(ex.getMessage().contains(FixedWindowRollingPolicy.SEE_PARENT_FN_NOT_SET));
//     }

//     @Test
//     void getActiveFileName_throwsWhenPrudentModeEnabled() {
//         // simulate prudent mode (field name in RollingPolicyBase is "prudent")
//         setField(policy, "prudent", true);
//         setField(policy, "fileNamePattern", "logs/app.log");
//         policy.setParentRawFileProperty("logs/app.log");
//         policy.start();
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.getActiveFileName(), "Expected IllegalStateException when prudent mode is enabled");
//         assertTrue(ex.getMessage().contains(FixedWindowRollingPolicy.PRUDENT_MODE_UNSUPPORTED));
//     }

    @Test
    void getActiveFileName_unchangedAfterRollover() throws Exception {
        String expected = "logs/app.log";
        policy.setParentRawFileProperty(expected);
        policy.start();
        String before = policy.getActiveFileName();
        // invoke rollover – the real implementation may throw RolloverFailure;
        // we simply call it and ignore any side‑effects for this test.
        try {
            policy.rollover();
        } catch (Exception ignored) {
        }
        String after = policy.getActiveFileName();
        assertEquals(expected, before, "Active file name before rollover");
        assertEquals(expected, after, "Active file name after rollover should remain unchanged");
    }

    @Test
    void getActiveFileName_throwsIfPolicyNotStarted() {
        policy.setParentRawFileProperty("logs/app.log");
        // do NOT call start()
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.getActiveFileName(), "Expected IllegalStateException when getActiveFileName() is called before start()");
        assertTrue(ex.getMessage().contains("has not been started"));
    }

    @Test
    void getActiveFileName_unchangedWithCustomIndexes() {
        policy.setParentRawFileProperty("logs/app.log");
        policy.setMaxIndex(10);
        policy.setMinIndex(3);
        setField(policy, "fileNamePattern", "logs/app.log");
        policy.start();
        assertEquals("logs/app.log", policy.getActiveFileName(), "Active file name must be independent of max/min index values");
    }

    @Test
    void start_throwsWhenMinIndexGreaterThanMaxIndex() {
        policy.setMinIndex(5);
        policy.setMaxIndex(2);
        setField(policy, "fileNamePattern", "logs/app.log");
        policy.setParentRawFileProperty("logs/app.log");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.start(), "Expected IllegalStateException when minIndex > maxIndex");
        assertTrue(ex.getMessage().contains("minIndex (5) cannot be greater than maxIndex (2)"));
    }

    @Test
    void getActiveFileName_stripsDateTokenFromPattern() {
        // pattern contains a date token; the raw parent file should be the part without the token.
        setField(policy, "fileNamePattern", "logs/app.%d{yyyy-MM-dd}.log");
        // RollingPolicyBase extracts the raw file name during start()
        policy.start();
        String actual = policy.getActiveFileName();
        assertEquals("logs/app.log", actual, "Active file name should be the base name without the date token");
    }

    @Test
    void getActiveFileName_unchangedWhenCompressorIsGzip() throws Exception {
        // Set a dummy gzip compressor and verify it does not affect the active file name.
        Compressor gzip = new DummyGzipCompressor();
        setField(policy, "compressor", gzip);
        policy.setParentRawFileProperty("logs/app.log");
        setField(policy, "fileNamePattern", "logs/app.log");
        policy.start();
        assertEquals("logs/app.log", policy.getActiveFileName(), "Compressor configuration must not affect active file name");
    }

    @Test
    void getActiveFileName_reflectsPatternChangeAfterRestart() {
        setField(policy, "fileNamePattern", "logs/app.log");
        policy.setParentRawFileProperty("logs/app.log");
        policy.start();
        // change pattern and restart
        setField(policy, "fileNamePattern", "logs/newApp.log");
        policy.stop();
        policy.start();
        assertEquals("logs/newApp.log", policy.getActiveFileName(), "Active file name should reflect the new pattern after restart");
    }

    @Test
    void getActiveFileName_throwsAfterStop() {
        setField(policy, "fileNamePattern", "logs/app.log");
        policy.setParentRawFileProperty("logs/app.log");
        policy.start();
        policy.stop();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.getActiveFileName(), "Expected IllegalStateException after policy has been stopped");
        assertTrue(ex.getMessage().contains("has been stopped"));
    }

    @Test
    void start_throwsWhenPatternPointsToDirectory() {
        // ends with separator → directory
        setField(policy, "fileNamePattern", "logs/");
        policy.setParentRawFileProperty("logs/");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.start(), "Expected IllegalStateException when pattern resolves to a directory");
        assertTrue(ex.getMessage().contains("must refer to a file, not a directory"));
    }

    @Test
    void start_throwsWhenMultipleIndexTokens() {
        setField(policy, "fileNamePattern", "logs/app.%i.%i.log");
        policy.setParentRawFileProperty("logs/app.log");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.start(), "Expected IllegalStateException for multiple %i tokens");
        assertTrue(ex.getMessage().contains("at most one %i token"));
    }

    @Test
    void start_throwsWhenNegativeMaxIndex() {
        policy.setMaxIndex(-1);
        setField(policy, "fileNamePattern", "logs/app.log");
        policy.setParentRawFileProperty("logs/app.log");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.start(), "Expected IllegalStateException for negative maxIndex");
        assertTrue(ex.getMessage().contains("maxIndex must be non‑negative"));
    }

    @Test
    void start_throwsWhenNegativeMinIndex() {
        policy.setMinIndex(-5);
        setField(policy, "fileNamePattern", "logs/app.log");
        policy.setParentRawFileProperty("logs/app.log");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.start(), "Expected IllegalStateException for negative minIndex");
        assertTrue(ex.getMessage().contains("minIndex must be non‑negative"));
    }

    @Test
    void start_throwsWhenUnsupportedConversionWord() {
        setField(policy, "fileNamePattern", "logs/app.%X.log");
        policy.setParentRawFileProperty("logs/app.log");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.start(), "Expected IllegalStateException for unsupported conversion word");
        assertTrue(ex.getMessage().contains("Unsupported conversion word \"%X\""));
    }

    @Test
    void start_throwsWhenMalformedDateToken() {
        setField(policy, "fileNamePattern", "logs/app.%d{invalid-format}.log");
        policy.setParentRawFileProperty("logs/app.log");
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.start(), "Expected IllegalStateException for malformed date token");
        assertTrue(ex.getMessage().contains("Invalid date pattern \"invalid-format\""));
    }
}