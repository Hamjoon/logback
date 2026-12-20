package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class FixedWindowRollingPolicy_getActiveFileName_Test {

    /**
     * Instance under test.
     */
    private FixedWindowRollingPolicy policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        policy = new FixedWindowRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up reference.
        policy = null;
    }

    /**
     * Helper that sets the protected {@code parentRawFileProperty} field in the
     * {@link RollingPolicyBase} super‑class via reflection.
     *
     * @param policy the policy instance
     * @param value  the value to set (may be {@code null})
     */
    private static void setParentRawFileProperty(FixedWindowRollingPolicy policy, String value) {
        try {
            Field field = RollingPolicyBase.class.getDeclaredField("parentRawFileProperty");
            field.setAccessible(true);
            field.set(policy, value);
        } catch (Exception e) {
            fail("Unable to set parentRawFileProperty via reflection", e);
        }
    }

    /**
     * When the parent raw file property is set, {@code getActiveFileName()}
     * should return the exact same value.
     */
    @Test
    void getActiveFileName_returnsParentRawFileProperty_whenSet() {
        // GIVEN
        String expectedFileName = "application.log";
        setParentRawFileProperty(policy, expectedFileName);
        // WHEN
        String actual = policy.getActiveFileName();
        // THEN
        assertEquals(expectedFileName, actual, "getActiveFileName() should return the value set via setParentRawFileProperty()");
    }

    /**
     * If the parent raw file property has not been set, the method should return
     * {@code null}. This mirrors the behaviour of the superclass implementation.
     */
    @Test
    void getActiveFileName_returnsNull_whenParentRawFilePropertyNotSet() {
        // GIVEN – no call to setParentRawFileProperty()
        // WHEN
        String actual = policy.getActiveFileName();
        // THEN
        assertNull(actual, "getActiveFileName() should return null when the parent raw file property has not been configured");
    }

    @ParameterizedTest(name = "[{index}] raw pattern = \"{0}\"")
    @ValueSource(strings = { // empty string
    // index placeholder only
    // date + index placeholders
    "", // plain file name without placeholders
    "logs/app-%i.log", "logs/app-%d{yyyy-MM-dd}_%i.log", "simple.log" })
    @DisplayName("getActiveFileName() returns raw pattern unchanged for various edge‑case inputs")
    void getActiveFileName_returnsRawPatternUnchanged(String rawPattern) {
        // GIVEN
        setParentRawFileProperty(policy, rawPattern);
        // WHEN
        String actual = policy.getActiveFileName();
        // THEN
        assertEquals(rawPattern, actual, "The raw pattern should be returned unchanged, regardless of its content");
    }

    @Test
    @DisplayName("getActiveFileName() throws IllegalStateException when FileNamePattern is not set")
    void getActiveFileName_throwsWhenFileNamePatternMissing() {
        // GIVEN – we deliberately do NOT configure any FileNamePattern.
        // The policy class defines the constant message we expect.
        String expectedMessage = FixedWindowRollingPolicy.FNP_NOT_SET;
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.getActiveFileName(), "Missing FileNamePattern must cause an IllegalStateException");
        assertTrue(ex.getMessage().contains(expectedMessage), "Exception message should contain the predefined constant");
    }

    @Test
    @DisplayName("getActiveFileName() throws IllegalStateException when parent raw file property is null")
    void getActiveFileName_throwsWhenParentRawFilePropertyNull() {
        // GIVEN – explicitly set the raw property to null via reflection
        setParentRawFileProperty(policy, null);
        String expectedMessage = FixedWindowRollingPolicy.SEE_PARENT_FN_NOT_SET;
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.getActiveFileName(), "Null parent raw file property must cause an IllegalStateException");
        assertTrue(ex.getMessage().contains(expectedMessage), "Exception message should contain the SEE_PARENT_FN_NOT_SET constant");
    }

    @Test
    @DisplayName("getActiveFileName() throws IllegalStateException when prudent mode is enabled")
    void getActiveFileName_throwsWhenPrudentModeEnabled() {
        // GIVEN – enable prudent mode via the (protected) setter in the superclass.
        // The method is not public, so we use reflection.
        try {
            java.lang.reflect.Method prudentSetter = RollingPolicyBase.class.getDeclaredMethod("setPrudent", boolean.class);
            prudentSetter.setAccessible(true);
            prudentSetter.invoke(policy, true);
        } catch (Exception e) {
            fail("Unable to enable prudent mode via reflection", e);
        }
        String expectedMessage = FixedWindowRollingPolicy.PRUDENT_MODE_UNSUPPORTED;
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> policy.getActiveFileName(), "Prudent mode must be rejected with an IllegalStateException");
        assertTrue(ex.getMessage().contains(expectedMessage), "Exception message should contain the PRUDENT_MODE_UNSUPPORTED constant");
    }
}
