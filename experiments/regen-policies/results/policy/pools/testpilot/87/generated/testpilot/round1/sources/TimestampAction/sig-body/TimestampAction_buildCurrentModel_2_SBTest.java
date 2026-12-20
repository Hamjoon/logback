package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class TimestampAction_buildCurrentModel_2_SBTest {

    // Subclass that exposes the protected method as public for testing
    private static class TestableTimestampAction extends TimestampAction {
        public Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String name,
                                             Attributes attr) {
            return super.buildCurrentModel(ctx, name, attr);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = mock(Attributes.class);

        // Define expected attribute values
        String expectedKey = "myKey";
        String expectedDatePattern = "yyyy-MM-dd HH:mm:ss";
        String expectedTimeReference = "now";
        String expectedScope = "context";

        // Stub attribute look‑ups using the constants defined in TimestampAction
        when(mockAttributes.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn(expectedKey);
        when(mockAttributes.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn(expectedDatePattern);
        when(mockAttributes.getValue(TimestampAction.TIME_REFERENCE_ATTRIBUTE)).thenReturn(expectedTimeReference);
        when(mockAttributes.getValue(TimestampAction.SCOPE_ATTRIBUTE)).thenReturn(expectedScope);

        TestableTimestampAction action = new TestableTimestampAction();

        // Act
        Model model = action.invokeBuildCurrentModel(mockContext, "timestamp", mockAttributes);

        // Assert
        assertNotNull("Model should not be null", model);
        assertThat(model, instanceOf(TimestampModel.class));

        TimestampModel tsModel = (TimestampModel) model;
        assertEquals("Key should be set from attribute", expectedKey, tsModel.getKey());
        assertEquals("Date pattern should be set from attribute", expectedDatePattern, tsModel.getDatePattern());
        assertEquals("Time reference should be set from attribute", expectedTimeReference, tsModel.getTimeReference());
        assertEquals("Scope should be set from attribute", expectedScope, tsModel.getScopeStr());
    }
}
