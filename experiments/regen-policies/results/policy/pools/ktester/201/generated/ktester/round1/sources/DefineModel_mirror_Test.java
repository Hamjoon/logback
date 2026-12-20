package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DefineModel_mirror_Test {

    /**
     * Helper that sets the {@code name} property on a {@link DefineModel}
     * via reflection. The actual {@code NamedComponentModel} base class is
     * not part of the provided snippet, so we use reflection to avoid compile‑time
     * dependencies on its API.
     */
    private void setName(DefineModel model, String name) {
        try {
            Method setter = model.getClass().getSuperclass().getDeclaredMethod("setName", String.class);
            setter.setAccessible(true);
            setter.invoke(model, name);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set name via reflection", e);
        }
    }

    /**
     * Helper that retrieves the {@code name} property from a {@link DefineModel}
     * via reflection.
     */
    private String getName(DefineModel model) {
        try {
            Method getter = model.getClass().getSuperclass().getDeclaredMethod("getName");
            getter.setAccessible(true);
            return (String) getter.invoke(model);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get name via reflection", e);
        }
    }

    /**
     * Supplies test arguments for {@link #mirrorCopiesScopeStrAndName}.
     *
     * Each {@link Arguments} consists of:
     * <ol>
     *   <li>source scopeStr</li>
     *   <li>source name</li>
     *   <li>expected scopeStr after mirroring</li>
     *   <li>expected name after mirroring</li>
     * </ol>
     */
    private static Stream<Arguments> provideMirrorCopyCases() {
        return Stream.of(// Normal case: non‑null, non‑empty scope string
        Arguments.of("global", "source", "global", "source"), // Boundary case: empty scope string
        Arguments.of("", "emptyScope", "", "emptyScope"));
    }

    /**
     * Verifies that {@link DefineModel#mirror(Model)} copies the {@code scopeStr}
     * value from the source {@link DefineModel} to the target instance and that
     * the method executes without throwing an exception.
     */
    @Test
    void mirror_copiesScopeStrFromSource() {
        // GIVEN – a source DefineModel with a specific scope string
        DefineModel source = new DefineModel();
        source.setScopeStr("sourceScope");
        // AND – a target DefineModel with a different initial scope string
        DefineModel target = new DefineModel();
        target.setScopeStr("initialScope");
        // WHEN – the target mirrors the source
        target.mirror(source);
        // THEN – the target's scopeStr must be equal to the source's scopeStr
        assertEquals("sourceScope", target.getScopeStr(), "mirror should copy the scopeStr from the source model");
        // AND – the source instance remains unchanged
        assertEquals("sourceScope", source.getScopeStr(), "source model should retain its original scopeStr");
    }

    /**
     * Parameterized test that verifies {@code mirror} copies both {@code scopeStr}
     * and the inherited {@code name} field from the source model to the target.
     *
     * The test data includes a normal case (non‑null, non‑empty scope) and a
     * boundary case (empty string scope).
     */
    @ParameterizedTest(name = "[{index}] sourceScope=''{0}'', sourceName=''{1}''")
    @MethodSource("provideMirrorCopyCases")
    void mirrorCopiesScopeStrAndName(String sourceScope, String sourceName, String expectedScope, String expectedName) {
        // GIVEN – a source DefineModel with the supplied scope and name
        DefineModel source = new DefineModel();
        source.setScopeStr(sourceScope);
        setName(source, sourceName);
        // AND – a target DefineModel with different initial values
        DefineModel target = new DefineModel();
        target.setScopeStr("initialScope");
        setName(target, "initialName");
        // WHEN – the target mirrors the source
        target.mirror(source);
        // THEN – the target's scopeStr and name must match the source's values
        assertEquals(expectedScope, target.getScopeStr(), "mirror should copy the scopeStr from the source model");
        assertEquals(expectedName, getName(target), "mirror should copy the name from the source model via super.mirror");
        // AND – the source instance must remain unchanged
        assertEquals(sourceScope, source.getScopeStr(), "source model's scopeStr must stay unchanged");
        assertEquals(sourceName, getName(source), "source model's name must stay unchanged");
    }

    /**
     * Verifies that passing a {@link Model} instance that is not a {@link DefineModel}
     * results in a {@link ClassCastException} because the implementation casts the
     * argument to {@code DefineModel} without checking its type.
     */
    @Test
    void testMirrorClassCastException() {
        // GIVEN – a target DefineModel
        DefineModel target = new DefineModel();
        // AND – a dummy Model subclass that is NOT DefineModel
        Model dummy = new Model() {
        };
        // WHEN / THEN – mirroring should throw ClassCastException
        assertThrows(ClassCastException.class, () -> target.mirror(dummy), "mirror should throw ClassCastException when the argument is not a DefineModel");
    }
}
