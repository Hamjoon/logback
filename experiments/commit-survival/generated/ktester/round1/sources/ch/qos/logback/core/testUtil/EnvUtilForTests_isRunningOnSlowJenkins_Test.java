package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class EnvUtilForTests_isRunningOnSlowJenkins_Test {

    /**
     * Ensure that the system property used by {@code EnvUtilForTests.isRunningOnSlowJenkins()}
     * is cleared before the whole test suite runs. This avoids interference from the environment
     * in which the tests are executed.
     */
    @BeforeAll
    static void setupBeforeAll() {
        System.clearProperty(CoreTestConstants.SLOW_JENKINS);
    }

    /**
     * Clear the property before each test to guarantee a clean starting state.
     */
    @BeforeEach
    void setupBeforeEach() {
        System.clearProperty(CoreTestConstants.SLOW_JENKINS);
    }

    /**
     * Remove the property after each test so that later tests (or other test classes)
     * are not affected by a leftover value.
     */
    @AfterEach
    void teardownAfterEach() {
        System.clearProperty(CoreTestConstants.SLOW_JENKINS);
    }

    @Test
    @DisplayName("isRunningOnSlowJenkins() returns false when the property is not set")
    void shouldReturnFalseWhenPropertyNotPresent() {
        // given: the property is absent (handled by @BeforeEach)
        // when
        boolean result = EnvUtilForTests.isRunningOnSlowJenkins();
        // then
        assertFalse(result, "Expected false when the slow‑jenkins system property is not defined");
    }

    @Test
    @DisplayName("isRunningOnSlowJenkins() returns true when the property is set")
    void shouldReturnTrueWhenPropertyPresent() {
        // given
        System.setProperty(CoreTestConstants.SLOW_JENKINS, "true");
        // when
        boolean result = EnvUtilForTests.isRunningOnSlowJenkins();
        // then
        assertTrue(result, "Expected true when the slow‑jenkins system property is defined");
    }

    @Test
    @DisplayName("isRunningOnSlowJenkins() returns true when the property is set to an empty string")
    void shouldReturnTrueWhenPropertySetToEmptyString() {
        // given: property exists but its value is the empty string
        System.setProperty(CoreTestConstants.SLOW_JENKINS, "");
        // when
        boolean result = EnvUtilForTests.isRunningOnSlowJenkins();
        // then
        assertTrue(result, "Expected true when the property exists even if its value is empty");
    }

    @Test
    @DisplayName("isRunningOnSlowJenkins() returns true when the property is set to whitespace only")
    void shouldReturnTrueWhenPropertySetToWhitespaceOnly() {
        // given: property exists with whitespace characters only
        System.setProperty(CoreTestConstants.SLOW_JENKINS, "   ");
        // when
        boolean result = EnvUtilForTests.isRunningOnSlowJenkins();
        // then
        assertTrue(result, "Expected true when the property exists even if its value is only whitespace");
    }

    @Test
    @DisplayName("isRunningOnSlowJenkins() returns false after the property is set and then cleared")
    void shouldReturnFalseWhenPropertyClearedAfterBeingSet() {
        // given: set the property first
        System.setProperty(CoreTestConstants.SLOW_JENKINS, "someValue");
        // and then clear it again
        System.clearProperty(CoreTestConstants.SLOW_JENKINS);
        // when
        boolean result = EnvUtilForTests.isRunningOnSlowJenkins();
        // then
        assertFalse(result, "Expected false after the property has been cleared");
    }
}