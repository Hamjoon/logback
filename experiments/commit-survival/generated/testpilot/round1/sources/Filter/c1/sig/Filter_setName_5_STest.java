// Use this package and copy the imports your test needs.
package ch.qos.logback.core.filter;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_setName_5_STest {

    @Test
    public void testSetName() {
        // Create a concrete Filter instance (Filter is abstract)
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };

        // Initial name should be null
        assertNull(filter.getName());

        // Set a name and verify
        filter.setName("myFilter");
        assertEquals("myFilter", filter.getName());

        // Change the name and verify the update
        filter.setName("newName");
        assertEquals("newName", filter.getName());

        // Set name to null and verify it becomes null again
        filter.setName(null);
        assertNull(filter.getName());
    }
}
