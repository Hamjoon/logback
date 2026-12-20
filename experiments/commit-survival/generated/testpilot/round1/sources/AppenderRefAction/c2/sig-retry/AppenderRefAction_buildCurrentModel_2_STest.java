package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderRefAction_buildCurrentModel_2_STest {

    /**
     * A small test‑specific subclass that exposes the protected
     * {@code buildCurrentModel} method as a public one.
     */
    private static class TestableAppenderRefAction extends AppenderRefAction {
        public Model invokeBuildCurrentModel(SaxEventInterpretationContext ic,
                                             String elementName,
                                             Attributes attrs) {
            return super.buildCurrentModel(ic, elementName, attrs);
        }
    }

    /**
     * Verifies that {@link AppenderRefAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}
     * creates an {@link AppenderRefModel} and correctly copies the {@code ref}
     * attribute from the supplied {@link Attributes}.
     */
    @Test
    public void testBuildCurrentModel() {
        // ------------------------------------------------------------
        // Arrange – create a minimal Attributes instance containing a
        //           single attribute named "ref" with the value "FILE".
        // ------------------------------------------------------------
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "ref", "ref", "CDATA", "FILE");

        // A mock interpretation context – the method under test does not
        // interact with it, but the signature requires a non‑null value.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // ------------------------------------------------------------
        // Act – invoke the protected method via the public wrapper.
        // ------------------------------------------------------------
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        Model result = action.invokeBuildCurrentModel(ctx, "appender-ref", attrs);

        // ------------------------------------------------------------
        // Assert – the result must be an AppenderRefModel with the expected ref.
        // ------------------------------------------------------------
        assertNotNull("The returned model should not be null", result);
        assertThat("The model should be an instance of AppenderRefModel",
                result, instanceOf(AppenderRefModel.class));

        AppenderRefModel appenderRefModel = (AppenderRefModel) result;
        assertEquals("The ref attribute should be copied verbatim",
                "FILE", appenderRefModel.getRef());
    }
}
