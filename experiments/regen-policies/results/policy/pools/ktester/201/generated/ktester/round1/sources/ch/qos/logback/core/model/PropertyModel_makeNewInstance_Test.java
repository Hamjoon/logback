import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PropertyModel_makeNewInstance_Test {

    // Simple subclass used in one of the tests
//     class SubPropertyModel extends PropertyModel {
    }

    // No override of makeNewInstance – inherits the protected implementation
//     @Test
//     void makeNewInstance_returnsFreshPropertyModel() {
//         // GIVEN: an existing PropertyModel with some state
//         PropertyModel original = new PropertyModel();
//         original.setValue("someValue");
//         original.setFile("someFile");
//         original.setResource("someResource");
//         original.setScopeStr("someScope");
//         // WHEN: makeNewInstance is invoked
//         PropertyModel fresh = original.makeNewInstance();
//         // THEN: a new, distinct instance is returned with default (null) fields
//         assertNotNull(fresh, "makeNewInstance should not return null");
//         assertNotSame(original, fresh, "makeNewInstance should return a different instance");
//         assertEquals(PropertyModel.class, fresh.getClass(), "The fresh instance must be of type PropertyModel");
//         // All properties of the fresh instance should be null (default state)
//         assertNull(fresh.getValue(), "Fresh instance should have null value");
//         assertNull(fresh.getFile(), "Fresh instance should have null file");
//         assertNull(fresh.getResource(), "Fresh instance should have null resource");
//         assertNull(fresh.getScopeStr(), "Fresh instance should have null scopeStr");
//     }

    /**
     * Ensure that the fresh instance is not considered equal to the original
     * when the original contains non‑null values.
     */
//     @Test
//     void freshInstance_isNotEqualToOriginalWithState() {
//         // GIVEN: an original model populated with data
//         PropertyModel original = new PropertyModel();
//         original.setValue("v1");
//         original.setFile("f1");
//         original.setResource("r1");
//         original.setScopeStr("s1");
//         // WHEN: a new instance is created
//         PropertyModel fresh = original.makeNewInstance();
//         // THEN: they must not be equal (assuming equals checks the fields)
//         assertNotEquals(original, fresh, "A fresh instance with default fields should not be equal to the populated original");
//     }

    /**
     * Verify that invoking {@code makeNewInstance()} on a subclass still returns a plain
     * {@link PropertyModel} and does not copy any state from the subclass instance.
     */
//     @Test
//     void makeNewInstance_onSubclass_returnsBasePropertyModel() {
//         // GIVEN: a subclass that adds no extra behaviour
//         SubPropertyModel sub = new SubPropertyModel();
//         sub.setValue("subValue");
//         sub.setFile("subFile");
//         sub.setResource("subResource");
//         sub.setScopeStr("subScope");
//         // WHEN: the protected method is called on the subclass instance
//         PropertyModel fresh = sub.makeNewInstance();
//         // THEN: the returned object must be a plain PropertyModel, not the subclass
//         assertEquals(PropertyModel.class, fresh.getClass(), "makeNewInstance should always create a new PropertyModel, not a subclass instance");
//         // And its fields must be reset to default (null)
//         assertNull(fresh.getValue(), "Fresh instance should have null value");
//         assertNull(fresh.getFile(), "Fresh instance should have null file");
//         assertNull(fresh.getResource(), "Fresh instance should have null resource");
//         assertNull(fresh.getScopeStr(), "Fresh instance should have null scopeStr");
//     }
}