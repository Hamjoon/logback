package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_equals_7_STest {

    @Test
    public void testEquals() {
        // Build first component model with a child and an attribute
        ComponentModel modelA = new ComponentModel();
        modelA.setName("myComp");
        modelA.setTag("component");
        modelA.addAttribute("key", "value");

        ComponentModel childA = new ComponentModel();
        childA.setName("child");
        childA.setTag("sub");
        modelA.addChild(childA);

        // Build second component model that is logically identical to the first
        ComponentModel modelB = new ComponentModel();
        modelB.setName("myComp");
        modelB.setTag("component");
        modelB.addAttribute("key", "value");

        ComponentModel childB = new ComponentModel();
        childB.setName("child");
        childB.setTag("sub");
        modelB.addChild(childB);

        // Reflexivity
        assertTrue(modelA.equals(modelA));

        // Symmetry and logical equality
        assertTrue(modelA.equals(modelB));
        assertTrue(modelB.equals(modelA));

        // Consistency with null
        assertFalse(modelA.equals(null));

        // Different attribute value should make the models unequal
        ComponentModel modelC = new ComponentModel();
        modelC.setName("myComp");
        modelC.setTag("component");
        modelC.addAttribute("key", "different"); // different value
        assertFalse(modelA.equals(modelC));

        // Different child should also make the models unequal
        ComponentModel modelD = new ComponentModel();
        modelD.setName("myComp");
        modelD.setTag("component");
        modelD.addAttribute("key", "value");
        ComponentModel childD = new ComponentModel();
        childD.setName("differentChild");
        childD.setTag("sub");
        modelD.addChild(childD);
        assertFalse(modelA.equals(modelD));
    }
}
