package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class ImportModel_mirror_Test {

    /**
     * Simple subclass used to verify that the cast accepts subclasses of ImportModel.
     */
    private static class CustomImportModel extends ImportModel {
        // No additional behaviour – just a distinct runtime type.
    }

    /**
     * Simple factory that creates an {@link ImportModel} with the given className.
     */
    private static ImportModel modelWithClassName(String className) {
        ImportModel m = new ImportModel();
        m.setClassName(className);
        return m;
    }

    /**
     * Generates a string consisting of the given character repeated {@code count} times.
     */
    private static String repeat(char c, int count) {
        char[] arr = new char[count];
        java.util.Arrays.fill(arr, c);
        return new String(arr);
    }

    /**
     * Data provider for {@link #mirrorCopiesClassName_NormalBehaviour(String, String)}.
     */
    private static Stream<Arguments> provideNormalBehaviourCases() {
        return Stream.of(// regular non‑null value
        Arguments.of("SourceClass", "SourceClass"), // null source className
        Arguments.of(null, null), // empty string
        Arguments.of("", ""), // whitespace only
        Arguments.of("   ", "   "), // Unicode characters
        Arguments.of("クラス名", "クラス名"), // large string (10 000 characters)
        Arguments.of(repeat('x', 10_000), repeat('x', 10_000)));
    }

    /**
     * Verifies that {@link ImportModel#mirror(Model)} copies the {@code className}
     * from the source {@code ImportModel} to the target instance.
     */
    @Test
    void mirrorCopiesClassName() {
        // GIVEN
        ImportModel source = new ImportModel();
        String expectedClassName = "com.example.MyClass";
        source.setClassName(expectedClassName);
        ImportModel target = new ImportModel();
        // Ensure the target starts with a different value (or null) to detect copying.
        target.setClassName("different.Value");
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals(expectedClassName, target.getClassName(), "The className should be copied from the source ImportModel");
    }

    /**
     * Ensures that calling {@code mirror} with a {@code Model} that is not an
     * {@link ImportModel} results in a {@code ClassCastException}. This reflects
     * the cast performed inside the method implementation.
     */
    @Test
    void mirrorWithIncompatibleModelThrowsException() {
        // GIVEN
        ImportModel target = new ImportModel();
        Model incompatible = new Model() {

            @Override
            protected void mirror(Model that) {
                // No‑op for the anonymous subclass.
            }

            @Override
            protected Model makeNewInstance() {
                return this;
            }
        };
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> target.mirror(incompatible), "Mirror should throw ClassCastException when the argument is not an ImportModel");
    }

    /**
     * Verifies that {@link ImportModel#mirror(Model)} copies the {@code className}
     * from the source model to the target model for a variety of inputs.
     */
    @ParameterizedTest(name = "[{index}] source className=''{0}'' → expected=''{1}''")
    @MethodSource("provideNormalBehaviourCases")
    void mirrorCopiesClassName_NormalBehaviour(String sourceClassName, String expectedClassName) {
        // GIVEN
        ImportModel source = modelWithClassName(sourceClassName);
        ImportModel target = new ImportModel();
        // initialise target with a different value to ensure the copy really occurs
        target.setClassName("initialValue");
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals(expectedClassName, target.getClassName(), "The className should be copied from the source ImportModel");
    }

    @Test
    @DisplayName("Existing target value is overwritten by source className")
    void mirrorOverwritesExistingClassName() {
        // GIVEN
        ImportModel source = modelWithClassName("NewClass");
        ImportModel target = modelWithClassName("OldClass");
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals("NewClass", target.getClassName(), "The target's previous className must be replaced by the source's value");
    }

    @Test
    @DisplayName("Mirroring an ImportModel with itself leaves className unchanged")
    void mirrorSelfDoesNotChangeClassName() {
        // GIVEN
        ImportModel target = modelWithClassName("SelfClass");
        // WHEN
        target.mirror(target);
        // THEN
        assertEquals("SelfClass", target.getClassName(), "Self‑mirroring should not modify the className");
    }

    @Test
    @DisplayName("A subclass of ImportModel is accepted by the cast")
    void mirrorAcceptsSubclass() {
        // GIVEN
        CustomImportModel source = new CustomImportModel();
        source.setClassName("SubClass");
        ImportModel target = new ImportModel();
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals("SubClass", target.getClassName(), "The target should receive the className from a subclass instance");
    }

    @Test
    @DisplayName("Passing null to mirror() results in NullPointerException")
    void mirrorNullArgumentThrowsNPE() {
        // GIVEN
        ImportModel target = new ImportModel();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> target.mirror(null), "Mirror should throw NullPointerException when the argument is null");
    }

    @Test
    @DisplayName("Sequential mirrors update the target className each time")
    void multipleSequentialMirrorsUpdateTarget() {
        // GIVEN
        ImportModel sourceA = modelWithClassName("First");
        ImportModel sourceB = modelWithClassName("Second");
        ImportModel target = new ImportModel();
        // WHEN – first mirror
        target.mirror(sourceA);
        // THEN – after first mirror
        assertEquals("First", target.getClassName(), "After the first mirror the target should contain 'First'");
        // WHEN – second mirror
        target.mirror(sourceB);
        // THEN – after second mirror
        assertEquals("Second", target.getClassName(), "After the second mirror the target should contain 'Second'");
    }

    /**
     * Verifies that {@link ImportModel#mirror(Model)} copies the {@code className}
     * from the source {@code ImportModel} to the target instance.
     */
    @Test
    void mirrorCopiesClassName_Simple() {
        // GIVEN
        ImportModel source = new ImportModel();
        String expectedClassName = "com.example.MyClass";
        source.setClassName(expectedClassName);
        ImportModel target = new ImportModel();
        // Ensure the target starts with a different value (or null) to detect copying.
        target.setClassName("different.Value");
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals(expectedClassName, target.getClassName(), "The className should be copied from the source ImportModel");
    }
}
