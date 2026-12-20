package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class AppenderRefModel_mirror_Test {

    /**
     * Shared test data used by several test methods.
     */
    private static final String REF_VALUE = "myAppender";

    /**
     * Shared constant used by several test cases.
     */
    private static final String INITIAL_REF = "initialRef";

    /**
     * Simple subclass used only for the test.
     */
    static class CustomAppenderRefModel extends AppenderRefModel {
        // No extra behaviour; inherits everything.
    }

    static Stream<Arguments> provideMirrorSuccessCases() {
        return Stream.of(// normal non‑null value
        Arguments.of("fileAppender"), // null value
        Arguments.of((String) null));
    }

    static Stream<Arguments> provideInvalidArgumentCases() {
        Model notAnAppenderRef = new Model() {
        };
        return Stream.of(Arguments.of(notAnAppenderRef, ClassCastException.class), Arguments.of(null, NullPointerException.class));
    }

    /**
     * Verifies that {@code mirror} copies the {@code ref} field from the source
     * {@link AppenderRefModel} to the target instance.
     */
    @Test
    void mirrorCopiesRefFromSource() {
        // GIVEN
        AppenderRefModel source = new AppenderRefModel();
        source.setRef(REF_VALUE);
        AppenderRefModel target = new AppenderRefModel();
        // ensure the value is overwritten
        target.setRef("differentRef");
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals(REF_VALUE, target.getRef(), "The target's ref should be equal to the source's ref after mirroring.");
    }

    /**
     * Verifies that invoking {@code mirror} with a {@link Model} that is not an
     * {@link AppenderRefModel} results in a {@link ClassCastException}.
     */
    @Test
    void mirrorThrowsClassCastExceptionForWrongModelType() {
        // GIVEN
        Model wrongModel = new Model() {
        };
        AppenderRefModel target = new AppenderRefModel();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> target.mirror(wrongModel), "Calling mirror with a Model that is not an AppenderRefModel should throw ClassCastException.");
    }

    /**
     * Mirrors a source {@link AppenderRefModel} into a target and checks that the
     * {@code ref} field is copied correctly. Covers both a regular string and a
     * {@code null} value.
     */
    @ParameterizedTest(name = "[{index}] source.ref = \"{0}\"")
    @MethodSource("provideMirrorSuccessCases")
    void mirrorSuccess(String sourceRef) {
        // GIVEN
        AppenderRefModel source = new AppenderRefModel();
        source.setRef(sourceRef);
        AppenderRefModel target = new AppenderRefModel();
        // ensure the value is overwritten
        target.setRef(INITIAL_REF);
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals(sourceRef, target.getRef(), "The target's ref should be identical to the source's ref after mirroring.");
    }

    @Test
    void overwriteExistingRef() {
        // GIVEN
        AppenderRefModel source = new AppenderRefModel();
        source.setRef("fileAppender");
        AppenderRefModel target = new AppenderRefModel();
        // different initial value
        target.setRef("consoleAppender");
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals("fileAppender", target.getRef(), "The existing ref should be overwritten by the source's ref.");
    }

    @Test
    void selfMirrorDoesNotChangeRef() {
        // GIVEN
        AppenderRefModel instance = new AppenderRefModel();
        instance.setRef("databaseAppender");
        // WHEN
        instance.mirror(instance);
        // THEN
        assertEquals("databaseAppender", instance.getRef(), "Mirroring an object onto itself should leave the ref unchanged.");
    }

    @Test
    void emptyStringRefIsCopied() {
        // GIVEN
        AppenderRefModel source = new AppenderRefModel();
        source.setRef("");
        AppenderRefModel target = new AppenderRefModel();
        target.setRef(INITIAL_REF);
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals("", target.getRef(), "An empty string ref must be copied exactly.");
    }

    @Test
    void whitespaceRefIsCopied() {
        // GIVEN
        AppenderRefModel source = new AppenderRefModel();
        // three spaces
        source.setRef("   ");
        AppenderRefModel target = new AppenderRefModel();
        target.setRef(INITIAL_REF);
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals("   ", target.getRef(), "A whitespace‑only ref must be copied without trimming.");
    }

    @Test
    void subclassSourceIsAccepted() {
        // GIVEN
        CustomAppenderRefModel source = new CustomAppenderRefModel();
        source.setRef("customAppender");
        AppenderRefModel target = new AppenderRefModel();
        target.setRef(INITIAL_REF);
        // WHEN
        // casting works because source is an AppenderRefModel
        target.mirror(source);
        // THEN
        assertEquals("customAppender", target.getRef(), "Ref from a subclass instance should be copied correctly.");
    }

    @Test
    void longRefStringIsCopied() {
        // GIVEN
        // 10,000‑character string
        String longRef = "a".repeat(10_000);
        AppenderRefModel source = new AppenderRefModel();
        source.setRef(longRef);
        AppenderRefModel target = new AppenderRefModel();
        target.setRef(INITIAL_REF);
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals(longRef, target.getRef(), "The long ref string must be copied exactly, without truncation.");
    }

    @Test
    void specialCharactersRefIsCopied() {
        // GIVEN
        String special = "!@#$%^&*()_+-=[]{}|;:\\\",.<>/?`~";
        AppenderRefModel source = new AppenderRefModel();
        source.setRef(special);
        AppenderRefModel target = new AppenderRefModel();
        target.setRef(INITIAL_REF);
        // WHEN
        target.mirror(source);
        // THEN
        assertEquals(special, target.getRef(), "Ref containing special characters must be copied verbatim.");
    }

    @ParameterizedTest(name = "[{index}] expects {1}")
    @MethodSource("provideInvalidArgumentCases")
    void mirrorInvalidArgument(Model wrongModel, Class<? extends Throwable> expectedException) {
        // GIVEN
        AppenderRefModel target = new AppenderRefModel();
        // WHEN / THEN
        assertThrows(expectedException, () -> target.mirror(wrongModel), "Calling mirror with an invalid argument should throw " + expectedException.getSimpleName());
    }
}
