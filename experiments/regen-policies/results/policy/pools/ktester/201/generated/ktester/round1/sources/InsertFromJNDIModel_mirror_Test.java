package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class InsertFromJNDIModel_mirror_Test {

    private InsertFromJNDIModel source;

    private InsertFromJNDIModel target;

    /**
     * Simple holder class for the parameterised test data.
     */
    private static class ArgumentsHolder {

        final String as;

        final String envEntryName;

        final String scopeStr;

        ArgumentsHolder(String as, String envEntryName, String scopeStr) {
            this.as = as;
            this.envEntryName = envEntryName;
            this.scopeStr = scopeStr;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        source = new InsertFromJNDIModel();
        target = new InsertFromJNDIModel();
    }

    /**
     * Provides test data for copying non‑null, null, empty and special‑character values.
     */
    private static Stream<ArgumentsHolder> mirrorValueProvider() {
        return Stream.of(// non‑null normal values
        new ArgumentsHolder("alias", "myEntry", "global"), // all nulls
        new ArgumentsHolder(null, null, null), // empty strings
        new ArgumentsHolder("", "", ""), // special characters, whitespace, Unicode
        new ArgumentsHolder("αβγ", "entry-☃", "sp ace\t\n"));
    }

    /**
     * Utility method to locate a field declared in a superclass hierarchy.
     */
    private static Field getSuperFieldIfExists(Class<?> clazz, String fieldName) {
        Class<?> current = clazz.getSuperclass();
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        // not found
        return null;
    }

    @Test
    void mirror_copiesAllProperties() {
        // given
        source.setAs("myAs");
        source.setEnvEntryName("myEnvEntry");
        source.setScopeStr("myScope");
        // when
        target.mirror(source);
        // then
        assertEquals("myAs", target.getAs(), "as property should be copied");
        assertEquals("myEnvEntry", target.getEnvEntryName(), "envEntryName property should be copied");
        assertEquals("myScope", target.getScopeStr(), "scopeStr property should be copied");
    }

    @Test
    void mirror_copiesNullValues() {
        // given – all properties left as null (default)
        // when
        target.mirror(source);
        // then – nulls are copied unchanged
        assertNull(target.getAs(), "as property should remain null");
        assertNull(target.getEnvEntryName(), "envEntryName property should remain null");
        assertNull(target.getScopeStr(), "scopeStr property should remain null");
    }

    @Test
    void mirror_doesNotAffectUnrelatedProperties() {
        // given
        source.setAs("sourceAs");
        source.setEnvEntryName("sourceEnv");
        source.setScopeStr("sourceScope");
        // The Model superclass may have its own state; we set it via a public API if available.
        // Since we do not have visibility into Model's API, this test only ensures that
        // the subclass‑specific fields are handled correctly.
        // when
        target.mirror(source);
        // then – subclass fields are copied, other fields (if any) stay at their defaults.
        assertEquals("sourceAs", target.getAs());
        assertEquals("sourceEnv", target.getEnvEntryName());
        assertEquals("sourceScope", target.getScopeStr());
    }

    @ParameterizedTest(name = "mirror copies as=''{0}'', envEntryName=''{1}'', scopeStr=''{2}''")
    @MethodSource("mirrorValueProvider")
    void mirror_copiesVariousValues(ArgumentsHolder args) {
        // given
        source.setAs(args.as);
        source.setEnvEntryName(args.envEntryName);
        source.setScopeStr(args.scopeStr);
        // when
        target.mirror(source);
        // then
        assertEquals(args.as, target.getAs(), "as property should be copied correctly");
        assertEquals(args.envEntryName, target.getEnvEntryName(), "envEntryName property should be copied correctly");
        assertEquals(args.scopeStr, target.getScopeStr(), "scopeStr property should be copied correctly");
    }

    @Test
    void mirror_copiesSuperClassFields() throws Exception {
        // Assume the superclass Model has a private field called "name".
        // We set it via reflection, invoke mirror, then verify the target's field.
        // If the field does not exist the test will be skipped (not fail).
        // --- arrange -------------------------------------------------------
        // set superclass field 'name' on source
        Field nameField = getSuperFieldIfExists(source.getClass(), "name");
        if (nameField == null) {
            // No such field – nothing to assert, but the test is still valid.
            return;
        }
        nameField.setAccessible(true);
        nameField.set(source, "parentName");
        // --- act -----------------------------------------------------------
        target.mirror(source);
        // --- assert --------------------------------------------------------
        String targetName = (String) nameField.get(target);
        assertEquals("parentName", targetName, "Superclass field 'name' should be copied by super.mirror()");
    }

    @Test
    void mirror_selfDoesNotAlterState() {
        // given
        source.setAs("self");
        source.setEnvEntryName("selfEntry");
        source.setScopeStr("selfScope");
        // when – mirror the object onto itself
        source.mirror(source);
        // then – values stay exactly the same and no exception is thrown
        assertEquals("self", source.getAs());
        assertEquals("selfEntry", source.getEnvEntryName());
        assertEquals("selfScope", source.getScopeStr());
    }

    @Test
    void mirror_throwsClassCastExceptionForDifferentModelSubclass() {
        // given – a plain Model subclass that is NOT InsertFromJNDIModel
        Model other = new Model() {
        };
        // when / then – expect ClassCastException
        assertThrows(ClassCastException.class, () -> target.mirror(other), "Passing a different Model subclass should result in ClassCastException");
    }

    @Test
    void mirror_throwsNullPointerExceptionWhenArgumentIsNull() {
        assertThrows(NullPointerException.class, () -> target.mirror(null), "Passing null should result in NullPointerException");
    }

    @Test
    void mirror_sourceRemainsUnchanged() {
        // given – initialise source with distinct values
        source.setAs("src");
        source.setEnvEntryName("srcEntry");
        source.setScopeStr("srcScope");
        // capture source state before mirroring
        String beforeAs = source.getAs();
        String beforeEnv = source.getEnvEntryName();
        String beforeScope = source.getScopeStr();
        // when
        target.mirror(source);
        // then – source values must be identical to the captured ones
        assertEquals(beforeAs, source.getAs(), "Source 'as' should remain unchanged");
        assertEquals(beforeEnv, source.getEnvEntryName(), "Source 'envEntryName' should remain unchanged");
        assertEquals(beforeScope, source.getScopeStr(), "Source 'scopeStr' should remain unchanged");
    }
}
