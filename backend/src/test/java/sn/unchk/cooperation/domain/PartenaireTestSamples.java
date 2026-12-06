package sn.unchk.cooperation.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class PartenaireTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + 2L * Integer.MAX_VALUE);

    public static Partenaire getPartenaireSample1() {
        return new Partenaire().id(1L).nom("nom1").sigle("sigle1").pays("pays1").ville("ville1").siteWeb("siteWeb1").email("email1");
    }

    public static Partenaire getPartenaireSample2() {
        return new Partenaire().id(2L).nom("nom2").sigle("sigle2").pays("pays2").ville("ville2").siteWeb("siteWeb2").email("email2");
    }

    public static Partenaire getPartenaireRandomSampleGenerator() {
        return new Partenaire()
            .id(longCount.incrementAndGet())
            .nom(UUID.randomUUID().toString())
            .sigle(UUID.randomUUID().toString())
            .pays(UUID.randomUUID().toString())
            .ville(UUID.randomUUID().toString())
            .siteWeb(UUID.randomUUID().toString())
            .email(UUID.randomUUID().toString());
    }
}
