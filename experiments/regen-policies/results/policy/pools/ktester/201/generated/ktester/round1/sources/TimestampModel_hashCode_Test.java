package ch.qos.logback.core.model;

import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class TimestampModel_hashCode_Test extends NamedModel {

    private TimestampModel modelA;

    private TimestampModel modelB;

    private String datePattern;

    private String scopeStr;

    private String timeReference;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh pair of instances
        modelA = new TimestampModel();
        modelB = new TimestampModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        modelA = null;
        modelB = null;
    }

    /**
     * Helper that populates both models with identical values.
     */
    private void populateIdenticalValues() {
        // Assuming the key is part of the super class state that influences super.hashCode()
        modelA.setKey("shared-key");
        modelB.setKey("shared-key");
        modelA.setDatePattern("yyyy-MM-dd");
        modelB.setDatePattern("yyyy-MM-dd");
        modelA.setScopeStr("global");
        modelB.setScopeStr("global");
        modelA.setTimeReference("epoch");
        modelB.setTimeReference("epoch");
    }

    /**
     * Populates a model with the given values. {@code key} corresponds to the
     * {@code name} field of the superclass {@link NamedModel}.
     */
    private void setAll(TimestampModel m, String key, String datePattern, String scopeStr, String timeReference) {
        if (key != null) {
            m.setKey(key);
        }
        m.setDatePattern(datePattern);
        m.setScopeStr(scopeStr);
        m.setTimeReference(timeReference);
    }

    /**
     * Computes the expected hash code using the same algorithm as the
     * implementation, but obtains the superclass hash via reflection.
     */
    private int computeExpectedHash(TimestampModel model) throws Exception {
        // invoke super.hashCode()
        Method superHash = TimestampModel.class.getSuperclass().getDeclaredMethod("hashCode");
        superHash.setAccessible(true);
        int result = (int) superHash.invoke(model);
        // combine with the three TimestampModel fields exactly as the real class does
        result = 31 * result + (model.getDatePattern() != null ? model.getDatePattern().hashCode() : 0);
        result = 31 * result + (model.getScopeStr() != null ? model.getScopeStr().hashCode() : 0);
        result = 31 * result + (model.getTimeReference() != null ? model.getTimeReference().hashCode() : 0);
        return result;
    }

    private static Stream<Arguments> mixedNullNonNullProvider() {
        return Stream.of(Arguments.of("Only scopeStr is null", "mixed1", "HH:mm:ss", null, "system"), Arguments.of("datePattern and timeReference are null", "mixed2", null, "local", null));
    }

    public String getDatePattern() {
        return datePattern;
    }

    public void setDatePattern(String datePattern) {
        this.datePattern = datePattern;
    }

    public String getScopeStr() {
        return scopeStr;
    }

    public void setScopeStr(String scopeStr) {
        this.scopeStr = scopeStr;
    }

    public String getTimeReference() {
        return timeReference;
    }

    public void setTimeReference(String timeReference) {
        this.timeReference = timeReference;
    }

    @Test
    void hashCode_sameState_shouldBeEqual() {
        populateIdenticalValues();
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        assertEquals(hashA, hashB, "Hash codes must be equal when all relevant fields match");
    }

    @Test
    void hashCode_differentDatePattern_shouldNotBeEqual() {
        populateIdenticalValues();
        modelB.setDatePattern("MM/dd/yyyy");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Hash codes should differ when datePattern differs");
    }

    @Test
    void hashCode_differentScopeStr_shouldNotBeEqual() {
        populateIdenticalValues();
        modelB.setScopeStr("local");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Hash codes should differ when scopeStr differs");
    }

    @Test
    void hashCode_differentTimeReference_shouldNotBeEqual() {
        populateIdenticalValues();
        modelB.setTimeReference("system");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Hash codes should differ when timeReference differs");
    }

    @Test
    void hashCode_consistency_multipleCalls_shouldReturnSameValue() {
        populateIdenticalValues();
        int first = modelA.hashCode();
        int second = modelA.hashCode();
        int third = modelA.hashCode();
        assertEquals(first, second, "Hash code must be consistent across calls");
        assertEquals(second, third, "Hash code must be consistent across calls");
    }

    /**
     * 1. All fields null – expect 31 * super.hashCode()
     */
    @Test
    void hashCode_allFieldsNull() throws Exception {
        setAll(modelA, null, null, null, null);
        int expected = computeExpectedHash(modelA);
        assertEquals(expected, modelA.hashCode(), "When all TimestampModel fields are null the hash should be 31³ * super.hashCode()");
    }

    /**
     * 2. All fields non‑null – verify full formula
     */
    @Test
    void hashCode_allFieldsNonNull() throws Exception {
        setAll(modelA, "myName", "yyyy-MM-dd", "global", "epoch");
        int expected = computeExpectedHash(modelA);
        assertEquals(expected, modelA.hashCode(), "Hash should combine super hash with non‑null fields");
    }

    /**
     * 3. Mixed null / non‑null (two cases)
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("mixedNullNonNullProvider")
    void hashCode_mixedNullNonNull(String description, String key, String datePattern, String scopeStr, String timeReference) throws Exception {
        setAll(modelA, key, datePattern, scopeStr, timeReference);
        int expected = computeExpectedHash(modelA);
        assertEquals(expected, modelA.hashCode(), description);
    }

    /**
     * 4. Equality contract – equal objects must have equal hash codes
     */
    @Test
    void hashCode_equalityContract_equalObjects() {
        setAll(modelA, "sameName", "pattern", "scope", "ref");
        setAll(modelB, "sameName", "pattern", "scope", "ref");
        assertEquals(modelA.hashCode(), modelB.hashCode(), "Equal objects must produce identical hash codes");
    }

    /**
     * 5. Equality contract – unequal objects (different superclass field)
     */
    @Test
    void hashCode_inequalityContract_differentSuperField() {
        setAll(modelA, "nameA", "patternA", "scopeA", "refA");
        setAll(modelB, "nameB", "patternA", "scopeA", "refA");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Objects differing in superclass field should have different hash codes");
    }

    /**
     * 6. Equality contract – unequal objects (different datePattern)
     */
    @Test
    void hashCode_inequalityContract_differentDatePattern() {
        setAll(modelA, "sameName", "pattern1", "scope", "ref");
        setAll(modelB, "sameName", "pattern2", "scope", "ref");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Objects differing in datePattern should have different hash codes");
    }

    /**
     * 7. Determinism – repeated invocations on the same instance
     */
    @Test
    void hashCode_determinism_multipleInvocations() {
        setAll(modelA, "stable", "yyyy/MM/dd", "session", "now");
        int first = modelA.hashCode();
        int second = modelA.hashCode();
        int third = modelA.hashCode();
        assertEquals(first, second);
        assertEquals(second, third);
    }

    /**
     * 8. Empty string fields
     */
    @Test
    void hashCode_allEmptyStrings() throws Exception {
        setAll(modelA, "", "", "", "");
        int expected = computeExpectedHash(modelA);
        assertEquals(expected, modelA.hashCode(), "Empty strings should be treated like any other non‑null value");
    }

    /**
     * 9. Unicode characters
     */
    @Test
    void hashCode_unicodeCharacters() throws Exception {
        setAll(modelA, "ユニコード", "yyyy‑MM‑dd", "范围", "시간");
        int expected = computeExpectedHash(modelA);
        assertEquals(expected, modelA.hashCode(), "Unicode characters must be handled correctly");
    }

    /**
     * 10. Order sensitivity – swapping datePattern and scopeStr
     */
    @Test
    void hashCode_orderSensitivity() {
        setAll(modelA, "orderTest", "first", "second", "third");
        setAll(modelB, "orderTest", "second", "first", "third");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Hash calculation must be order‑sensitive");
    }

    /**
     * 11. Hash changes after field mutation
     */
    @Test
    void hashCode_changesAfterMutation() {
        setAll(modelA, "mutable", "initial", "scope", "ref");
        int before = modelA.hashCode();
        // mutate a field
        modelA.setDatePattern("changed");
        int after = modelA.hashCode();
        assertNotEquals(before, after, "Hash code must change after mutating a contributing field");
    }

    /**
     * 12. Null name (superclass field) with non‑null TimestampModel fields
     */
    @Test
    void hashCode_nullNameNonNullFields() throws Exception {
        setAll(modelA, null, "pattern", "scope", "ref");
        int expected = computeExpectedHash(modelA);
        assertEquals(expected, modelA.hashCode(), "A null superclass field must not break the hash calculation");
    }

    /**
     * 13. Very long strings (≈1000 chars)
     */
    @Test
    void hashCode_veryLongStrings() throws Exception {
        String longStr = "a".repeat(1000);
        setAll(modelA, "longName", longStr, longStr, longStr);
        int expected = computeExpectedHash(modelA);
        assertEquals(expected, modelA.hashCode(), "Hash code should handle very long string inputs without error");
    }
}
