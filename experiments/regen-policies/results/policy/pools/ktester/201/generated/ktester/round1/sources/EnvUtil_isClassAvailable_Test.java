package ch.qos.logback.core.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnvUtil_isClassAvailable_Test {

    /**
     * Verify that a known class (java.lang.String) is reported as available.
     */
    @Test
    void shouldReturnTrueWhenClassIsPresent() {
        // GIVEN
        Class<?> caller = EnvUtil.class;
        String existingClassName = "java.lang.String";
        // WHEN
        boolean result = EnvUtil.isClassAvailable(caller, existingClassName);
        // THEN
        assertTrue(result, "Expected class '" + existingClassName + "' to be reported as available");
    }

    /**
     * Verify that a non‑existent class name is reported as unavailable.
     */
    @Test
    void shouldReturnFalseWhenClassIsMissing() {
        // GIVEN
        Class<?> caller = EnvUtil.class;
        String missingClassName = "com.this.does.not.Exist";
        // WHEN
        boolean result = EnvUtil.isClassAvailable(caller, missingClassName);
        // THEN
        assertFalse(result, "Expected class '" + missingClassName + "' to be reported as unavailable");
    }

    /**
     * Verify that passing {@code null} as {@code callerClass} results in a
     * {@link NullPointerException}. The method does not catch this exception,
     * so it should propagate to the caller.
     *
     * We use a static mock of {@link Loader} to simulate the NPE that the
     * real implementation would throw when {@code callerClass} is {@code null}.
     */
    @Test
    void shouldThrowNullPointerExceptionWhenCallerClassIsNull() {
        // GIVEN
        Class<?> caller = null;
        String className = "java.lang.String";
        // Mock the static method Loader.getClassLoaderOfClass to throw NPE
        try (MockedStatic<Loader> mockedLoader = Mockito.mockStatic(Loader.class)) {
            mockedLoader.when(() -> Loader.getClassLoaderOfClass(caller)).thenThrow(new NullPointerException("callerClass is null"));
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> EnvUtil.isClassAvailable(caller, className), "Expected NullPointerException when callerClass is null");
        }
    }
}
