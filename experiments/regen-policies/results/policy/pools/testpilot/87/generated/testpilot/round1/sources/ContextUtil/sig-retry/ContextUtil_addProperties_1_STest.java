package ch.qos.logback.core.util;

import ch.qos.logback.core.ContextBase;
import java.util.Properties;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextUtil_addProperties_1_STest {

    @Test
    public void testAddProperties() {
        // Arrange: create a context and put a custom property into it
        ContextBase ctx = new ContextBase();
        ctx.putProperty("myKey", "myValue");

        // Create a ContextUtil instance and install the context so that it can be used
        ContextUtil contextUtil = new ContextUtil();
        contextUtil.setContext(ctx);
        try {
            // Act: invoke the method under test
            Properties props = new Properties();
            contextUtil.addProperties(props);

            // Assert: the property we added to the context must appear in the resulting Properties
            assertEquals("myValue", props.getProperty("myKey"));
        } finally {
            // Clean‑up: clear the context to avoid side‑effects on other tests
            contextUtil.setContext(null);
        }
    }
}
