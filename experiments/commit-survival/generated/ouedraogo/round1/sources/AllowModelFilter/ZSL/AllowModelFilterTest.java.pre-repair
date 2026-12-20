package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class AllowModelFilterTest {

    /**
     * Simple concrete subclass of {@link Model} used to differentiate
     * the runtime class from {@code Model.class}.
     */
    private static class TestModel extends Model {
        // No additional behavior required for the tests.
    }

    @Test
    public void testAcceptWhenModelClassMatchesAllowedType() {
        // Arrange: filter that allows plain Model instances
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new Model();

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals("When the model class matches the allowed type, the filter should ACCEPT.",
                FilterReply.ACCEPT, reply);
    }

    @Test
    public void testNeutralWhenModelClassDoesNotMatchAllowedType() {
        // Arrange: filter that allows only TestModel instances
        AllowModelFilter filter = new AllowModelFilter(TestModel.class);
        Model model = new Model(); // plain Model, not a TestModel

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals("When the model class does NOT match the allowed type, the filter should be NEUTRAL.",
                FilterReply.NEUTRAL, reply);
    }

    @Test
    public void testAcceptForSubclassWhenAllowedTypeIsSubclass() {
        // Arrange: filter that allows only TestModel instances
        AllowModelFilter filter = new AllowModelFilter(TestModel.class);
        Model testModel = new TestModel(); // instance of the allowed subclass

        // Act
        FilterReply reply = filter.decide(testModel);

        // Assert
        assertEquals("A TestModel instance should be ACCEPTed when the allowed type is TestModel.class.",
                FilterReply.ACCEPT, reply);
    }

    @Test(expected = NullPointerException.class)
    public void testDecideThrowsNPEWhenModelIsNull() {
        // Arrange: any filter (allowed type does not matter)
        AllowModelFilter filter = new AllowModelFilter(Model.class);

        // Act: passing null should trigger a NullPointerException because
        // the implementation calls model.getClass()
        filter.decide(null);
    }

    @Test
    public void testAllowedModelTypeIsStoredCorrectly() throws Exception {
        // Arrange
        AllowModelFilter filter = new AllowModelFilter(TestModel.class);

        // Use reflection to read the private final field – this verifies that the
        // constructor stores the exact class object that we passed.
        java.lang.reflect.Field field = AllowModelFilter.class.getDeclaredField("allowedModelType");
        field.setAccessible(true);
        Class<?> storedClass = (Class<?>) field.get(filter);

        // Assert
        assertSame("The stored allowedModelType should be exactly the class passed to the constructor.",
                TestModel.class, storedClass);
    }
}
