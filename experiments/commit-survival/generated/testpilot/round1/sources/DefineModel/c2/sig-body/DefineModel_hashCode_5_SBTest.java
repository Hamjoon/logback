package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // Create a DefineModel instance and set an initial scope string
        DefineModel model = new DefineModel();
        model.setScopeStr("initialScope");

        // Hash code must be stable for the same object state
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();
        assertEquals("hashCode should be consistent across multiple invocations", firstHash, secondHash);

        // Changing the scope string should affect the hash code
        model.setScopeStr("differentScope");
        int changedHash = model.hashCode();
        assertNotEquals("hashCode should change when the scopeStr field changes", firstHash, changedHash);
    }
}
