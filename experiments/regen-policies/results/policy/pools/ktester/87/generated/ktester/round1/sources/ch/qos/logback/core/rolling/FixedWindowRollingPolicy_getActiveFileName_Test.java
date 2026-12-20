package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.FileAppender;

@ExtendWith(MockitoExtension.class)
class FixedWindowRollingPolicy_getActiveFileName_Test {

    private FixedWindowRollingPolicy policy;

    @BeforeEach
    void setupBeforeEach() {
        policy = new FixedWindowRollingPolicy();
    }

    /* ---------------------------------------------------------
     *  Helper to invoke the protected method getParentsRawFileProperty()
     *  (used only for sanity checks in some tests).
     * --------------------------------------------------------- */
    private String invokeGetParentsRawFileProperty(FixedWindowRollingPolicy p) {
        try {
            Method m = RollingPolicyBase.class.getDeclaredMethod("getParentsRawFileProperty");
            m.setAccessible(true);
            return (String) m.invoke(p);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> validConfigurationProvider() {
        return Stream.of(Arguments.of("Absolute path – pattern with %i", "app-%i.log", "/var/log/app.log", "/var/log/app.log"), Arguments.of("Relative path – pattern with %i", "logs/rolling/trace-%i.log", "logs/rolling/trace.log", "logs/rolling/trace.log"));
    }

    /**
     * Helper that sets the {@code parentFileName} field of {@link RollingPolicyBase}
     * via reflection. The field is protected in the library and does not have a
     * public setter.
     */
//     private void setParentFileName(FixedWindowRollingPolicy p, String parentFileName) {
//         @SuppressWarnings("unchecked")
//         FileAppender<Object> mockAppender = mock(FileAppender.class);
//         when(mockAppender.getFile()).thenReturn(parentFileName);
//         when(mockAppender.isPrudent()).thenReturn(false);
//         // direct package‑level access – the field is protected in RollingPolicyBase
//         p.parent = mockAppender;
//     }

    /**
     * Helper that sets a parent {@code FileAppender} whose {@code getFile()}
     * returns {@code null}.  Used for tests that need a parent without a
     * configured raw file property.
     */
//     private void setParentWithNullFile(FixedWindowRollingPolicy p) {
//         @SuppressWarnings("unchecked")
//         FileAppender<Object> mockAppender = mock(FileAppender.class);
//         when(mockAppender.getFile()).thenReturn(null);
//         when(mockAppender.isPrudent()).thenReturn(false);
//         p.parent = mockAppender;
//     }

    /**
     * Verify that {@code getActiveFileName()} returns the value that was supplied
     * as the parent raw file property.
     */
    @Test
    void getActiveFileName_returnsParentWhenSet() {
        // GIVEN
        String expectedFileName = "application.log";
        setParentFileName(policy, expectedFileName);
        policy.setFileNamePattern("app-%i.log");
        policy.start();
        // WHEN
        String actualFileName = policy.getActiveFileName();
        // THEN
        assertEquals(expectedFileName, actualFileName, "getActiveFileName() should return the parent raw file property that was set");
    }

    /**
     * Verify that {@code getActiveFileName()} throws an {@link IllegalStateException}
     * when the parent raw file property has not been configured.
     */
    @Test
    void getActiveFileName_throwsWhenParentNotSet() {
        // GIVEN – a parent is present but its file property is null
        setParentWithNullFile(policy);
        policy.setFileNamePattern("app-%i.log");
        policy.start();
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, policy::getActiveFileName, "Expected getActiveFileName() to throw IllegalStateException when parent is not set");
        assertTrue(thrown.getMessage().contains(FixedWindowRollingPolicy.SEE_PARENT_FN_NOT_SET), "Exception message should contain the constant SEE_PARENT_FN_NOT_SET");
    }

    /* ---------------------------------------------------------
     *  Valid configuration – parent raw file property resolved.
     * --------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConfigurationProvider")
    void getActiveFileName_returnsParentWhenConfigured(String description, String fileNamePattern, String parentFileName, String expected) {
        // GIVEN
        policy.setFileNamePattern(fileNamePattern);
        setParentFileName(policy, parentFileName);
        policy.start();
        // WHEN
        String actual = policy.getActiveFileName();
        // THEN
        assertEquals(expected, actual, "Active file name should be the resolved parent raw file property");
    }

    /* ---------------------------------------------------------
     *  Missing FileNamePattern – should fail with FNP_NOT_SET.
     * --------------------------------------------------------- */
    @Test
    void getActiveFileName_failsWhenFileNamePatternMissing() {
        // GIVEN: we deliberately do NOT call setFileNamePattern()
        setParentFileName(policy, "any.log");
        // WHEN / THEN – start() itself should complain about the missing pattern
        IllegalStateException ex = assertThrows(IllegalStateException.class, policy::start, "Expected IllegalStateException when FileNamePattern is not set");
        assertTrue(ex.getMessage().contains(FixedWindowRollingPolicy.FNP_NOT_SET), "Exception message must contain FNP_NOT_SET constant");
    }

    /* ---------------------------------------------------------
     *  Parent file name not set – should fail with SEE_PARENT_FN_NOT_SET.
     * --------------------------------------------------------- */
    @Test
    void getActiveFileName_failsWhenParentFileNameNotSet() {
        // GIVEN: pattern is present but parent is never set
        policy.setFileNamePattern("app-%i.log");
        // No parent – we set a mock with null file to avoid NPE in start()
        setParentWithNullFile(policy);
        policy.start();
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, policy::getActiveFileName, "Expected IllegalStateException when parent raw file property is missing");
        assertTrue(ex.getMessage().contains(FixedWindowRollingPolicy.SEE_PARENT_FN_NOT_SET), "Exception message must contain SEE_PARENT_FN_NOT_SET constant");
    }

