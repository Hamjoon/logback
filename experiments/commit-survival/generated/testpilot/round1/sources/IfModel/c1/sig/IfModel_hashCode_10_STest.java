package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link IfModel#hashCode()}.
 */
public class IfModel_hashCode_10_STest {

    @Test
    public void testHashCode() throws Exception {
        // two freshly created instances must have the same hash code
        IfModel if1 = new IfModel();
        IfModel if2 = new IfModel();
        assertEquals("Hash codes of two default instances should be equal",
                if1.hashCode(), if2.hashCode());

        // set the same condition on both instances via reflection (to avoid
        // depending on the exact setter name)
        Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        conditionField.set(if1, "myCondition");
        conditionField.set(if2, "myCondition");

        // after setting identical state, hash codes must still match
        assertEquals("Hash codes should match when internal state is identical",
                if1.hashCode(), if2.hashCode());

        // hashCode must be stable – repeated calls return the same value
        int firstHash = if1.hashCode();
        for (int i = 0; i < 5; i++) {
            assertEquals("hashCode must be consistent across invocations",
                    firstHash, if1.hashCode());
        }

        // change the condition of the second instance – hash codes should diverge
        conditionField.set(if2, "differentCondition");
        assertNotEquals("Hash codes should differ when internal state differs",
                if1.hashCode(), if2.hashCode());

        // sanity check: two new instances with different conditions are not equal
        IfModel if3 = new IfModel();
        IfModel if4 = new IfModel();
        conditionField.set(if3, "A");
        conditionField.set(if4, "B");
        assertNotEquals("Distinct conditions must lead to different hash codes",
                if3.hashCode(), if4.hashCode());
    }
}
