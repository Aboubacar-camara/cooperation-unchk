package sn.unchk.cooperation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import sn.unchk.cooperation.domain.enumeration.StatutAccord;
import sn.unchk.cooperation.domain.enumeration.TypeAccord;
import sn.unchk.cooperation.service.dto.AccordDTO;

/**
 * Tests unitaires (JUnit 5) des règles métier des accords.
 * Ils n'ont besoin ni de Spring ni de base de données : ils s'exécutent en quelques millisecondes.
 */
class AccordReglesTest {

    /** Date du jour fixée pour que les tests donnent toujours le même résultat. */
    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 6);

    @Nested
    @DisplayName("Calcul du statut")
    class CalculStatut {

        @Test
        @DisplayName("date de fin dans plus de 90 jours → ACTIF")
        void actifSiFinLointaine() {
            assertThat(AccordRegles.calculerStatut(StatutAccord.ACTIF, AUJOURDHUI.plusDays(200), AUJOURDHUI)).isEqualTo(StatutAccord.ACTIF);
        }

        @Test
        @DisplayName("date de fin dans moins de 90 jours → ECHEANCE_PROCHE")
        void echeanceProcheSiFinDansMoinsDe90Jours() {
            assertThat(AccordRegles.calculerStatut(StatutAccord.ACTIF, AUJOURDHUI.plusDays(37), AUJOURDHUI)).isEqualTo(
                StatutAccord.ECHEANCE_PROCHE
            );
        }

        @Test
        @DisplayName("limite : 89 jours → ECHEANCE_PROCHE, 90 jours → ACTIF")
        void limiteDes90Jours() {
            assertThat(AccordRegles.calculerStatut(StatutAccord.ACTIF, AUJOURDHUI.plusDays(89), AUJOURDHUI)).isEqualTo(
                StatutAccord.ECHEANCE_PROCHE
            );
            assertThat(AccordRegles.calculerStatut(StatutAccord.ACTIF, AUJOURDHUI.plusDays(90), AUJOURDHUI)).isEqualTo(StatutAccord.ACTIF);
        }

        @Test
        @DisplayName("l'accord se termine aujourd'hui → encore ECHEANCE_PROCHE")
        void finAujourdhui() {
            assertThat(AccordRegles.calculerStatut(StatutAccord.ACTIF, AUJOURDHUI, AUJOURDHUI)).isEqualTo(StatutAccord.ECHEANCE_PROCHE);
        }

        @Test
        @DisplayName("date de fin dépassée → EXPIRE")
        void expireSiFinDepassee() {
            assertThat(AccordRegles.calculerStatut(StatutAccord.ECHEANCE_PROCHE, AUJOURDHUI.minusDays(1), AUJOURDHUI)).isEqualTo(
                StatutAccord.EXPIRE
            );
        }

        @Test
        @DisplayName("sans date de fin → ACTIF")
        void actifSansDateDeFin() {
            assertThat(AccordRegles.calculerStatut(null, null, AUJOURDHUI)).isEqualTo(StatutAccord.ACTIF);
        }

        @Test
        @DisplayName("un accord en négociation garde son statut")
        void enNegociationConserve() {
            assertThat(AccordRegles.calculerStatut(StatutAccord.EN_NEGOCIATION, AUJOURDHUI.plusDays(10), AUJOURDHUI)).isEqualTo(
                StatutAccord.EN_NEGOCIATION
            );
        }

        @Test
        @DisplayName("un accord est « en cours » s'il est ACTIF ou en ECHEANCE_PROCHE")
        void estEnCours() {
            assertThat(AccordRegles.estEnCours(StatutAccord.ACTIF)).isTrue();
            assertThat(AccordRegles.estEnCours(StatutAccord.ECHEANCE_PROCHE)).isTrue();
            assertThat(AccordRegles.estEnCours(StatutAccord.EXPIRE)).isFalse();
            assertThat(AccordRegles.estEnCours(StatutAccord.EN_NEGOCIATION)).isFalse();
        }
    }

    @Nested
    @DisplayName("Validations")
    class Validations {

        @Test
        @DisplayName("accord valide → aucune erreur")
        void accordValide() {
            AccordDTO accord = accord(TypeAccord.ACCORD_CADRE, LocalDate.of(2024, 1, 10), LocalDate.of(2027, 1, 12));
            assertThatCode(() -> AccordRegles.valider(accord)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("date de fin avant la date de signature → erreur")
        void dateFinAvantSignature() {
            AccordDTO accord = accord(TypeAccord.ACCORD_CADRE, LocalDate.of(2024, 1, 10), LocalDate.of(2023, 1, 10));
            assertThatThrownBy(() -> AccordRegles.valider(accord))
                .isInstanceOf(RegleMetierException.class)
                .extracting("code")
                .isEqualTo("datefininvalide");
        }

        @Test
        @DisplayName("date de fin égale à la date de signature → erreur")
        void dateFinEgaleSignature() {
            AccordDTO accord = accord(TypeAccord.ACCORD_CADRE, LocalDate.of(2024, 1, 10), LocalDate.of(2024, 1, 10));
            assertThatThrownBy(() -> AccordRegles.valider(accord)).isInstanceOf(RegleMetierException.class);
        }

        @Test
        @DisplayName("sans date de fin → aucune erreur (durée indéterminée)")
        void sansDateDeFin() {
            AccordDTO accord = accord(TypeAccord.MEMORANDUM, LocalDate.of(2024, 1, 10), null);
            assertThatCode(() -> AccordRegles.valider(accord)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("avenant sans accord parent → erreur")
        void avenantSansParent() {
            AccordDTO avenant = accord(TypeAccord.AVENANT, LocalDate.of(2024, 1, 10), LocalDate.of(2025, 1, 10));
            assertThatThrownBy(() -> AccordRegles.valider(avenant))
                .isInstanceOf(RegleMetierException.class)
                .extracting("code")
                .isEqualTo("avenantsansparent");
        }

        @Test
        @DisplayName("avenant avec accord parent → aucune erreur")
        void avenantAvecParent() {
            AccordDTO avenant = accord(TypeAccord.AVENANT, LocalDate.of(2024, 1, 10), LocalDate.of(2025, 1, 10));
            AccordDTO parent = new AccordDTO();
            parent.setId(1L);
            avenant.setAccordParent(parent);
            assertThatCode(() -> AccordRegles.valider(avenant)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("un accord ne peut pas être son propre parent")
        void propreParent() {
            AccordDTO avenant = accord(TypeAccord.AVENANT, LocalDate.of(2024, 1, 10), LocalDate.of(2025, 1, 10));
            avenant.setId(5L);
            AccordDTO parent = new AccordDTO();
            parent.setId(5L);
            avenant.setAccordParent(parent);
            assertThatThrownBy(() -> AccordRegles.valider(avenant))
                .isInstanceOf(RegleMetierException.class)
                .extracting("code")
                .isEqualTo("parentinvalide");
        }

        /** Petit utilitaire pour construire un accord de test. */
        private AccordDTO accord(TypeAccord type, LocalDate dateSignature, LocalDate dateFin) {
            AccordDTO accord = new AccordDTO();
            accord.setType(type);
            accord.setDateSignature(dateSignature);
            accord.setDateFin(dateFin);
            return accord;
        }
    }
}
