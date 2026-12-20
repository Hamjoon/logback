package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class PropertyModel_hashCode_11_STest {

    @Test
    public void testHashCode() {
        // Create two PropertyModel instances with identical state
        PropertyModel p1 = new PropertyModel();
        p1.setName("myName");
        p1.setValue("myValue");
        p1.setScope("myScope");

        PropertyModel p2 = new PropertyModel();
        p2.setName("myName");
        p2.setValue("myValue");
        p2.setScope("myScope");

        // hashCode must be consistent across multiple invocations
        int hash1First = p1.hashCode();
        int hash1Second = p1.hashCode();
        assertEquals("hashCode should be consistent", hash1First, hash1Second);

        // Identical objects must produce the same hashCode
        assertEquals("Identical PropertyModel instances should have equal hashCodes",
                p1.hashCode(), p2.hashCode());

        // Changing a significant field should change the hashCode
        p2.setName("differentName");
        assertThat("Changing a field should affect hashCode",
                p1.hashCode(), Matchers.not(p2.hashCode()));
    }
}
