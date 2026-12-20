package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link IfModel#equals(Object)}.
 *
 * The original test used non‑existent {@code addThen} / {@code addElse} methods.
 * The current {@code IfModel} API exposes the child lists via {@code getThen()}
 * and {@code getElse()}, so we add children directly to those lists.
 */
public class IfModel_equals_11_STest {

    @Test
    public void testEquals() {
        // Create first IfModel with condition and then/else children
        IfModel model1 = new IfModel();
        model1.setCondition("myCondition");
        Model thenMock = Mockito.mock(Model.class);
        Model elseMock = Mockito.mock(Model.class);
        model1.getThen().add(thenMock);
        model1.getElse().add(elseMock);

        // Create second IfModel with identical state
        IfModel model2 = new IfModel();
        model2.setCondition("myCondition");
        model2.getThen().add(thenMock);
        model2.getElse().add(elseMock);

        // Positive equality checks
        assertTrue("Identical models should be equal", model1.equals(model2));
        assertTrue("Equality should be symmetric", model2.equals(model1));

        // Negative checks: null and different type
        assertFalse("Model should not be equal to null", model1.equals(null));
        assertFalse("Model should not be equal to an unrelated type", model1.equals("someString"));

        // Different condition
        IfModel differentCondition = new IfModel();
        differentCondition.setCondition("otherCondition");
        differentCondition.getThen().add(thenMock);
        differentCondition.getElse().add(elseMock);
        assertFalse("Models with different conditions should not be equal", model1.equals(differentCondition));

        // Different then child
        Model otherThenMock = Mockito.mock(Model.class);
        IfModel differentThen = new IfModel();
        differentThen.setCondition("myCondition");
        differentThen.getThen().add(otherThenMock);
        differentThen.getElse().add(elseMock);
        assertFalse("Models with different 'then' children should not be equal", model1.equals(differentThen));

        // Different else child
        Model otherElseMock = Mockito.mock(Model.class);
        IfModel differentElse = new IfModel();
        differentElse.setCondition("myCondition");
        differentElse.getThen().add(thenMock);
        differentElse.getElse().add(otherElseMock);
        assertFalse("Models with different 'else' children should not be equal", model1.equals(differentElse));
    }
}
