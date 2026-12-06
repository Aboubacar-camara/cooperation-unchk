package sn.unchk.cooperation.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ComiteSuiviTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static ComiteSuivi getComiteSuiviSample1() {
        return new ComiteSuivi().id(1L).nom("nom1");
    }

    public static ComiteSuivi getComiteSuiviSample2() {
        return new ComiteSuivi().id(2L).nom("nom2");
    }

    public static ComiteSuivi getComiteSuiviRandomSampleGenerator() {
        return new ComiteSuivi().id(longCount.incrementAndGet()).nom(UUID.randomUUID().toString());
    }
}
