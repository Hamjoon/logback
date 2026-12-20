package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.fail;

/**
 * Tests for {@link AppenderAttachableImpl#addAppender(Appender)}.
 */
public class AppenderAttachableImpl_addAppender_1_SBTest {

    @Test
    public void testAddAppender() throws Exception {
        // Create the object under test
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        // Access the internal COWArrayList via reflection
        Field listField = AppenderAttachableImpl.class.getDeclaredField("appenderList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        COWArrayList<Appender<Object>> appenderList =
                (COWArrayList<Appender<Object>>) listField.get(attachable);

        // Initially the list must be empty
        assertThat(appenderList.size(), is(0));

        // Create a mock appender and add it
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = Mockito.mock(Appender.class);
        attachable.addAppender(mockAppender);

        // The list should now contain exactly one element – the mock appender
        assertThat(appenderList.size(), is(1));
        assertThat(appenderList.get(0), sameInstance(mockAppender));

        // Adding the same appender again must not create a duplicate
        attachable.addAppender(mockAppender);
        assertThat(appenderList.size(), is(1));

        // Adding a second, different appender should increase the size
        @SuppressWarnings("unchecked")
        Appender<Object> secondAppender = Mockito.mock(Appender.class);
        attachable.addAppender(secondAppender);
        assertThat(appenderList.size(), is(2));
        assertThat(appenderList, hasItems(mockAppender, secondAppender));

        // Adding a null appender must throw IllegalArgumentException
        try {
            attachable.addAppender(null);
            fail("Expected IllegalArgumentException when adding null appender");
        } catch (IllegalArgumentException e) {
            // expected – verify the message is meaningful
            assertThat(e.getMessage(), containsString("Null argument"));
        }
    }
}
