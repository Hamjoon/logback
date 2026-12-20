package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AppenderBase_toString_Test {

    private TestAppender appender;

    private TestAppender testAppender;

    /**
     * Simple concrete implementation of {@link AppenderBase} for testing purposes.
     */
    private static class TestAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – not needed for toString() tests
        }
    }

    /**
     * Another concrete implementation used to verify that the runtime class name
     * is respected.
     */
    private static class AnotherAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – not needed for toString() tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise both fields so that every test works with a non‑null instance.
        appender = new TestAppender();
        testAppender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        appender = null;
        testAppender = null;
    }

    @Test
    void toStringShouldContainClassNameAndNullNameWhenNameNotSet() {
        // given – name has not been set (default is null)
        // when
        String result = appender.toString();
        // then
        String expectedPrefix = appender.getClass().getName() + "[null]";
        assertEquals(expectedPrefix, result, "toString() should contain the runtime class name and a null name");
    }

    @Test
    void toStringShouldContainClassNameAndProvidedName() {
        // given
        String expectedName = "MyAppender";
        testAppender.setName(expectedName);
        // when
        String result = testAppender.toString();
        // then
        String expected = testAppender.getClass().getName() + "[" + expectedName + "]";
        assertEquals(expected, result, "toString() should contain the runtime class name and the configured name");
    }

    @Test
    @DisplayName("toString() with empty string name")
    void toStringShouldHandleEmptyStringName() {
        // given
        testAppender.setName("");
        // when
        String result = testAppender.toString();
        // then
        String expected = testAppender.getClass().getName() + "[]";
        assertEquals(expected, result, "toString() should display empty brackets when the name is an empty string");
    }

    @Test
    @DisplayName("toString() with name containing special characters")
    void toStringShouldPreserveSpecialCharactersInName() {
        // given
        String specialName = "App-ender_01!@#";
        testAppender.setName(specialName);
        // when
        String result = testAppender.toString();
        // then
        String expected = testAppender.getClass().getName() + "[" + specialName + "]";
        assertEquals(expected, result, "toString() must preserve special characters inside the brackets");
    }

    @Test
    @DisplayName("toString() on a different concrete subclass")
    void toStringShouldReflectDifferentSubclassName() {
        // given – a second concrete subclass with its own name
        AnotherAppender anotherAppender = new AnotherAppender();
        String anotherName = "AnotherOne";
        anotherAppender.setName(anotherName);
        // when
        String result = anotherAppender.toString();
        // then
        String expected = anotherAppender.getClass().getName() + "[" + anotherName + "]";
        assertEquals(expected, result, "toString() should use the actual subclass's fully qualified name");
    }
}
