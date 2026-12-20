package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NamedModel_mirror_Test {

    private static Stream<Arguments> provideSourceModelsForNormalBehavior() {
        return Stream.of(// non‑null name – should be copied verbatim
        Arguments.of("sourceName", "sourceName"), // null name – should result in a null target name (no NPE)
        Arguments.of(null, null));
    }

    @Test
    void mirrorCopiesNameFromSource() {
        // given
        NamedModel source = new NamedModel();
        source.setName("sourceName");
        NamedModel target = new NamedModel();
        target.setName("originalName");
        // when
        target.mirror(source);
        // then
        assertEquals("sourceName", target.getName(), "Target name should be copied from the source model");
    }

    @Test
    void mirrorThrowsClassCastExceptionWhenArgumentIsNotNamedModel() {
        // given
        Model notANamedModel = mock(Model.class);
        NamedModel target = new NamedModel();
        // when / then
        assertThrows(ClassCastException.class, () -> target.mirror(notANamedModel), "mirror should throw ClassCastException when the argument is not a NamedModel");
    }

    /**
     * Verifies that {@code mirror} copies the {@code name} field from the source
     * {@link NamedModel} to the target, regardless of whether the source name
     * is {@code null} or a concrete string.
     */
    @ParameterizedTest(name = "source name = {0}")
    @MethodSource("provideSourceModelsForNormalBehavior")
    void mirrorNormalBehavior(String sourceName, String expectedName) {
        // given
        NamedModel source = new NamedModel();
        source.setName(sourceName);
        NamedModel target = new NamedModel();
        target.setName("original");
        // when
        target.mirror(source);
        // then
        assertEquals(expectedName, target.getName(), "Target name should match the source name after mirror");
    }

    /**
     * The implementation casts the argument to {@link NamedModel} before
     * delegating to {@code super.mirror}. Passing {@code null} therefore leads
     * to a {@link NullPointerException} when the cast result is dereferenced.
     */
    @Test
    void mirrorNullArgumentThrowsNullPointerException() {
        NamedModel target = new NamedModel();
        assertThrows(NullPointerException.class, () -> target.mirror(null), "mirror(null) should throw NullPointerException");
    }
}
