package ch.qos.logback.core.model;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
// class ImportModel_mirror_Test {

    protected String name;

    private static Stream<ImportModel> successfulCopyProvider() {
        ImportModel model1 = new ImportModel();
        model1.setClassName("com.example.Foo");
        ImportModel model2 = new ImportModel();
        model2.setClassName("org.sample.Bar");
        return Stream.of(model1, model2);
    }

//     protected void mirror(Model that) {
//         this.name = that.name;
//     }

    protected abstract Model makeNewInstance();

    public static Model duplicate(Model original) {
        Model copy = original.makeNewInstance();
        copy.mirror(original);
        return copy;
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
        // given a Model that is NOT an ImportModel
        Model otherModel = new Model() {

            @Override
            protected void mirror(Model that) {
                // no‑op
            }

            @Override
            protected Model makeNewInstance() {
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

    @Test
    void mirrorCopiesSuperclassField() throws Exception {
        // given: source with both subclass and superclass fields set
        ImportModel source = new ImportModel();
        source.setClassName("A");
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

    @Test
    void mirrorThrowsNullPointerExceptionWhenArgumentIsNull() {
        // given
        ImportModel target = new ImportModel();
        // when / then
        assertThrows(NullPointerException.class, () -> target.mirror(null), "mirror should throw NullPointerException when the argument is null");
    }
}