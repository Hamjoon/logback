package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class InsertFromJNDIModel_setEnvEntryName_Test {

    private InsertFromJNDIModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        model = new InsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector in long test suites.
        model = null;
    }

    @Test
    @DisplayName("setEnvEntryName should store the provided value and be retrievable via getEnvEntryName")
    void testSetEnvEntryName() {
        // given
        String expected = "java:comp/env/jdbc/MyDataSource";
        // when
        model.setEnvEntryName(expected);
        // then
        assertEquals(expected, model.getEnvEntryName(), "The envEntryName set via setEnvEntryName should be returned by getEnvEntryName");
    }

    @Test
    @DisplayName("setEnvEntryName should accept null values")
    void testSetEnvEntryNameWithNull() {
        // given
        String expected = null;
        // when
        model.setEnvEntryName(expected);
        // then
        assertNull(model.getEnvEntryName(), "The envEntryName should be null after setting a null value");
    }

    @ParameterizedTest(name = "[{index}] setEnvEntryName(''{0}'') should be reflected by getEnvEntryName")
    @ValueSource(strings = { "env/entry/1", "   leading and trailing spaces   ", "特殊字符-ß-ø-ç" })
    @NullAndEmptySource
    void testSetEnvEntryNameVariousInputs(String input) {
        // when
        model.setEnvEntryName(input);
        // then
        assertEquals(input, model.getEnvEntryName(), "The getter should return exactly the value that was set, even for edge cases");
    }
}
