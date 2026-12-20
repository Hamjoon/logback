package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class TimestampModel_hashCode_Test {

    private TimestampModel modelA;

    private TimestampModel modelB;

    @BeforeEach
    void setupBeforeEach() {
        modelA = new TimestampModel();
        modelB = new TimestampModel();
        // Initialise common values – these are the values that make the
        // two objects logically equal (including the key defined in the
        // superclass NamedModel).
        modelA.setKey("myKey");
        modelB.setKey("myKey");
        modelA.setDatePattern("yyyy-MM-dd");
        modelB.setDatePattern("yyyy-MM-dd");
        modelA.setScopeStr("someScope");
        modelB.setScopeStr("someScope");
        modelA.setTimeReference("now");
        modelB.setTimeReference("now");
    }

    /**
     * Helper that creates a {@link TimestampModel} and sets the supplied
     * parameters (any of which may be {@code null}).
     */
    private TimestampModel buildModel(String key, String datePattern, String scopeStr, String timeReference) {
        TimestampModel m = new TimestampModel();
        m.setKey(key);
        m.setDatePattern(datePattern);
        m.setScopeStr(scopeStr);
        m.setTimeReference(timeReference);
        return m;
    }

    static Stream<Arguments> allNullFieldsProvider() {
        // Expected hash = 30 752 as documented in the JSON case.
        return Stream.of(Arguments.of(null, null, null, null, 30752));
    }

    static Stream<Arguments> keyOnlyNonNullProvider() {
        // Expected hash = 34 069 as documented.
        return Stream.of(Arguments.of("k", null, null, null, 34069));
    }

    static Stream<Arguments> datePatternOnlyNonNullProvider() {
        // Expected hash = 3 117 484 as documented.
        return Stream.of(Arguments.of(null, "dp", null, null, 3117484));
    }

    static Stream<Arguments> allFieldsNonNullProvider() {
        // Expected hash = 3 238 095 as documented.
        return Stream.of(Arguments.of("k", "dp", "sc", "tr", 3238095));
    }

    @Test
    void hashCode_sameState_shouldBeEqual() {
        // Given: modelA and modelB have identical state (setup in @BeforeEach)
        // When:
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        // Then:
        assertEquals(hashA, hashB, "Hash codes must be equal for objects with identical state");
    }

    @Test
    void hashCode_differentDatePattern_shouldDiffer() {
        // Given: change only the datePattern of modelB
        modelB.setDatePattern("dd/MM/yyyy");
        // When:
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        // Then:
        assertNotEquals(hashA, hashB, "Hash codes should differ when datePattern differs");
    }

    @Test
    void hashCode_differentScopeStr_shouldDiffer() {
        // Given: change only the scopeStr of modelB
        modelB.setScopeStr("otherScope");
        // When:
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        // Then:
        assertNotEquals(hashA, hashB, "Hash codes should differ when scopeStr differs");
    }

    @Test
    void hashCode_differentTimeReference_shouldDiffer() {
        // Given: change only the timeReference of modelB
        modelB.setTimeReference("epoch");
        // When:
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        // Then:
        assertNotEquals(hashA, hashB, "Hash codes should differ when timeReference differs");
    }

    @Test
    void hashCode_nullFields_shouldIncludeSuperHash() {
        // Given: all TimestampModel‑specific fields are null
        modelA.setDatePattern(null);
        modelA.setScopeStr(null);
        modelA.setTimeReference(null);
        modelB.setDatePattern(null);
        modelB.setScopeStr(null);
        modelB.setTimeReference(null);
        // When:
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        // Then: they must still be equal because the super hash (based on the key)
        // is part of the calculation.
        assertEquals(hashA, hashB, "Hash codes must be equal when all custom fields are null but super state is equal");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] all fields null → expected hash {1}")
    @MethodSource("allNullFieldsProvider")
    void hashCode_allNullFields(String key, String datePattern, String scopeStr, String timeReference, int expectedHash) {
        TimestampModel model = buildModel(key, datePattern, scopeStr, timeReference);
        assertEquals(expectedHash, model.hashCode(), "Hash code does not match the expected value when all fields are null");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] only key non‑null → expected hash {4}")
    @MethodSource("keyOnlyNonNullProvider")
    void hashCode_keyOnlyNonNull(String key, String datePattern, String scopeStr, String timeReference, int expectedHash) {
        TimestampModel model = buildModel(key, datePattern, scopeStr, timeReference);
        assertEquals(expectedHash, model.hashCode(), "Hash code does not match the expected value when only the key is non‑null");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] only datePattern non‑null → expected hash {4}")
    @MethodSource("datePatternOnlyNonNullProvider")
    void hashCode_datePatternOnlyNonNull(String key, String datePattern, String scopeStr, String timeReference, int expectedHash) {
        TimestampModel model = buildModel(key, datePattern, scopeStr, timeReference);
        assertEquals(expectedHash, model.hashCode(), "Hash code does not match the expected value when only datePattern is non‑null");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] all fields non‑null → expected hash {4}")
    @MethodSource("allFieldsNonNullProvider")
    void hashCode_allFieldsNonNull(String key, String datePattern, String scopeStr, String timeReference, int expectedHash) {
        TimestampModel model = buildModel(key, datePattern, scopeStr, timeReference);
        assertEquals(expectedHash, model.hashCode(), "Hash code does not match the expected value when all fields are non‑null");
    }

    // -----------------------------------------------------------------
    @Test
    void hashCode_consistency_multipleCallsReturnSameValue() {
        // Given: a model with known state
        TimestampModel model = buildModel("k", "dp", "sc", "tr");
        int first = model.hashCode();
        int second = model.hashCode();
        int third = model.hashCode();
        // Then: all invocations must return the identical integer
        assertEquals(first, second, "Second hashCode call returned a different value");
        assertEquals(first, third, "Third hashCode call returned a different value");
    }

    // -----------------------------------------------------------------
    @Test
    void hashCode_equalityContract_identicalObjectsSameHash() {
        // Given: two distinct instances with identical field values
        TimestampModel first = buildModel("k", "dp", "sc", "tr");
        TimestampModel second = buildModel("k", "dp", "sc", "tr");
        // When:
        int hashFirst = first.hashCode();
        int hashSecond = second.hashCode();
        // Then: hash codes must be equal, reinforcing the equals‑hashCode contract
        assertEquals(hashFirst, hashSecond, "Two equal TimestampModel instances must produce the same hash code");
    }

    // -----------------------------------------------------------------
    @Test
    void hashCode_mutabilityEffect_hashChangesAfterFieldModification() {
        // Given: a model with an initial state
        TimestampModel model = buildModel("k", "dp", "sc", "tr");
        int originalHash = model.hashCode();
        // When: mutate the datePattern field
        model.setDatePattern("dp2");
        int mutatedHash = model.hashCode();
        // Then: the hash must differ from the original value
        assertNotEquals(originalHash, mutatedHash, "Hash code must change after mutating a field that participates in its calculation");
    }
}
