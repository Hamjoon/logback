package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AppenderBase_getName_Test {

    private TestAppender appender;

    /**
     * Simple concrete implementation of {@link AppenderBase} for testing.
     */
    private static class TestAppender extends AppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need a concrete class to instantiate.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference; helps GC in larger test suites.
        appender = null;
    }

    /**
     * Provides a set of name values together with the expected result of {@code getName()}.
     * The {@code null} case is included to verify that {@code setName(null)} clears the name.
     */
    private static Stream<Arguments> nameProvider() {
        return Stream.of(// input name, expected result
        // explicit null
        Arguments.of(null, null), // empty string
        Arguments.of("", ""), // regular name
        Arguments.of("FileAppender", "FileAppender"), // Unicode & special chars
        Arguments.of("Appender_ß∂ƒ©", "Appender_ß∂ƒ©"));
    }

    @Test
    void getName_returnsNullWhenNotSet() {
        // Given: a newly created appender (name not set)
        // When: getName() is called
        String name = appender.getName();
        // Then: the result should be null
        assertNull(name, "Appender name should be null before it is set");
    }

    @Test
    void getName_returnsPreviouslySetValue() {
        // Given: an appender with a specific name
        String expectedName = "myAppender";
        appender.setName(expectedName);
        // When: getName() is called
        String actualName = appender.getName();
        // Then: the returned name matches the one that was set
        assertEquals(expectedName, actualName, "Appender name should match the value provided via setName()");
    }

    @Test
    void getName_isStableAcrossLifecycleMethods() {
        // Given: a name is set before the appender is started
        String expectedName = "lifecycleAppender";
        appender.setName(expectedName);
        // start the appender
        appender.start();
        // stop the appender
        appender.stop();
        // When: getName() is called after lifecycle changes
        String actualName = appender.getName();
        // Then: the name remains unchanged
        assertEquals(expectedName, actualName, "Appender name should remain unchanged after start/stop");
    }

    @ParameterizedTest(name = "setName({0}) → getName() returns {1}")
    @MethodSource("nameProvider")
    void getName_reflectsSetName(String setName, String expected) {
        // When: setName is invoked with the supplied value
        appender.setName(setName);
        // Then: getName should return the exact value (or null)
        if (expected == null) {
            assertNull(appender.getName(), "Appender name should be null after setName(null)");
        } else {
            assertEquals(expected, appender.getName(), "Appender name should match the value set via setName()");
        }
    }

    /**
     * Verifies that the last call to {@code setName} wins when the method is invoked
     * multiple times.
     */
    @Test
    void getName_lastSetNameWins() {
        // Given: two successive name assignments
        appender.setName("First");
        appender.setName("FinalName");
        // When: getName() is called
        String actual = appender.getName();
        // Then: the value from the last call is returned
        assertEquals("FinalName", actual, "The most recent call to setName should determine the stored name");
    }
}
