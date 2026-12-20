package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModel_setAs_Test {

    private InsertFromJNDIModel model;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh instance of InsertFromJNDIModel for each test
        model = new InsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup the instance reference; not strictly required but keeps the pattern consistent
        model = null;
    }

    private static Stream<Arguments> basicAssignmentProvider() {
        return Stream.of(Arguments.of("myVariable", "Typical non‑null, non‑empty string"), Arguments.of("", "Empty string"), Arguments.of(null, "Null value"), Arguments.of("   ", "Whitespace‑only string"), Arguments.of("aVeryLongStringThatExceedsTypicalLengthsUsedInConfigurationFilesToCheckIfAnyUnexpectedTruncationOccurs", "Very long string"));
    }

    private static Stream<Arguments> specialCharacterProvider() {
        return Stream.of(Arguments.of("\nline1\nline2", "String containing newline characters"), Arguments.of("\t\t", "String consisting of two tab characters"), Arguments.of("变量", "Unicode (non‑ASCII) characters"));
    }

    @Test
    void setAs_ShouldStoreProvidedValue() {
        // GIVEN
        String expectedAs = "myVariable";
        // WHEN
        model.setAs(expectedAs);
        // THEN
        assertEquals(expectedAs, model.getAs(), "The value set via setAs should be returned by getAs");
    }

    @Test
    void setAs_NullValue_ShouldStoreNull() {
        // GIVEN
        String expectedAs = null;
        // WHEN
        model.setAs(expectedAs);
        // THEN
        assertNull(model.getAs(), "setAs should allow null values");
    }

    @ParameterizedTest(name = "[{index}] setAs(''{0}'') → getAs() = ''{0}''")
    @MethodSource("basicAssignmentProvider")
    void setAs_BasicAssignments(String input, String description) {
        // GIVEN
        // (description is only for readability in the test report)
        // WHEN
        model.setAs(input);
        // THEN
        assertEquals(input, model.getAs(), "setAs should store the exact value that was provided");
        // other fields must stay at their default (null)
        assertNull(model.getEnvEntryName(), "envEntryName should remain null after only setAs");
        assertNull(model.getScopeStr(), "scopeStr should remain null after only setAs");
    }

    @ParameterizedTest(name = "[{index}] setAs(''{0}'') → getAs() preserves special chars")
    @MethodSource("specialCharacterProvider")
    void setAs_SpecialCharacterStrings(String input, String description) {
        // WHEN
        model.setAs(input);
        // THEN
        assertEquals(input, model.getAs(), "setAs must preserve special characters exactly");
        // other fields unchanged
        assertNull(model.getEnvEntryName());
        assertNull(model.getScopeStr());
    }

    @Test
    void setAs_SequentialAssignments_OverwritePreviousValue() {
        // GIVEN
        model.setAs("first");
        // WHEN
        model.setAs("second");
        // THEN
        assertEquals("second", model.getAs(), "The second call to setAs should overwrite the first value");
        assertNull(model.getEnvEntryName());
        assertNull(model.getScopeStr());
    }

    @Test
    void setAs_SequentialAssignments_NullThenNonNull() {
        // GIVEN
        model.setAs(null);
        // WHEN
        model.setAs("finalValue");
        // THEN
        assertEquals("finalValue", model.getAs(), "A subsequent non‑null assignment must replace a prior null value");
        assertNull(model.getEnvEntryName());
        assertNull(model.getScopeStr());
    }

    @Test
    void setAs_WithOtherFieldsSetBefore_ShouldPreserveOtherFields() {
        // GIVEN
        model.setEnvEntryName("env1");
        model.setScopeStr("scope1");
        // WHEN
        model.setAs("as1");
        // THEN
        assertEquals("as1", model.getAs(), "as field should reflect the value set by setAs");
        assertEquals("env1", model.getEnvEntryName(), "envEntryName must stay unchanged after setAs");
        assertEquals("scope1", model.getScopeStr(), "scopeStr must stay unchanged after setAs");
    }

    @Test
    void setAs_WithOtherFieldsSetAfter_ShouldNotAffectExistingAs() {
        // GIVEN
        model.setAs("as2");
        // WHEN
        model.setEnvEntryName("env2");
        // THEN
        assertEquals("as2", model.getAs(), "Existing as value must remain after later calls to other setters");
        assertEquals("env2", model.getEnvEntryName(), "envEntryName should reflect the later assignment");
        assertNull(model.getScopeStr(), "scopeStr should remain null when never set");
    }

    @Test
    void defaultState_AllGettersReturnNull() {
        // No interaction performed; verify the freshly constructed model state.
        assertNull(model.getAs(), "Default as should be null");
        assertNull(model.getEnvEntryName(), "Default envEntryName should be null");
        assertNull(model.getScopeStr(), "Default scopeStr should be null");
    }
}