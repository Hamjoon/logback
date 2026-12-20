package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class TimestampModel_equals_Test {

    private TimestampModel baseModel;

    @BeforeEach
    void setupBeforeEach() {
        baseModel = new TimestampModel();
        // Populate fields that are part of the equality contract
        // from NamedModel
        baseModel.setKey("myKey");
        baseModel.setDatePattern("yyyy-MM-dd");
        baseModel.setScopeStr("someScope");
        baseModel.setTimeReference("now");
        baseModel = new TimestampModel();
        // fields defined in the super‑class NamedModel
        baseModel.setKey("myKey");
        // fields defined in TimestampModel
        baseModel.setDatePattern("yyyy-MM-dd");
        baseModel.setScopeStr("someScope");
        baseModel.setTimeReference("now");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance references
        baseModel = null;
    }

    /* --------------------------------------------------------------------- */
    private static TimestampModel model(String key, String datePattern, String scopeStr, String timeReference) {
        TimestampModel m = new TimestampModel();
        m.setKey(key);
        m.setDatePattern(datePattern);
        m.setScopeStr(scopeStr);
        m.setTimeReference(timeReference);
        return m;
    }

    static Stream<Arguments> referenceEqualityProvider() {
        return Stream.of(// same instance (first branch “this == obj”)
        Arguments.of("sameInstance", null, true), // null comparison (super.equals(null) → false)
        Arguments.of("null", null, false));
    }

    static Stream<Arguments> classTypeMismatchProvider() {
        return Stream.of(Arguments.of("differentClass", new Object()));
    }

    static Stream<Arguments> superEqualityFailureProvider() {
        TimestampModel other = // different key
        model(// different key
        "differentKey", "yyyy-MM-dd", "someScope", "now");
        return Stream.of(Arguments.of("differentSuperKey", other));
    }

    static Stream<Arguments> datePatternMismatchProvider() {
        TimestampModel other = model("myKey", "dd/MM/yyyy", "someScope", "now");
        return Stream.of(Arguments.of("differentDatePattern", other));
    }

    static Stream<Arguments> scopeStrMismatchProvider() {
        TimestampModel other = model("myKey", "yyyy-MM-dd", "otherScope", "now");
        return Stream.of(Arguments.of("differentScopeStr", other));
    }

    static Stream<Arguments> timeReferenceMismatchProvider() {
        TimestampModel other = model("myKey", "yyyy-MM-dd", "someScope", "future");
        return Stream.of(Arguments.of("differentTimeReference", other));
    }

    static Stream<Arguments> mixedNullFieldsProvider() {
        TimestampModel base = model("myKey", "yyyy-MM-dd", "someScope", "now");
        TimestampModel nullDatePattern = model("myKey", null, "someScope", "now");
        TimestampModel nullScopeStr = model("myKey", "yyyy-MM-dd", null, "now");
        TimestampModel nullTimeRef = model("myKey", "yyyy-MM-dd", "someScope", null);
        return Stream.of(// one side null datePattern
        Arguments.of("nullDatePatternVsNonNull", nullDatePattern, base, false), // one side null scopeStr
        Arguments.of("nullScopeStrVsNonNull", nullScopeStr, base, false), // one side null timeReference
        Arguments.of("nullTimeReferenceVsNonNull", nullTimeRef, base, false));
    }

    @Test
    void equals_isReflexive() {
        assertTrue(baseModel.equals(baseModel), "An object must be equal to itself");
    }

    @Test
    void equals_nullComparison_returnsFalse() {
        assertFalse(baseModel.equals(null), "Comparing with null must return false");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        Object other = new Object();
        assertFalse(baseModel.equals(other), "Objects of different classes must not be equal");
    }

    @Test
    void equals_differentSuperKey_returnsFalse() {
        TimestampModel other = new TimestampModel();
        // super field differs
        other.setKey("differentKey");
        other.setDatePattern(baseModel.getDatePattern());
        other.setScopeStr(baseModel.getScopeStr());
        other.setTimeReference(baseModel.getTimeReference());
        assertFalse(baseModel.equals(other), "Objects with different super‑class key must not be equal");
    }

    @Test
    void equals_differentDatePattern_returnsFalse() {
        TimestampModel other = new TimestampModel();
        other.setKey(baseModel.getKey());
        // different
        other.setDatePattern("dd/MM/yyyy");
        other.setScopeStr(baseModel.getScopeStr());
        other.setTimeReference(baseModel.getTimeReference());
        assertFalse(baseModel.equals(other), "Objects with different datePattern must not be equal");
    }

    @Test
    void equals_differentScopeStr_returnsFalse() {
        TimestampModel other = new TimestampModel();
        other.setKey(baseModel.getKey());
        other.setDatePattern(baseModel.getDatePattern());
        // different
        other.setScopeStr("otherScope");
        other.setTimeReference(baseModel.getTimeReference());
        assertFalse(baseModel.equals(other), "Objects with different scopeStr must not be equal");
    }

    @Test
    void equals_differentTimeReference_returnsFalse() {
        TimestampModel other = new TimestampModel();
        other.setKey(baseModel.getKey());
        other.setDatePattern(baseModel.getDatePattern());
        other.setScopeStr(baseModel.getScopeStr());
        // different
        other.setTimeReference("future");
        assertFalse(baseModel.equals(other), "Objects with different timeReference must not be equal");
    }

    @Test
    void equals_allFieldsMatch_returnsTrue() {
        TimestampModel other = new TimestampModel();
        other.setKey(baseModel.getKey());
        other.setDatePattern(baseModel.getDatePattern());
        other.setScopeStr(baseModel.getScopeStr());
        other.setTimeReference(baseModel.getTimeReference());
        assertTrue(baseModel.equals(other), "Objects with identical state must be equal");
        // Also verify symmetry
        assertTrue(other.equals(baseModel), "Equality must be symmetric");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("referenceEqualityProvider")
    void equals_referenceEquality(String description, TimestampModel other, boolean expected) {
        // For the “sameInstance” case we must pass the exact same reference.
        TimestampModel argument = description.equals("sameInstance") ? baseModel : other;
        assertEquals(expected, baseModel.equals(argument), description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("classTypeMismatchProvider")
    void equals_classTypeMismatch(String description, Object other) {
        assertFalse(baseModel.equals(other), description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("superEqualityFailureProvider")
    void equals_superEqualityFailure(String description, TimestampModel other) {
        assertFalse(baseModel.equals(other), description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void equals_allFieldsEqual() {
        TimestampModel other = model("myKey", "yyyy-MM-dd", "someScope", "now");
        assertTrue(baseModel.equals(other), "Objects with identical state must be equal");
        // symmetry check
        assertTrue(other.equals(baseModel), "Equality must be symmetric");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("datePatternMismatchProvider")
    void equals_datePatternMismatch(String description, TimestampModel other) {
        assertFalse(baseModel.equals(other), description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("scopeStrMismatchProvider")
    void equals_scopeStrMismatch(String description, TimestampModel other) {
        assertFalse(baseModel.equals(other), description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("timeReferenceMismatchProvider")
    void equals_timeReferenceMismatch(String description, TimestampModel other) {
        assertFalse(baseModel.equals(other), description);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void equals_allNullFields() {
        TimestampModel a = model("myKey", null, null, null);
        TimestampModel b = model("myKey", null, null, null);
        assertTrue(a.equals(b), "Both instances have null datePattern, scopeStr and timeReference → should be equal");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("mixedNullFieldsProvider")
    void equals_mixedNullFields(String description, TimestampModel left, TimestampModel right, boolean expected) {
        assertEquals(expected, left.equals(right), description);
    }
}
