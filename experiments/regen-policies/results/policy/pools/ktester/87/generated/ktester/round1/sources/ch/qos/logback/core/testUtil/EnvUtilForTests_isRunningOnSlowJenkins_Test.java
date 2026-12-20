package ch.qos.logback.core.testUtil;

// assumed location of the constant
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.testUtil.CoreTestConstants;

@ExtendWith(MockitoExtension.class)
class EnvUtilForTests_isRunningOnSlowJenkins_Test {

    /**
     * The name of the system property used by {@link EnvUtilForTests#isRunningOnSlowJenkins()}
     */
    private static final String SLOW_JENKINS_PROP = CoreTestConstants.SLOW_JENKINS;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        System.clearProperty(SLOW_JENKINS_PROP);
    }

    @AfterEach
    void teardownAfterEach() {
        // Remove the property after each test to avoid side‑effects on other tests.
        System.clearProperty(SLOW_JENKINS_PROP);
    }

    /**
     * Supplies test arguments for {@link #shouldReturnExpectedResultBasedOnSystemProperty}.
     *
     * @return a stream of {@link Arguments} containing property values and expected results.
     */
    private static Stream<Arguments> slowJenkinsCases() {
        return Stream.of(// Case: property not set → false
        Arguments.of(null, false), // Case: property set to a non‑empty string (e.g., "true") → true
        Arguments.of("true", true), // Case: property set to an empty string → true (non‑null)
        Arguments.of("", true));
    }

    @Test
    @DisplayName("isRunningOnSlowJenkins() returns true when the slow‑jenkins system property is set")
    void shouldReturnTrueWhenPropertyIsSet() {
        // given
        System.setProperty(SLOW_JENKINS_PROP, "true");
        // when
        boolean result = EnvUtilForTests.isRunningOnSlowJenkins();
        // then
        assertTrue(result, "Expected true when the slow‑jenkins property is present");
    }

    @Test
    @DisplayName("isRunningOnSlowJenkins() returns false when the slow‑jenkins system property is not set")
    void shouldReturnFalseWhenPropertyIsNotSet() {
        // given
        // (property is already cleared by @BeforeEach)
        // when
        boolean result = EnvUtilForTests.isRunningOnSlowJenkins();
        // then
        assertFalse(result, "Expected false when the slow‑jenkins property is absent");
    }

    /**
     * Parameterized test that verifies {@link EnvUtilForTests#isRunningOnSlowJenkins()}
     * returns the expected boolean for various system‑property configurations.
     *
     * @param propertyValue the value to set for {@code CoreTestConstants.SLOW_JENKINS};
     *                      {@code null} means the property is not set.
     * @param expected      the expected result of the method under test.
     */
    @ParameterizedTest(name = "[{index}] propertyValue={0} → expected={1}")
    @MethodSource("slowJenkinsCases")
    void shouldReturnExpectedResultBasedOnSystemProperty(String propertyValue, boolean expected) {
        // given: set or clear the property according to the test case
        if (propertyValue != null) {
            System.setProperty(SLOW_JENKINS_PROP, propertyValue);
        } else {
            System.clearProperty(SLOW_JENKINS_PROP);
        }
        // when: invoke the method under test
        boolean result = EnvUtilForTests.isRunningOnSlowJenkins();
        // then: verify the outcome matches the expectation
        assertEquals(expected, result, () -> String.format("With property value [%s] the method should return %s", propertyValue, expected));
    }
}