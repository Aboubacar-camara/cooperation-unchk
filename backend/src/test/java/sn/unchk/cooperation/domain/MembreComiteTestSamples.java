package sn.unchk.cooperation.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class MembreComiteTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static MembreComite getMembreComiteSample1() {
        return new MembreComite().id(1L).nomComplet("nomComplet1").fonction("fonction1").email("email1");
    }

    public static MembreComite getMembreComiteSample2() {
        return new MembreComite().id(2L).nomComplet("nomComplet2").fonction("fonction2").email("email2");
    }

    public static MembreComite getMembreComiteRandomSampleGenerator() {
        return new MembreComite()
            .id(longCount.incrementAndGet())
            .nomComplet(UUID.randomUUID().toString())
            .fonction(UUID.randomUUID().toString())
            .email(UUID.randomUUID().toString());
    }
}
