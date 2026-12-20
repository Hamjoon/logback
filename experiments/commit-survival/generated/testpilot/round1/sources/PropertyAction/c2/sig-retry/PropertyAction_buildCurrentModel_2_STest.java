package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}.
 */
public class PropertyAction_buildCurrentModel_2_STest {

    /**
     * Verifies that {@code buildCurrentModel} creates a {@link PropertyModel}
     * with the expected name and value taken from the supplied {@link Attributes}.
     */
    @Test
    public void testBuildCurrentModel() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the interpretation context – the method does not use it,
        // but we must supply a non‑null instance.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Prepare attributes: PropertyAction expects both "name" and "value"
        // attributes (the element name argument is ignored by the implementation).
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "name", "name", "CDATA", "myProp");
        attrs.addAttribute("", "value", "value", "CDATA", "myValue");

        // Create a concrete subclass that exposes the protected method.
        PropertyAction action = new PropertyAction() {
            @Override
            public Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                           String name,
                                           Attributes attributes) {
                // Call the original protected implementation.
                return super.buildCurrentModel(interpretationContext, name, attributes);
            }
        };

        // Act ----------------------------------------------------------------
        // The element name argument is irrelevant for PropertyAction; we can pass null.
        Model result = action.buildCurrentModel(ctx, null, attrs);

        // Assert -------------------------------------------------------------
        // The result must be a PropertyModel.
        assertThat(result, instanceOf(PropertyModel.class));

        PropertyModel pm = (PropertyModel) result;
        // The name attribute should be stored in the model.
        assertEquals("myProp", pm.getName());
        // The value attribute should be transferred to the model.
        assertEquals("myValue", pm.getValue());
    }
}
