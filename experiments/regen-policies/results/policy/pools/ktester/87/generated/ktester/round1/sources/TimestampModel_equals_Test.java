package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class TimestampModel_equals_Test {

    private TimestampModel referenceModel;

    @BeforeEach
    void setupBeforeEach() {
        referenceModel = new TimestampModel();
        // Populate fields that belong to the superclass (NamedModel) as well as this class
        referenceModel.setKey("myKey");
        referenceModel.setDatePattern("yyyy-MM-dd");
        referenceModel.setScopeStr("global");
        referenceModel.setTimeReference("epoch");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance references
        referenceModel = null;
    }

    /**
     * Supplies TimestampModel instances that differ from {@link #referenceModel}
     * by exactly one field.
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> fieldDifferenceProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("datePattern differs", createModel("myKey", "dd/MM/yyyy", "global", "epoch")), org.junit.jupiter.params.provider.Arguments.of("scopeStr differs", createModel("myKey", "yyyy-MM-dd", "local", "epoch")), org.junit.jupiter.params.provider.Arguments.of("timeReference differs", createModel("myKey", "yyyy-MM-dd", "global", "system")));
    }

    /**
     * Helper to create a {@link TimestampModel} with the supplied values.
     */
    private static TimestampModel createModel(String key, String datePattern, String scopeStr, String timeReference) {
        TimestampModel model = new TimestampModel();
        model.setKey(key);
        model.setDatePattern(datePattern);
        model.setScopeStr(scopeStr);
        model.setTimeReference(timeReference);
        return model;
    }

    @Test
    void equals_returnsTrue_whenSameInstance() {
        assertTrue(referenceModel.equals(referenceModel), "equals should return true when comparing the same instance");
    }

    @Test
    void equals_returnsFalse_whenComparedWithNull() {
        assertFalse(referenceModel.equals(null), "equals should return false when compared with null");
    }

    @Test
    void equals_returnsFalse_whenDifferentClass() {
        // completely unrelated class
        Object other = new Object();
        assertFalse(referenceModel.equals(other), "equals should return false when compared with an object of a different class");
    }

    @Test
    void equals_returnsFalse_whenSuperclassFieldsDiffer() {
        TimestampModel other = new TimestampModel();
        // Same TimestampModel specific fields
        other.setDatePattern(referenceModel.getDatePattern());
        other.setScopeStr(referenceModel.getScopeStr());
        other.setTimeReference(referenceModel.getTimeReference());
        // Different key (field defined in NamedModel)
        other.setKey("differentKey");
        assertFalse(referenceModel.equals(other), "equals should return false when superclass (NamedModel) fields differ");
    }

    @Test
    void equals_returnsFalse_whenDatePatternDiffers() {
        TimestampModel other = new TimestampModel();
        other.setKey(referenceModel.getKey());
        // different
        other.setDatePattern("dd/MM/yyyy");
        other.setScopeStr(referenceModel.getScopeStr());
        other.setTimeReference(referenceModel.getTimeReference());
        assertFalse(referenceModel.equals(other), "equals should return false when datePattern differs");
    }

    @Test
    void equals_returnsFalse_whenScopeStrDiffers() {
        TimestampModel other = new TimestampModel();
        other.setKey(referenceModel.getKey());
        other.setDatePattern(referenceModel.getDatePattern());
        // different
        other.setScopeStr("local");
        other.setTimeReference(referenceModel.getTimeReference());
        assertFalse(referenceModel.equals(other), "equals should return false when scopeStr differs");
    }

    @Test
    void equals_returnsFalse_whenTimeReferenceDiffers() {
        TimestampModel other = new TimestampModel();
        other.setKey(referenceModel.getKey());
        other.setDatePattern(referenceModel.getDatePattern());
        other.setScopeStr(referenceModel.getScopeStr());
        // different
        other.setTimeReference("system");
        assertFalse(referenceModel.equals(other), "equals should return false when timeReference differs");
    }

    @Test
    void equals_returnsTrue_whenAllRelevantFieldsMatch() {
        TimestampModel other = new TimestampModel();
        other.setKey(referenceModel.getKey());
        other.setDatePattern(referenceModel.getDatePattern());
        other.setScopeStr(referenceModel.getScopeStr());
        other.setTimeReference(referenceModel.getTimeReference());
        assertTrue(referenceModel.equals(other), "equals should return true when all relevant fields (including superclass) match");
    }

    @Test
    void equals_throwsNullPointerException_whenArgumentIsNull() {
        // According to the current implementation, a null argument reaches
        // super.equals(null) which may dereference the argument, leading to NPE.
        assertThrows(NullPointerException.class, () -> referenceModel.equals(null), "equals should throw NullPointerException when the argument is null");
    }

    @Test
    void equals_returnsFalse_whenComparedWithDifferentClass() {
        // unrelated class
        Object other = new Object();
        assertFalse(referenceModel.equals(other), "equals should return false when compared with an object of a different class");
    }

    @Test
    void equals_throwsClassCastException_whenSuperclassCastsUnrelatedObject() {
        // The superclass (NamedModel) might cast the argument to NamedModel without a type check.
        // Passing a String forces that cast, which should raise ClassCastException.
        assertThrows(ClassCastException.class, () -> referenceModel.equals("someString"), "equals should throw ClassCastException when superclass attempts an invalid cast");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("fieldDifferenceProvider")
    void equals_returnsFalse_whenSpecificFieldDiffers(String description, TimestampModel other) {
        assertFalse(referenceModel.equals(other), description);
    }

    @Test
    void equals_returnsTrue_whenBothDatePatternAreNull() {
        TimestampModel left = new TimestampModel();
        left.setKey("myKey");
        // null on left
        left.setDatePattern(null);
        left.setScopeStr("global");
        left.setTimeReference("epoch");
        TimestampModel right = new TimestampModel();
        right.setKey("myKey");
        // null on right
        right.setDatePattern(null);
        right.setScopeStr("global");
        right.setTimeReference("epoch");
        assertTrue(left.equals(right), "equals should return true when both datePattern fields are null and other fields match");
    }

    @Test
    void equals_returnsFalse_whenOneDatePatternIsNull() {
        TimestampModel left = new TimestampModel();
        left.setKey("myKey");
        // null on left
        left.setDatePattern(null);
        left.setScopeStr("global");
        left.setTimeReference("epoch");
        TimestampModel right = new TimestampModel();
        right.setKey("myKey");
        // non‑null on right
        right.setDatePattern("yyyy-MM-dd");
        right.setScopeStr("global");
        right.setTimeReference("epoch");
        assertFalse(left.equals(right), "equals should return false when only one datePattern is null");
    }
}
