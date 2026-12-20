package ch.qos.logback.core.joran.action;

import ch.qos.logback.classic.joran.action.AppenderRefAction;
import ch.qos.logback.classic.model.AppenderRefModel;
import ch.qos.logback.classic.model.LoggerModel;
import ch.qos.logback.classic.model.RootModel;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class AppenderRefAction_validPreconditions_1_STest {

    /**
     * Tests the {@code validPreconditions} method of {@link AppenderRefAction}.
     * <p>
     * The method should return {@code true} when:
     * <ul>
     *   <li>The parent model is a {@link LoggerModel} or {@link RootModel}.</li>
     *   <li>The required {@code ref} attribute is present.</li>
     * </ul>
     * It should return {@code false} when either of those conditions is not met.
     */
    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // Helper: expose the protected method via an anonymous subclass.
        // -----------------------------------------------------------------
        AppenderRefAction action = new AppenderRefAction() {
            @Override
            public boolean validPreconditions(InterpretationContext intercon,
                                               String name,
                                               Attributes attributes) {
                return super.validPreconditions(intercon, name, attributes);
            }
        };

        // -----------------------------------------------------------------
        // Common mocks
        // -----------------------------------------------------------------
        InterpretationContext ctx = Mockito.mock(InterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("ref")).thenReturn("myAppender");

        // -----------------------------------------------------------------
        // 1. Valid case – parent is LoggerModel and ref attribute present.
        // -----------------------------------------------------------------
        LoggerModel loggerModel = new LoggerModel();
        Mockito.when(ctx.peekObject()).thenReturn(loggerModel);
        assertTrue("Should be valid when parent is LoggerModel and ref attribute exists",
                action.validPreconditions(ctx, "appender-ref", attrs));

        // -----------------------------------------------------------------
        // 2. Valid case – parent is RootModel and ref attribute present.
        // -----------------------------------------------------------------
        RootModel rootModel = new RootModel();
        Mockito.when(ctx.peekObject()).thenReturn(rootModel);
        assertTrue("Should be valid when parent is RootModel and ref attribute exists",
                action.validPreconditions(ctx, "appender-ref", attrs));

        // -----------------------------------------------------------------
        // 3. Invalid case – parent is neither LoggerModel nor RootModel.
        // -----------------------------------------------------------------
        AppenderRefModel unrelatedModel = new AppenderRefModel(); // any concrete Model not allowed
        Mockito.when(ctx.peekObject()).thenReturn(unrelatedModel);
        assertFalse("Should be invalid when parent is not LoggerModel/RootModel",
                action.validPreconditions(ctx, "appender-ref", attrs));

        // -----------------------------------------------------------------
        // 4. Invalid case – missing required 'ref' attribute.
        // -----------------------------------------------------------------
        Mockito.when(attrs.getValue("ref")).thenReturn(null); // simulate missing attribute
        Mockito.when(ctx.peekObject()).thenReturn(loggerModel); // parent back to a valid one
        assertFalse("Should be invalid when the 'ref' attribute is missing",
                action.validPreconditions(ctx, "appender-ref", attrs));
    }
}
