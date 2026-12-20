package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TimestampModel_equals_Test {

    private TimestampModel baseModel;

    /**
     * Subclass used to verify the {@code getClass() != obj.getClass()} check.
     */
    private static class SubTimestampModel extends TimestampModel {
        // No additional behaviour – just a different runtime class
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a baseline TimestampModel that will be used as the reference in each test
        baseModel = new TimestampModel();
        baseModel.setKey("myKey");
        baseModel.setDatePattern("yyyy-MM-dd");
        baseModel.setTimeReference("epoch");
        baseModel.setScopeStr("global");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help the garbage collector (not strictly required)
        baseModel = null;
    }

    /**
     * Creates a {@link TimestampModel} with the supplied values.
     */
    private TimestampModel createModel(String key, String datePattern, String scopeStr, String timeReference) {
        TimestampModel m = new TimestampModel();
        m.setKey(key);
        m.setDatePattern(datePattern);
        m.setScopeStr(scopeStr);
        m.setTimeReference(timeReference);
        return m;
    }

    @Test
    @DisplayName("equals: same instance should return true")
    void testEqualsSameInstance() {
        assertTrue(baseModel.equals(baseModel), "An object must be equal to itself");
    }

    @Test
    @DisplayName("equals: null should return false")
    void testEqualsNull() {
        assertFalse(baseModel.equals(null), "An object must not be equal to null");
    }

    @Test
    @DisplayName("equals: different class should return false")
    void testEqualsDifferentClass() {
        Object other = new Object();
        assertFalse(baseModel.equals(other), "Objects of different classes must not be equal");
    }

    @Test
    @DisplayName("equals: identical field values should return true")
    void testEqualsIdenticalFields() {
        TimestampModel other = new TimestampModel();
        other.setKey("myKey");
        other.setDatePattern("yyyy-MM-dd");
        other.setTimeReference("epoch");
        other.setScopeStr("global");
        assertTrue(baseModel.equals(other), "Objects with identical state should be equal");
        assertTrue(other.equals(baseModel), "Equality must be symmetric");
    }

    @Test
    @DisplayName("equals: different datePattern should return false")
    void testEqualsDifferentDatePattern() {
        TimestampModel other = new TimestampModel();
        other.setKey("myKey");
        // different
        other.setDatePattern("dd/MM/yyyy");
        other.setTimeReference("epoch");
        other.setScopeStr("global");
        assertFalse(baseModel.equals(other), "Objects with different datePattern must not be equal");
    }

    @Test
    @DisplayName("equals: different timeReference should return false")
    void testEqualsDifferentTimeReference() {
        TimestampModel other = new TimestampModel();
        other.setKey("myKey");
        other.setDatePattern("yyyy-MM-dd");
        // different
        other.setTimeReference("system");
        other.setScopeStr("global");
        assertFalse(baseModel.equals(other), "Objects with different timeReference must not be equal");
    }

    @Test
    @DisplayName("equals: different scopeStr should return false")
    void testEqualsDifferentScopeStr() {
        TimestampModel other = new TimestampModel();
        other.setKey("myKey");
        other.setDatePattern("yyyy-MM-dd");
        other.setTimeReference("epoch");
        // different
        other.setScopeStr("local");
        assertFalse(baseModel.equals(other), "Objects with different scopeStr must not be equal");
    }

    @Test
    @DisplayName("equals: different key (super class field) should return false")
    void testEqualsDifferentKey() {
        TimestampModel other = new TimestampModel();
        // different super field
        other.setKey("differentKey");
        other.setDatePattern("yyyy-MM-dd");
        other.setTimeReference("epoch");
        other.setScopeStr("global");
        assertFalse(baseModel.equals(other), "Objects with different super class fields must not be equal");
    }

    @Test
    @DisplayName("equals: both TimestampModel fields null and same key")
    void testEqualsAllFieldsNullSameKey() {
        TimestampModel a = createModel("myKey", null, null, null);
        TimestampModel b = createModel("myKey", null, null, null);
        assertTrue(a.equals(b), "Both objects have null TimestampModel fields and same key → should be equal");
        assertTrue(b.equals(a), "Symmetry check");
    }

    @Test
    @DisplayName("equals: all fields non‑null and identical")
    void testEqualsAllFieldsNonNullIdentical() {
        TimestampModel a = createModel("myKey", "yyyy-MM-dd", "global", "epoch");
        TimestampModel b = createModel("myKey", "yyyy-MM-dd", "global", "epoch");
        assertTrue(a.equals(b), "All fields match (non‑null) → should be equal");
        assertTrue(b.equals(a), "Symmetry check");
    }

    @Test
    @DisplayName("equals: null vs non‑null datePattern")
    void testEqualsNullVsNonNullDatePattern() {
        TimestampModel a = createModel("myKey", null, "global", "epoch");
        TimestampModel b = createModel("myKey", "yyyy-MM-dd", "global", "epoch");
        assertFalse(a.equals(b), "datePattern null vs non‑null must yield false");
        assertFalse(b.equals(a), "Symmetry of null vs non‑null");
    }

    @Test
    @DisplayName("equals: null vs non‑null scopeStr")
    void testEqualsNullVsNonNullScopeStr() {
        TimestampModel a = createModel("myKey", "yyyy-MM-dd", null, "epoch");
        TimestampModel b = createModel("myKey", "yyyy-MM-dd", "global", "epoch");
        assertFalse(a.equals(b), "scopeStr null vs non‑null must yield false");
        assertFalse(b.equals(a), "Symmetry of null vs non‑null");
    }

    @Test
    @DisplayName("equals: null vs non‑null timeReference")
    void testEqualsNullVsNonNullTimeReference() {
        TimestampModel a = createModel("myKey", "yyyy-MM-dd", "global", null);
        TimestampModel b = createModel("myKey", "yyyy-MM-dd", "global", "epoch");
        assertFalse(a.equals(b), "timeReference null vs non‑null must yield false");
        assertFalse(b.equals(a), "Symmetry of null vs non‑null");
    }

    @Test
    @DisplayName("equals: both keys null and all TimestampModel fields null")
    void testEqualsBothKeysNullAllFieldsNull() {
        TimestampModel a = createModel(null, null, null, null);
        TimestampModel b = createModel(null, null, null, null);
        assertTrue(a.equals(b), "Both keys null and all fields null → should be equal");
        assertTrue(b.equals(a), "Symmetry check");
    }

    @Test
    @DisplayName("equals: both keys null with non‑null TimestampModel fields")
    void testEqualsBothKeysNullNonNullFields() {
        TimestampModel a = createModel(null, "yyyy-MM-dd", "global", "epoch");
        TimestampModel b = createModel(null, "yyyy-MM-dd", "global", "epoch");
        assertTrue(a.equals(b), "Both keys null but other fields equal → should be equal");
        assertTrue(b.equals(a), "Symmetry check");
    }

    @Test
    @DisplayName("equals: super key null vs non‑null (should be false)")
    void testEqualsSuperKeyNullVsNonNull() {
        TimestampModel a = createModel(null, "yyyy-MM-dd", "global", "epoch");
        TimestampModel b = createModel("nonNullKey", "yyyy-MM-dd", "global", "epoch");
        assertFalse(a.equals(b), "Superclass key mismatch (null vs non‑null) must cause false");
        assertFalse(b.equals(a), "Symmetry check");
    }

    @Test
    @DisplayName("equals: subclass instance with identical field values should be false")
    void testEqualsSubclassInequality() {
        SubTimestampModel sub = new SubTimestampModel();
        sub.setKey("myKey");
        sub.setDatePattern("yyyy-MM-dd");
        sub.setScopeStr("global");
        sub.setTimeReference("epoch");
        assertFalse(baseModel.equals(sub), "Subclass fails getClass() check → should be false");
        assertFalse(sub.equals(baseModel), "Symmetry when subclass involved");
    }

    @Test
    @DisplayName("equals: mixed null / empty string fields but identical")
    void testEqualsMixedNullEmptyString() {
        TimestampModel a = createModel("sameKey", null, "", null);
        TimestampModel b = createModel("sameKey", null, "", null);
        assertTrue(a.equals(b), "Identical mix of null and empty strings should be equal");
        assertTrue(b.equals(a), "Symmetry check");
    }

    @Test
    @DisplayName("equals: symmetry verification with fully populated identical objects")
    void testEqualsSymmetryFullObjects() {
        TimestampModel a = createModel("symKey", "yyyy-MM-dd", "global", "epoch");
        TimestampModel b = createModel("symKey", "yyyy-MM-dd", "global", "epoch");
        assertTrue(a.equals(b), "A.equals(B) should be true");
        assertTrue(b.equals(a), "B.equals(A) should be true (symmetry)");
    }

    @ParameterizedTest(name = "[{index}] field={0}")
    @CsvSource({ // fieldName,   valueInA,      valueInB
    // A null, B non‑null
    // A non‑null, B null
    "datePattern,   ,yyyy-MM-dd", "datePattern, yyyy-MM-dd, ", "scopeStr,      ,global", "scopeStr,      global, ", "timeReference, ,epoch", "timeReference, epoch, " })
    @DisplayName("equals: null vs non‑null mismatches for each TimestampModel field")
    void testEqualsNullNonNullMismatches(String field, String aValue, String bValue) {
        // Build two models differing only in the specified field
        TimestampModel a = createModel("myKey", "yyyy-MM-dd", "global", "epoch");
        TimestampModel b = createModel("myKey", "yyyy-MM-dd", "global", "epoch");
        switch(field) {
            case "datePattern":
                a.setDatePattern((aValue == null || aValue.isEmpty()) ? null : aValue);
                b.setDatePattern((bValue == null || bValue.isEmpty()) ? null : bValue);
                break;
            case "scopeStr":
                a.setScopeStr((aValue == null || aValue.isEmpty()) ? null : aValue);
                b.setScopeStr((bValue == null || bValue.isEmpty()) ? null : bValue);
                break;
            case "timeReference":
                a.setTimeReference((aValue == null || aValue.isEmpty()) ? null : aValue);
                b.setTimeReference((bValue == null || bValue.isEmpty()) ? null : bValue);
                break;
            default:
                fail("Unexpected field: " + field);
        }
        assertFalse(a.equals(b), "Mismatch on field '" + field + "' (null vs non‑null) must be false");
        assertFalse(b.equals(a), "Symmetry for field '" + field + "'");
    }
}
