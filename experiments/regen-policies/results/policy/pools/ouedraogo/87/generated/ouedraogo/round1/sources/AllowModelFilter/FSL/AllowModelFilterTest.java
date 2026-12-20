package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class AllowModelFilterTest {

    /**
     * Verify that a model whose concrete class is exactly the allowed type
     * yields {@link FilterReply#ACCEPT}.
     */
    @Test
    public void shouldAcceptWhenModelClassMatchesAllowedType() {
        // allowed type is the base Model class
        AllowModelFilter filter = new AllowModelFilter(Model.class);

        Model model = new Model(); // concrete class is Model
        FilterReply reply = filter.decide(model);

        assertEquals("When the model class matches the allowed type, the filter must ACCEPT",
                FilterReply.ACCEPT, reply);
    }

    /**
     * Verify that a model whose concrete class does **not** match the allowed type
     * yields {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void shouldReturnNeutralWhenModelClassDoesNotMatchAllowedType() {
        // allowed type is the base Model class
        AllowModelFilter filter = new AllowModelFilter(Model.class);

        // Create a subclass of Model – its class is different from Model.class
        Model subModel = new Model() {
            // no additional behaviour, just a distinct runtime class
        };

        FilterReply reply = filter.decide(subModel);

        assertEquals("When the model class differs from the allowed type, the filter must be NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that the filter works when the allowed type is a subclass of {@link Model}.
     * Only instances whose concrete class is that subclass are accepted.
     */
    @Test
    public void shouldAcceptOnlyExactSubclassWhenAllowedTypeIsSubclass() {
        // Define a concrete subclass of Model to be used as the allowed type
        class SpecialModel extends Model { }

        // Allowed type is SpecialModel.class
        AllowModelFilter filter = new AllowModelFilter(SpecialModel.class);

        // Instance of the exact allowed subclass – should be ACCEPT
        Model allowedInstance = new SpecialModel();
        assertEquals(FilterReply.ACCEPT, filter.decide(allowedInstance));

        // Instance of the base Model class – should be NEUTRAL
        Model baseInstance = new Model();
        assertEquals(FilterReply.NEUTRAL, filter.decide(baseInstance));

        // Instance of another anonymous subclass – should be NEUTRAL
        Model anotherSubclass = new Model() { };
        assertEquals(FilterReply.NEUTRAL, filter.decide(anotherSubclass));
    }

    /**
     * Verify that a {@code null} model argument results in a {@link NullPointerException}.
     * The implementation directly dereferences {@code model}, so this is the expected behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void shouldThrowNPEWhenModelIsNull() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        filter.decide(null); // should throw NPE
    }

    /**
     * Verify that the filter does not accidentally accept when the allowed type
     * is {@code Object.class} (which is not a subclass of {@link Model} in this context).
     * Since the check uses {@code ==}, the result must be NEUTRAL for any Model instance.
     */
    @Test
    public void shouldReturnNeutralWhenAllowedTypeIsUnrelatedClass() {
        AllowModelFilter filter = new AllowModelFilter(Object.class.asSubclass(Model.class));
        // The above cast is legal only because of type erasure; at runtime the allowed type
        // is Object.class, which will never be == model.getClass() for a Model instance.

        Model model = new Model();
        assertEquals(FilterReply.NEUTRAL, filter.decide(model));
    }
}
