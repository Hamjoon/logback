package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SiftAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}.
 * The method is {@code protected}, but because this test resides in the same package it can
 * be invoked directly.
 */
public class SiftAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SiftAction siftAction = new SiftAction();

        // The interpretation context is not used by the current implementation,
        // but we provide a mock to satisfy the method signature.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Attributes are also not inspected by the current implementation,
        // but we supply a mock to keep the test realistic.
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        String localName = "mySiftElement";

        // Act
        Model model = siftAction.buildCurrentModel(mockContext, localName, mockAttributes);

        // Assert
        assertNotNull("The returned model should not be null", model);
        assertThat("The model should be an instance of SiftModel", model, instanceOf(SiftModel.class));

        // The SiftAction implementation sets the model's name to the supplied localName.
        SiftModel siftModel = (SiftModel) model;
        assertEquals("The model name should match the supplied localName", localName, siftModel.getName());
    }
}
