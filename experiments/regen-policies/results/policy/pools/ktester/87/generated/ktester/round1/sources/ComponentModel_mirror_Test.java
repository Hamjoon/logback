package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class ComponentModel_mirror_Test {

    private ComponentModel source;

    private ComponentModel target;

    @BeforeEach
    void setupBeforeEach() {
        source = new ComponentModel();
        target = new ComponentModel();
        // Initialise with distinct values so we can verify the copy/overwrite.
        source.setClassName("com.example.SourceClass");
        target.setClassName("com.example.TargetClass");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy.
        source = null;
        target = null;
    }

    /**
     * Provides a range of valid {@code className} values, including null,
     * empty string and a very long string (10 000 characters).
     */
    static Stream<Arguments> validComponentModelProvider() {
        // Typical non‑null value
        Arguments typical = Arguments.of("ch.qos.logback.core.ConsoleAppender");
        // Null value – mirror should propagate null without throwing
        Arguments nullValue = Arguments.of((String) null);
        // Empty string
        Arguments empty = Arguments.of("");
        // Very long string (10 000 characters)
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        Arguments longString = Arguments.of(sb.toString());
        return Stream.of(typical, nullValue, empty, longString);
    }

    @Test
    void mirror_copiesClassNameFromSource() {
        // GIVEN – source and target are prepared in @BeforeEach
        // WHEN
        // protected method is accessible within the same package
        target.mirror(source);
        // THEN
        assertEquals(source.getClassName(), target.getClassName(), "The className should be copied from the source ComponentModel to the target.");
    }

    @Test
    void mirror_overwritesExistingClassName() {
        // GIVEN – target already has a different className (set in @BeforeEach)
        // WHEN
        target.mirror(source);
        // THEN
        assertNotEquals("com.example.TargetClass", target.getClassName(), "The original className should be overwritten.");
        assertEquals("com.example.SourceClass", target.getClassName(), "The className after mirroring must match the source's className.");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for valid source ComponentModel values
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => sourceClassName=''{0}''")
    @MethodSource("validComponentModelProvider")
    void mirror_validComponentModel(String sourceClassName) {
        // GIVEN
        source.setClassName(sourceClassName);
        // Ensure target starts with a different value to detect overwriting.
        target.setClassName("initial.Target");
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals(sourceClassName, target.getClassName(), "The className should be exactly copied from the source.");
    }

    /* --------------------------------------------------------------
     *  Tests for invalid inputs – expecting exceptions
     * -------------------------------------------------------------- */
    @Test
    void mirror_nullArgument_throwsNullPointerException() {
        // GIVEN
        Model nullModel = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> target.mirror(nullModel), "Passing null should result in a NullPointerException because the method casts the argument without a null‑check.");
    }

    @Test
    void mirror_wrongModelSubclass_throwsClassCastException() {
        // GIVEN: an anonymous subclass of Model that is NOT a ComponentModel
        Model otherModel = new Model() {
        };
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> target.mirror(otherModel), "When the argument is a Model instance of a different concrete subclass, the cast to ComponentModel should fail.");
    }
}
