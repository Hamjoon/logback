package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class Filter_getName_4_STest {

    // Minimal concrete implementation of the abstract Filter class
    private static class DummyFilter extends Filter<Object> {
        @Override
        public FilterReply decide(Object event) {
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testGetName() {
        DummyFilter filter = new DummyFilter();

        // By default the name should be null
        assertNull("Default name should be null", filter.getName());

        // After setting a name, getName should return the same value
        String expectedName = "myTestFilter";
        filter.setName(expectedName);
        assertEquals("Name should match the value set via setName()", expectedName, filter.getName());

        // Changing the name again should reflect the new value
        String newName = "anotherName";
        filter.setName(newName);
        assertEquals("Name should be updated after a second setName()", newName, filter.getName());
    }
}
