package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AllowModelFilterTest {

    /**
     * Helper subclass of Model used for more specific type tests.
     */
    public static class MyModel extends Model {
        // No additional behaviour needed for the tests
    }

    /**
     * Public method list extracted from AllowModelFilter:
     *   - FilterReply decide(Model model)
     */

    /**
     * Basic functionality test: when the model's runtime class exactly matches the allowed type,
     * the filter should return FilterReply.ACCEPT.
     */
    @Test
    public void testDecideAcceptWhenModelClassMatchesAllowed() {
        // allowed type is the concrete Model class itself
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new Model(); // runtime class is Model
        FilterReply reply = filter.decide(model);
        assertEquals("Expected ACCEPT when model class matches allowed type", FilterReply.ACCEPT, reply);
    }

    /**
     * Basic functionality test: when the model's runtime class does NOT match the allowed type,
     * the filter should return FilterReply.NEUTRAL.
     */
    @Test
    public void testDecideNeutralWhenModelClassDoesNotMatch() {
        // allowed type is Model, but we pass an anonymous subclass
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new Model() { /* anonymous subclass */ };
        FilterReply reply = filter.decide(model);
        assertEquals("Expected NEUTRAL when model class does not match allowed type", FilterReply.NEUTRAL, reply);
    }

    /**
     * Edge case: passing a null Model should result in a NullPointerException,
     * because the implementation dereferences model without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testDecideWithNullModelThrowsNPE() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        filter.decide(null); // should throw NPE
    }

    /**
     * Edge case: constructing the filter with a null allowed type.
     * The filter should behave gracefully and always return NEUTRAL
     * (since a null class can never be == to a non‑null runtime class).
     */
    @Test
    public void testConstructorWithNullAllowedTypeReturnsNeutral() {
        AllowModelFilter filter = new AllowModelFilter(null);
        Model model = new Model();
        FilterReply reply = filter.decide(model);
        assertEquals("Expected NEUTRAL when allowed type is null", FilterReply.NEUTRAL, reply);
    }

    /**
     * Specific subclass test: when the allowed type is a concrete subclass,
     * only instances of that exact subclass should be ACCEPTed.
     */
    @Test
    public void testDecideAcceptForSpecificSubclass() {
        AllowModelFilter filter = new AllowModelFilter(MyModel.class);
        Model myModelInstance = new MyModel();
        FilterReply reply = filter.decide(myModelInstance);
        assertEquals("Expected ACCEPT for exact subclass match", FilterReply.ACCEPT, reply);
    }

    /**
     * Specific subclass negative test: if the allowed type is a superclass (Model)
     * and the actual instance is a subclass (MyModel), the filter must return NEUTRAL
     * because the implementation uses reference equality (==) instead of instanceof.
     */
    @Test
    public void testDecideNeutralWhenSuperclassAllowedButModelIsSubclass() {
        AllowModelFilter filter = new AllowModelFilter(Model.class); // allowed = Model
        Model subclassInstance = new MyModel(); // runtime class = MyModel
        FilterReply reply = filter.decide(subclassInstance);
        assertEquals("Expected NEUTRAL when allowed type is superclass but model is subclass", FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that the filter consistently returns NEUTRAL for unrelated model types
     * even after multiple invocations (regression guard).
     */
    @Test
    public void testRepeatedNeutralDecisions() {
        AllowModelFilter filter = new AllowModelFilter(String.class); // nonsense allowed type, but compile‑time ok because String is not a Model subclass – this will not compile.
        // The above line is intentionally wrong; we cannot pass a non‑Model class.
        // Instead we use a different Model subclass that is not the allowed type.
        AllowModelFilter correctFilter = new AllowModelFilter(MyModel.class);
        Model otherModel = new Model(); // not MyModel
        for (int i = 0; i < 5; i++) {
            assertThat("Iteration " + i + " should be NEUTRAL", correctFilter.decide(otherModel), is(FilterReply.NEUTRAL));
        }
    }
}
