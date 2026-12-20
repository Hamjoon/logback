package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;

public class RandomUtilTest {

    /*** Basic test for getRandomServerPort() ***/
    @Test
    public void basicGetRandomServerPort() {
        int port = RandomUtil.getRandomServerPort();
        assertTrue("Port should be >= 1024", port >= 1024);
        assertTrue("Port should be <= 21023", port <= 21023);
    }

    /*** Edge‑case test: many calls stay within the allowed interval ***/
    @Test
    public void getRandomServerPort_multipleCallsStayInRange() {
        for (int i = 0; i < 10_000; i++) {
            int p = RandomUtil.getRandomServerPort();
            assertTrue("Port < 1024 on iteration " + i, p >= 1024);
            assertTrue("Port > 21023 on iteration " + i, p <= 21023);
        }
    }

    /*** Basic test for getPositiveInt() ***/
    @Test
    public void basicGetPositiveInt() {
        int value = RandomUtil.getPositiveInt();
        assertTrue("Value should be >= 0", value >= 0);
    }

    /*** Edge‑case test: many calls never produce a negative value ***/
    @Test
    public void getPositiveInt_multipleCallsStayNonNegative() {
        for (int i = 0; i < 10_000; i++) {
            int v = RandomUtil.getPositiveInt();
            assertTrue("Negative value on iteration " + i, v >= 0);
        }
    }
}
