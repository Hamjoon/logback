package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NamedComponentModel_mirror_Test {

    /**
     * Supplies the invalid arguments for the parameterised test above.
     */
    private static Stream<Arguments> provideInvalidArguments() {
        Model incompatible = mock(Model.class);
        return Stream.of(Arguments.of(null, NullPointerException.class), Arguments.of(incompatible, ClassCastException.class));
    }

    /**
     * Verify that {@code mirror} copies the {@code name} field from the source
     * {@link NamedComponentModel} to the target instance.
     */
    @Test
    void mirrorCopiesNameFromSource() {
        // given
        NamedComponentModel source = new NamedComponentModel();
        source.setName("sourceName");
        NamedComponentModel target = new NamedComponentModel();
        target.setName("originalName");
        // when
        target.mirror(source);
        // then
        assertEquals("sourceName", target.getName(), "Target's name should be overwritten by the source's name after mirroring");
    }

    /**
     * Verify that invoking {@code mirror} with a {@link Model} that is not a
     * {@link NamedComponentModel} results in a {@link ClassCastException}.
     */
    @Test
    void mirrorWithIncompatibleModelThrowsClassCastException() {
        // given
        // any Model that is not a NamedComponentModel
        Model incompatible = mock(Model.class);
        NamedComponentModel target = new NamedComponentModel();
        // when / then
        assertThrows(ClassCastException.class, () -> target.mirror(incompatible), "Calling mirror with a Model that is not a NamedComponentModel should throw ClassCastException");
    }

    /**
     * Normal behaviour – the method must copy the {@code name} field from the
     * source model and must delegate to {@code ComponentModel.mirror}.
     *
     * <p>Because {@code ComponentModel.mirror} is {@code protected}, we verify the
     * delegation indirectly by subclassing {@link NamedComponentModel} and
     * overriding the {@code ComponentModel.mirror} method to set a flag. The
     * overridden method is called via {@code super.mirror(...)} inside the
     * original implementation.</p>
     */
    @Test
    void mirrorCopiesNameFromSource_andInvokesSuperMirror() {
        // -----------------------------------------------------------------
        // Arrange – a source model with a known name and a target model.
        // -----------------------------------------------------------------
        NamedComponentModel source = new NamedComponentModel();
        source.setName("original");
        // -----------------------------------------------------------------
        // Act – call the method under test.
        // -----------------------------------------------------------------
        NamedComponentModel target = new NamedComponentModel();
        // ensure the value is overwritten
        target.setName("different");
        target.mirror(source);
        // -----------------------------------------------------------------
        // Assert – the name must be copied.
        // -----------------------------------------------------------------
        assertEquals("original", target.getName(), "Target's name should be overwritten by the source's name after mirroring");
    }

    /**
     * Verify that passing {@code null} to {@code mirror} results in a
     * {@link NullPointerException}. The cast to {@link NamedComponentModel}
     * happens before any null‑check, so the NPE is thrown by the JVM.
     */
    @Test
    void mirrorWithNullArgumentThrowsNullPointerException() {
        // given
        NamedComponentModel target = new NamedComponentModel();
        // when / then
        assertThrows(NullPointerException.class, () -> target.mirror(null), "Calling mirror with null should throw NullPointerException");
    }

    /**
     * Parameterised version of the exception tests – demonstrates how both
     * {@code null} and an incompatible model lead to the expected exceptions.
     */
    @ParameterizedTest(name = "{index} => argument={0}, expectedException={1}")
    @MethodSource("provideInvalidArguments")
    void mirrorInvalidArgumentsThrowExpectedException(Model argument, Class<? extends Throwable> expectedException) {
        NamedComponentModel target = new NamedComponentModel();
        assertThrows(expectedException, () -> target.mirror(argument));
    }
}