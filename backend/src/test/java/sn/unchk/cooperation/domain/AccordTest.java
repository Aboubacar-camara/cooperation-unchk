package sn.unchk.cooperation.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static sn.unchk.cooperation.domain.AccordTestSamples.*;
import static sn.unchk.cooperation.domain.AccordTestSamples.*;
import static sn.unchk.cooperation.domain.ActiviteTestSamples.*;
import static sn.unchk.cooperation.domain.ComiteSuiviTestSamples.*;
import static sn.unchk.cooperation.domain.DocumentAccordTestSamples.*;
import static sn.unchk.cooperation.domain.PartenaireTestSamples.*;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import sn.unchk.cooperation.web.rest.TestUtil;

class AccordTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Accord.class);
        Accord accord1 = getAccordSample1();
        Accord accord2 = new Accord();
        assertThat(accord1).isNotEqualTo(accord2);

        accord2.setId(accord1.getId());
        assertThat(accord1).isEqualTo(accord2);

        accord2 = getAccordSample2();
        assertThat(accord1).isNotEqualTo(accord2);
    }

    @Test
    void documentTest() {
        Accord accord = getAccordRandomSampleGenerator();
        DocumentAccord documentAccordBack = getDocumentAccordRandomSampleGenerator();

        accord.addDocument(documentAccordBack);
        assertThat(accord.getDocuments()).containsOnly(documentAccordBack);
        assertThat(documentAccordBack.getAccord()).isEqualTo(accord);

        accord.removeDocument(documentAccordBack);
        assertThat(accord.getDocuments()).doesNotContain(documentAccordBack);
        assertThat(documentAccordBack.getAccord()).isNull();

        accord.documents(new HashSet<>(Set.of(documentAccordBack)));
        assertThat(accord.getDocuments()).containsOnly(documentAccordBack);
        assertThat(documentAccordBack.getAccord()).isEqualTo(accord);

        accord.setDocuments(new HashSet<>());
        assertThat(accord.getDocuments()).doesNotContain(documentAccordBack);
        assertThat(documentAccordBack.getAccord()).isNull();
    }

    @Test
    void activiteTest() {
        Accord accord = getAccordRandomSampleGenerator();
        Activite activiteBack = getActiviteRandomSampleGenerator();

        accord.addActivite(activiteBack);
        assertThat(accord.getActivites()).containsOnly(activiteBack);
        assertThat(activiteBack.getAccord()).isEqualTo(accord);

        accord.removeActivite(activiteBack);
        assertThat(accord.getActivites()).doesNotContain(activiteBack);
        assertThat(activiteBack.getAccord()).isNull();

        accord.activites(new HashSet<>(Set.of(activiteBack)));
        assertThat(accord.getActivites()).containsOnly(activiteBack);
        assertThat(activiteBack.getAccord()).isEqualTo(accord);

        accord.setActivites(new HashSet<>());
        assertThat(accord.getActivites()).doesNotContain(activiteBack);
        assertThat(activiteBack.getAccord()).isNull();
    }

    @Test
    void accordParentTest() {
        Accord accord = getAccordRandomSampleGenerator();
        Accord accordBack = getAccordRandomSampleGenerator();

        accord.setAccordParent(accordBack);
        assertThat(accord.getAccordParent()).isEqualTo(accordBack);

        accord.accordParent(null);
        assertThat(accord.getAccordParent()).isNull();
    }

    @Test
    void comiteSuiviTest() {
        Accord accord = getAccordRandomSampleGenerator();
        ComiteSuivi comiteSuiviBack = getComiteSuiviRandomSampleGenerator();

        accord.setComiteSuivi(comiteSuiviBack);
        assertThat(accord.getComiteSuivi()).isEqualTo(comiteSuiviBack);
        assertThat(comiteSuiviBack.getAccord()).isEqualTo(accord);

        accord.comiteSuivi(null);
        assertThat(accord.getComiteSuivi()).isNull();
        assertThat(comiteSuiviBack.getAccord()).isNull();
    }

    @Test
    void partenaireTest() {
        Accord accord = getAccordRandomSampleGenerator();
        Partenaire partenaireBack = getPartenaireRandomSampleGenerator();

        accord.setPartenaire(partenaireBack);
        assertThat(accord.getPartenaire()).isEqualTo(partenaireBack);

        accord.partenaire(null);
        assertThat(accord.getPartenaire()).isNull();
    }
}
