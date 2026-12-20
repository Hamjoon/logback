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

        // Install the context so that ContextUtil can see it
        ContextUtil.setContext(ctx);
        try {
            // Act: invoke the method under test
            Properties props = new Properties();
            ContextUtil.addProperties(props);

            // Assert: the property we added to the context must appear in the resulting Properties
            assertEquals("myValue", props.getProperty("myKey"));
        } finally {
            // Clean‑up: clear the static context to avoid side‑effects on other tests
            ContextUtil.setContext(null);
        }
    }
}
