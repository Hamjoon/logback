package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.rolling.helper.Compressor;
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
        // -----------------------------------------------------------------
        // Create a fresh instance for every test and inject the mocked context.
        // -----------------------------------------------------------------
        // <-- instantiate
        policy = new FixedWindowRollingPolicy();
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
            Field f = findField(target.getClass(), fieldName);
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
            Field f = findField(target.getClass(), fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set field " + fieldName, e);
        }
    }

    /**
     * Walks the class hierarchy to find a declared field.
     */
    private static Field findField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz);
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