import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ComponentModel_mirror_Test {

    private TestableComponentModel source;

    private TestableComponentModel target;

    /**
     * Simple subclass that makes the protected {@code mirror} method public for testing.
     */
//     private static class TestableComponentModel extends ComponentModel {

//         void invokeMirror(Model that) {
//             // call the protected method defined in {@link NamedModel}
//             super.mirror(that);
//         }
    }

    /**
     * Minimal concrete subclass used to verify type‑checking in {@code mirror}.
     */
//     private static class OtherModel extends Model {
    }

    @BeforeEach
    void setupBeforeEach() {
        source = new TestableComponentModel();
        target = new TestableComponentModel();
    }

//     @Test
//     @DisplayName("mirror copies className from source to target")
//     void mirrorCopiesClassName() {
//         // given
//         String expectedClassName = "com.example.MyComponent";
//         source.setClassName(expectedClassName);
//         // when
//         target.invokeMirror(source);
//         // then
//         assertEquals(expectedClassName, target.getClassName(), "Target's className should be identical to source's after mirroring");
//     }

//     @Test
//     @DisplayName("mirror throws ClassCastException when passed a non‑ComponentModel")
//     void mirrorThrowsWhenWrongType() {
//         // given
//         Model wrongType = new Model() {
//         };
//         // when / then
//         assertThrows(ClassCastException.class, () -> target.invokeMirror(wrongType), "Calling mirror with a Model that is not a ComponentModel must throw ClassCastException");
//     }

//     @Test
//     @DisplayName("mirror throws NullPointerException when passed null")
//     void testMirror_NullArgument() {
//         // given: a null argument
//         Model nullModel = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> target.invokeMirror(nullModel), "Passing a null Model to mirror should result in a NullPointerException");
//     }

//     @Test
//     @DisplayName("mirror throws ClassCastException when passed an OtherModel instance")
//     void testMirror_WrongType() {
//         // given: an instance of a different Model subclass
//         Model other = new OtherModel();
//         // when / then
//         assertThrows(ClassCastException.class, () -> target.invokeMirror(other), "Providing a Model instance that is not a ComponentModel triggers a ClassCastException");
//     }
}