package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.TrivialStatusListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class TrivialStatusListener_stop_3_STest {

    @Test
    public void testStop() throws Exception {
        // create the listener and start it
        TrivialStatusListener listener = new TrivialStatusListener();
        assertFalse("Listener should be stopped initially", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // add a status while started – it should be recorded
        Status firstStatus = Mockito.mock(Status.class);
        listener.addStatusEvent(firstStatus);

        // obtain the internal status list via reflection (searching the class hierarchy)
        Field listField = findFieldRecursively(TrivialStatusListener.class, "statusList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Status> statusList = (List<Status>) listField.get(listener);
        assertEquals("One status should have been recorded", 1, statusList.size());

        // now stop the listener
        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());

        // try to add another status – it must NOT be recorded
        Status secondStatus = Mockito.mock(Status.class);
        listener.addStatusEvent(secondStatus);
        assertEquals("No additional status should be recorded after stop()", 1, statusList.size());
    }

    /**
     * Walks up the class hierarchy to locate a declared field with the given name.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findFieldRecursively(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz.getName());
    }
}
