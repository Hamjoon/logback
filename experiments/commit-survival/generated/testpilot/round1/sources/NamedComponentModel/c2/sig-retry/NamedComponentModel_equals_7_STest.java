package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_equals_7_STest {

    @Test
    public void testEquals() {
        // Create first instance with specific name and class
        NamedComponentModel modelA = new NamedComponentModel();
        modelA.setName("myComponent");
        // use the correct setter for the class name
        modelA.setClassName("com.example.MyComponent");

        // Create second instance with the same state
        NamedComponentModel modelB = new NamedComponentModel();
        modelB.setName("myComponent");
        modelB.setClassName("com.example.MyComponent");

        // Reflexive
        assertTrue("Object should be equal to itself", modelA.equals(modelA));

        // Symmetric and logical equality
        assertTrue("Objects with same name and class should be equal", modelA.equals(modelB));
        assertTrue("Symmetry: second object should also be equal to first", modelB.equals(modelA));

        // Consistency with null
        assertFalse("Object should not be equal to null", modelA.equals(null));

        // Consistency with different type
        assertFalse("Object should not be equal to an instance of a different class", modelA.equals("some string"));

        // Different name -> not equal
        NamedComponentModel modelDiffName = new NamedComponentModel();
        modelDiffName.setName("otherComponent");
        modelDiffName.setClassName("com.example.MyComponent");
        assertFalse("Objects with different name should not be equal", modelA.equals(modelDiffName));

        // Different class -> not equal
        NamedComponentModel modelDiffClass = new NamedComponentModel();
        modelDiffClass.setName("myComponent");
        modelDiffClass.setClassName("com.example.OtherComponent");
        assertFalse("Objects with different class should not be equal", modelA.equals(modelDiffClass));
    }
}
