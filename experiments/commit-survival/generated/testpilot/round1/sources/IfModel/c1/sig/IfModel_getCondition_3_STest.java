package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link IfModel#getCondition()}.
 */
public class IfModel_getCondition_3_STest {

    @Test
    public void testGetCondition() {
        // Create a fresh IfModel instance.
        IfModel ifModel = new IfModel();

        // By default the condition should be null.
        assertNull("Condition should be null before it is set", ifModel.getCondition());

        // Set a specific condition string.
        String expectedCondition = "someCondition";
        ifModel.setCondition(expectedCondition);

        // Verify that getCondition returns the value that was set.
        assertThat("getCondition() should return the value set via setCondition()", 
                   ifModel.getCondition(), Matchers.is(expectedCondition));
    }
}
