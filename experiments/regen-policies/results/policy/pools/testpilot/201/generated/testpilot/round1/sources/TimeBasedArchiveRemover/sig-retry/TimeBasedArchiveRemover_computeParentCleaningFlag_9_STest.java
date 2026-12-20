package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_STest {

    @Test
    public void testComputeParentCleaningFlag() {
        // a minimal Context implementation required by FileNamePattern
        Context context = new ContextBase();

        // create the remover and give it the same context (not strictly required for the method,
        // but keeps the object in a valid state)
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();
        remover.setContext(context);

        // 1. Pattern without any date (%d) or index (%i) token – should NOT require parent cleaning
        FileNamePattern simplePattern = new FileNamePattern("log.txt", context);
        assertFalse(remover.computeParentCleaningFlag(simplePattern));

        // 2. Pattern with a date token but no directory separator after it – should NOT require parent cleaning
        FileNamePattern dateOnlyPattern = new FileNamePattern("%d{yyyy-MM-dd}.log", context);
        assertFalse(remover.computeParentCleaningFlag(dateOnlyPattern));

        // 3. Pattern with a date token followed by a '/' – should require parent cleaning
        FileNamePattern dateWithSlashPattern = new FileNamePattern("%d{yyyy-MM-dd}/app.log", context);
        assertTrue(remover.computeParentCleaningFlag(dateWithSlashPattern));

        // 4. Pattern containing an index token (%i) – should require parent cleaning regardless of slash
        FileNamePattern indexPattern = new FileNamePattern("app-%i.log", context);
        assertTrue(remover.computeParentCleaningFlag(indexPattern));
    }
}
