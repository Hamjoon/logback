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
class UnsynchronizedAppenderBase_setName_Test {

    private UnsynchronizedAppenderBase<Object> appender;

    /**
     * Minimal concrete implementation used only for exercising the base class logic.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – not relevant for the setName tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the GC in larger test suites
        appender = null;
    }

    private static Stream<Arguments> basicNameProvider() {
        return Stream.of(Arguments.of("MyAppender", "MyAppender"), // empty string
        Arguments.of("", ""), // whitespace only
        Arguments.of("   ", "   "), // null value
        Arguments.of(null, null), Arguments.of("A very long name that exceeds typical length limits to ensure no truncation occurs in the setter", "A very long name that exceeds typical length limits to ensure no truncation occurs in the setter"));
    }

    private static Stream<Arguments> specialCharNameProvider() {
        return Stream.of(Arguments.of("Appender_#1$%&", "Appender_#1$%&"), Arguments.of("名前付きアペンダー", "名前付きアペンダー"), Arguments.of("🚀🚀🚀", "🚀🚀🚀"), Arguments.of("Line1\nLine2", "Line1\nLine2"), // Embedded null character (U+0000) – Java strings can contain it
        Arguments.of("NullChar\u0000Inside", "NullChar\u0000Inside"));
    }

    @Test
    void setName_assignsGivenName() {
        // given
        String expectedName = "myAppender";
        // when
        appender.setName(expectedName);
        // then
        assertEquals(expectedName, appender.getName(), "The name set via setName should be returned by getName");
    }

    @Test
    void setName_allowsNullValue() {
        // when
        appender.setName(null);
        // then
        assertNull(appender.getName(), "Setting a null name should result in a null value from getName");
    }

    @Test
    void setName_doesNotChangeStartedFlag() {
        // given
        boolean startedBefore = appender.isStarted();
        // when
        appender.setName("someName");
        // then
        assertEquals(startedBefore, appender.isStarted(), "Calling setName must not alter the started state of the appender");
    }

    @ParameterizedTest(name = "[{index}] setName(''{0}'') → expected ''{1}''")
    @MethodSource("basicNameProvider")
    void setName_basicFunctionality(String inputName, String expected) {
        // when
        appender.setName(inputName);
        // then
        assertEquals(expected, appender.getName(), "getName() should return exactly the value passed to setName()");
    }

    @ParameterizedTest(name = "[{index}] setName(''{0}'') → expected ''{1}''")
    @MethodSource("specialCharNameProvider")
    void setName_specialCharacters(String inputName, String expected) {
        // when
        appender.setName(inputName);
        // then
        assertEquals(expected, appender.getName(), "The getter must preserve special characters unchanged");
    }

    @Test
    void setName_repeatedAssignments() {
        // first assignment
        appender.setName("First");
        assertEquals("First", appender.getName(), "Initial name should be stored correctly");
        // second assignment – should overwrite the first one
        appender.setName("Second");
        assertEquals("Second", appender.getName(), "Subsequent setName call must overwrite the previous value");
    }

    @Test
    void setName_doesNotChangeStartedFlag_whenAlreadyStarted() {
        // given: start the appender so that started == true
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition: appender must be started");
        // when
        appender.setName("AfterStart");
        // then
        assertEquals("AfterStart", appender.getName(), "Name should be updated even when appender is started");
        assertTrue(appender.isStarted(), "setName must not alter the started flag");
    }
}
