package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_hashCode_9_STest {

    @Test
    public void testHashCode() {
        // two freshly created instances should have identical hash codes
        InsertFromJNDIModel m1 = new InsertFromJNDIModel();
        InsertFromJNDIModel m2 = new InsertFromJNDIModel();
        assertEquals("Default instances must produce the same hash code", m1.hashCode(), m2.hashCode());

        // hashCode must be stable for the same object
        int first = m1.hashCode();
        int second = m1.hashCode();
        assertEquals("hashCode must be consistent across invocations", first, second);

        // after mutating a significant field the hash code should change
        m1.setName("myName");
        int afterNameChange = m1.hashCode();
        assertNotEquals("Changing the name should affect the hash code", first, afterNameChange);

        // a second object with the same state must now have the same hash code as the first
        m2.setName("myName");
        assertEquals("Objects with identical state must have identical hash codes",
                m1.hashCode(), m2.hashCode());

        // further mutation should again change the hash code
        m1.setJndiName("java:comp/env/myJndi");
        int afterJndiChange = m1.hashCode();
        assertNotEquals("Changing the JNDI name should affect the hash code", afterNameChange, afterJndiChange);
    }
}
