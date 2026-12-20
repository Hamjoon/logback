// Use this package and copy the imports your test needs.
package ch.qos.logback.core.filter;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.filter.Filter
// public void setName(String name)
// public void setName(String name) {
//         this.name = name;
//     }
public class Filter_setName_5_SBTest {

    @Test
    public void testSetName() {
        // Create a concrete instance of the abstract Filter class
        Filter<Object> filter = new Filter<Object>() {
            @Override
            public FilterReply decide(Object event) {
                // Simple implementation that does not affect the test
                return FilterReply.NEUTRAL;
            }
        };

        // Initially the name should be null
        assertNull("Initial name should be null", filter.getName());

        // Set a non‑null name and verify
        String firstName = "myFilter";
        filter.setName(firstName);
        assertEquals("Name should be set to firstName", firstName, filter.getName());

        // Change the name and verify the new value
        String secondName = "newName";
        filter.setName(secondName);
        assertThat("Name should be updated to secondName", filter.getName(), Matchers.is(secondName));

        // Set the name to null and verify that it is cleared
        filter.setName(null);
        assertThat("Name should be null after setting to null", filter.getName(), Matchers.nullValue());
    }
}
