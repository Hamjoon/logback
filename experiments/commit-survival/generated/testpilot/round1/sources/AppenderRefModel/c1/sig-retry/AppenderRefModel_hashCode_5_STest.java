package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // create two equal models (same ref)
        AppenderRefModel model1 = new AppenderRefModel();
        model1.setRef("FILE");

        AppenderRefModel model2 = new AppenderRefModel();
        model2.setRef("FILE");

        // equal objects must have the same hash code
        assertEquals("Hash codes of equal objects must match", model1.hashCode(), model2.hashCode());

        // hashCode must be consistent across multiple invocations
        int firstHash = model1.hashCode();
        assertEquals(firstHash, model1.hashCode());
        assertEquals(firstHash, model1.hashCode());

        // create a different model (different ref)
        AppenderRefModel model3 = new AppenderRefModel();
        model3.setRef("CONSOLE");

        // different objects are allowed (but not required) to have different hash codes;
        // we assert they are *likely* different to catch obvious implementation errors.
        assertNotEquals("Different ref should lead to different hash code", model1.hashCode(), model3.hashCode());
    }
}
