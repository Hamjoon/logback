package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_hashCode_6_STest {

    @Test
    public void testHashCode() {
        // Create two instances with identical state
        NamedComponentModel model1 = new NamedComponentModel();
        model1.setName("myAppender");
        model1.setClazz("ch.qos.logback.core.FileAppender");

        NamedComponentModel model2 = new NamedComponentModel();
        model2.setName("myAppender");
        model2.setClazz("ch.qos.logback.core.FileAppender");

        // 1. hashCode must be consistent for the same object
        int firstHash = model1.hashCode();
        int secondHash = model1.hashCode();
        assertEquals("hashCode should be consistent across invocations", firstHash, secondHash);

        // 2. Equal objects (as defined by their fields) must have the same hashCode
        assertEquals("Objects with identical state must have identical hashCodes",
                model1.hashCode(), model2.hashCode());

        // 3. Changing a significant field should affect the hashCode
        model2.setName("differentAppender");
        assertNotEquals("Changing the name should change the hashCode",
                model1.hashCode(), model2.hashCode());
    }
}
