package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Model_mirror_Test {

    /**
     * Simple concrete subclass that makes {@code mirror} publicly accessible.
     */
    private static class TestModel extends Model {

        /**
         * Delegates to the protected {@code mirror} implementation.
         */
        public void mirrorPublic(Model that) {
            super.mirror(that);
        }
    }

    /**
     * Provides source models with different combinations of tag, bodyText and
     * lineNumber to verify that {@code mirror} copies exactly those fields.
     */
    private static Stream<Arguments> provideModelsForMirrorCopy() {
        return Stream.of(// Standard non‑null values
        Arguments.of("INFO", "Sample log", 42), // Null values and zero line number
        Arguments.of(null, null, 0), // Empty strings and a negative line number
        Arguments.of("", "", -5));
    }

    @Test
    @DisplayName("mirror copies tag, bodyText and lineNumber from source to target")
    void testMirrorCopiesRelevantFields() {
        // GIVEN: a source model populated with distinct values
        Model source = new Model();
        source.setTag("exampleTag");
        source.addText("example body text");
        source.setLineNumber(123);
        // AND: a fresh target model (all fields at their defaults)
        TestModel target = new TestModel();
        // WHEN: the protected mirror method is invoked via the public wrapper
        target.mirrorPublic(source);
        // THEN: the three mirrored fields must match the source values
        assertEquals("exampleTag", target.getTag(), "Tag should be mirrored");
        assertEquals("example body text", target.getBodyText(), "Body text should be mirrored");
        assertEquals(123, target.getLineNumber(), "Line number should be mirrored");
        // AND: other fields must remain untouched (default values)
        assertFalse(target.isHandled(), "Handled flag should stay false");
        assertFalse(target.isSkipped(), "Skipped flag should stay false");
        assertTrue(target.getSubModels().isEmpty(), "Sub‑model list should stay empty");
    }

    @Test
    @DisplayName("mirror throws NullPointerException when source is null")
    void testMirrorWithNullArgument() {
        // GIVEN: a target model
        TestModel target = new TestModel();
        // WHEN / THEN: invoking mirror with a null argument should raise NPE
        assertThrows(NullPointerException.class, () -> target.mirrorPublic(null), "Calling mirror with null should throw NullPointerException");
    }

    @ParameterizedTest(name = "mirror copies tag=''{0}'', bodyText=''{1}'', lineNumber={2}")
    @MethodSource("provideModelsForMirrorCopy")
    @DisplayName("mirror copies tag, bodyText and lineNumber for various inputs")
    void testMirrorCopiesVariousFields(String tag, String bodyText, int lineNumber) {
        // GIVEN: a source model populated with the supplied values
        Model source = new Model();
        // fields have package‑private visibility, so we can set them directly
        source.tag = tag;
        source.bodyText = bodyText;
        source.lineNumber = lineNumber;
        // AND: a fresh target model
        TestModel target = new TestModel();
        // WHEN: mirroring the source onto the target
        target.mirrorPublic(source);
        // THEN: the three mirrored fields must match the source values
        assertEquals(tag, target.getTag(), "Tag should be mirrored");
        assertEquals(bodyText, target.getBodyText(), "Body text should be mirrored");
        assertEquals(lineNumber, target.getLineNumber(), "Line number should be mirrored");
    }

    @Test
    @DisplayName("mirror does not affect subModels, handled or skipped flags")
    void testMirrorDoesNotAffectOtherState() {
        // GIVEN: a source model with distinct values
        Model source = new Model();
        source.tag = "DEBUG";
        source.bodyText = "debug";
        source.lineNumber = 3;
        // AND: a target model that already has non‑default state
        TestModel target = new TestModel();
        target.handled = true;
        target.skipped = true;
        Model sub = new Model();
        sub.tag = "SUB";
        target.subModels.add(sub);
        // Capture the original state for later comparison
        boolean originalHandled = target.handled;
        boolean originalSkipped = target.skipped;
        List<Model> originalSubModels = List.copyOf(target.getSubModels());
        // WHEN: mirroring the source onto the target
        target.mirrorPublic(source);
        // THEN: only the three fields are changed; other state stays the same
        assertEquals("DEBUG", target.getTag(), "Tag should be mirrored");
        assertEquals("debug", target.getBodyText(), "Body text should be mirrored");
        assertEquals(3, target.getLineNumber(), "Line number should be mirrored");
        assertEquals(originalHandled, target.isHandled(), "Handled flag must stay unchanged");
        assertEquals(originalSkipped, target.isSkipped(), "Skipped flag must stay unchanged");
        assertEquals(originalSubModels, target.getSubModels(), "Sub‑model list must stay unchanged");
    }

    @Test
    @DisplayName("mirror with the same instance leaves fields unchanged and throws no exception")
    void testMirrorSelfCopy() {
        // GIVEN: a target model with some initial state
        TestModel target = new TestModel();
        target.tag = "SELF";
        target.bodyText = "self body";
        target.lineNumber = 99;
        target.handled = true;
        target.skipped = true;
        Model sub = new Model();
        sub.tag = "INNER";
        target.subModels.add(sub);
        // Capture the original state
        String originalTag = target.getTag();
        String originalBody = target.getBodyText();
        int originalLine = target.getLineNumber();
        boolean originalHandled = target.isHandled();
        boolean originalSkipped = target.isSkipped();
        List<Model> originalSubs = List.copyOf(target.getSubModels());
        // WHEN: mirroring the model onto itself
        assertDoesNotThrow(() -> target.mirrorPublic(target), "Mirroring a model onto itself should not throw");
        // THEN: all fields remain exactly as before
        assertEquals(originalTag, target.getTag(), "Tag should remain unchanged");
        assertEquals(originalBody, target.getBodyText(), "Body text should remain unchanged");
        assertEquals(originalLine, target.getLineNumber(), "Line number should remain unchanged");
        assertEquals(originalHandled, target.isHandled(), "Handled flag should remain unchanged");
        assertEquals(originalSkipped, target.isSkipped(), "Skipped flag should remain unchanged");
        assertEquals(originalSubs, target.getSubModels(), "Sub‑model list should remain unchanged");
    }
}