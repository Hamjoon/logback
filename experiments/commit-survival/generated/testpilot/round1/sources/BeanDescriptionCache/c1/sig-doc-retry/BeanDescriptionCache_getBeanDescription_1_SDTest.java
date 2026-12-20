package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class BeanDescriptionCache_getBeanDescription_1_SDTest {

    @Test
    public void testGetBeanDescription() {
        // BeanDescriptionCache requires a Context instance; use ContextBase (a simple implementation)
        BeanDescriptionCache cache = new BeanDescriptionCache(new ContextBase());

        // Retrieve bean descriptions for two different classes
        Object stringDescFirst = cache.getBeanDescription(String.class);
        Object stringDescSecond = cache.getBeanDescription(String.class);
        Object integerDesc = cache.getBeanDescription(Integer.class);

        // Verify that the descriptions are not null
        assertNotNull("Bean description for String should not be null", stringDescFirst);
        assertNotNull("Bean description for Integer should not be null", integerDesc);

        // Verify that repeated calls for the same class return the same cached instance
        assertSame("Repeated calls for the same class must return the same instance",
                stringDescFirst, stringDescSecond);

        // Verify that different classes receive different bean description instances
        assertNotSame("Different classes must have different bean description instances",
                stringDescFirst, integerDesc);
    }
}
