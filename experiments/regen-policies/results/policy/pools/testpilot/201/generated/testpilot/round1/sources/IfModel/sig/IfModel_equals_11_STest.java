package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class IfModel_equals_11_STest {

    @Test
    public void testEquals() {
        // Create first IfModel with condition and then/else children
        IfModel model1 = new IfModel();
        model1.setCondition("myCondition");
        Model thenMock = Mockito.mock(Model.class);
        Model elseMock = Mockito.mock(Model.class);
        model1.addThen(thenMock);
        model1.addElse(elseMock);

        // Create second IfModel with identical state
        IfModel model2 = new IfModel();
        model2.setCondition("myCondition");
        model2.addThen(thenMock);
        model2.addElse(elseMock);

        // Positive equality checks
        assertTrue("Identical models should be equal", model1.equals(model2));
        assertTrue("Equality should be symmetric", model2.equals(model1));

        // Negative checks: null and different type
        assertFalse("Model should not be equal to null", model1.equals(null));
        assertFalse("Model should not be equal to an unrelated type", model1.equals("someString"));

        // Different condition
        IfModel differentCondition = new IfModel();
        differentCondition.setCondition("otherCondition");
        differentCondition.addThen(thenMock);
        differentCondition.addElse(elseMock);
        assertFalse("Models with different conditions should not be equal", model1.equals(differentCondition));

        // Different then child
        Model otherThenMock = Mockito.mock(Model.class);
        IfModel differentThen = new IfModel();
        differentThen.setCondition("myCondition");
        differentThen.addThen(otherThenMock);
        differentThen.addElse(elseMock);
        assertFalse("Models with different 'then' children should not be equal", model1.equals(differentThen));

        // Different else child
        Model otherElseMock = Mockito.mock(Model.class);
        IfModel differentElse = new IfModel();
        differentElse.setCondition("myCondition");
        differentElse.addThen(thenMock);
        differentElse.addElse(otherElseMock);
        assertFalse("Models with different 'else' children should not be equal", model1.equals(differentElse));
    }
}
