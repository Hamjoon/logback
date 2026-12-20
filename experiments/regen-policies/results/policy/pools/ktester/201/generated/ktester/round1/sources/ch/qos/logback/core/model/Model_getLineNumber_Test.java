import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Model_getLineNumber_Test {

    /**
     * Instance of the class under test.
     */
//     private Model model;

    /**
     * Helper subclass that exposes the protected {@code makeNewInstance} method.
     */
//     class TestableModel extends Model {

//         Model newInstance() {
//             return super.makeNewInstance();
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test
//         model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly necessary)
        model = null;
    }

    @Test
    @DisplayName("Default line number should be 0")
    void defaultLineNumber_isZero() {
        // Given: a newly created Model (handled by @BeforeEach)
        // When: we retrieve its line number
        int lineNumber = model.getLineNumber();
        // Then: the default value must be 0 (Java's default for int fields)
        assertEquals(0, lineNumber, "A freshly instantiated Model should have lineNumber == 0");
    }

    @Test
    @DisplayName("Setter should correctly update line number")
    void setLineNumber_updatesValue() {
        // Given
        int expected = 123;
        // When
        model.setLineNumber(expected);
        int actual = model.getLineNumber();
        // Then
        assertEquals(expected, actual, "Model.getLineNumber() must return the value set via setLineNumber()");
    }

    @Test
    @DisplayName("Negative line numbers are stored unchanged")
    void setNegativeLineNumber_isPreserved() {
        // Given
        int expected = -42;
        // When
        model.setLineNumber(expected);
        int actual = model.getLineNumber();
        // Then
        assertEquals(expected, actual, "Model should preserve negative line numbers as provided");
    }

    @ParameterizedTest(name = "setLineNumber({0}) stores the exact value")
    @ValueSource(ints = { 0, 42, Integer.MAX_VALUE, Integer.MIN_VALUE })
    @DisplayName("Various integer values are stored and retrieved unchanged")
    void setVariousLineNumbers_arePreserved(int value) {
        // When
        model.setLineNumber(value);
        int actual = model.getLineNumber();
        // Then
        assertEquals(value, actual, "Model should return the exact line number that was set");
    }

//     @Test
//     @DisplayName("Duplicate model retains line number")
//     void duplicate_retainsLineNumber() {
//         // Given
//         int expected = 123;
//         model.setLineNumber(expected);
//         // When
//         Model copy = Model.duplicate(model);
//         // Then
//         assertNotNull(copy, "duplicate should not return null");
//         assertEquals(expected, copy.getLineNumber(), "Duplicated Model must retain the original line number");
//     }

//     @Test
//     @DisplayName("Line number after resetForReuse returns to default (0)")
//     void resetForReuse_clearsLineNumber() {
//         // Given a non‑default line number
//         model.setLineNumber(99);
//         // When resetForReuse is invoked via reflection (method is not public)
//         try {
//             java.lang.reflect.Method m = Model.class.getDeclaredMethod("resetForReuse");
//             m.setAccessible(true);
//             m.invoke(model);
//         } catch (Exception e) {
//             fail("Failed to invoke resetForReuse via reflection", e);
//         }
//         // Then the line number should be back to its default value
//         assertEquals(0, model.getLineNumber(), "resetForReuse should reset lineNumber to its default value (0)");
//     }

    @Test
    @DisplayName("deepMarkAsSkipped does not modify line number")
    void deepMarkAsSkipped_doesNotAffectLineNumber() {
        // Given
        int expected = 77;
        model.setLineNumber(expected);
        // When
        model.deepMarkAsSkipped();
        // Then
        assertEquals(expected, model.getLineNumber(), "deepMarkAsSkipped must leave lineNumber unchanged");
    }

//     @Test
//     @DisplayName("Parent line number unaffected by child's line number")
//     void parentLineNumberUnaffectedByChild() {
//         // Given a parent and a child model with distinct line numbers
//         Model parent = new Model();
//         parent.setLineNumber(55);
//         Model child = new Model();
//         child.setLineNumber(10);
//         parent.addSubModel(child);
//         // When we query the parent's line number
//         int parentLine = parent.getLineNumber();
//         // Then it must stay as the value set on the parent
//         assertEquals(55, parentLine, "Adding a sub‑model must not change the parent’s lineNumber");
//     }

//     @Test
//     @DisplayName("Duplicate retains line numbers of nested sub‑models")
//     void duplicateNestedSubModel_retainsLineNumbers() {
//         // Build a model hierarchy
//         Model root = new Model();
//         root.setLineNumber(33);
//         Model child = new Model();
//         child.setLineNumber(99);
//         root.addSubModel(child);
//         // Duplicate the hierarchy
//         Model rootCopy = Model.duplicate(root);
//         // Verify root line number
//         assertEquals(33, rootCopy.getLineNumber(), "Root of duplicated model must keep original lineNumber");
//         // Verify child line number
//         assertEquals(1, rootCopy.getSubModels().size(), "Duplicated model should contain exactly one sub‑model");
//         Model childCopy = rootCopy.getSubModels().get(0);
//         assertEquals(99, childCopy.getLineNumber(), "Duplicated sub‑model must retain its original lineNumber");
//     }

//     @Test
//     @DisplayName("makeNewInstance creates a fresh Model with default line number")
//     void makeNewInstance_startsWithDefaultLineNumber() {
//         // Expose the protected makeNewInstance via a test subclass
//         TestableModel testable = new TestableModel();
//         Model fresh = testable.newInstance();
//         assertNotNull(fresh, "makeNewInstance should produce a non‑null Model");
//         assertEquals(0, fresh.getLineNumber(), "A newly created Model via makeNewInstance must have lineNumber == 0");
//     }

//     @Test
//     @DisplayName("Calling getLineNumber on a null reference throws NullPointerException")
//     void nullReference_throwsNPE() {
//         Model nullModel = null;
//         assertThrows(NullPointerException.class, nullModel::getLineNumber, "Invoking getLineNumber on a null Model should throw NullPointerException");
//     }
}