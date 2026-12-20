package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AllowModelFilterTest {

    /**
     * Simple concrete subclass of Model used to verify that the filter performs an
     * exact class comparison (i.e. {@code model.getClass() == allowedModelType}) and
     * does not treat subclasses as a match.
     */
    private static class SubModel extends Model {
        // No additional behaviour needed for the tests.
    }

    @Test
    public void testDecideReturnsAcceptWhenModelClassMatchesAllowedType() {
        // Arrange: filter configured to allow the exact Model class
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new Model(); // instance whose class is Model.class

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertThat("Filter should ACCEPT when model class matches allowed type",
                reply, is(FilterReply.ACCEPT));
    }

    @Test
    public void testDecideReturnsNeutralWhenModelIsSubclassOfAllowedType() {
        // Arrange: filter configured to allow the base Model class
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model subModel = new SubModel(); // subclass instance

        // Act
        FilterReply reply = filter.decide(subModel);

        // Assert
        assertThat("Filter should be NEUTRAL for subclasses (exact class check)",
                reply, is(FilterReply.NEUTRAL));
    }

    @Test
    public void testDecideReturnsAcceptWhenAllowedTypeIsSubclassAndModelIsThatSubclass() {
        // Arrange: filter configured to allow SubModel specifically
        AllowModelFilter filter = new AllowModelFilter(SubModel.class);
        Model subModel = new SubModel();

        // Act
        FilterReply reply = filter.decide(subModel);

        // Assert
        assertThat("Filter should ACCEPT when model class exactly matches the allowed subclass type",
                reply, is(FilterReply.ACCEPT));
    }

    @Test
    public void testDecideReturnsNeutralWhenModelClassDoesNotMatchAllowedType() {
        // Arrange: filter configured to allow SubModel, but we pass a plain Model instance
        AllowModelFilter filter = new AllowModelFilter(SubModel.class);
        Model model = new Model();

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertThat("Filter should be NEUTRAL when model class differs from allowed type",
                reply, is(FilterReply.NEUTRAL));
    }

    @Test(expected = NullPointerException.class)
    public void testDecideThrowsNullPointerExceptionWhenModelIsNull() {
        // Arrange: any allowed type (Model.class) – the exact value does not matter here
        AllowModelFilter filter = new AllowModelFilter(Model.class);

        // Act: passing null should trigger a NPE because the implementation calls model.getClass()
        filter.decide(null);
    }
}
