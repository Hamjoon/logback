package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AppenderBase_setName_Test {

    private TestAppender appender;

    /**
     * Very long string (10 000 'a' characters) used in one of the parameterized cases.
     */
    private static final String LONG_STRING = "a".repeat(10_000);

    /**
     * A tiny concrete implementation of {@link AppenderBase} used only for testing.
     */
    private static class TestAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – we are only interested in the name handling logic.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid cross‑test contamination.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the garbage collector in larger suites.
        appender = null;
    }

    /**
     * Supplies the arguments for {@link #setNameStoresVariousValues(String, String)}.
     */
    private static Stream<Arguments> nameProvider() {
        return Stream.of(// typical non‑empty name
        Arguments.of("MyAppender", "MyAppender"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null), // leading and trailing whitespace
        Arguments.of("   LeadingAndTrailingSpaces   ", "   LeadingAndTrailingSpaces   "), // special characters (note the escaped double‑quote)
        Arguments.of("!@#$%^&*()_+-=[]{}|;':\",.<>/?`~", "!@#$%^&*()_+-=[]{}|;':\",.<>/?`~"), // Unicode characters
        Arguments.of("日志追加器", "日志追加器"), // very long string (10 000 'a's)
        Arguments.of(LONG_STRING, LONG_STRING));
    }

    @Test
    void setNameShouldStoreProvidedName() {
        // given
        String expectedName = "myAppender";
        // when
        appender.setName(expectedName);
        // then
        assertEquals(expectedName, appender.getName(), "Appender name should be the same as the value passed to setName()");
    }

    @Test
    void setNameShouldAllowNull() {
        // given
        String expectedName = null;
        // when
        appender.setName(expectedName);
        // then
        assertNull(appender.getName(), "Appender name should be null when setName(null) is invoked");
    }

    /**
     * Parameterized test that covers the majority of the supplied test cases:
     * <ul>
     *   <li>regular non‑empty name</li>
     *   <li>empty string</li>
     *   <li>null</li>
     *   <li>leading/trailing whitespace</li>
     *   <li>special characters</li>
     *   <li>Unicode characters</li>
     *   <li>very long string</li>
     * </ul>
     */
    @ParameterizedTest(name = "setName(''{0}'') should result in getName() == ''{1}''")
    @MethodSource("nameProvider")
    void setNameStoresVariousValues(String inputName, String expectedName) {
        // when
        appender.setName(inputName);
        // then
        assertEquals(expectedName, appender.getName(), () -> "Expected getName() to return the same value that was passed to setName()");
    }

    /**
     * Verifies that invoking {@code setName} multiple times overwrites the previous value
     * with the most recent one.
     */
    @Test
    void setNameCalledTwiceShouldOverwritePreviousValue() {
        // first assignment
        appender.setName("FirstName");
        assertEquals("FirstName", appender.getName(), "Initial name should be stored correctly");
        // second assignment – should replace the first
        appender.setName("SecondName");
        assertEquals("SecondName", appender.getName(), "Second call to setName should overwrite the previous name");
    }
}
