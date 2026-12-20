package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link IfModel#toString()}.
 */
public class IfModel_toString_9_STest {

    @Test
    public void testToString() {
        // Arrange – create an IfModel with a condition and mocked then/else models
        IfModel ifModel = new IfModel();
        ifModel.setCondition("myCondition");

        Model thenMock = Mockito.mock(Model.class);
        Mockito.when(thenMock.toString()).thenReturn("ThenModelString");
        Model elseMock = Mockito.mock(Model.class);
        Mockito.when(elseMock.toString()).thenReturn("ElseModelString");

        // Use the correct setter names defined in IfModel
        ifModel.setThen(thenMock);
        ifModel.setElse(elseMock);

        // Act – obtain the string representation
        String result = ifModel.toString();

        // Assert – the result must contain the condition and the string forms of the sub‑models
        assertNotNull("toString() must not return null", result);
        assertThat(result, Matchers.allOf(
                Matchers.containsString("myCondition"),
                Matchers.containsString("ThenModelString"),
                Matchers.containsString("ElseModelString")
        ));
    }
}
