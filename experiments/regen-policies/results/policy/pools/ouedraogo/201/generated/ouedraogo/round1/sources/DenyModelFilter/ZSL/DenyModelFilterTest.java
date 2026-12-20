package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class DenyModelFilterTest {

    /**
     * A simple concrete subclass of {@link Model} used to verify that
     * {@link DenyModelFilter} distinguishes between the exact class and a subclass.
     */
    private static class SubModel extends Model {
        // No additional behaviour required for the tests.
    }

    @Test
    public void decide_ShouldReturnDeny_WhenModelClassExactlyMatchesDeniedType() {
        // Arrange: filter denies the base Model class
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model model = new Model();

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals("Expected DENY when model class is exactly the denied type",
                FilterReply.DENY, reply);
    }

    @Test
    public void decide_ShouldReturnNeutral_WhenModelIsSubclassOfDeniedType() {
        // Arrange: filter denies the base Model class, but we pass a subclass
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model subModel = new SubModel();

        // Act
        FilterReply reply = filter.decide(subModel);

        // Assert
        assertEquals("Expected NEUTRAL for a subclass of the denied type",
                FilterReply.NEUTRAL, reply);
    }

    @Test
    public void decide_ShouldReturnNeutral_WhenDeniedTypeIsSubclassButModelIsBaseClass() {
        // Arrange: filter denies SubModel, but we give it a plain Model instance
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model model = new Model();

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals("Expected NEUTRAL when the model is not the exact denied subclass",
                FilterReply.NEUTRAL, reply);
    }

    @Test
    public void decide_ShouldReturnDeny_WhenModelClassExactlyMatchesDeniedSubclass() {
        // Arrange: filter denies SubModel and we provide a SubModel instance
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model subModel = new SubModel();

        // Act
        FilterReply reply = filter.decide(subModel);

        // Assert
        assertEquals("Expected DENY when model class exactly matches the denied subclass",
                FilterReply.DENY, reply);
    }

    @Test(expected = NullPointerException.class)
    public void decide_ShouldThrowNullPointerException_WhenModelIsNull() {
        // Arrange
        DenyModelFilter filter = new DenyModelFilter(Model.class);

        // Act
        filter.decide(null);

        // Assert is handled by the expected exception
    }
}
