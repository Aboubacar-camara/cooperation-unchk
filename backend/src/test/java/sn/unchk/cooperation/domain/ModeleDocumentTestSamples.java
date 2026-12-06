package sn.unchk.cooperation.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ModeleDocumentTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static ModeleDocument getModeleDocumentSample1() {
        return new ModeleDocument().id(1L).titre("titre1");
    }

    public static ModeleDocument getModeleDocumentSample2() {
        return new ModeleDocument().id(2L).titre("titre2");
    }

    public static ModeleDocument getModeleDocumentRandomSampleGenerator() {
        return new ModeleDocument().id(longCount.incrementAndGet()).titre(UUID.randomUUID().toString());
    }
}
