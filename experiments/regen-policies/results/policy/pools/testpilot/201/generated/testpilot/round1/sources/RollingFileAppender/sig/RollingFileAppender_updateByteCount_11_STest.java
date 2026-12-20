package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class RollingFileAppender_updateByteCount_11_STest {

    @Test
    public void testUpdateByteCount() throws Exception {
        // Create the appender and give it a minimal context so that it can be used.
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(ContextUtil.getContext());

        // Access the protected method updateByteCount(byte[])
        Method updateByteCount = RollingFileAppender.class
                .getDeclaredMethod("updateByteCount", byte[].class);
        updateByteCount.setAccessible(true);

        // The field that stores the accumulated byte count is private.
        // In Logback it is called "fileLength".  If the name changes we fall back to "byteCount".
        Field byteCountField;
        try {
            byteCountField = RollingFileAppender.class.getDeclaredField("fileLength");
        } catch (NoSuchFieldException e) {
            byteCountField = RollingFileAppender.class.getDeclaredField("byteCount");
        }
        byteCountField.setAccessible(true);

        // Initially the count must be zero.
        assertEquals(0L, byteCountField.getLong(appender));

        // First update with a 10‑byte array.
        byte[] tenBytes = new byte[10];
        updateByteCount.invoke(appender, (Object) tenBytes);
        assertEquals(10L, byteCountField.getLong(appender));

        // Second update with a 5‑byte array – total should be 15.
        byte[] fiveBytes = new byte[5];
        updateByteCount.invoke(appender, (Object) fiveBytes);
        assertEquals(15L, byteCountField.getLong(appender));

        // Passing null must not change the count.
        updateByteCount.invoke(appender, (Object) null);
        assertEquals(15L, byteCountField.getLong(appender));
    }
}
