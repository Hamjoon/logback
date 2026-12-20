package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link IfModel#toString()} implementation.
 */
public class IfModel_toString_9_STest {

    @Test
    public void testToString() {
        // Arrange: create an IfModel and configure it
        IfModel ifModel = new IfModel();
        String condition = "someCondition == true";
        ifModel.setCondition(condition);

        // Act: obtain the string representation
        String result = ifModel.toString();

        // Assert: the result should contain the class name and the condition value
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the simple class name",
                result, Matchers.containsString("IfModel"));
        assertThat("toString() should contain the condition that was set",
                result, Matchers.containsString(condition));
    }
}
