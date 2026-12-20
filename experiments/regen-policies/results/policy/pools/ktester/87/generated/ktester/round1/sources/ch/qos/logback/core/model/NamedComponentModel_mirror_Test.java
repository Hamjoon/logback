package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NamedComponentModel_mirror_Test {

    private NamedComponentModel target;

    private NamedComponentModel source;

    @BeforeEach
    void setupBeforeEach() {
        target = new NamedComponentModel();
        source = new NamedComponentModel();
    }

    /**
     * Supplies the different name scenarios for {@link #mirror_ShouldCopyVariousNames}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> nameProvider() {
        // 10,000 characters
        String longString = "a".repeat(10_000);
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("sourceName", "sourceName"), org.junit.jupiter.params.provider.Arguments.of(null, null), org.junit.jupiter.params.provider.Arguments.of("", ""), org.junit.jupiter.params.provider.Arguments.of("   ", "   "), org.junit.jupiter.params.provider.Arguments.of(longString, longString));
    }

    /**
     * Verify that {@code mirror} copies the {@code name} field from the source
     * instance to the target instance.
     */
    @Test
    void mirror_ShouldCopyNameFromSource() {
        // given
        String expectedName = "myComponent";
        source.setName(expectedName);
        // (other fields of ComponentModel are left at their defaults – they are
        //  handled by super.mirror and are not part of this unit test.)
        // when
        target.mirror(source);
        // then
        assertEquals(expectedName, target.getName(), "The target's name should be equal to the source's name after mirroring.");
    }

    /**
     * Verify that calling {@code mirror} with a {@link Model} that is **not**
     * a {@link NamedComponentModel} results in a {@link ClassCastException}.
     */
    @Test
    void mirror_WithIncompatibleModel_ShouldThrowClassCastException() {
        // given
        // a mock that is not a NamedComponentModel
        Model incompatibleModel = mock(Model.class);
        // when / then
        assertThrows(ClassCastException.class, () -> target.mirror(incompatibleModel), "Mirroring with an incompatible Model type must throw ClassCastException.");
    }

    /**
     * Verify that calling {@code mirror} with {@code null} propagates a
     * {@link NullPointerException}. The implementation casts the argument to
     * {@link NamedComponentModel} and then delegates to {@code super.mirror},
     * both of which will fail when the argument is {@code null}.
     */
    @Test
    void mirror_WithNullArgument_ShouldThrowNullPointerException() {
        // given
        Model nullModel = null;
        // when / then
        assertThrows(NullPointerException.class, () -> target.mirror(nullModel), "Mirroring with a null argument should throw NullPointerException.");
    }

    /**
     * Parameterized test that checks copying of various {@code name} values,
     * including {@code null}, empty, whitespace‑only and a very long string.
     *
     * @param sourceName the name set on the source instance
     * @param expected   the expected name on the target after mirroring
     */
    @ParameterizedTest(name = "[{index}] source name = \"{0}\"")
    @MethodSource("nameProvider")
    void mirror_ShouldCopyVariousNames(String sourceName, String expected) {
        // given
        source.setName(sourceName);
        // when
        target.mirror(source);
        // then
        assertEquals(expected, target.getName(), () -> "Expected target name to be \"" + expected + "\" after mirroring.");
    }

    /**
     * Verify that mirroring an object onto itself does not alter its {@code name}
     * (or throw an exception). This also exercises the {@code super.mirror}
     * call with the same instance.
     */
    @Test
    void mirror_SelfMirroring_ShouldLeaveStateUnchanged() {
        // given
        String originalName = "selfName";
        target.setName(originalName);
        // when
        // source == target
        target.mirror(target);
        // then
        assertEquals(originalName, target.getName(), "Self‑mirroring should keep the name unchanged.");
    }
}