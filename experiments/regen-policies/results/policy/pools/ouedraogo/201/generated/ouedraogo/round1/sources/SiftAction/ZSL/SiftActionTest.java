package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.instanceOf;

/**
 * Unit tests for {@link SiftAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>pre‑condition validation with zero and non‑zero attributes</li>
 *   <li>model construction – the returned model must be a {@link SiftModel}</li>
 *   <li>the behaviour of {@link BaseModelAction#begin} with valid and invalid pre‑conditions</li>
 *   <li>that {@link BaseModelAction#body} and {@link BaseModelAction#end} do not throw unexpected exceptions</li>
 * </ul>
 */
public class SiftActionTest {

    private SiftAction siftAction;
    private SaxEventInterpretationContext interpretationContext;
    private Attributes emptyAttributes;
    private Attributes nonEmptyAttributes;
    private static final String ELEMENT_NAME = "sift";

    @Before
    public void setUp() {
        // Create the action under test
        siftAction = new SiftAction();

        // Create a minimal SaxEventInterpretationContext – the concrete Context implementation
        // from Logback is not part of the provided API, so we pass null for the Context and use a
        // mock SaxEventInterpreter. This is sufficient because the tests exercise only the
        // logic that does not depend on the Context itself.
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        interpretationContext = new SaxEventInterpretationContext(null, mockInterpreter);

        // Mock Attributes with zero attributes
        emptyAttributes = Mockito.mock(Attributes.class);
        Mockito.when(emptyAttributes.getLength()).thenReturn(0);

        // Mock Attributes with a single attribute (any name/value)
        nonEmptyAttributes = Mockito.mock(Attributes.class);
        Mockito.when(nonEmptyAttributes.getLength()).thenReturn(1);
        Mockito.when(nonEmptyAttributes.getQName(0)).thenReturn("dummy");
        Mockito.when(nonEmptyAttributes.getValue(0)).thenReturn("value");
    }

    /**
     * {@link SiftAction#validPreconditions} should return {@code true}
     * when the element has no attributes.
     */
    @Test
    public void testValidPreconditionsWithNoAttributes() {
        boolean result = siftAction.validPreconditions(interpretationContext, ELEMENT_NAME, emptyAttributes);
        assertTrue("Preconditions should be valid when there are no attributes", result);
    }

    /**
     * {@link SiftAction#validPreconditions} should return {@code false}
     * when the element carries at least one attribute.
     */
    @Test
    public void testValidPreconditionsWithAttributes() {
        boolean result = siftAction.validPreconditions(interpretationContext, ELEMENT_NAME, nonEmptyAttributes);
        assertFalse("Preconditions should be invalid when attributes are present", result);
    }

    /**
     * {@link SiftAction#buildCurrentModel} must create a {@link SiftModel}
     * instance.
     */
    @Test
    public void testBuildCurrentModelCreatesSiftModel() {
        Model model = siftAction.buildCurrentModel(interpretationContext, ELEMENT_NAME, emptyAttributes);
        assertNotNull("Model should not be null", model);
        assertThat("Model should be an instance of SiftModel", model, instanceOf(SiftModel.class));
    }

    /**
     * When pre‑conditions are satisfied, {@link BaseModelAction#begin}
     * should push a new {@link SiftModel} onto the interpretation context's
     * model stack.
     */
    @Test
    public void testBeginPushesModelOnValidPreconditions() throws ActionException {
        // Ensure the stack is initially empty
        assertTrue("Model stack should be empty before begin()", interpretationContext.isModelStackEmpty());

        // Call begin with zero attributes (valid)
        siftAction.begin(interpretationContext, ELEMENT_NAME, emptyAttributes);

        // After begin, the stack must contain exactly one model and it must be a SiftModel
        assertFalse("Model stack should not be empty after begin()", interpretationContext.isModelStackEmpty());
        Model top = interpretationContext.peekModel();
        assertNotNull("Top model on stack should not be null", top);
        assertThat("Top model should be a SiftModel", top, instanceOf(SiftModel.class));

        // Clean up for other tests
        interpretationContext.popModel();
        assertTrue("Model stack should be empty after cleanup", interpretationContext.isModelStackEmpty());
    }

    /**
     * When pre‑conditions are not satisfied, {@link BaseModelAction#begin}
     * must not push any model onto the stack.
     */
    @Test
    public void testBeginDoesNotPushModelOnInvalidPreconditions() throws ActionException {
        // Ensure the stack is initially empty
        assertTrue("Model stack should be empty before begin()", interpretationContext.isModelStackEmpty());

        // Call begin with a non‑empty attribute set (invalid)
        siftAction.begin(interpretationContext, ELEMENT_NAME, nonEmptyAttributes);

        // The stack must remain empty
        assertTrue("Model stack should remain empty when preconditions are invalid",
                interpretationContext.isModelStackEmpty());
    }

    /**
     * Verify that {@link BaseModelAction#body} and {@link BaseModelAction#end}
     * do not throw any unexpected exceptions when invoked with a valid context.
     */
    @Test
    public void testBodyAndEndDoNotThrow() throws ActionException {
        // body may be called after begin – we use a simple string
        siftAction.body(interpretationContext, "some body text");

        // end should complete without exception
        siftAction.end(interpretationContext, ELEMENT_NAME);
    }
}
