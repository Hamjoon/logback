package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

public class AppenderAttachableImpl_addAppender_1_SDTest {

    @Test
    public void testAddAppender() {
        // Arrange: create the attachable and two mock appenders
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);

        // Act: add the first appender
        attachable.addAppender(appender1);
        List<Appender<Object>> listAfterFirstAdd = getAppenderList(attachable);

        // Assert: the list contains exactly the first appender
        assertEquals("List size after first add should be 1", 1, listAfterFirstAdd.size());
        assertSame("The stored appender should be the one added", appender1, listAfterFirstAdd.get(0));

        // Act: add the same appender again (should be ignored)
        attachable.addAppender(appender1);
        List<Appender<Object>> listAfterDuplicateAdd = getAppenderList(attachable);

        // Assert: size remains unchanged, no duplicate entry
        assertEquals("List size should remain 1 after adding duplicate", 1, listAfterDuplicateAdd.size());

        // Act: add a second, distinct appender
        attachable.addAppender(appender2);
        List<Appender<Object>> listAfterSecondAdd = getAppenderList(attachable);

        // Assert: list now contains both appenders, order is not important
        assertEquals("List size should be 2 after adding a second distinct appender", 2, listAfterSecondAdd.size());
        assertThat("List should contain both appenders", listAfterSecondAdd,
                containsInAnyOrder(appender1, appender2));
    }

    /**
     * Helper that extracts the current appenders from an {@link AppenderAttachableImpl}
     * using its public {@code iteratorForAppenders()} method.
     */
    private static List<Appender<Object>> getAppenderList(AppenderAttachableImpl<Object> attachable) {
        List<Appender<Object>> list = new ArrayList<>();
        attachable.iteratorForAppenders().forEachRemaining(list::add);
        return list;
    }
}
