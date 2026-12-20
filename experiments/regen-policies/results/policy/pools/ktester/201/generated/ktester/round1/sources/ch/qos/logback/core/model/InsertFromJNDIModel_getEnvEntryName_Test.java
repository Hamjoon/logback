package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

// retained from template; no mocks used but harmless
@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModel_getEnvEntryName_Test {

    private InsertFromJNDIModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        model = new InsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (optional)
        model = null;
    }

    /**
     * Supplies the different combinations of input / expected values.
     * Includes:
     *   - a typical JNDI name,
     *   - an empty string,
     *   - an explicit null.
     */
    private static Stream<Arguments> envEntryNameProvider() {
        return Stream.of(Arguments.of("java:comp/env/jdbc/MyDataSource", "java:comp/env/jdbc/MyDataSource"), // empty string case
        Arguments.of("", ""), // explicit null case
        Arguments.of(null, null));
    }

    @Test
    @DisplayName("getEnvEntryName returns the value set via setEnvEntryName")
    void shouldReturnSetEnvEntryName() {
        // given
        String expected = "java:comp/env/jdbc/MyDataSource";
        model.setEnvEntryName(expected);
        // when
        String actual = model.getEnvEntryName();
        // then
        assertEquals(expected, actual, "The returned envEntryName should match the value set");
    }

    @Test
    @DisplayName("getEnvEntryName returns null when envEntryName has not been set")
    void shouldReturnNullWhenEnvEntryNameNotSet() {
        // given
        // No call to setEnvEntryName – the field stays at its default null
        // when
        String actual = model.getEnvEntryName();
        // then
        assertNull(actual, "The envEntryName should be null when not initialized");
    }

    @Test
    @DisplayName("getEnvEntryName reflects the latest value after multiple updates")
    void shouldReflectLatestEnvEntryNameAfterUpdates() {
        // given
        model.setEnvEntryName("firstValue");
        model.setEnvEntryName("secondValue");
        // when
        String actual = model.getEnvEntryName();
        // then
        assertEquals("secondValue", actual, "The method should return the most recently set value");
    }
}