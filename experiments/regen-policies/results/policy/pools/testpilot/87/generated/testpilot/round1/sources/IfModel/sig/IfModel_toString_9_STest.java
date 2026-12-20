package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link IfModel#toString()} implementation.
 */
public class IfModel_toString_9_STest {

    @Test
    public void testToString() {
        // Arrange: create an IfModel with a test condition and a mocked child model.
        IfModel ifModel = new IfModel();
        String testCondition = "someCondition == true";
        ifModel.setTest(testCondition);

        Model child = Mockito.mock(Model.class);
        Mockito.when(child.toString()).thenReturn("MockedChildModel");
        ifModel.addChild(child);

        // Act: obtain the string representation.
        String result = ifModel.toString();

        // Assert: the result should not be null and must contain the test condition
        // and the child's string representation.
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the test condition",
                result, Matchers.containsString(testCondition));
        assertThat("toString() should contain the child's toString() output",
                result, Matchers.containsString("MockedChildModel"));
    }
}
