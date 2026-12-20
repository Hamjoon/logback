package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class ComponentModel_mirror_Test {

    private static Stream<Arguments> provideClassNameValues() {
        String longString = "L".repeat(10_000);
        String specialChars = "!@#$%^&*()_+|~=`{}[]:\\;'<>,.?/\"";
        return Stream.of(Arguments.of("Null className", null), Arguments.of("Empty string", ""), Arguments.of("Long (10,000 chars) string", longString), Arguments.of("Special characters", specialChars));
    }

    @Test
    void mirror_copiesClassNameFromSource() {
        // GIVEN
        ComponentModel source = new ComponentModel();
        String expectedClassName = "com.example.MyComponent";
        source.setClassName(expectedClassName);
        ComponentModel target = new ComponentModel();
        // Ensure the target starts with a different value (or null) to prove the copy.
        target.setClassName("different.value");
        // WHEN
        // The method under test is protected, but accessible because the test class is
        // in the same package.
        target.mirror(source);
        // THEN
        assertEquals(expectedClassName, target.getClassName(), "Target's className should be copied from the source ComponentModel");
    }

    @Test
    void mirror_withNullArgument_throwsNullPointerException() {
        // GIVEN
        ComponentModel target = new ComponentModel();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> target.mirror(null), "Calling mirror with a null argument should throw NPE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void mirror_withWrongTypeArgument_throwsClassCastException() {
        // GIVEN
        ComponentModel target = new ComponentModel();
        Model wrongType = new Model() {
        };
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> target.mirror(wrongType), "Passing a Model that is not a ComponentModel should cause a ClassCastException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void mirror_delegatesToSuper_mirrorAndCopiesClassName() {
        // GIVEN
        ComponentModel source = new ComponentModel();
        source.setClassName("SuperCopy");
        // (If Model had its own fields, we could set them here and later verify they were copied.)
        ComponentModel target = new ComponentModel();
        target.setClassName("oldValue");
        // WHEN – invoke the method under test
        target.mirror(source);
        // THEN – className must be copied; absence of exception implies super.mirror executed.
        assertEquals("SuperCopy", target.getClassName(), "className should be copied after super.mirror delegation");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => className=''{0}''")
    @MethodSource("provideClassNameValues")
    void mirror_copiesVariousClassNameValues(String description, String sourceValue) {
        // GIVEN
        ComponentModel source = new ComponentModel();
        source.setClassName(sourceValue);
        ComponentModel target = new ComponentModel();
        target.setClassName("initial");
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals(sourceValue, target.getClassName(), "[" + description + "] Target's className should match the source value");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void mirror_selfMirror_noChange() {
        // GIVEN
        ComponentModel instance = new ComponentModel();
        instance.setClassName("SelfClass");
        // WHEN – mirror the instance onto itself
        instance.mirror(instance);
        // THEN – the className must remain exactly the same object/value
        assertEquals("SelfClass", instance.getClassName(), "Mirroring onto itself should not alter className");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void mirror_overwritesExistingClassName() {
        // GIVEN
        ComponentModel source = new ComponentModel();
        source.setClassName("NewClass");
        ComponentModel target = new ComponentModel();
        target.setClassName("OldClass");
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals("NewClass", target.getClassName(), "Target's className must be overwritten with the source's value");
    }
}
