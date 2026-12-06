package sn.unchk.cooperation.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class DocumentAccordTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static DocumentAccord getDocumentAccordSample1() {
        return new DocumentAccord().id(1L).nomFichier("nomFichier1");
    }

    public static DocumentAccord getDocumentAccordSample2() {
        return new DocumentAccord().id(2L).nomFichier("nomFichier2");
    }

    public static DocumentAccord getDocumentAccordRandomSampleGenerator() {
        return new DocumentAccord().id(longCount.incrementAndGet()).nomFichier(UUID.randomUUID().toString());
    }
}
