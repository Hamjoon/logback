package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderRefAction}.
 *
 * <p>The tests focus on the only public behaviour of this class – the
 * {@code buildCurrentModel} method (protected in the original class).  To
 * access it we create a small concrete subclass that exposes a public wrapper.
 * This allows us to test the method without invoking the full Joran parsing
 * machinery.</p>
 *
 * <p>All edge‑cases that can be exercised without depending on internal
 * Logback classes (e.g. {@code PreconditionValidator}) are covered:</p>
 * <ul>
 *   <li>normal attribute with a non‑empty reference</li>
 *   <li>attribute present but empty string</li>
 *   <li>attribute missing (null reference)</li>
 *   <li>null {@code Attributes} argument (expects {@link NullPointerException})</li>
 * </ul>
 */
public class AppenderRefActionTest {

    /**
     * Small concrete subclass that simply forwards the protected
     * {@code buildCurrentModel} method so the test code can call it.
     */
    private static class TestableAppenderRefAction extends AppenderRefAction {
        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext ctx,
                                       String name,
                                       org.xml.sax.Attributes attributes) {
            // delegate to the original protected implementation
            return super.buildCurrentModel(ctx, name, attributes);
        }
    }

    /**
     * Helper that creates a dummy {@link SaxEventInterpretationContext}.
     * The constructor of {@code SaxEventInterpretContext} only stores the
     * supplied {@code Context} and {@code SaxEventInterpreter}; they are not
     * used by {@code buildCurrentModel}, therefore {@code null} values are
     * safe here.
     */
    private SaxEventInterpretationContext dummyInterpretationContext() {
        // Both arguments may be null – the method under test does not touch them.
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void testBuildCurrentModelSetsRef() {
        // Arrange
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "myAppender");

        TestableAppenderRefAction action = new TestableAppenderRefAction();

        // Act
        Model model = action.buildCurrentModel(dummyInterpretationContext(),
                                               "appender-ref",
                                               attrs);

        // Assert
        assertNotNull("Returned model must not be null", model);
        assertTrue("Model should be an instance of AppenderRefModel",
                   model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("Ref attribute should be copied to the model",
                     "myAppender", arm.getRef());
    }

    @Test
    public void testBuildCurrentModelWithEmptyRef() {
        // Arrange
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "");

        TestableAppenderRefAction action = new TestableAppenderRefAction();

        // Act
        Model model = action.buildCurrentModel(dummyInterpretationContext(),
                                               "appender-ref",
                                               attrs);

        // Assert
        assertNotNull(model);
        assertTrue(model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("Empty string should be stored as‑is", "", arm.getRef());
    }

    @Test
    public void testBuildCurrentModelMissingRefAttribute() {
        // Arrange – Attributes without the REF_ATTRIBUTE
        AttributesImpl attrs = new AttributesImpl();

        TestableAppenderRefAction action = new TestableAppenderRefAction();

        // Act
        Model model = action.buildCurrentModel(dummyInterpretationContext(),
                                               "appender-ref",
                                               attrs);

        // Assert
        assertNotNull(model);
        assertTrue(model instanceof AppenderRefModel);
        AppenderRefModel arm = (AppenderRefModel) model;
        assertNull("Missing REF_ATTRIBUTE should result in a null ref", arm.getRef());
    }

    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModelNullAttributes() {
        // Arrange
        TestableAppenderRefAction action = new TestableAppenderRefAction();

        // Act – this should throw NPE because the method dereferences the
        // Attributes parameter without a null‑check.
        action.buildCurrentModel(dummyInterpretationContext(),
                                 "appender-ref",
                                 null);
        // No assert needed – the expected exception rule handles verification.
    }
}
