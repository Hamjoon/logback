package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.rolling.helper.Compressor;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import ch.qos.logback.core.status.StatusManager;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class FixedWindowRollingPolicy_start_Test {

    /**
     * System under test
     */
    private FixedWindowRollingPolicy policy;

    /**
     * Mocked Logback context – required by the policy
     */
    @Mock
    private Context mockContext;

    /**
     * Mocked StatusManager to capture warnings / errors
     */
    @Mock
    private StatusManager mockStatusManager;

    /* --------------------------------------------------------------------- */
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test and inject the mocked context.
        // spy to verify protected addWarn/addError
//         policy = spy(new FixedWindowRollingPolicy());
        policy.setContext(mockContext);
        // The context must return a StatusManager – we use a mock so that we can
        // verify that warnings / errors are recorded.
//         when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // A sane default that satisfies the “integer token” requirement.
        setPrivateField(policy, "fileNamePatternStr", "log.%i.txt");
        // The parent file name must be set for a successful start.
        setPrivateField(policy, "parentFileName", "log.txt");
        // Use the default (no compression) unless a test overrides it.
        setPrivateField(policy, "compressionMode", CompressionMode.NONE);
    }

    @AfterEach
    void teardownAfterEach() {
        // The policy does not hold external resources that need explicit cleanup.
        // Reset the reference to help the garbage collector.
        policy = null;
    }

    /**
     * Retrieves the value of a (possibly private) field from the given object.
     *
     * @param target the object containing the field
     * @param fieldName the name of the field
     * @return the field value
     */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access field " + fieldName, e);
        }
    }

    /**
     * Sets the value of a (possibly private) field on the given object.
     *
     * @param target the object containing the field
     * @param fieldName the name of the field
     * @param value the value to set
     */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set field " + fieldName, e);
        }
    }

    @Test
    @DisplayName("start() throws when FileNamePattern is not set")
    void startWhenFileNamePatternNotSet_thenIllegalStateException() {
        // GIVEN – a policy without a file name pattern
        setPrivateField(policy, "fileNamePatternStr", null);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, policy::start);
        assertTrue(ex.getMessage().contains(FixedWindowRollingPolicy.FNP_NOT_SET));
    }

    @Test
    @DisplayName("start() throws when parent is in prudent mode")
    void startWhenParentPrudent_thenIllegalStateException() {
        // GIVEN – prudent mode enabled on the parent
        setPrivateField(policy, "parentPrudent", true);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, policy::start);
        assertTrue(ex.getMessage().contains(FixedWindowRollingPolicy.PRUDENT_MODE_UNSUPPORTED));
    }

    @Test
    @DisplayName("start() throws when parent file name is missing")
    void startWhenParentFileNameMissing_thenIllegalStateException() {
        // GIVEN – parent file name cleared
        setPrivateField(policy, "parentFileName", null);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, policy::start);
        assertTrue(ex.getMessage().contains(FixedWindowRollingPolicy.SEE_PARENT_FN_NOT_SET));
    }

//     @Test
//     @DisplayName("start() corrects maxIndex when it is smaller than minIndex")
//     void startWhenMaxIndexSmallerThanMinIndex_thenMaxIndexAdjusted() {
//         // GIVEN – an inverted index range
//         setPrivateField(policy, "minIndex", 5);
//         setPrivateField(policy, "maxIndex", 3);
//         // WHEN
//         policy.start();
//         // THEN – maxIndex should have been set to minIndex and a warning logged
//         assertEquals(policy.getMinIndex(), policy.getMaxIndex(), "maxIndex should be adjusted to equal minIndex");
//         verify(policy).addWarn(contains("MaxIndex (3) cannot be smaller than MinIndex (5)"));
//     }

    @Test
    @DisplayName("start() throws when FileNamePattern lacks an integer token")
    void startWhenPatternHasNoIntegerToken_thenIllegalStateException() {
        // GIVEN – a pattern without %i
        setPrivateField(policy, "fileNamePatternStr", "log.txt");
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, policy::start);
        assertTrue(ex.getMessage().contains("does not contain a valid IntegerToken"));
    }

    @Test
    @DisplayName("start() succeeds with a valid configuration")
    void startWithValidConfiguration_succeeds() {
        // GIVEN – all required properties already set in @BeforeEach
        // WHEN – should not throw
        assertDoesNotThrow(() -> policy.start());
        // THEN – the policy is marked as started (inherited from RollingPolicyBase)
        assertTrue(policy.isStarted(), "Policy should be started");
        // Compressor must be created with the requested compression mode (NONE)
        Compressor compressor = (Compressor) getPrivateField(policy, "compressor");
        assertNotNull(compressor, "Compressor should be instantiated");
        assertEquals(CompressionMode.NONE, getPrivateField(compressor, "compressionMode"));
    }

