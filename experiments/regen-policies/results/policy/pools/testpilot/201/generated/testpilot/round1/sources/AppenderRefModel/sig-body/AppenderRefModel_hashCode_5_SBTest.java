package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // two instances with the same ref should have identical hash codes
        AppenderRefModel modelA = new AppenderRefModel();
        modelA.setRef("myAppender");

        AppenderRefModel modelB = new AppenderRefModel();
        modelB.setRef("myAppender");

        assertEquals("Hash codes must be equal for equal ref values", modelA.hashCode(), modelB.hashCode());

        // an instance with a different ref should produce a different hash code
        AppenderRefModel modelC = new AppenderRefModel();
        modelC.setRef("otherAppender");

        assertNotEquals("Hash codes should differ when ref values differ", modelA.hashCode(), modelC.hashCode());

        // hashCode must be consistent across multiple invocations
        int firstCall = modelA.hashCode();
        int secondCall = modelA.hashCode();
        assertEquals("hashCode must be consistent across calls", firstCall, secondCall);
    }
}
