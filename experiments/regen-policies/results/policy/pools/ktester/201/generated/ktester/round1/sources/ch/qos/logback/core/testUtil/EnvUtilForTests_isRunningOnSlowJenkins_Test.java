package ch.qos.logback.core.testUtil;

// adjust the package if needed
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.testUtil.CoreTestConstants;

@ExtendWith(MockitoExtension.class)
class EnvUtilForTests_isRunningOnSlowJenkins_Test {

    /**
     * Holds the original value of the system property (if any) so we can restore it after each test.
     */
    private String originalPropertyValue;

    @BeforeEach
    void setupBeforeEach() {
        // Preserve the current value (could be null) before each test runs.
        originalPropertyValue = System.getProperty(CoreTestConstants.SLOW_JENKINS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original value so other tests are not affected.
        if (originalPropertyValue != null) {
            System.setProperty(CoreTestConstants.SLOW_JENKINS, originalPropertyValue);
        } else {
            System.clearProperty(CoreTestConstants.SLOW_JENKINS);
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean up any leftover property after all tests have finished.
        System.clearProperty(CoreTestConstants.SLOW_JENKINS);
    }

    @Test
    @DisplayName("isRunningOnSlowJenkins returns true when the system property is set")
    void shouldReturnTrueWhenPropertyIsSet() {
        // given
        System.setProperty(CoreTestConstants.SLOW_JENKINS, "true");
        // when
        boolean result = EnvUtilForTests.isRunningOnSlowJenkins();
        // then
        assertTrue(result, "Expected true when the slow‑jenkins property is present");
    }

    @Test
    @DisplayName("isRunningOnSlowJenkins returns false when the system property is not set")
    void shouldReturnFalseWhenPropertyIsNotSet() {
        // given
        System.clearProperty(CoreTestConstants.SLOW_JENKINS);
        // when
        boolean result = EnvUtilForTests.isRunningOnSlowJenkins();
        // then
        assertFalse(result, "Expected false when the slow‑jenkins property is absent");
    }

    @Test
    @DisplayName("isRunningOnSlowJenkins returns false when the property is absent")
    void shouldReturnFalseWhenPropertyIsAbsent() {
        // given: ensure the property is not defined
        System.clearProperty(CoreTestConstants.SLOW_JENKINS);
        // when
        boolean result = EnvUtilForTests.isRunningOnSlowJenkins();
        // then
        assertFalse(result, "Expected false when the slow‑jenkins property is absent");
    }

    @ParameterizedTest(name = "property value \"{0}\" → true")
    @ValueSource(strings = { "true", "", "   " })
    @DisplayName("isRunningOnSlowJenkins returns true for any present property value")
    void shouldReturnTrueWhenPropertyIsPresent(String propertyValue) {
        // given: set the target property to the supplied value (including empty / whitespace)
        System.setProperty(CoreTestConstants.SLOW_JENKINS, propertyValue);
        // when
        boolean result = EnvUtilForTests.isRunningOnSlowJenkins();
        // then
        assertTrue(result, () -> "Expected true when the slow‑jenkins property is present (value: \"" + propertyValue + "\")");
    }

    @Test
    @DisplayName("isRunningOnSlowJenkins returns false after the property has been cleared")
    void shouldReturnFalseAfterClearingProperty() {
        // given: set the property first, then clear it
        System.setProperty(CoreTestConstants.SLOW_JENKINS, "true");
        System.clearProperty(CoreTestConstants.SLOW_JENKINS);
        // when
        boolean result = EnvUtilForTests.isRunningOnSlowJenkins();
        // then
        assertFalse(result, "Expected false after the property has been cleared");
    }

    @Test
    @DisplayName("isRunningOnSlowJenkins ignores unrelated system properties")
    void shouldIgnoreUnrelatedSystemProperty() {
        // given: set a different system property; ensure the target one is absent
        System.clearProperty(CoreTestConstants.SLOW_JENKINS);
        System.setProperty("some.unrelated.key", "value");
        // when
        boolean result = EnvUtilForTests.isRunningOnSlowJenkins();
        // then
        assertFalse(result, "Expected false because the target slow‑jenkins property is still absent despite other properties being set");
    }
}