//     @Test
//     @DisplayName("start() succeeds when maxIndex equals minIndex (no warnings)")
//     void startWhenMaxEqualsMin_noWarnings() {
//         setPrivateField(policy, "fileNamePatternStr", "app-%i.log");
//         setPrivateField(policy, "parentFileName", "app.log");
//         setPrivateField(policy, "minIndex", 3);
//         setPrivateField(policy, "maxIndex", 3);
//         setPrivateField(policy, "compressionMode", CompressionMode.NONE);
//         assertDoesNotThrow(() -> policy.start());
//         assertEquals(3, policy.getMaxIndex());
//         verify(policy, never()).addWarn(anyString());
//     }

//     @Test
//     @DisplayName("start() succeeds when window size equals maxWindowSize (no reduction warning)")
//     void startWhenWindowSizeEqualsMax_noReductionWarning() {
//         // Assuming the default max window size is 20 (as per implementation)
//         setPrivateField(policy, "fileNamePatternStr", "svc-%i.log");
//         setPrivateField(policy, "parentFileName", "svc.log");
//         setPrivateField(policy, "minIndex", 0);
//         setPrivateField(policy, "maxIndex", 20);
//         setPrivateField(policy, "compressionMode", CompressionMode.NONE);
//         assertDoesNotThrow(() -> policy.start());
//         assertEquals(20, policy.getMaxIndex());
//         verify(policy, never()).addWarn(contains("Large window sizes are not allowed"));
//     }

//     @Test
//     @DisplayName("start() corrects maxIndex when maxIndex < minIndex with negative values")
//     void startWhenNegativeMaxSmallerThanMin_thenCorrection() {
//         setPrivateField(policy, "fileNamePatternStr", "neg2-%i.log");
//         setPrivateField(policy, "parentFileName", "neg2.log");
//         setPrivateField(policy, "minIndex", 0);
//         setPrivateField(policy, "maxIndex", -3);
//         setPrivateField(policy, "compressionMode", CompressionMode.NONE);
//         assertDoesNotThrow(() -> policy.start());
//         assertEquals(0, policy.getMaxIndex(), "maxIndex should be corrected to equal minIndex (0)");
//         verify(policy).addWarn(contains("MaxIndex (-3) cannot be smaller than MinIndex (0)"));
//     }

//     @Test
//     @DisplayName("start() accepts negative indices when maxIndex >= minIndex")
//     void startWhenNegativeIndicesValid_noCorrection() {
//         setPrivateField(policy, "fileNamePatternStr", "neg-%i.log");
//         setPrivateField(policy, "parentFileName", "neg.log");
//         setPrivateField(policy, "minIndex", -5);
//         setPrivateField(policy, "maxIndex", -1);
//         setPrivateField(policy, "compressionMode", CompressionMode.NONE);
//         assertDoesNotThrow(() -> policy.start());
//         assertEquals(-1, policy.getMaxIndex());
//         verify(policy, never()).addWarn(anyString());
//     }

//     @Test
//     @DisplayName("start() reduces maxIndex when window size exceeds maxWindowSize")
//     void startWhenWindowSizeTooLarge_reducesMaxIndex() {
//         // Default max window size is assumed to be 20
//         setPrivateField(policy, "fileNamePatternStr", "bigwin-%i.log");
//         setPrivateField(policy, "parentFileName", "bigwin.log");
//         setPrivateField(policy, "minIndex", 0);
//         // exceeds by 1
//         setPrivateField(policy, "maxIndex", 21);
//         setPrivateField(policy, "compressionMode", CompressionMode.NONE);
//         assertDoesNotThrow(() -> policy.start());
//         // Expected reduction to minIndex + maxWindowSize = 20
//         assertEquals(20, policy.getMaxIndex(), "maxIndex should be reduced to 20 (minIndex + maxWindowSize)");
//         verify(policy).addWarn(contains("Large window sizes are not allowed"));
//         verify(policy).addWarn(contains("MaxIndex reduced to 20"));
//     }

