package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class RenameUtil_toString_5_SBTest {

    @Test
    public void testToString() {
        RenameUtil renameUtil = new RenameUtil();
        String result = renameUtil.toString();
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", result);
    }
}
