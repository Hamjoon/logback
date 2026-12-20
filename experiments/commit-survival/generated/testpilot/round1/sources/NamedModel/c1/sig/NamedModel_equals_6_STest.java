package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_equals_6_STest {

    @Test
    public void testEquals() {
        // create two instances with the same name
        NamedModel modelA = new NamedModel();
        modelA.setName("sameName");
        NamedModel modelB = new NamedModel();
        modelB.setName("sameName");

        // create an instance with a different name
        NamedModel modelDiff = new NamedModel();
        modelDiff.setName("differentName");

        // reflexive: object must be equal to itself
        assertTrue("Object should be equal to itself", modelA.equals(modelA));

        // symmetric & logical equality: same name => equal
        assertTrue("Objects with identical names should be equal", modelA.equals(modelB));
        assertTrue("Equality should be symmetric", modelB.equals(modelA));

        // inequality: different name
        assertFalse("Objects with different names must not be equal", modelA.equals(modelDiff));

        // null comparison
        assertFalse("Object must not be equal to null", modelA.equals(null));

        // different class comparison
        assertFalse("Object must not be equal to an instance of another class", modelA.equals("someString"));
    }
}
