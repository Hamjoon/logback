// Use this package and copy the imports your test needs.
package ch.qos.logback.core.filter;

// ch.qos.logback.core.filter.Filter
// public void setName(String name)
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_setName_5_STest {

    @Test
    public void testSetName() {
        // Create a concrete instance of the abstract Filter class
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                return FilterReply.NEUTRAL;
            }
        };

        // Initially the name should be null
        assertNull("Name should be null before setting", filter.getName());

        // Set a non‑null name and verify it is stored correctly
        String firstName = "myTestFilter";
        filter.setName(firstName);
        assertEquals("Name should match the value set", firstName, filter.getName());

        // Overwrite with another non‑null name
        String secondName = "anotherName";
        filter.setName(secondName);
        assertEquals("Name should be updated to the new value", secondName, filter.getName());

        // Set the name to null and verify that it becomes null
        filter.setName(null);
        assertNull("Name should be null after setting null", filter.getName());
    }
}
