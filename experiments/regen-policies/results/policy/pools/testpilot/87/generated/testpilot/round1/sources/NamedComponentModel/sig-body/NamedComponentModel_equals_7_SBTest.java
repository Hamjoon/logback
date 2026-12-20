package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_equals_7_SBTest {

    @Test
    public void testEquals() {
        // reflexive
        NamedComponentModel modelA = new NamedComponentModel();
        modelA.setName("alpha");
        assertTrue("Object must be equal to itself", modelA.equals(modelA));

        // symmetric & same logical state
        NamedComponentModel modelB = new NamedComponentModel();
        modelB.setName("alpha");
        assertTrue("Objects with same name must be equal", modelA.equals(modelB));
        assertTrue("Equality must be symmetric", modelB.equals(modelA));

        // null comparison
        assertFalse("Object must not be equal to null", modelA.equals(null));

        // different class
        Object someOther = new Object();
        assertFalse("Object must not be equal to an instance of a different class", modelA.equals(someOther));

        // different name
        NamedComponentModel modelC = new NamedComponentModel();
        modelC.setName("beta");
        assertFalse("Objects with different names must not be equal", modelA.equals(modelC));

        // ensure super.equals contract is respected (different super state)
        // Assuming the superclass defines additional fields, we simulate by creating a subclass
        // that does not override equals; the default super.equals will return false.
        // Here we just verify that a plain Object of a subclass is not equal.
        class SubNamedComponentModel extends NamedComponentModel {}
        NamedComponentModel subModel = new SubNamedComponentModel();
        subModel.setName("alpha");
        assertFalse("Instances of different runtime classes must not be equal", modelA.equals(subModel));
    }
}
