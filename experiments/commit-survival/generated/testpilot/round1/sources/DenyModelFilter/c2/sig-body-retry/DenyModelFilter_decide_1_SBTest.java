package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DenyModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link DenyModelFilter#decide(Model)}.
 */
public class DenyModelFilter_decide_1_SBTest {

    @Test
    public void testDecide() throws Exception {
        // The constructor of DenyModelFilter requires a Class<? extends Model>.
        // We can safely pass the Model interface itself; the actual value will be
        // overwritten via reflection later in the test.
        DenyModelFilter filter = new DenyModelFilter(Model.class);

        // -----------------------------------------------------------------
        // Scenario 1: model class matches the deniedModelType → DENY
        // -----------------------------------------------------------------
        // Create a mock Model; its runtime class will be a unique Mockito‑generated class
        Model deniedMock = Mockito.mock(Model.class);
        Class<? extends Model> deniedClass = deniedMock.getClass();

        // Set the private field 'deniedModelType' via reflection (no public setter in the class)
        Field deniedField = DenyModelFilter.class.getDeclaredField("deniedModelType");
        deniedField.setAccessible(true);
        deniedField.set(filter, deniedClass);

        // Verify that the filter returns DENY for the matching mock
        FilterReply replyForDenied = filter.decide(deniedMock);
        assertEquals("When the model class equals deniedModelType the filter must return DENY",
                FilterReply.DENY, replyForDenied);

        // -----------------------------------------------------------------
        // Scenario 2: model class does NOT match deniedModelType → NEUTRAL
        // -----------------------------------------------------------------
        // Create a second mock; its class will be different from 'deniedClass'
        Model otherMock = Mockito.mock(Model.class);
        assertNotEquals("The second mock must have a different runtime class",
                deniedClass, otherMock.getClass());

        // Verify that the filter returns NEUTRAL for a non‑matching model
        FilterReply replyForOther = filter.decide(otherMock);
        assertEquals("When the model class differs from deniedModelType the filter must return NEUTRAL",
                FilterReply.NEUTRAL, replyForOther);
    }
}
