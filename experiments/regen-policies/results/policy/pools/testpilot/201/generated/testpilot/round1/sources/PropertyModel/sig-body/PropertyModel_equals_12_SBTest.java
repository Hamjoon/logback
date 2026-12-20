package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_equals_12_SBTest {

    @Test
    public void testEquals() {
        // Create two identical PropertyModel instances
        PropertyModel p1 = new PropertyModel();
        p1.setName("myProp");
        p1.setValue("myValue");
        p1.setScopeStr("context");
        p1.setFile("config.xml");
        p1.setResource("resource.xml");

        PropertyModel p2 = new PropertyModel();
        p2.setName("myProp");
        p2.setValue("myValue");
        p2.setScopeStr("context");
        p2.setFile("config.xml");
        p2.setResource("resource.xml");

        // Reflexive
        assertTrue(p1.equals(p1));

        // Symmetric and consistent for equal objects
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // Inequality when any field differs
        PropertyModel pDiffFile = new PropertyModel();
        pDiffFile.setName("myProp");
        pDiffFile.setValue("myValue");
        pDiffFile.setScopeStr("context");
        pDiffFile.setFile("different.xml"); // different
        pDiffFile.setResource("resource.xml");
        assertFalse(p1.equals(pDiffFile));

        PropertyModel pDiffResource = new PropertyModel();
        pDiffResource.setName("myProp");
        pDiffResource.setValue("myValue");
        pDiffResource.setScopeStr("context");
        pDiffResource.setFile("config.xml");
        pDiffResource.setResource("different.xml"); // different
        assertFalse(p1.equals(pDiffResource));

        PropertyModel pDiffScope = new PropertyModel();
        pDiffScope.setName("myProp");
        pDiffScope.setValue("myValue");
        pDiffScope.setScopeStr("different"); // different
        pDiffScope.setFile("config.xml");
        pDiffScope.setResource("resource.xml");
        assertFalse(p1.equals(pDiffScope));

        PropertyModel pDiffValue = new PropertyModel();
        pDiffValue.setName("myProp");
        pDiffValue.setValue("different"); // different
        pDiffValue.setScopeStr("context");
        pDiffValue.setFile("config.xml");
        pDiffValue.setResource("resource.xml");
        assertFalse(p1.equals(pDiffValue));

        PropertyModel pDiffName = new PropertyModel();
        pDiffName.setName("different"); // different
        pDiffName.setValue("myValue");
        pDiffName.setScopeStr("context");
        pDiffName.setFile("config.xml");
        pDiffName.setResource("resource.xml");
        assertFalse(p1.equals(pDiffName));

        // Comparison with null should be false
        assertFalse(p1.equals(null));

        // Comparison with an object of a different type should be false
        assertFalse(p1.equals("some string"));
    }
}
