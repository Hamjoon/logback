package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link AppenderAttachableImpl#detachAndStopAllAppenders()}.
 */
public class AppenderAttachableImpl_detachAndStopAllAppenders_6_STest {

    @Test
    public void testDetachAndStopAllAppenders() throws Exception {
        // Arrange: create the attachable and two mock appenders
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<Object> appender1 = (Appender<Object>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<Object> appender2 = (Appender<Object>) Mockito.mock(Appender.class);

        // give each mock a deterministic name
        Mockito.when(appender1.getName()).thenReturn("app1");
        Mockito.when(appender2.getName()).thenReturn("app2");

        // Act: add the appenders and verify they are attached
        attachable.addAppender(appender1);
        attachable.addAppender(appender2);
        assertNotNull("Appender1 should be attached before detach", attachable.getAppender("app1"));
        assertNotNull("Appender2 should be attached before detach", attachable.getAppender("app2"));

        // Act: detach and stop all
        attachable.detachAndStopAllAppenders();

        // Assert: each appender's stop() method was invoked exactly once
        Mockito.verify(appender1, Mockito.times(1)).stop();
        Mockito.verify(appender2, Mockito.times(1)).stop();

        // Assert: the attachable no longer returns the appenders by name
        assertNull("Appender1 should be detached after detachAndStopAllAppenders", attachable.getAppender("app1"));
        assertNull("Appender2 should be detached after detachAndStopAllAppenders", attachable.getAppender("app2"));

        // Assert: internal list is empty (using reflection because the field is private)
        Field listField = AppenderAttachableImpl.class.getDeclaredField("appenderList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        COWArrayList<Appender<Object>> internalList = (COWArrayList<Appender<Object>>) listField.get(attachable);
        assertThat("Internal appender list should be empty after detachAndStopAllAppenders", internalList, hasSize(0));
    }
}