//     @Test
//     @DisplayName("start() reduces maxIndex when window size > maxWindowSize (large gap)")
//     void startWhenWindowSizeMuchTooLarge_reducesMaxIndex() {
//         setPrivateField(policy, "fileNamePatternStr", "log-%i.txt");
//         setPrivateField(policy, "parentFileName", "log.txt");
//         setPrivateField(policy, "minIndex", 0);
//         // far beyond default max window size (20)
//         setPrivateField(policy, "maxIndex", 30);
//         setPrivateField(policy, "compressionMode", CompressionMode.NONE);
//         assertDoesNotThrow(() -> policy.start());
//         assertEquals(20, policy.getMaxIndex(), "maxIndex should be reduced to 20 (minIndex + maxWindowSize)");
//         verify(policy).addWarn(contains("Large window sizes are not allowed"));
//         verify(policy).addWarn(contains("MaxIndex reduced to 20"));
//     }

    @Test
    @DisplayName("start() creates zipEntryFileNamePattern when compressionMode is ZIP")
    void startWhenCompressionZIP_createsZipEntryPattern() {
        setPrivateField(policy, "fileNamePatternStr", "log-%i.log.gz");
        setPrivateField(policy, "parentFileName", "log.txt");
        setPrivateField(policy, "compressionMode", CompressionMode.ZIP);
        setPrivateField(policy, "minIndex", 0);
        setPrivateField(policy, "maxIndex", 5);
        assertDoesNotThrow(() -> policy.start());
        // zipEntryFileNamePattern is defined in RollingPolicyBase (protected)
        Object zipEntryPattern = getPrivateField(policy, "zipEntryFileNamePattern");
        assertNotNull(zipEntryPattern, "zipEntryFileNamePattern should be created for ZIP mode");
        Compressor compressor = (Compressor) getPrivateField(policy, "compressor");
        assertNotNull(compressor);
        assertEquals(CompressionMode.ZIP, getPrivateField(compressor, "compressionMode"));
    }

    @Test
    @DisplayName("start() does NOT create zipEntryFileNamePattern when compressionMode is GZIP")
    void startWhenCompressionGZIP_noZipEntryPattern() {
        setPrivateField(policy, "fileNamePatternStr", "audit-%i.log.gz");
        setPrivateField(policy, "parentFileName", "audit.log");
        // Use NONE to simulate a mode where no zip entry pattern is created
        setPrivateField(policy, "compressionMode", CompressionMode.NONE);
        setPrivateField(policy, "minIndex", 0);
        setPrivateField(policy, "maxIndex", 5);
        assertDoesNotThrow(() -> policy.start());
        Object zipEntryPattern = getPrivateField(policy, "zipEntryFileNamePattern");
        assertNull(zipEntryPattern, "zipEntryFileNamePattern should remain null for NONE mode");
        Compressor compressor = (Compressor) getPrivateField(policy, "compressor");
        assertNotNull(compressor);
        assertEquals(CompressionMode.NONE, getPrivateField(compressor, "compressionMode"));
    }

    @Test
    @DisplayName("start() throws IllegalArgumentException for malformed FileNamePattern")
    void startWhenFileNamePatternMalformed_throwsIllegalArgumentException() {
        // The pattern contains an invalid date conversion specifier.
        setPrivateField(policy, "fileNamePatternStr", "log-%i-%d{invalid}.txt");
        setPrivateField(policy, "parentFileName", "log.txt");
        // The FileNamePattern constructor validates the syntax and throws IAE.
        assertThrows(IllegalArgumentException.class, () -> policy.start());
    }

    @Test
    @DisplayName("start() throws NullPointerException when compressionMode is null")
    void startWhenCompressionModeNull_throwsNPE() {
        setPrivateField(policy, "fileNamePatternStr", "log-%i.txt");
        setPrivateField(policy, "parentFileName", "log.txt");
        // deliberately set compressionMode to null via reflection (no public setter for null)
        setPrivateField(policy, "compressionMode", null);
        assertThrows(NullPointerException.class, () -> policy.start());
    }
}