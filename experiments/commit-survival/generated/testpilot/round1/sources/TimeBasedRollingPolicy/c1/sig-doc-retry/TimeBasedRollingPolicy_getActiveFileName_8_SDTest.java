package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getActiveFileName_8_SDTest {

    @Test
    public void testGetActiveFileName() {
        // ------------------------------------------------------------
        // 1. Prepare a mock RollingFileAppender that returns a non‑empty file name.
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        RollingFileAppender<Object> appenderWithFile = Mockito.mock(RollingFileAppender.class);
        Context context = new ContextBase();
        Mockito.when(appenderWithFile.getContext()).thenReturn(context);
        Mockito.when(appenderWithFile.getFile()).thenReturn("mylog.log");

        // ------------------------------------------------------------
        // 2. Configure the TimeBasedRollingPolicy with a pattern and the mock parent.
        // ------------------------------------------------------------
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(context);
        policy.setParent(appenderWithFile);
        policy.setFileNamePattern("mylog-%d{yyyy-MM-dd}.log");
        policy.start();

        // ------------------------------------------------------------
        // 3. When the parent file name is set, getActiveFileName() must return it unchanged.
        // ------------------------------------------------------------
        String activeFileName = policy.getActiveFileName();
        assertEquals("mylog.log", activeFileName);

        // ------------------------------------------------------------
        // 4. Now test the situation where the parent does NOT specify a file name.
        //    The policy should generate the name from the pattern for the current period.
        // ------------------------------------------------------------
        RollingFileAppender<Object> appenderWithoutFile = Mockito.mock(RollingFileAppender.class);
        Mockito.when(appenderWithoutFile.getContext()).thenReturn(context);
        // Returning null (or an empty string) signals that the parent has no file configured.
        Mockito.when(appenderWithoutFile.getFile()).thenReturn(null);

        TimeBasedRollingPolicy<Object> policyGenerated = new TimeBasedRollingPolicy<>();
        policyGenerated.setContext(context);
        policyGenerated.setParent(appenderWithoutFile);
        policyGenerated.setFileNamePattern("mylog-%d{yyyy-MM-dd}.log");
        policyGenerated.start();

        String generatedName = policyGenerated.getActiveFileName();

        // Expected name: "mylog-" + today(yyyy-MM-dd) + ".log"
        String expectedDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String expectedName = "mylog-" + expectedDate + ".log";

        assertEquals("Generated active file name should match the pattern for today",
                     expectedName, generatedName);
    }
}
