package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ImportModel_mirror_Test {

    private ImportModel source;

    private ImportModel target;

    /**
     * A minimal concrete subclass of {@link Model} that is NOT an {@link ImportModel}.
     * Used to verify that an inappropriate type causes a ClassCastException.
     */
    private static class SomeOtherModel extends Model {
        // No additional behaviour needed for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        source = new ImportModel();
        target = new ImportModel();
        // Initialise distinct values so we can verify the copy.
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
     * Provides a stream of {@link ImportModel} instances with various className
     * values to be used as the source of a mirror operation.
     */
    private static Stream<ImportModel> successfulCopyProvider() {
        ImportModel alpha = new ImportModel();
        alpha.setClassName("Alpha");
        ImportModel empty = new ImportModel();
        empty.setClassName("");
        ImportModel longString = new ImportModel();
        // 1,024‑character string (simple repetition of 'x')
        longString.setClassName("x".repeat(1024));
        ImportModel unicode = new ImportModel();
        unicode.setClassName("Ω≈ç√∫˜µ≤≥÷");
        return Stream.of(alpha, empty, longString, unicode);
    }

    @Test
    void mirror_copiesClassNameFromSourceToTarget() {
        // GIVEN: source ImportModel already has its className set (done in @BeforeEach)
        // WHEN: we mirror the source into the target
        target.mirror(source);
        // THEN: the target's className must be equal to the source's className
        assertEquals(source.getClassName(), target.getClassName(), "mirror should copy className from the source ImportModel");
    }

    @Test
    void mirror_doesNotAlterOtherStateWhenClassNameIsNull() {
        // GIVEN: source with a null className
        source.setClassName(null);
        String originalTargetClassName = target.getClassName();
        // WHEN
        target.mirror(source);
        // THEN: the target's className becomes null (the value from source)
        assertNull(target.getClassName(), "mirror should copy a null className from the source");
        // Ensure no other side‑effects on unrelated fields (if any were added later)
        // Since ImportModel currently only holds className, we just verify that the
        // previous value is indeed replaced.
        assertNotEquals(originalTargetClassName, target.getClassName(), "previous className should be replaced even when source is null");
    }

    @ParameterizedTest(name = "mirror copies className \"{0}\" correctly")
    @MethodSource("successfulCopyProvider")
    void mirror_successfulCopies_variousValues(ImportModel src) {
        // GIVEN: target already has a different className (set in @BeforeEach)
        // WHEN: mirroring the provided source into the target
        target.mirror(src);
        // THEN: the target's className must match the source's className
        assertEquals(src.getClassName(), target.getClassName(), () -> "Expected className to be copied from source: " + src.getClassName());
    }

    @Test
    void mirror_throwsNullPointerException_whenArgumentIsNull() {
        // GIVEN: a null argument
        Model nullModel = null;
        // WHEN / THEN: a NullPointerException is expected due to the cast inside mirror()
        assertThrows(NullPointerException.class, () -> target.mirror(nullModel), "Calling mirror(null) should throw NullPointerException");
    }

    @Test
    void mirror_throwsClassCastException_whenArgumentIsNotImportModel() {
        // GIVEN: a Model instance that is not an ImportModel
        Model other = new SomeOtherModel();
        // WHEN / THEN: ClassCastException should be thrown by the explicit cast
        assertThrows(ClassCastException.class, () -> target.mirror(other), "Calling mirror with a non‑ImportModel should throw ClassCastException");
    }

    @Test
    void mirror_selfMirroringDoesNotChangeState() {
        // GIVEN: source and target reference the same instance
        ImportModel self = new ImportModel();
        self.setClassName("SelfClass");
        // WHEN: mirror is called with itself
        self.mirror(self);
        // THEN: className remains unchanged and no exception is thrown
        assertEquals("SelfClass", self.getClassName(), "Self‑mirroring should leave className unchanged");
    }

    @Test
    void mirror_overwritesExistingClassName() {
        // GIVEN: target already holds a different className
        target.setClassName("OriginalValue");
        // source with a new className
        source.setClassName("Beta");
        // WHEN: mirror source into target
        target.mirror(source);
        // THEN: target's className must be overwritten by source's value
        assertEquals("Beta", target.getClassName(), "mirror should overwrite any existing className in the destination");
    }
}
