package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // create two equal models
        AppenderRefModel model1 = new AppenderRefModel();
        model1.setRef("FILE");
        model1.setLevel("INFO");
        model1.setAdditive(false);

        AppenderRefModel model2 = new AppenderRefModel();
        model2.setRef("FILE");
        model2.setLevel("INFO");
        model2.setAdditive(false);

        // equal objects must have the same hash code
        assertEquals("Hash codes of equal objects must match", model1.hashCode(), model2.hashCode());

        // hashCode must be consistent across multiple invocations
        int firstHash = model1.hashCode();
        assertEquals(firstHash, model1.hashCode());
        assertEquals(firstHash, model1.hashCode());

        // create a different model (different ref)
        AppenderRefModel model3 = new AppenderRefModel();
        model3.setRef("CONSOLE");
        model3.setLevel("INFO");
        model3.setAdditive(false);

        // different objects are allowed (but not required) to have different hash codes;
        // we assert they are *likely* different to catch obvious implementation errors.
        assertNotEquals("Different ref should lead to different hash code", model1.hashCode(), model3.hashCode());

        // create a different model (different level)
        AppenderRefModel model4 = new AppenderRefModel();
        model4.setRef("FILE");
        model4.setLevel("DEBUG");
        model4.setAdditive(false);
        assertNotEquals("Different level should lead to different hash code", model1.hashCode(), model4.hashCode());

        // create a different model (different additive flag)
        AppenderRefModel model5 = new AppenderRefModel();
        model5.setRef("FILE");
        model5.setLevel("INFO");
        model5.setAdditive(true);
        assertNotEquals("Different additive flag should lead to different hash code", model1.hashCode(), model5.hashCode());
    }
}
