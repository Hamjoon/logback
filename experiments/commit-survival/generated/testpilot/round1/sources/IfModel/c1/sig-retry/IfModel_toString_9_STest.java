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
        // Arrange – create an IfModel and populate it with test data
        IfModel ifModel = new IfModel();
        String condition = "level == INFO";
        ifModel.setCondition(condition);

        // Mock the nested Model objects so we can control their toString() output
        Model thenModel = Mockito.mock(Model.class);
        Mockito.when(thenModel.toString()).thenReturn("ThenModelMock");
        ifModel.setThen(thenModel);   // corrected method name

        Model elseModel = Mockito.mock(Model.class);
        Mockito.when(elseModel.toString()).thenReturn("ElseModelMock");
        ifModel.setElse(elseModel);   // corrected method name

        // Act – obtain the string representation
        String result = ifModel.toString();

        // Assert – the result should contain the condition and the string forms of the nested models
        assertNotNull("toString() must not return null", result);
        assertThat(result, Matchers.allOf(
                Matchers.containsString(condition),
                Matchers.containsString("ThenModelMock"),
                Matchers.containsString("ElseModelMock")
        ));
    }
}
