import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NamedModel_makeNewInstance_Test {

    /**
     * Simple subclass that does not override {@code makeNewInstance()}
     */
//     static class NamedModelSub extends NamedModel {
    }

    // No override – inherits makeNewInstance()
//     @Test
//     void makeNewInstance_returnsNewNamedModelWithDefaultState() {
//         // given: an existing NamedModel (optionally with a name set)
//         NamedModel original = new NamedModel();
//         original.setName("original-name");
//         // when: a new instance is created via the protected method
//         NamedModel newInstance = original.makeNewInstance();
//         // then: the new instance is not null, not the same object,
//         // and its name field is in the default state (null)
//         assertNotNull(newInstance, "makeNewInstance() should not return null");
//         assertNotSame(original, newInstance, "makeNewInstance() should return a different object than the caller");
//         assertNull(newInstance.getName(), "A freshly created NamedModel should have a null name");
//     }

    /**
     * Verify that {@code makeNewInstance()} creates a fresh {@link NamedModel}
     * object that is a different reference from the caller.
     */
//     @Test
//     void makeNewInstance_returnsDifferentObject() {
//         // given
//         NamedModel original = new NamedModel();
//         original.setName("original-name");
//         // when
//         NamedModel newInstance = original.makeNewInstance();
//         // then
//         assertNotNull(newInstance, "makeNewInstance() should not return null");
//         assertNotSame(original, newInstance, "makeNewInstance() should return a different object than the caller");
//         assertEquals(NamedModel.class, newInstance.getClass(), "The returned instance must be of type NamedModel");
//     }

    /**
     * Confirm that the newly created instance has its {@code name} property
     * unset (i.e. {@code null}) which represents the default state.
     */
//     @Test
//     void makeNewInstance_hasNullNameByDefault() {
//         // given
//         NamedModel original = new NamedModel();
//         // when
//         NamedModel newInstance = original.makeNewInstance();
//         // then
//         assertNull(newInstance.getName(), "A freshly created NamedModel should have a null name");
//     }

    /**
     * Ensure that changes to the original object's state do not affect the
     * instance returned by {@code makeNewInstance()} – the two objects must be
     * completely independent.
     */
//     @Test
//     void makeNewInstance_isIndependentFromOriginal() {
//         // given
//         NamedModel original = new NamedModel();
//         original.setName("original-name");
//         // when
//         NamedModel newInstance = original.makeNewInstance();
//         // mutate the original after creation
//         original.setName("modified-name");
//         // then
//         assertNull(newInstance.getName(), "The new instance must retain its default state (null name) even after the original is modified");
//         assertEquals("modified-name", original.getName(), "The original object should reflect the mutation");
//     }

    /**
     * Validate that the protected implementation in {@link NamedModel} always
     * constructs a plain {@link NamedModel}, even when the method is invoked
     * from a subclass that does not override it.
     */
//     @Test
//     void makeNewInstance_fromSubclass_returnsNamedModelNotSubclass() {
//         // given: a subclass that inherits the protected method unchanged
//         NamedModelSub subclassInstance = new NamedModelSub();
//         // when
//         NamedModel returned = subclassInstance.makeNewInstance();
//         // then
//         assertNotNull(returned, "Returned instance must not be null");
//         assertEquals(NamedModel.class, returned.getClass(), "makeNewInstance() should always return a plain NamedModel, not the subclass type");
//     }
}