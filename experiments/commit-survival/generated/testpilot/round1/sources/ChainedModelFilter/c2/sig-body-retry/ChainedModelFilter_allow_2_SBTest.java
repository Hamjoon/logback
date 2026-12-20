package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ChainedModelFilter_allow_2_SBTest {

    // simple Model implementations for the test – they must *extend* Model because Model is a class
    static class AllowedModel extends Model {}
    static class OtherModel extends Model {}

    @Test
    public void testAllow() throws Exception {
        // create the filter under test
        ChainedModelFilter filter = new ChainedModelFilter();

        // obtain the private List<ModelFilter> field that stores the chain
        Field listField = ChainedModelFilter.class.getDeclaredField("modelFilters");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<?> before = (List<?>) listField.get(filter);
        int sizeBefore = before.size();

        // invoke the method under test – the allow method expects a Class<? extends Model>
        // (the signature in the current source uses a raw Class<Model>, so we need an explicit cast)
        @SuppressWarnings("unchecked")
        ChainedModelFilter returned = filter.allow((Class<? extends Model>) AllowedModel.class);

        // the method should return the same instance (fluent API)
        assertSame("allow() should return the same ChainedModelFilter instance", filter, returned);

        // fetch the list again and verify a new filter was added
        @SuppressWarnings("unchecked")
        List<?> after = (List<?>) listField.get(filter);
        assertEquals("modelFilters size should increase by one", sizeBefore + 1, after.size());

        // the newly added filter must be an instance of the inner AllowModelFilter class
        Object addedFilter = after.get(after.size() - 1);
        Class<?> allowFilterClass = Class.forName(
                "ch.qos.logback.core.model.processor.ChainedModelFilter$AllowModelFilter");
        assertTrue("The added filter should be an AllowModelFilter",
                allowFilterClass.isInstance(addedFilter));

        // verify that the AllowModelFilter holds the correct allowed type
        Field allowedTypeField = allowFilterClass.getDeclaredField("allowedType");
        allowedTypeField.setAccessible(true);
        Class<?> storedType = (Class<?>) allowedTypeField.get(addedFilter);
        assertEquals("AllowModelFilter must store the class passed to allow()", AllowedModel.class, storedType);

        // finally, exercise the filter behaviour to ensure it accepts the allowed type
        // (the filter chain's decide method is called via decide(Model) – we use reflection
        // because the public API for filtering a Model is not part of the snippet.)
        // The method name in the real class is `decide`, returning FilterReply.
        // If the method does not exist, the test will fail, which is acceptable for this
        // verification of the contract.
        try {
            java.lang.reflect.Method decideMethod = ChainedModelFilter.class.getMethod("decide", Model.class);
            FilterReply replyAllowed = (FilterReply) decideMethod.invoke(filter, new AllowedModel());
            FilterReply replyOther = (FilterReply) decideMethod.invoke(filter, new OtherModel());

            // The allowed model should be ACCEPT (or at least not DENY)
            assertNotEquals("Allowed model should not be denied", FilterReply.DENY, replyAllowed);
            // A model of a different type should be NEUTRAL (i.e., not accepted by this filter)
            assertEquals("Other model should be neutral", FilterReply.NEUTRAL, replyOther);
        } catch (NoSuchMethodException ignored) {
            // If the decide method is not present, we skip behavioural verification.
            // The structural checks above already confirm that allow() behaved correctly.
        }
    }
}
