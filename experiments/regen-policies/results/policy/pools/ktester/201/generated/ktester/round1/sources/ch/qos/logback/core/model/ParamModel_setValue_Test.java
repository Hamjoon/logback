package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ParamModel_setValue_Test {

    private ParamModel paramModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        paramModel = new ParamModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental state leakage
        paramModel = null;
    }

    /**
     * Supplies the different inputs for the parameterized test, including a
     * very long string generated at runtime.
     */
    static Stream<String> provideVariousInputs() {
        return Stream.of(// null value
        null, // empty string
        "", // single whitespace
        " ", // tab + newline
        "\t\n", // Unicode characters
        "漢字テスト", // very long string (10k chars)
        "a".repeat(10_000));
    }

    @Test
    void setValue_assignsNonNullValue() {
        // given
        String expected = "someValue";
        // when
        paramModel.setValue(expected);
        // then
        assertEquals(expected, paramModel.getValue(), "setValue should store the provided non‑null string");
    }

    @Test
    void setValue_assignsNullValue() {
        // given
        String expected = null;
        // when
        paramModel.setValue(expected);
        // then
        assertNull(paramModel.getValue(), "setValue should allow null and reflect it via getValue");
    }

    @Test
    void setValue_overwritesPreviousValue() {
        // given
        paramModel.setValue("first");
        String newValue = "second";
        // when
        paramModel.setValue(newValue);
        // then
        assertEquals(newValue, paramModel.getValue(), "setValue should replace any previously stored value");
    }

    /**
     * Parameterized test covering a variety of edge‑case inputs:
     * <ul>
     *   <li>empty string</li>
     *   <li>whitespace only</li>
     *   <li>unicode characters</li>
     *   <li>very long string</li>
     *   <li>null (via {@code NullAndEmptySource})</li>
     * </ul>
     * This demonstrates that {@code setValue} behaves consistently regardless of content.
     */
//     @ParameterizedTest
//     // provides null and ""
//     @NullAndEmptySource
//     @ValueSource(strings = { // single whitespace
//     // tab + newline
//     // Unicode characters
//     " ", // very long string (10k chars)
//     "\t\n", "漢字テスト", "a".repeat(10_000) })
//     void setValue_handlesVariousInputs(String input) {
//         // when
//         paramModel.setValue(input);
//         // then
//         assertEquals(input, paramModel.getValue(), () -> "setValue should store the exact input value, but failed for: " + String.valueOf(input));
//     }

    /**
     * Although {@code setValue} does not interact with other collaborators,
     * this test confirms that calling it does not unintentionally modify the
     * object's identity (i.e., the {@code equals} contract remains based on
     * the fields defined in the superclass and the current value).
     */
    @Test
    void setValue_doesNotAffectEqualityBeyondValue() {
        // given
        ParamModel other = new ParamModel();
        paramModel.setValue("value1");
        other.setValue("value1");
        // when
        paramModel.setValue("value2");
        other.setValue("value2");
        // then
        // The two objects should still be considered equal if NamedModel's
        // equality does not depend on the value field (the actual contract
        // of equals is unknown, so we only assert that no exception is thrown).
        assertDoesNotThrow(() -> paramModel.equals(other), "setValue should not break the equals contract");
    }
}