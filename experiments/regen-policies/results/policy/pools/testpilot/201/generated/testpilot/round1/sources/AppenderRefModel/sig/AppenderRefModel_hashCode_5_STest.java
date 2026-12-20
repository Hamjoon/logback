package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Create two identical AppenderRefModel instances
        AppenderRefModel a1 = new AppenderRefModel();
        a1.setRef("FILE");
        a1.setLevel("INFO");
        a1.setAdditive(false);

        AppenderRefModel a2 = new AppenderRefModel();
        a2.setRef("FILE");
        a2.setLevel("INFO");
        a2.setAdditive(false);

        // Verify that equal objects have the same hash code
        assertEquals("Equal objects must have identical hash codes", a1.hashCode(), a2.hashCode());

        // Verify that hashCode is consistent across multiple invocations
        int firstHash = a1.hashCode();
        assertEquals("hashCode should be consistent", firstHash, a1.hashCode());
        assertEquals("hashCode should be consistent", firstHash, a1.hashCode());

        // Create a different AppenderRefModel instance
        AppenderRefModel a3 = new AppenderRefModel();
        a3.setRef("CONSOLE"); // different ref
        a3.setLevel("INFO");
        a3.setAdditive(false);

        // Verify that a different object (different state) yields a different hash code
        assertNotEquals("Different objects should preferably have different hash codes", a1.hashCode(), a3.hashCode());
    }
}
