package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ImportModel_mirror_Test {

    /**
     * Parameter provider for successful copy scenarios.
     * Each element supplies a source ImportModel with a specific className.
     */
    private static Stream<ImportModel> successfulCopyProvider() {
        ImportModel model1 = new ImportModel();
        model1.setClassName("com.example.Foo");
        ImportModel model2 = new ImportModel();
        model2.setClassName("org.sample.Bar");
        return Stream.of(model1, model2);
    }

    @Test
    void mirrorCopiesClassName() {
        // given
        ImportModel source = new ImportModel();
        String expectedClassName = "com.example.MyClass";
        source.setClassName(expectedClassName);
        ImportModel target = new ImportModel();
        // when
        target.mirror(source);
        // then
        assertEquals(expectedClassName, target.getClassName(), "mirror should copy the className from the source ImportModel");
    }

    @Test
    void mirrorThrowsClassCastExceptionWhenModelIsNotImportModel() {
        // given
        Model otherModel = new Model() {

            @Override
            protected void mirror(Model that) {
                // no‑op for this anonymous subclass
            }

            @Override
            protected ImportModel makeNewInstance() {
                return null;
            }
        };
        ImportModel target = new ImportModel();
        // when / then
        assertThrows(ClassCastException.class, () -> target.mirror(otherModel), "mirror should throw ClassCastException when the argument is not an ImportModel");
    }

    @ParameterizedTest(name = "mirror should copy className \"{0}\"")
    @MethodSource("successfulCopyProvider")
    void mirrorCopiesClassNameParameterized(ImportModel source) {
        // given
        ImportModel target = new ImportModel();
        // when
        target.mirror(source);
        // then
        assertEquals(source.getClassName(), target.getClassName(), "mirror must copy the className from source to target");
    }

    /**
     * Verifies that fields defined in the superclass {@code Model}
     * are also mirrored via the call to {@code super.mirror(actual)}.
     * The test uses reflection because the superclass does not expose
     * a public accessor for the field {@code name}.
     */
    @Test
    void mirrorCopiesSuperclassField() throws Exception {
        // given: create source and set both superclass and subclass fields
        ImportModel source = new ImportModel();
        source.setClassName("A");
        // Use reflection to set the protected field 'name' defined in Model
        Field nameField = Model.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(source, "base");
        ImportModel target = new ImportModel();
        // when
        target.mirror(source);
        // then: subclass field
        assertEquals("A", target.getClassName(), "className should be copied from source to target");
        // then: superclass field
        String targetName = (String) nameField.get(target);
        assertEquals("base", targetName, "superclass field 'name' should be copied via super.mirror");
    }

    /**
     * Passing {@code null} to {@code mirror} should result in a
     * {@link NullPointerException}. The exception originates from the
     * attempt to cast {@code null} to {@code ImportModel} and subsequently
     * invoking {@code super.mirror(null)}.
     */
    @Test
    void mirrorThrowsNullPointerExceptionWhenArgumentIsNull() {
        // given
        ImportModel target = new ImportModel();
        // when / then
        assertThrows(NullPointerException.class, () -> target.mirror(null), "mirror should throw NullPointerException when the argument is null");
    }
}
