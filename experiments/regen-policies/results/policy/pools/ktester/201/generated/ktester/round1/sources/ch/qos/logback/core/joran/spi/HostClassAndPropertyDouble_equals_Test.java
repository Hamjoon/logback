package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HostClassAndPropertyDouble_equals_Test {

    private HostClassAndPropertyDouble instanceWithValues;

    private HostClassAndPropertyDouble sameInstanceWithValues;

    private HostClassAndPropertyDouble differentHostClass;

    private HostClassAndPropertyDouble differentPropertyName;

    private HostClassAndPropertyDouble bothNullFields;

    private HostClassAndPropertyDouble bothNullFieldsCopy;

    @BeforeEach
    void setupBeforeEach() {
        // Typical instance with non‑null fields
        instanceWithValues = new HostClassAndPropertyDouble(String.class, "property");
        // same reference
        sameInstanceWithValues = instanceWithValues;
        // Same property name but different host class
        differentHostClass = new HostClassAndPropertyDouble(Integer.class, "property");
        // Same host class but different property name
        differentPropertyName = new HostClassAndPropertyDouble(String.class, "otherProperty");
        // Both fields null
        bothNullFields = new HostClassAndPropertyDouble(null, null);
        bothNullFieldsCopy = new HostClassAndPropertyDouble(null, null);
    }

    /**
     * Helper that builds a {@link HostClassAndPropertyDouble} from the textual
     * representation used in the JSON (e.g. {@code "String.class"} or {@code "null"}).
     */
    private static HostClassAndPropertyDouble buildInstance(String classExpr, String propertyExpr) {
        Class<?> clazz = null;
        if (!"null".equals(classExpr)) {
            // Very small utility to resolve a few well‑known classes used in the tests.
            switch(classExpr) {
                case "String.class":
                    clazz = String.class;
                    break;
                case "Integer.class":
                    clazz = Integer.class;
                    break;
                case "Object.class":
                    clazz = Object.class;
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported class expression: " + classExpr);
            }
        }
        String property = "null".equals(propertyExpr) ? null : propertyExpr;
        return new HostClassAndPropertyDouble(clazz, property);
    }

    // ---- Group: Identity and Null Checks ------------------------------------
    private static Stream<Arguments> identityAndNullChecksProvider() {
        return Stream.of(Arguments.of(new HostClassAndPropertyDouble(String.class, "prop"), // same reference
        new HostClassAndPropertyDouble(String.class, "prop"), true, "same reference"), Arguments.of(new HostClassAndPropertyDouble(String.class, "prop"), null, false, "null argument"), Arguments.of(new HostClassAndPropertyDouble(String.class, "prop"), "some string", false, "different class argument"));
    }

    // ---- Group: Both Fields Null -------------------------------------------
    private static Stream<Arguments> bothFieldsNullProvider() {
        return Stream.of(Arguments.of(new HostClassAndPropertyDouble(null, null), new HostClassAndPropertyDouble(null, null), true, "both fields null in both objects"));
    }

    // ---- Group: hostClass Null / Non‑Null Mismatch -------------------------
    private static Stream<Arguments> hostClassNullMismatchProvider() {
        return Stream.of(Arguments.of(new HostClassAndPropertyDouble(null, "prop"), new HostClassAndPropertyDouble(String.class, "prop"), false, "instance null hostClass vs non‑null hostClass"));
    }

    // ---- Group: hostClass Value Mismatch ------------------------------------
    private static Stream<Arguments> hostClassValueMismatchProvider() {
        return Stream.of(Arguments.of(new HostClassAndPropertyDouble(Integer.class, "prop"), new HostClassAndPropertyDouble(String.class, "prop"), false, "different non‑null hostClass values"));
    }

    // ---- Group: propertyName Null / Non‑Null Mismatch -----------------------
    private static Stream<Arguments> propertyNameNullMismatchProvider() {
        return Stream.of(Arguments.of(new HostClassAndPropertyDouble(String.class, null), new HostClassAndPropertyDouble(String.class, "prop"), false, "null propertyName vs non‑null propertyName"));
    }

    // ---- Group: propertyName Value Mismatch ---------------------------------
    private static Stream<Arguments> propertyNameValueMismatchProvider() {
        return Stream.of(Arguments.of(new HostClassAndPropertyDouble(String.class, "propA"), new HostClassAndPropertyDouble(String.class, "propB"), false, "same hostClass, different propertyName values"));
    }

    // ---- Group: Full Equality (both fields equal) -------------------------
    private static Stream<Arguments> fullEqualityProvider() {
        return Stream.of(Arguments.of(new HostClassAndPropertyDouble(String.class, "prop"), new HostClassAndPropertyDouble(String.class, "prop"), true, "both hostClass and propertyName equal"));
    }

    // ---- Group: Both hostClass equal, propertyName both null -----------------
    private static Stream<Arguments> hostClassEqualPropertyNullProvider() {
        return Stream.of(Arguments.of(new HostClassAndPropertyDouble(String.class, null), new HostClassAndPropertyDouble(String.class, null), true, "same non‑null hostClass, both propertyName null"));
    }

    // ---- Group: Both hostClass null, propertyName equal non‑null -------------
    private static Stream<Arguments> hostClassNullPropertyEqualProvider() {
        return Stream.of(Arguments.of(new HostClassAndPropertyDouble(null, "prop"), new HostClassAndPropertyDouble(null, "prop"), true, "both hostClass null, same non‑null propertyName"));
    }

    // ---- Group: Both hostClass null, propertyName mismatch ------------------
    private static Stream<Arguments> hostClassNullPropertyMismatchProvider() {
        return Stream.of(Arguments.of(new HostClassAndPropertyDouble(null, "propA"), new HostClassAndPropertyDouble(null, "propB"), false, "both hostClass null, different propertyName values"));
    }

    // ---- Group: Case‑sensitive propertyName mismatch -----------------------
    private static Stream<Arguments> caseSensitivePropertyNameMismatchProvider() {
        return Stream.of(Arguments.of(new HostClassAndPropertyDouble(String.class, "Prop"), new HostClassAndPropertyDouble(String.class, "prop"), false, "propertyName differs only by case"));
    }

    // ---- Group: Empty propertyName equality ---------------------------------
    private static Stream<Arguments> emptyPropertyNameEqualityProvider() {
        return Stream.of(Arguments.of(new HostClassAndPropertyDouble(String.class, ""), new HostClassAndPropertyDouble(String.class, ""), true, "both propertyName empty strings"));
    }

    // ---- Group: Empty vs null propertyName mismatch ------------------------
    private static Stream<Arguments> emptyVsNullPropertyNameMismatchProvider() {
        return Stream.of(Arguments.of(new HostClassAndPropertyDouble(String.class, ""), new HostClassAndPropertyDouble(String.class, null), false, "empty string vs null propertyName"));
    }

    @Test
    void equals_sameInstance_returnsTrue() {
        assertTrue(instanceWithValues.equals(sameInstanceWithValues));
    }

    @Test
    void equals_nullObject_returnsFalse() {
        assertFalse(instanceWithValues.equals(null));
    }

    @Test
    void equals_differentClass_returnsFalse() {
        assertFalse(instanceWithValues.equals("some string"));
    }

    @Test
    void equals_bothFieldsNullAndEqual_returnsTrue() {
        assertTrue(bothNullFields.equals(bothNullFieldsCopy));
    }

    @Test
    void equals_differentHostClass_returnsFalse() {
        assertFalse(instanceWithValues.equals(differentHostClass));
    }

    @Test
    void equals_differentPropertyName_returnsFalse() {
        assertFalse(instanceWithValues.equals(differentPropertyName));
    }

    @Test
    void equals_allFieldsEqual_returnsTrue() {
        HostClassAndPropertyDouble another = new HostClassAndPropertyDouble(String.class, "property");
        assertTrue(instanceWithValues.equals(another));
    }

    @ParameterizedTest(name = "[Identity and Null Checks] {3}")
    @MethodSource("identityAndNullChecksProvider")
    void equals_identityAndNullChecks(HostClassAndPropertyDouble instance, Object other, boolean expected, String description) {
        assertEquals(expected, instance.equals(other));
    }

    @ParameterizedTest(name = "[Both Fields Null] {3}")
    @MethodSource("bothFieldsNullProvider")
    void equals_bothFieldsNull(HostClassAndPropertyDouble instance, HostClassAndPropertyDouble other, boolean expected, String description) {
        assertEquals(expected, instance.equals(other));
    }

    @ParameterizedTest(name = "[hostClass Null / Non‑Null Mismatch] {3}")
    @MethodSource("hostClassNullMismatchProvider")
    void equals_hostClassNullMismatch(HostClassAndPropertyDouble instance, HostClassAndPropertyDouble other, boolean expected, String description) {
        assertEquals(expected, instance.equals(other));
    }

    @ParameterizedTest(name = "[hostClass Value Mismatch] {3}")
    @MethodSource("hostClassValueMismatchProvider")
    void equals_hostClassValueMismatch(HostClassAndPropertyDouble instance, HostClassAndPropertyDouble other, boolean expected, String description) {
        assertEquals(expected, instance.equals(other));
    }

    @ParameterizedTest(name = "[propertyName Null / Non‑Null Mismatch] {3}")
    @MethodSource("propertyNameNullMismatchProvider")
    void equals_propertyNameNullMismatch(HostClassAndPropertyDouble instance, HostClassAndPropertyDouble other, boolean expected, String description) {
        assertEquals(expected, instance.equals(other));
    }

    @ParameterizedTest(name = "[propertyName Value Mismatch] {3}")
    @MethodSource("propertyNameValueMismatchProvider")
    void equals_propertyNameValueMismatch(HostClassAndPropertyDouble instance, HostClassAndPropertyDouble other, boolean expected, String description) {
        assertEquals(expected, instance.equals(other));
    }

    @ParameterizedTest(name = "[Full Equality] {3}")
    @MethodSource("fullEqualityProvider")
    void equals_fullEquality(HostClassAndPropertyDouble instance, HostClassAndPropertyDouble other, boolean expected, String description) {
        assertEquals(expected, instance.equals(other));
    }

    @ParameterizedTest(name = "[Both hostClass equal, propertyName both null] {3}")
    @MethodSource("hostClassEqualPropertyNullProvider")
    void equals_hostClassEqualPropertyNull(HostClassAndPropertyDouble instance, HostClassAndPropertyDouble other, boolean expected, String description) {
        assertEquals(expected, instance.equals(other));
    }

    @ParameterizedTest(name = "[Both hostClass null, propertyName equal non‑null] {3}")
    @MethodSource("hostClassNullPropertyEqualProvider")
    void equals_hostClassNullPropertyEqual(HostClassAndPropertyDouble instance, HostClassAndPropertyDouble other, boolean expected, String description) {
        assertEquals(expected, instance.equals(other));
    }

    @ParameterizedTest(name = "[Both hostClass null, propertyName mismatch] {3}")
    @MethodSource("hostClassNullPropertyMismatchProvider")
    void equals_hostClassNullPropertyMismatch(HostClassAndPropertyDouble instance, HostClassAndPropertyDouble other, boolean expected, String description) {
        assertEquals(expected, instance.equals(other));
    }

    @ParameterizedTest(name = "[Case‑sensitive propertyName mismatch] {3}")
    @MethodSource("caseSensitivePropertyNameMismatchProvider")
    void equals_caseSensitivePropertyNameMismatch(HostClassAndPropertyDouble instance, HostClassAndPropertyDouble other, boolean expected, String description) {
        assertEquals(expected, instance.equals(other));
    }

    @ParameterizedTest(name = "[Empty propertyName equality] {3}")
    @MethodSource("emptyPropertyNameEqualityProvider")
    void equals_emptyPropertyNameEquality(HostClassAndPropertyDouble instance, HostClassAndPropertyDouble other, boolean expected, String description) {
        assertEquals(expected, instance.equals(other));
    }

    @ParameterizedTest(name = "[Empty vs null propertyName mismatch] {3}")
    @MethodSource("emptyVsNullPropertyNameMismatchProvider")
    void equals_emptyVsNullPropertyNameMismatch(HostClassAndPropertyDouble instance, HostClassAndPropertyDouble other, boolean expected, String description) {
        assertEquals(expected, instance.equals(other));
    }
}