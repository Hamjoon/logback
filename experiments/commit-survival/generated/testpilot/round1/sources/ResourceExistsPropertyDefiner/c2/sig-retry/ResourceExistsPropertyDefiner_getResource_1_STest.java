package ch.qos.logback.core.property;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefiner_getResource_1_STest {

    @Test
    public void testGetResource() {
        // Arrange: create a context with a known property
        ContextBase context = new ContextBase();
        context.putProperty("my.prop", "myValue");

        // Create the definer and configure it
        ResourceExistsPropertyDefiner definer = new ResourceExistsPropertyDefiner();
        definer.setContext(context);
        // The resource string contains a variable that should be substituted
        definer.setResource("classpath:${my.prop}/config.xml");

        // The variable substitution is performed during the start() lifecycle method
        definer.start();

        // Act: invoke the method under test
        String actual = definer.getResource();

        // Assert: the variable should be resolved by OptionHelper.substVars
        assertEquals("classpath:myValue/config.xml", actual);
    }
}
