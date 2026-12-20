package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Model_getLineNumber_Test {

    /**
     * Instance under test, created fresh for each test method.
     */
    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new Model before each test to guarantee isolation
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        model = null;
    }

    /**
     * Data provider for {@link #setVariousLineNumbers_thenGetLineNumber_returnsSameValue(int)}
     */
    private static Stream<Integer> lineNumberValuesProvider() {
        return Stream.of(// positive
        42, // explicit zero
        0, // negative
        -5, // max int, checks overflow handling
        Integer.MAX_VALUE);
    }

    @Test
    @DisplayName("Default line number should be 0")
    void defaultLineNumber_isZero() {
        // Given a freshly constructed Model (no line number set)
        // When we query the line number
        int actual = model.getLineNumber();
        // Then it should be the Java default for int, i.e., 0
        assertEquals(0, actual, "A newly created Model must report line number 0");
    }

    @Test
    @DisplayName("Setter and getter for line number work together")
    void setLineNumber_thenGetLineNumber_returnsSameValue() {
        // Given a specific line number
        int expected = 123;
        // When we set it
        model.setLineNumber(expected);
        // Then the getter must return the same value
        assertEquals(expected, model.getLineNumber(), "getLineNumber() should return the value previously set via setLineNumber()");
    }

    @Test
    @DisplayName("Line number remains unchanged after unrelated operations")
    void lineNumberUnaffectedByOtherModelMutations() {
        // Given a model with a known line number
        int initialLine = 7;
        model.setLineNumber(initialLine);
        // When we perform other public operations on the model
        model.setTag("sampleTag");
        model.addText("some body text");
        // Adding a sub‑model to ensure no side‑effects on the line number
        Model child = new Model();
        child.setLineNumber(99);
        model.addSubModel(child);
        // Then the original line number must stay the same
        assertEquals(initialLine, model.getLineNumber(), "Operations unrelated to line number must not modify its value");
    }

    /**
     * Parameterised test covering positive, zero, negative and max‑int values.
     * The JSON groups {@code setLineNumberPositive}, {@code setLineNumberZero},
     * {@code setLineNumberNegative} and {@code setLineNumberMaxInt} are merged
     * into a single data provider for brevity.
     */
    @ParameterizedTest(name = "[{index}] setLineNumber({0}) → getLineNumber() = {0}")
    @MethodSource("lineNumberValuesProvider")
    void setVariousLineNumbers_thenGetLineNumber_returnsSameValue(int lineNumber) {
        // When we set a specific line number
        model.setLineNumber(lineNumber);
        // Then the getter must return exactly that value
        assertEquals(lineNumber, model.getLineNumber(), () -> "Expected lineNumber to be " + lineNumber + " after setLineNumber");
    }

    @Test
    @DisplayName("Duplicate model receives original lineNumber and remains independent")
    void duplicateModelLineNumberIndependence() {
        // ---------------------------------------------------------
        // 1️⃣  Create original model and set its line number to 10
        // ---------------------------------------------------------
        Model original = new Model();
        original.setLineNumber(10);
        // ---------------------------------------------------------
        // 2️⃣  Duplicate the original model
        // ---------------------------------------------------------
        Model copy = Model.duplicate(original);
        // Verify that the duplicate initially mirrors the original's line number
        assertEquals(10, copy.getLineNumber(), "Duplicate should inherit the original's lineNumber at creation");
        // ---------------------------------------------------------
        // 3️⃣  Change the duplicate's line number to 20
        // ---------------------------------------------------------
        copy.setLineNumber(20);
        // ---------------------------------------------------------
        // 4️⃣  Ensure both models are now independent
        // ---------------------------------------------------------
        assertEquals(20, copy.getLineNumber(), "After modification, duplicate must return its new lineNumber");
        assertEquals(10, original.getLineNumber(), "Original model's lineNumber must stay unchanged after duplicate is modified");
    }

    @Test
    @DisplayName("Parent and child models maintain isolated line numbers")
    void subModelLineNumberIsolation() {
        // ---------------------------------------------------------
        // Parent model with lineNumber = 1
        // ---------------------------------------------------------
        Model parent = new Model();
        parent.setLineNumber(1);
        assertEquals(1, parent.getLineNumber(), "Parent should report its own lineNumber");
        // ---------------------------------------------------------
        // Child model with lineNumber = 2, added as a sub‑model
        // ---------------------------------------------------------
        Model child = new Model();
        child.setLineNumber(2);
        parent.addSubModel(child);
        // Verify child's line number is independent of the parent
        assertEquals(2, child.getLineNumber(), "Child should report its own lineNumber distinct from the parent");
        // Also ensure the parent's line number remains unchanged after adding the child
        assertEquals(1, parent.getLineNumber(), "Adding a sub‑model must not affect the parent's lineNumber");
    }
}