package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_mirror_2_STest {

    @Test
    public void testMirror() {
        // Create a source model and populate it with values
        AppenderRefModel source = new AppenderRefModel();
        source.setRef("myAppender");
        source.setLevel("INFO");

        // Create a target model with different initial values to ensure they are overwritten
        AppenderRefModel target = new AppenderRefModel();
        target.setRef("otherAppender");
        target.setLevel("DEBUG");

        // Invoke the protected mirror method (accessible because the test is in the same package)
        target.mirror(source);

        // Verify that all relevant fields have been copied from source to target
        assertEquals("myAppender", target.getRef());
        assertEquals("INFO", target.getLevel());
    }
}
