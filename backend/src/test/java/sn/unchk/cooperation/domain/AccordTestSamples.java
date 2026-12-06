package sn.unchk.cooperation.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AccordTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static Accord getAccordSample1() {
        return new Accord().id(1L).reference("reference1").intitule("intitule1");
    }

    public static Accord getAccordSample2() {
        return new Accord().id(2L).reference("reference2").intitule("intitule2");
    }

    public static Accord getAccordRandomSampleGenerator() {
        return new Accord().id(longCount.incrementAndGet()).reference(UUID.randomUUID().toString()).intitule(UUID.randomUUID().toString());
    }
}
