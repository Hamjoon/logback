package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_equals_7_STest {

    @Test
    public void testEquals() {
        // Build first component model with a child and an attribute
        ComponentModel modelA = new ComponentModel();
        modelA.setTag("component");
        // name is stored as an attribute in this version of ComponentModel
        modelA.getAttributes().put("name", "myComp");
        modelA.getAttributes().put("key", "value");

        ComponentModel childA = new ComponentModel();
        childA.setTag("sub");
        childA.getAttributes().put("name", "child");
        modelA.getChildren().add(childA);

        // Build second component model that is logically identical to the first
        ComponentModel modelB = new ComponentModel();
        modelB.setTag("component");
        modelB.getAttributes().put("name", "myComp");
        modelB.getAttributes().put("key", "value");

        ComponentModel childB = new ComponentModel();
        childB.setTag("sub");
        childB.getAttributes().put("name", "child");
        modelB.getChildren().add(childB);

        // Reflexivity
        assertTrue(modelA.equals(modelA));

        // Symmetry and logical equality
        assertTrue(modelA.equals(modelB));
        assertTrue(modelB.equals(modelA));

        // Consistency with null
        assertFalse(modelA.equals(null));

        // Different attribute value should make the models unequal
        ComponentModel modelC = new ComponentModel();
        modelC.setTag("component");
        modelC.getAttributes().put("name", "myComp");
        modelC.getAttributes().put("key", "different"); // different value
        assertFalse(modelA.equals(modelC));

        // Different child should also make the models unequal
        ComponentModel modelD = new ComponentModel();
        modelD.setTag("component");
        modelD.getAttributes().put("name", "myComp");
        modelD.getAttributes().put("key", "value");
        ComponentModel childD = new ComponentModel();
        childD.setTag("sub");
        childD.getAttributes().put("name", "differentChild");
        modelD.getChildren().add(childD);
        assertFalse(modelA.equals(modelD));
    }
}
