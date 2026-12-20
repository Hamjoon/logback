package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_mirror_2_STest {

    @Test
    public void testMirror() {
        // Create a source model and populate it with values
        AppenderRefModel source = new AppenderRefModel();
        source.setRef("myAppender");

        // Create a target model with a different initial value to ensure it is overwritten
        AppenderRefModel target = new AppenderRefModel();
        target.setRef("otherAppender");

        // Invoke the protected mirror method (accessible because the test is in the same package)
        target.mirror(source);

        // Verify that the ref field has been copied from source to target
        assertEquals("myAppender", target.getRef());
    }
}
