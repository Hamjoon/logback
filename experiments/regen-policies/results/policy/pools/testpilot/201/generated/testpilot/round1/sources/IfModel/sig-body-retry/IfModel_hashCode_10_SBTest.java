package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Objects;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link IfModel#hashCode()}.
 */
public class IfModel_hashCode_10_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // create the model under test
        IfModel model = new IfModel();

        // -----------------------------------------------------------------
        // Prepare the internal state (condition and branchState) via reflection
        // -----------------------------------------------------------------
        // condition field – it is a String, not a Model
        Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        String conditionValue = "testCondition";
        conditionField.set(model, conditionValue);

        // branchState field – we set it to null (the default) for simplicity
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        branchStateField.set(model, null);

        // --------------------------------------------------------------
        // Compute the expected hash code using the same algorithm as the
        // implementation in IfModel#hashCode()
        // --------------------------------------------------------------
        // obtain the super (Model) hashCode via reflection to avoid recursion
        Method superHashMethod = Model.class.getDeclaredMethod("hashCode");
        superHashMethod.setAccessible(true);
        int superHash = (int) superHashMethod.invoke(model);

        final int prime = 31;
        int expected = superHash;
        // IfModel.hashCode() combines the super hash with Objects.hash(condition, branchState)
        expected = prime * expected + Objects.hash(conditionValue, null);

        // -----------------------------------------------------------------
        // Verify that the actual hashCode matches the expected value
        // -----------------------------------------------------------------
        assertEquals(
                "IfModel.hashCode() should follow the contract defined in the source",
                expected,
                model.hashCode()
        );
    }
}
