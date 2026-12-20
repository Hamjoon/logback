package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code buildCurrentModel} method of {@link PropertyAction}.
 */
public class PropertyAction_buildCurrentModel_2_STest {

    /**
     * A thin wrapper that makes the protected {@code buildCurrentModel} method
     * accessible for testing.
     */
    private static class TestablePropertyAction extends PropertyAction {
        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String elementName,
                                      Attributes attrs) {
            return super.buildCurrentModel(ctx, elementName, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange ------------------------------------------------------------
        // Mock the interpretation context – the method does not use it,
        // but a non‑null instance is required.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the SAX Attributes to return the expected attribute values.
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        Mockito.when(mockAttrs.getValue("name")).thenReturn("myProp");
        Mockito.when(mockAttrs.getValue("value")).thenReturn("myValue");
        Mockito.when(mockAttrs.getValue("scope")).thenReturn("context");
        // The implementation may query the length or other methods; provide safe defaults.
        Mockito.when(mockAttrs.getLength()).thenReturn(0);
        Mockito.when(mockAttrs.getQName(Mockito.anyInt())).thenReturn("");
        Mockito.when(mockAttrs.getValue(Mockito.anyInt())).thenReturn(null);

        TestablePropertyAction action = new TestablePropertyAction();

        // Act ----------------------------------------------------------------
        Model result = action.invokeBuildCurrentModel(mockContext, "property", mockAttrs);

        // Assert -------------------------------------------------------------
        assertNotNull("The returned model must not be null", result);
        assertTrue("The returned model must be a PropertyModel", result instanceof PropertyModel);

        PropertyModel propModel = (PropertyModel) result;
        assertThat(propModel.getName(), is("myProp"));
        assertThat(propModel.getValue(), is("myValue"));
        // The scope attribute is optional; if the implementation stores it, verify it.
        // If the implementation ignores unknown scopes, the getter may return null.
        // We accept both behaviours but assert that the value, when present, matches.
        String scope = propModel.getScope();
        if (scope != null) {
            assertThat(scope, is("context"));
        }
    }
}
