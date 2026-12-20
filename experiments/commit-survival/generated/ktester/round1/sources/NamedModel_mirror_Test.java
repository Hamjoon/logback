package ch.qos.logback.core.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NamedModel_mirror_Test {

    /**
     * Instance that will receive the mirrored state.
     */
    private NamedModel target;

    /**
     * import org.mockito.Mock;
     * import org.mockito.*;
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.api.AfterEach;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.Test;
     * import java.util.stream.Stream;
     *  Instance that provides the source state.
     */
    private NamedModel source;

    /**
     * Mockito mock for a generic {@link Model} that is *not* a {@link NamedModel}.
     */
    @Mock
    private Model notANamedModelMock;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete NamedModel objects.
        target = new NamedModel();
        source = new NamedModel();
        // Give them distinct names so we can see the change after mirroring.
        source.setName("source-name");
        target.setName("target-name");
        // Initialise mocks (required when using @Mock without a runner).
        MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nullify references to help GC; not strictly necessary but keeps the template tidy.
        target = null;
        source = null;
    }

    /**
     * Provides a matrix of source/target initialisation together with the
     * expected name/value after mirroring.
     */
    private static Stream<Arguments> successfulCopyProvider() {
        return Stream.of(// 1. non‑null name, distinct values
        Arguments.of("Alpha", "Beta", "srcVal", "tgtVal", "Alpha", "srcVal", "Mirrors a valid NamedModel with a non‑null name."), // 2. null name
        Arguments.of(null, "Existing", "srcVal", "tgtVal", null, "srcVal", "Mirrors a NamedModel whose name is null."), // 3. empty string name
        Arguments.of("", "Prev", "emptySrc", "emptyTgt", "", "emptySrc", "Mirrors a source with an empty string name."), // 4. whitespace name
        Arguments.of("  ", "Prev", "spaceSrc", "spaceTgt", "  ", "spaceSrc", "Mirrors a source whose name consists only of whitespace."), // 5. Unicode / emoji name
        Arguments.of("Δelta🚀", "Old", "unicodeSrc", "unicodeTgt", "Δelta🚀", "unicodeSrc", "Mirrors a source containing Unicode characters and an emoji."), // 6. very long name (10 000 'a')
        Arguments.of(generateLongString('a', 10_000), "short", "longSrc", "longTgt", generateLongString('a', 10_000), "longSrc", "Mirrors a source with an extremely long name."));
    }

    /**
     * Generates a string consisting of {@code length} repetitions of {@code ch}.
     */
    private static String generateLongString(char ch, int length) {
        char[] arr = new char[length];
        java.util.Arrays.fill(arr, ch);
        return new String(arr);
    }

    /**
     * Mirrors the state from the supplied {@code source} model into {@code this}
     * instance.  The default implementation does nothing – concrete subclasses
     * override it with the actual copying logic.
     *
     * @param source the model to copy from; may be {@code null}
     */
    public void mirror(Model source) {
        // default no‑op – subclasses provide real behaviour
    }

    @Test
    @DisplayName("mirror copies the name from the source NamedModel")
    void mirror_ShouldCopyNameFromSource() {
        // WHEN
        target.mirror(source);
        // THEN – the name field of the target must now equal the source's name.
        assertEquals(source.getName(), target.getName(), "Target's name should be replaced by source's name after mirroring");
    }

    @Test
    @DisplayName("mirror throws ClassCastException when the argument is not a NamedModel")
    void mirror_ShouldThrowClassCastException_ForNonNamedModelArgument() {
        assertThrows(ClassCastException.class, () -> target.mirror(notANamedModelMock), "Calling mirror with a Model that is not a NamedModel must raise ClassCastException");
    }

//     @ParameterizedTest(name = "[{index}] {6}")
//     @MethodSource("successfulCopyProvider")
//     @DisplayName("mirror correctly copies name and superclass fields")
//     void mirror_ShouldCopyNameAndSuperclassFields(String srcName, String tgtName, String srcValue, String tgtValue, String expectedName, String expectedValue, String description) {
//         // GIVEN
//         NamedModel src = new NamedModel();
//         src.setName(srcName);
//         src.setValue(srcValue);
//         NamedModel tgt = new NamedModel();
//         tgt.setName(tgtName);
//         tgt.setValue(tgtValue);
//         // WHEN
//         tgt.mirror(src);
//         // THEN – name and superclass field must match the source.
//         assertEquals(expectedName, tgt.getName(), "Name should be copied from source to target");
//         assertEquals(expectedValue, tgt.getValue(), "Superclass field 'value' should be copied from source to target");
//     }

    @Test
    @DisplayName("mirror throws NullPointerException when source is null")
    void mirror_ShouldThrowNPE_WhenSourceIsNull() {
        NamedModel nullSource = null;
        assertThrows(NullPointerException.class, () -> target.mirror(nullSource), "Passing null as the source should raise NullPointerException");
    }

//     @Test
//     @DisplayName("mirror on the same instance leaves state unchanged")
//     void mirror_SameInstance_NoChange() {
//         // GIVEN
//         NamedModel same = new NamedModel();
//         same.setName("Gamma");
//         same.setValue("valSame");
//         // Capture state before mirroring
//         String beforeName = same.getName();
//         String beforeValue = same.getValue();
//         // WHEN
//         same.mirror(same);
//         // THEN – both fields must remain exactly as they were.
//         assertEquals(beforeName, same.getName(), "Name should remain unchanged when mirroring the same instance");
//         assertEquals(beforeValue, same.getValue(), "Superclass field 'value' should remain unchanged when mirroring the same instance");
//     }

//     @Test
//     @DisplayName("mirror propagates null superclass field")
//     void mirror_ShouldPropagateNullSuperclassField() {
//         // GIVEN
//         NamedModel src = new NamedModel();
//         src.setName("X");
//         // superclass field is null
//         src.setValue(null);
//         NamedModel tgt = new NamedModel();
//         tgt.setName("Y");
//         tgt.setValue("notnull");
//         // WHEN
//         tgt.mirror(src);
//         // THEN – name is overwritten and null is propagated for the superclass field.
//         assertEquals("X", tgt.getName(), "Name should be copied from source");
//         assertNull(tgt.getValue(), "Superclass field 'value' should become null after mirroring");
//     }

//     @Test
//     @DisplayName("mirror overwrites superclass fields even when names are equal")
//     void mirror_EqualNames_OverwriteSuperclassField() {
//         // GIVEN
//         NamedModel src = new NamedModel();
//         src.setName("Same");
//         src.setValue("srcVal");
//         NamedModel tgt = new NamedModel();
//         tgt.setName("Same");
//         tgt.setValue("tgtVal");
//         // WHEN
//         tgt.mirror(src);
//         // THEN – name stays the same, but the superclass field is replaced.
//         assertEquals("Same", tgt.getName(), "Name should stay identical");
//         assertEquals("srcVal", tgt.getValue(), "Superclass field 'value' must be overwritten with source's value");
//     }
}