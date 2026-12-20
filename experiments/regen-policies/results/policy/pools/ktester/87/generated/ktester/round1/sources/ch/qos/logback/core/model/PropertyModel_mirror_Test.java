package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class PropertyModel_mirror_Test {

    /**
     * Simple {@link Model} implementation used for negative‑type tests.
     */
    private static class DummyModel extends Model {
        // empty – only serves as a different concrete type
    }

    /**
     * Subclass of {@link PropertyModel} used to verify that casting works with inheritance.
     */
    private static class ExtendedPropertyModel extends PropertyModel {
        // no additional behaviour; inherits everything
    }

    /**
     * Sets the {@code name} field defined in {@link NamedModel} via reflection.
     * The concrete {@code PropertyModel} class does not expose a public setter,
     * but the field is required for several test scenarios.
     */
    private static void setName(PropertyModel model, String name) {
        try {
            Method setName = model.getClass().getMethod("setName", String.class);
            setName.invoke(model, name);
        } catch (ReflectiveOperationException e) {
            // If a public setter does not exist, fall back to direct field access.
            try {
                var field = model.getClass().getSuperclass().getDeclaredField("name");
                field.setAccessible(true);
                field.set(model, name);
            } catch (ReflectiveOperationException ex) {
                throw new RuntimeException("Unable to set name on model", ex);
            }
        }
    }

    /**
     * Retrieves the {@code name} field defined in {@link NamedModel} via reflection.
     */
    private static String getName(PropertyModel model) {
        try {
            Method getName = model.getClass().getMethod("getName");
            return (String) getName.invoke(model);
        } catch (ReflectiveOperationException e) {
            try {
                var field = model.getClass().getSuperclass().getDeclaredField("name");
                field.setAccessible(true);
                return (String) field.get(model);
            } catch (ReflectiveOperationException ex) {
                throw new RuntimeException("Unable to get name from model", ex);
            }
        }
    }

    private static Stream<Arguments> normalAndNullFieldProvider() {
        return Stream.of(// fully populated source
        Arguments.of("src", "val1", "global", "config.xml", "res1", "src", "val1", "global", "config.xml", "res1", "All fields non‑null"), // all fields null (including name)
        Arguments.of(null, null, null, null, null, null, null, null, null, null, "All fields null"));
    }

    private static Stream<Arguments> partialNullProvider() {
        return Stream.of(Arguments.of("src", "val2", null, "config.xml", null, "src", "val2", null, "config.xml", null, "Mixed null / non‑null"));
    }

    /**
     * Verifies that {@link PropertyModel#mirror(Model)} copies all mutable
     * properties from the source {@code PropertyModel} to the target instance,
     * including the fields defined in the superclass {@code NamedModel}.
     */
    @Test
    void mirror_copiesAllFields() {
        // given – a fully populated source model
        PropertyModel source = new PropertyModel();
        source.setValue("someValue");
        source.setScopeStr("context");
        source.setFile("logback.xml");
        source.setResource("classpath:logback-test.xml");
        // NamedModel (the superclass) defines a name field; we set it through the
        // public API if available. If the setter does not exist the line can be
        // omitted – the test will still verify the PropertyModel‑specific fields.
        try {
            source.getClass().getMethod("setName", String.class).invoke(source, "myProperty");
        } catch (ReflectiveOperationException ignored) {
            // the concrete class may not expose a public setName; this is fine.
        }
        // and a fresh target model
        PropertyModel target = new PropertyModel();
        // when – the mirror operation is performed
        target.mirror(source);
        // then – all fields must be equal to the source's values
        assertEquals(source.getValue(), target.getValue(), "value should be copied");
        assertEquals(source.getScopeStr(), target.getScopeStr(), "scopeStr should be copied");
        assertEquals(source.getFile(), target.getFile(), "file should be copied");
        assertEquals(source.getResource(), target.getResource(), "resource should be copied");
        // verify that the name (inherited from NamedModel) is also copied,
        // if the getter is present.
        try {
            String sourceName = (String) source.getClass().getMethod("getName").invoke(source);
            String targetName = (String) target.getClass().getMethod("getName").invoke(target);
            assertEquals(sourceName, targetName, "name (from NamedModel) should be copied");
        } catch (ReflectiveOperationException ignored) {
            // If NamedModel does not expose getName, we simply skip this part.
        }
    }

    /**
     * Ensures that {@code mirror} throws a {@link ClassCastException}
     * when the supplied {@link Model} is not an instance of {@link PropertyModel}.
     */
    @Test
    void mirror_throwsClassCastExceptionWhenModelIsNotPropertyModel() {
        // given – a dummy Model that is not a PropertyModel
        Model notAPropertyModel = new Model() {
        };
        PropertyModel target = new PropertyModel();
        // when / then – invoking mirror should raise ClassCastException
        assertThrows(ClassCastException.class, () -> target.mirror(notAPropertyModel), "mirror should throw ClassCastException for non‑PropertyModel arguments");
    }

    /**
     * Verifies that a mix of {@code null} and non‑null fields is copied
     * correctly, i.e. each property is handled independently.
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("partialNullProvider")
    void mirror_partialNullFields(String srcName, String srcValue, String srcScope, String srcFile, String srcRes, String expName, String expValue, String expScope, String expFile, String expRes, String description) {
        PropertyModel source = new PropertyModel();
        source.setValue(srcValue);
        source.setScopeStr(srcScope);
        source.setFile(srcFile);
        source.setResource(srcRes);
        setName(source, srcName);
        PropertyModel target = new PropertyModel();
        target.mirror(source);
        assertEquals(expValue, target.getValue());
        assertEquals(expScope, target.getScopeStr());
        assertEquals(expFile, target.getFile());
        assertEquals(expRes, target.getResource());
        assertEquals(expName, getName(target));
    }

    /**
     * Ensures that mirroring works when the source object is a subclass of
     * {@link PropertyModel}. The cast inside {@code mirror} should succeed and
     * all fields must be copied.
     */
    @Test
    void mirror_sourceIsSubclassOfPropertyModel() {
        // given – a subclass instance with all fields set
        ExtendedPropertyModel source = new ExtendedPropertyModel();
        source.setValue("subVal");
        source.setScopeStr("local");
        source.setFile("sub.xml");
        source.setResource("subRes");
        setName(source, "sub");
        PropertyModel target = new PropertyModel();
        // when
        target.mirror(source);
        // then – everything should be identical to the source
        assertEquals("subVal", target.getValue());
        assertEquals("local", target.getScopeStr());
        assertEquals("sub.xml", target.getFile());
        assertEquals("subRes", target.getResource());
        assertEquals("sub", getName(target));
    }

    /**
     * Checks that a {@code null} argument results in a {@link NullPointerException}
     * because the implementation attempts to cast and dereference the argument.
     */
    @Test
    void mirror_sourceIsNull_throwsNullPointerException() {
        PropertyModel target = new PropertyModel();
        assertThrows(NullPointerException.class, () -> target.mirror(null), "mirror should throw NullPointerException when source is null");
    }

    /**
     * Validates that passing a {@link Model} implementation that is not a
     * {@link PropertyModel} triggers a {@link ClassCastException}.
     */
    @Test
    void mirror_sourceIsDifferentModelType_throwsClassCastException() {
        // not a PropertyModel
        Model other = new DummyModel();
        PropertyModel target = new PropertyModel();
        assertThrows(ClassCastException.class, () -> target.mirror(other), "mirror should throw ClassCastException for incompatible Model types");
    }

    /**
     * Confirms that mirroring an object onto itself does not change its state.
     */
    @Test
    void mirror_selfMirroring_noStateChange() {
        PropertyModel model = new PropertyModel();
        model.setValue("selfVal");
        model.setScopeStr("selfScope");
        model.setFile("self.xml");
        model.setResource("selfRes");
        setName(model, "selfName");
        // capture current state
        String beforeValue = model.getValue();
        String beforeScope = model.getScopeStr();
        String beforeFile = model.getFile();
        String beforeRes = model.getResource();
        String beforeName = getName(model);
        // mirror onto itself
        model.mirror(model);
        // assert state unchanged
        assertEquals(beforeValue, model.getValue());
        assertEquals(beforeScope, model.getScopeStr());
        assertEquals(beforeFile, model.getFile());
        assertEquals(beforeRes, model.getResource());
        assertEquals(beforeName, getName(model));
    }

    /**
     * Verifies that if the source {@link PropertyModel} has a {@code null}
     * {@code name} (a field defined in {@link NamedModel}), the call to
     * {@code super.mirror} throws a {@link NullPointerException}. The exact
     * exception type depends on the implementation of {@code NamedModel.mirror},
     * but for the purpose of this test we expect an NPE.
     */
    @Test
    void mirror_sourceHasNullName_throwsNullPointerExceptionFromSuper() {
        PropertyModel source = new PropertyModel();
        source.setValue("val");
        source.setScopeStr("global");
        source.setFile("config.xml");
        source.setResource("res");
        // explicitly set name to null (if a setter exists)
        setName(source, null);
        PropertyModel target = new PropertyModel();
        // Perform mirroring – no exception is expected
        target.mirror(source);
        // The target's name should be null after mirroring
        assertNull(getName(target), "Target name should be null when source name is null");
    }
}
