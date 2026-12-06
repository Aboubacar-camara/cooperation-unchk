package sn.unchk.cooperation.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import sn.unchk.cooperation.domain.enumeration.StatutActivite;

/**
 * Tests unitaires de la règle des activités (sans base de données ni serveur).
 */
@DisplayName("Règles des activités")
class ActiviteReglesTest {

    @Test
    @DisplayName("activité réalisée sans date de réalisation → erreur")
    void realiseeSansDate() {
        assertThatThrownBy(() -> ActiviteRegles.valider(StatutActivite.REALISEE, null))
            .isInstanceOf(RegleMetierException.class)
            .hasFieldOrPropertyWithValue("code", "activitesansdaterealisation");
    }

    @Test
    @DisplayName("activité réalisée avec sa date → aucune erreur")
    void realiseeAvecDate() {
        assertThatCode(() -> ActiviteRegles.valider(StatutActivite.REALISEE, LocalDate.of(2026, 11, 20))).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("activité programmée sans date de réalisation → aucune erreur")
    void programmeeSansDate() {
        assertThatCode(() -> ActiviteRegles.valider(StatutActivite.PROGRAMMEE, null)).doesNotThrowAnyException();
    }
}
