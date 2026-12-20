package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModel_getEnvEntryName_Test {

    private InsertFromJNDIModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        model = new InsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly required but keeps the pattern consistent.
        model = null;
    }

    private static Stream<Arguments> singleSetProvider() {
        return Stream.of(// Empty string – should be returned unchanged (not null)
        Arguments.of("", ""), // Whitespace only string – should be returned unchanged
        Arguments.of("   ", "   "), // Unicode / emoji string
        Arguments.of("🚀🌟✨", "🚀🌟✨"), // Very long string (≈200 chars)
        Arguments.of("aVeryLongString........................................................................................................................................................................", "aVeryLongString........................................................................................................................................................................"), // Explicit null – setter accepts null, getter must return null
        Arguments.of(null, null));
    }

    private static Stream<Arguments> multipleUpdatesProvider() {
        return Stream.of(// normal update
        Arguments.of("initialName", "updatedName", "updatedName"), // set to non‑null then to null
        Arguments.of("first", null, null));
    }

    @Test
    @DisplayName("getEnvEntryName() returns null when property is not set")
    void getEnvEntryName_ReturnsNullByDefault() {
        // Given: a newly created InsertFromJNDIModel (no envEntryName set)
        // When
        String result = model.getEnvEntryName();
        // Then
        assertNull(result, "Expected envEntryName to be null when not initialized");
    }

    @Test
    @DisplayName("getEnvEntryName() returns the value set via setEnvEntryName")
    void getEnvEntryName_ReturnsValueSetBySetter() {
        // Given
        String expected = "java:comp/env/jdbc/MyDataSource";
        model.setEnvEntryName(expected);
        // When
        String actual = model.getEnvEntryName();
        // Then
        assertEquals(expected, actual, "The getter should return the exact value that was set by the setter");
    }

    @Test
    @DisplayName("getEnvEntryName() returns the last value set when called multiple times")
    void getEnvEntryName_ReturnsLastSetValue() {
        // Given
        model.setEnvEntryName("firstValue");
        String secondValue = "secondValue";
        model.setEnvEntryName(secondValue);
        // When
        String result = model.getEnvEntryName();
        // Then
        assertEquals(secondValue, result, "The getter should reflect the most recent value assigned to envEntryName");
    }

    @ParameterizedTest(name = "{index} => set=''{0}'', expected=''{1}''")
    @MethodSource("singleSetProvider")
    @DisplayName("getEnvEntryName() returns the exact value supplied to setEnvEntryName")
    void getEnvEntryName_SingleSetScenarios(String setValue, String expected) {
        // Given
        model.setEnvEntryName(setValue);
        // When
        String actual = model.getEnvEntryName();
        // Then
        assertEquals(expected, actual, () -> "Expected getter to return the value '" + expected + "' after setting it");
    }

    @ParameterizedTest(name = "{index} => first=''{0}'', second=''{1}'', expected=''{2}''")
    @MethodSource("multipleUpdatesProvider")
    @DisplayName("getEnvEntryName() reflects the most recent assignment after multiple updates")
    void getEnvEntryName_MultipleUpdates(String first, String second, String expected) {
        // Given
        model.setEnvEntryName(first);
        model.setEnvEntryName(second);
        // When
        String actual = model.getEnvEntryName();
        // Then
        assertEquals(expected, actual, () -> "After setting '" + first + "' then '" + second + "', expected '" + expected + "'");
    }

    @Test
    @DisplayName("Setting unrelated fields does not affect envEntryName")
    void getEnvEntryName_UnrelatedPropertiesDoNotInfluence() {
        // Given – set envEntryName and then unrelated properties
        String expectedEnv = "java:comp/env/jdbc/DB1";
        model.setEnvEntryName(expectedEnv);
        model.setAs("myAlias");
        model.setScopeStr("context");
        // When
        String actual = model.getEnvEntryName();
        // Then
        assertEquals(expectedEnv, actual, "Changing other fields should not modify the stored envEntryName");
    }

    @Test
    @DisplayName("When envEntryName is never set, other fields remain independent")
    void getEnvEntryName_NoEnvEntryNameButOtherFieldsSet() {
        // Given – only unrelated fields are set
        model.setAs("aliasOnly");
        model.setScopeStr("someScope");
        // When
        String actual = model.getEnvEntryName();
        // Then
        assertNull(actual, "Getter must return null when envEntryName has never been assigned, regardless of other fields");
    }
}