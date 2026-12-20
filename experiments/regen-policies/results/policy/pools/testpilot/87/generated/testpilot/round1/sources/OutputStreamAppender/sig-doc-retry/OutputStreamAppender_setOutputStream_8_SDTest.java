package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link OutputStreamAppender#setOutputStream(OutputStream)}.
 */
public class OutputStreamAppender_setOutputStream_8_SDTest {

    /**
     * Helper that walks the class hierarchy to find a declared field.
     */
    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // try superclass
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    @Test
    public void testSetOutputStream() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that a non‑null OutputStream is stored in the appender
        //    and propagated to a LayoutWrappingEncoder (if present).
        // -----------------------------------------------------------------
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();

        // mock OutputStream that will be injected
        OutputStream mockOs = Mockito.mock(OutputStream.class);

        // create a LayoutWrappingEncoder and give it a dummy layout
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<Object> dummyLayout = Mockito.mock(Layout.class);
        encoder.setLayout(dummyLayout);

        // attach the encoder to the appender
        appender.setEncoder(encoder);

        // invoke the method under test
        appender.setOutputStream(mockOs);

        // use reflection to read the private 'outputStream' field of the appender
        Field appenderOsField = findField(OutputStreamAppender.class, "outputStream");
        Object appenderOs = appenderOsField.get(appender);
        assertSame("Appender should keep the supplied OutputStream", mockOs, appenderOs);

        // verify that the encoder received the same OutputStream
        Field encoderOsField = findField(LayoutWrappingEncoder.class, "outputStream");
        Object encoderOs = encoderOsField.get(encoder);
        assertSame("LayoutWrappingEncoder should receive the same OutputStream", mockOs, encoderOs);

        // -----------------------------------------------------------------
        // 2. Verify that passing a null OutputStream results in an ErrorStatus
        // -----------------------------------------------------------------
        OutputStreamAppender<Object> appenderWithNull = new OutputStreamAppender<>();
        appenderWithNull.setOutputStream(null);

        List<Status> statusList = appenderWithNull.getStatusManager().getCopyOfStatusList();
        assertThat("A null OutputStream should generate an ErrorStatus",
                statusList, hasItem(instanceOf(ErrorStatus.class)));
    }
}
