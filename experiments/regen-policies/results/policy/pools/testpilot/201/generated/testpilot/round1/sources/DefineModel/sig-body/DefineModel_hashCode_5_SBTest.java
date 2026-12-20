package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // Create two instances with identical state
        DefineModel dm1 = new DefineModel();
        DefineModel dm2 = new DefineModel();

        // Both objects have the same scope string
        dm1.setScopeStr("myScope");
        dm2.setScopeStr("myScope");

        // Hash codes must be equal for equal logical state
        int hash1 = dm1.hashCode();
        int hash2 = dm2.hashCode();
        assertEquals("Hash codes should be equal when scopeStr is identical", hash1, hash2);

        // Changing the scope string must affect the hash code
        dm2.setScopeStr("differentScope");
        int hash3 = dm2.hashCode();
        assertNotEquals("Hash code should change when scopeStr changes", hash1, hash3);

        // Hash code must be consistent across multiple invocations on the same object
        assertEquals("Hash code should be consistent", hash1, dm1.hashCode());
    }
}