    /* ---------------------------------------------------------
     *  Pattern without %i placeholder – should fail with SEE_PARENT_FN_NOT_SET.
     * --------------------------------------------------------- */
    @Test
    void getActiveFileName_failsWhenPatternLacksIndexPlaceholder() {
        // GIVEN: pattern without %i, parent cannot be derived automatically
        policy.setFileNamePattern("app.log");
        setParentFileName(policy, "app.log");
        policy.start();
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, policy::getActiveFileName, "Expected IllegalStateException when pattern lacks %i placeholder");
        assertTrue(ex.getMessage().contains(FixedWindowRollingPolicy.SEE_PARENT_FN_NOT_SET), "Exception message must contain SEE_PARENT_FN_NOT_SET constant");
    }

    /* ---------------------------------------------------------
     *  Prudent mode unsupported – should fail with PRUDENT_MODE_UNSUPPORTED.
     * --------------------------------------------------------- */
    @Test
    void getActiveFileName_failsWhenPrudentModeEnabled() {
        // GIVEN: a valid pattern and prudent mode turned on
        policy.setFileNamePattern("logs/app-%i.log");
        setParentFileName(policy, "logs/app.log");
        // Enable prudent mode – the setter is protected, so we need to use
        // reflection on the declared method.
        try {
            Method setPrudent = RollingPolicyBase.class.getDeclaredMethod("setPrudent", boolean.class);
            setPrudent.setAccessible(true);
            setPrudent.invoke(policy, true);
        } catch (ReflectiveOperationException e) {
            fail("Unable to enable prudent mode via reflection", e);
        }
        policy.start();
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, policy::getActiveFileName, "Expected IllegalStateException when prudent mode is enabled");
        assertTrue(ex.getMessage().contains(FixedWindowRollingPolicy.PRUDENT_MODE_UNSUPPORTED), "Exception message must contain PRUDENT_MODE_UNSUPPORTED constant");
    }
}