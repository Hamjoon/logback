package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // two instances with the same ref should have identical hash codes
        AppenderRefModel model1 = new AppenderRefModel();
        model1.setRef("myAppender");
        AppenderRefModel model2 = new AppenderRefModel();
        model2.setRef("myAppender");

        assertEquals("Hash codes must be equal for equal ref values", model1.hashCode(), model2.hashCode());

        // changing the ref must change the hash code
        model2.setRef("otherAppender");
        assertNotEquals("Hash codes must differ when ref values differ", model1.hashCode(), model2.hashCode());

        // hashCode must be consistent across multiple invocations
        int firstCall = model1.hashCode();
        int secondCall = model1.hashCode();
        assertEquals("hashCode must be consistent across calls", firstCall, secondCall);
    }
}
