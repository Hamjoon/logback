package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.SiftingAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SiftingAppenderBase#setSiftModel(SiftModel)}.
 */
public class SiftingAppenderBase_setSiftModel_4_STest {

    @Test
    public void testSetSiftModel() {
        // Create a minimal concrete subclass of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(String discriminatingValue) {
                // Not needed for this test
                return null;
            }

            @Override
            protected boolean eventMarksEndOfLife(Object event) {
                // Not needed for this test
                return false;
            }
        };

        // Mock a SiftModel instance
        SiftModel mockModel = Mockito.mock(SiftModel.class);

        // Invoke the method under test
        appender.setSiftModel(mockModel);

        // Verify that the private field 'siftModel' now holds the mock instance
        try {
            java.lang.reflect.Field field = SiftingAppenderBase.class.getDeclaredField("siftModel");
            field.setAccessible(true);
            Object actual = field.get(appender);
            assertSame("The siftModel field should contain the model passed to setSiftModel()", mockModel, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing siftModel field: " + e);
        }
    }
}
