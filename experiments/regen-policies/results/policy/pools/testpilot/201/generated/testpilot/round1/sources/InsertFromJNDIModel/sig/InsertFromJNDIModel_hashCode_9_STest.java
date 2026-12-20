package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_hashCode_9_STest {

    @Test
    public void testHashCode() {
        // Create an instance of the class under test
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // The hashCode method must be deterministic: repeated invocations must return the same value
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();

        assertEquals("hashCode should be deterministic and return the same value on repeated calls",
                firstHash, secondHash);
    }
}
