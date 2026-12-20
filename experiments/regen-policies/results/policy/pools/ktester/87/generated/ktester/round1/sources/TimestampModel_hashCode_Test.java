package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.function.Consumer;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimestampModel_hashCode_Test {

    private TimestampModel modelA;

    private TimestampModel modelB;

    @BeforeEach
    void setupBeforeEach() {
        // Create two fresh instances with identical state
        modelA = new TimestampModel();
        modelA.setKey("myKey");
        modelA.setDatePattern("yyyy-MM-dd");
        modelA.setScopeStr("global");
        modelA.setTimeReference("now");
        modelB = new TimestampModel();
        modelB.setKey("myKey");
        modelB.setDatePattern("yyyy-MM-dd");
        modelB.setScopeStr("global");
        modelB.setTimeReference("now");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly necessary)
        modelA = null;
        modelB = null;
    }

    /**
     * Supplies the different field‑mutation scenarios for the parameterized test above.
     *
     * @return a stream of arguments: description + mutator
     */
    static Stream<Arguments> fieldChangeProvider() {
        return Stream.of(arguments("datePattern change", (Consumer<TimestampModel>) m -> m.setDatePattern("MM/dd/yyyy")), arguments("scopeStr change", (Consumer<TimestampModel>) m -> m.setScopeStr("local")), arguments("timeReference change", (Consumer<TimestampModel>) m -> m.setTimeReference("epoch")), arguments("key (super class) change", (Consumer<TimestampModel>) m -> m.setKey("differentKey")));
    }

    @Test
    void hashCode_isConsistentAcrossMultipleCalls() {
        int first = modelA.hashCode();
        int second = modelA.hashCode();
        int third = modelA.hashCode();
        assertEquals(first, second, "hashCode should be consistent across multiple invocations");
        assertEquals(first, third, "hashCode should be consistent across multiple invocations");
    }

    @Test
    void hashCode_isEqualForObjectsWithSameState() {
        // modelA and modelB have identical field values
        assertEquals(modelA, modelB, "Objects with the same state should be equal");
        assertEquals(modelA.hashCode(), modelB.hashCode(), "Equal objects must have identical hashCodes");
    }

    @Test
    void hashCode_differsWhenDatePatternChanges() {
        // change only datePattern
        modelB.setDatePattern("MM/dd/yyyy");
        assertNotEquals(modelA, modelB, "Objects should not be equal after changing datePattern");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "hashCode should change when datePattern changes");
    }

    @Test
    void hashCode_differsWhenScopeStrChanges() {
        // change only scopeStr
        modelB.setScopeStr("local");
        assertNotEquals(modelA, modelB, "Objects should not be equal after changing scopeStr");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "hashCode should change when scopeStr changes");
    }

    @Test
    void hashCode_differsWhenTimeReferenceChanges() {
        // change only timeReference
        modelB.setTimeReference("epoch");
        assertNotEquals(modelA, modelB, "Objects should not be equal after changing timeReference");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "hashCode should change when timeReference changes");
    }

    @Test
    void hashCode_differsWhenSuperKeyChanges() {
        // change super class field
        modelB.setKey("differentKey");
        assertNotEquals(modelA, modelB, "Objects should not be equal after changing super key");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "hashCode should incorporate super.hashCode() and change when key changes");
    }

    /**
     * Parameterized test that verifies the hash code changes when any of the
     * fields that participate in the calculation are modified.
     *
     * @param description a short description used for the test name
     * @param modifier    a lambda that mutates the second instance
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("fieldChangeProvider")
    void hashCode_differsWhenSpecificFieldChanges(String description, Consumer<TimestampModel> modifier) {
        // Arrange – two identical objects
        TimestampModel original = new TimestampModel();
        original.setKey("myKey");
        original.setDatePattern("yyyy-MM-dd");
        original.setScopeStr("global");
        original.setTimeReference("now");
        TimestampModel changed = new TimestampModel();
        changed.setKey("myKey");
        changed.setDatePattern("yyyy-MM-dd");
        changed.setScopeStr("global");
        changed.setTimeReference("now");
        // Act – apply the field‑specific mutation
        modifier.accept(changed);
        // Assert – objects are no longer equal and hash codes differ
        assertNotEquals(original, changed, description + ": objects should not be equal after the change");
        assertNotEquals(original.hashCode(), changed.hashCode(), description + ": hashCode should differ after the change");
    }
}