package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link SiftAction}.
 *
 * The tests cover the two methods overridden by {@code SiftAction}:
 *
 * <ul>
 *   <li>{@link SiftAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}</li>
 *   <li>{@link SiftAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}</li>
 * </ul>
 *
 * The tests deliberately avoid mocking any class that belongs to the Logback library
 * (as required by the task) and only mock {@link org.xml.sax.Attributes},
 * which is outside the library.  Real {@link SaxEventInterpretationContext}
 * instances are created with {@code null} arguments – the constructor tolerates
 * {@code null} because the methods under test never dereference those fields.
 */
public class SiftActionTest {

    /**
     * Helper that creates a {@link SaxEventInterpretationContext} with
     * {@code null} {@code Context} and {@code SaxEventInterpreter}.
     * This is sufficient for the methods we are testing because they do
     * not touch the context.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Creates a mock {@link Attributes} instance that reports the supplied
     * number of attributes.
     *
     * @param length number of attributes the mock should report
     * @return a mock {@code Attributes}
     */
    private Attributes mockAttributesWithLength(int length) {
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getLength()).thenReturn(length);
        // The validator may also call getQName/getLocalName – returning a dummy value avoids NPE.
        Mockito.when(attrs.getQName(Mockito.anyInt())).thenReturn("dummy");
        Mockito.when(attrs.getLocalName(Mockito.anyInt())).thenReturn("dummy");
        Mockito.when(attrs.getValue(Mockito.anyInt())).thenReturn("dummy");
        return attrs;
    }

    /**
     * {@code validPreconditions} must return {@code true} when the element
     * carries **zero** attributes.
     */
    @Test
    public void validPreconditions_ShouldBeTrue_WhenNoAttributes() {
        // Arrange
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext context = createInterpretationContext();
        Attributes noAttrs = mockAttributesWithLength(0);
        String elementName = "sift";

        // Act
        boolean result = action.validPreconditions(context, elementName, noAttrs);

        // Assert
        assertTrue("validPreconditions should be true when there are no attributes", result);
    }

    /**
     * {@code validPreconditions} must return {@code false} when the element
     * carries **any** attribute (the validator checks for zero attributes).
     */
    @Test
    public void validPreconditions_ShouldBeFalse_WhenAttributesPresent() {
        // Arrange
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext context = createInterpretationContext();
        Attributes someAttrs = mockAttributesWithLength(2); // simulate two attributes
        String elementName = "sift";

        // Act
        boolean result = action.validPreconditions(context, elementName, someAttrs);

        // Assert
        assertFalse("validPreconditions should be false when attributes are present", result);
    }

    /**
     * {@code buildCurrentModel} must create a fresh {@link SiftModel}
     * instance for every invocation.
     */
    @Test
    public void buildCurrentModel_ShouldReturnNewSiftModelInstance() {
        // Arrange
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext context = createInterpretationContext();
        Attributes attrs = mockAttributesWithLength(0);
        String elementName = "sift";

        // Act
        Model model1 = action.buildCurrentModel(context, elementName, attrs);
        Model model2 = action.buildCurrentModel(context, elementName, attrs);

        // Assert – type
        assertThat("Returned model should be an instance of SiftModel",
                model1, instanceOf(SiftModel.class));
        // Assert – distinct objects
        assertNotSame("Two successive calls must return distinct model objects", model1, model2);
    }

    /**
     * Additional sanity check: the model returned by {@code buildCurrentModel}
     * must not be {@code null} and must be a subclass of {@link Model}.
     */
    @Test
    public void buildCurrentModel_ShouldNeverReturnNullOrNonModel() {
        // Arrange
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext context = createInterpretationContext();
        Attributes attrs = mockAttributesWithLength(0);
        String elementName = "sift";

        // Act
        Model model = action.buildCurrentModel(context, elementName, attrs);

        // Assert
        assertNotNull("Model must not be null", model);
        assertThat("Model must be a subclass of Model", model, instanceOf(Model.class));
    }
}
