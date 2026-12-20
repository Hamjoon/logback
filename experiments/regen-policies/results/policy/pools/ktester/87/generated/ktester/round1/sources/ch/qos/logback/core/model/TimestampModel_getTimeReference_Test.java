package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TimestampModel_getTimeReference_Test {

    private TimestampModel timestampModel;

    /**
     * Helper subclass that exposes the protected {@code mirror} method for testing.
     */
    private static class MirrorableTimestampModel extends TimestampModel {

        void invokeMirror(Model that) {
            super.mirror(that);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        timestampModel = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and ensure no leftover state.
        timestampModel = null;
    }

    private static Stream<Arguments> provideAfterSettingValues() {
        return Stream.of(Arguments.of("contextBirth", "contextBirth"), Arguments.of("2023-12-31T23:59:59Z", "2023-12-31T23:59:59Z"), Arguments.of(null, null));
    }

    private static Stream<Arguments> provideMultipleUpdates() {
        return Stream.of(Arguments.of("first", "second", "second"), Arguments.of("someValue", null, null));
    }

    private static Stream<Arguments> provideEdgeStringValues() {
        // 1000‑character string
        String longString = "x".repeat(1000);
        return Stream.of(// empty string
        Arguments.of("", ""), // whitespace only
        Arguments.of("   ", "   "), // Unicode characters
        Arguments.of("特殊字符", "特殊字符"), // very long string
        Arguments.of(longString, longString));
    }

    @Test
    @DisplayName("getTimeReference() returns null for a newly created instance")
    void getTimeReference_DefaultIsNull() {
        // Given: a freshly constructed TimestampModel (setup in @BeforeEach)
        // When
        String result = timestampModel.getTimeReference();
        // Then
        assertNull(result, "Expected timeReference to be null for a new instance");
    }

    @Test
    @DisplayName("getTimeReference() returns the value set via setTimeReference()")
    void getTimeReference_ReturnsSetValue() {
        // Given
        String expected = "contextBirth";
        timestampModel.setTimeReference(expected);
        // When
        String actual = timestampModel.getTimeReference();
        // Then
        assertEquals(expected, actual, "getTimeReference() should return the exact value that was set");
    }

    @Test
    @DisplayName("getTimeReference() returns null when setTimeReference(null) is called")
    void getTimeReference_ReturnsNullWhenExplicitlySetToNull() {
        // Given
        timestampModel.setTimeReference(null);
        // When
        String result = timestampModel.getTimeReference();
        // Then
        assertNull(result, "Expected getTimeReference() to return null after explicitly setting null");
    }

    @ParameterizedTest(name = "[{index}] set ''{0}'' → expect ''{1}''")
    @MethodSource("provideAfterSettingValues")
    @DisplayName("After setting timeReference, getter returns the same value")
    void afterSetting_timeReference(String toSet, String expected) {
        // Given
        timestampModel.setTimeReference(toSet);
        // When
        String actual = timestampModel.getTimeReference();
        // Then
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "[{index}] first=''{0}'', second=''{1}'' → expect ''{2}''")
    @MethodSource("provideMultipleUpdates")
    @DisplayName("Multiple calls to setTimeReference keep the latest value")
    void multipleUpdates(String first, String second, String expected) {
        // Given
        timestampModel.setTimeReference(first);
        timestampModel.setTimeReference(second);
        // When
        String actual = timestampModel.getTimeReference();
        // Then
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Other setters after setTimeReference must not affect stored value")
    void otherSettersAfterTimeReference() {
        // Given
        timestampModel.setTimeReference("initial");
        timestampModel.setDatePattern("yyyy-MM-dd");
        timestampModel.setScopeStr("global");
        timestampModel.setKey("myKey");
        // When
        String actual = timestampModel.getTimeReference();
        // Then
        assertEquals("initial", actual, "Changing other fields must not modify the stored timeReference");
    }

    @Test
    @DisplayName("Setting other fields first and then timeReference works as expected")
    void otherSettersBeforeTimeReference() {
        // Given
        timestampModel.setDatePattern("dd/MM/yyyy");
        timestampModel.setScopeStr("local");
        timestampModel.setKey("anotherKey");
        timestampModel.setTimeReference("2024-01-01T00:00:00Z");
        // When
        String actual = timestampModel.getTimeReference();
        // Then
        assertEquals("2024-01-01T00:00:00Z", actual);
    }

    @Test
    @DisplayName("Two instances are independent – setting one does not affect the other")
    void instanceIsolation_singleReference() {
        // Given
        TimestampModel modelA = new TimestampModel();
        TimestampModel modelB = new TimestampModel();
        modelA.setTimeReference("A");
        // modelB remains untouched
        // When / Then
        assertEquals("A", modelA.getTimeReference(), "modelA should return its own value");
        assertNull(modelB.getTimeReference(), "modelB should still have null as it was never set");
    }

    @Test
    @DisplayName("Two distinct instances retain their own values")
    void instanceIsolation_twoReferences() {
        // Given
        TimestampModel modelA = new TimestampModel();
        TimestampModel modelB = new TimestampModel();
        modelA.setTimeReference("X");
        modelB.setTimeReference("Y");
        // When / Then
        assertEquals("X", modelA.getTimeReference(), "modelA must return its own value");
        assertEquals("Y", modelB.getTimeReference(), "modelB must return its own value");
    }

    @ParameterizedTest(name = "[{index}] set ''{0}'' → expect ''{1}''")
    @MethodSource("provideEdgeStringValues")
    @DisplayName("Edge‑case strings are stored verbatim")
    void edgeStringValues(String toSet, String expected) {
        // Given
        timestampModel.setTimeReference(toSet);
        // When
        String actual = timestampModel.getTimeReference();
        // Then
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("mirror(source) copies timeReference from source to target")
    void mirrorCopiesTimeReference() {
        // Given a source model with a specific timeReference
        TimestampModel source = new TimestampModel();
        source.setTimeReference("sourceVal");
        // And a fresh target model that will mirror the source
        MirrorableTimestampModel target = new MirrorableTimestampModel();
        // When the target mirrors the source
        target.invokeMirror(source);
        // Then the target's timeReference must match the source's
        assertEquals("sourceVal", target.getTimeReference(), "After mirroring, target should have the same timeReference as source");
    }
}