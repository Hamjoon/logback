package ch.qos.logback.core.model.processor;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.MockedStatic;

/**
 * Test for {@link TimestampModelHandler#handle(ModelInterpretationContext, Model)}.
 */
public class TimestampModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() {
        // ----- Arrange -------------------------------------------------------
        // Mock the Logback Context to control the birth time.
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getBirthTime()).thenReturn(0L); // epoch

        // Create the handler and inject the mocked Context via the required constructor.
        TimestampModelHandler handler = new TimestampModelHandler(mockContext);
        // (handler.setContext(mockContext); // not needed – constructor already sets it)

        // Build a well‑formed TimestampModel.
        TimestampModel timestampModel = new TimestampModel();
        timestampModel.setKey("myKey");
        timestampModel.setDatePattern("yyyy-MM-dd");
        timestampModel.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        timestampModel.setScopeStr("local"); // corresponds to ActionUtil.Scope.LOCAL

        // Mock the ModelInterpretationContext – we only need it as a parameter
        // for the static call to ActionUtil.setProperty.
        ModelInterpretationContext mockInterpretationContext = Mockito.mock(ModelInterpretationContext.class);

        // Expected formatted value for the epoch (0L) with the given pattern.
        CachingDateFormatter formatter = new CachingDateFormatter("yyyy-MM-dd");
        String expectedValue = formatter.format(0L);

        // ----- Act & Assert ---------------------------------------------------
        // Mock the static method ActionUtil.setProperty and verify the call.
        try (MockedStatic<ActionUtil> mockedActionUtil = Mockito.mockStatic(ActionUtil.class)) {
            handler.handle(mockInterpretationContext, timestampModel);

            // Verify that the property was set with the correct arguments.
            mockedActionUtil.verify(() -> ActionUtil.setProperty(
                    mockInterpretationContext,
                    "myKey",
                    expectedValue,
                    ActionUtil.Scope.LOCAL));
        }
    }
}
