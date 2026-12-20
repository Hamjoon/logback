package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DenyModelFilterTest {

    /**
     * Helper subclass used to verify that the filter checks for exact class equality
     * (i.e. it must NOT treat subclasses as a match).
     */
    private static class SubModel extends Model {
        // No additional behaviour required.
    }

    @Test
    public void testConstructorStoresDeniedModelType() throws Exception {
        // Arrange
        DenyModelFilter filter = new DenyModelFilter(Model.class);

        // Act – use reflection to read the private final field
        Field field = DenyModelFilter.class.getDeclaredField("deniedModelType");
        field.setAccessible(true);
        Class<?> storedType = (Class<?>) field.get(filter);

        // Assert
        assertEquals("Constructor should store the provided denied model type", Model.class, storedType);
    }

    @Test
    public void decide_returnsDeny_whenModelClassExactlyMatchesDeniedType() {
        // Arrange
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model model = new Model(); // exact type = Model.class

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals("Exact class match must be denied", FilterReply.DENY, reply);
    }

    @Test
    public void decide_returnsNeutral_whenModelClassDoesNotMatchDeniedType() {
        // Arrange
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model model = new Model(); // Model.class != SubModel.class

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals("Different class must result in NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    @Test
    public void decide_returnsNeutral_forSubclassWhenParentClassIsDenied() {
        // Arrange
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model subModel = new SubModel(); // subclass of Model

        // Act
        FilterReply reply = filter.decide(subModel);

        // Assert
        assertEquals("Subclass should not be denied when only the parent class is configured", 
                     FilterReply.NEUTRAL, reply);
    }

    @Test(expected = NullPointerException.class)
    public void decide_throwsNullPointerException_whenModelIsNull() {
        // Arrange
        DenyModelFilter filter = new DenyModelFilter(Model.class);

        // Act
        filter.decide(null); // should throw NPE because model.getClass() is invoked
    }
}
