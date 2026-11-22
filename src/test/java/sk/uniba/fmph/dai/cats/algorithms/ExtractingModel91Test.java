package sk.uniba.fmph.dai.cats.algorithms;

import org.junit.jupiter.api.Test;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;

import java.io.IOException;

public class ExtractingModel91Test extends AlgorithmTestBase {

    public ExtractingModel91Test() throws OWLOntologyCreationException, IOException {
        super("ExtractingModel91Test");
    }

    @Override
    protected void setUpInput() {
        ONTOLOGY_FILE = "ont/testExtractingModel9_1.owl";

        OBSERVATION =
                "Prefix: o: <http://www.co-ode.org/ontologies/ont.owl#>"
                        + " Class: o:A Class: o:C Class: o:E"
                        + " Individual: o:a Types: o:A and o:C and o:E";

        ABDUCIBLE_PREFIX = "http://www.co-ode.org/ontologies/ont.owl#";
    }

    @Override
    protected void setUpAbducibles() {
        OWLClass A = dataFactory.getOWLClass(":A", prefixManager);
        OWLClass B = dataFactory.getOWLClass(":B", prefixManager);
        OWLClass D = dataFactory.getOWLClass(":D", prefixManager);
        OWLClass E = dataFactory.getOWLClass(":E", prefixManager);

        symbolAbd.add(A);
        symbolAbd.add(B);
        symbolAbd.add(D);
        symbolAbd.add(E);
    }

    // ------- QXP -------

    @Test
    @Override
    void qxp() {

        super.qxp();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void qxpNoNeg() {

        super.qxpNoNeg();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void qxpSymbolAbd() {

        super.qxpSymbolAbd();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void qxpSymbolAbdNoNeg() {

        super.qxpSymbolAbdNoNeg();
        solve();
        testExplanationsFound(1);

    }

    // ------- MHS -------

    @Test
    @Override
    void mhs() {

        super.mhs();
        solve();
        testExplanationsFound(7);

    }

    @Test
    @Override
    void mxp() {

        super.mxp();
        solve();
        testExplanationsFound(1);

    }

    @Test
    @Override
    void hst() {

        super.hst();
        solve();
        testExplanationsFound(7);

    }

    @Test
    @Override
    void rct() {

        super.rct();
        solve();
        testExplanationsFound(7);

    }

    @Test
    @Override
    void mhsMxp() {

        super.mhsMxp();
        solve();
        testExplanationsFound(7);

    }

    @Test
    @Override
    void hstMxp() {

        super.hstMxp();
        solve();
        testExplanationsFound(7);

    }

    @Test
    @Override
    void rctMxp() {

        super.rctMxp();
        solve();
        testExplanationsFound(7);

    }

    @Test
    @Override
    void mhsNoNeg() {

        super.mhsNoNeg();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void hstNoNeg() {

        super.hstNoNeg();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void rctNoNeg() {

        super.rctNoNeg();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void mxpNoNeg() {

        super.mxpNoNeg();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void mhsMxpNoNeg() {

        super.mhsMxpNoNeg();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void hstMxpNoNeg() {

        super.hstMxpNoNeg();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void rctMxpNoNeg() {

        super.rctMxpNoNeg();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void mhsSymbolAbd() {

        super.mhsSymbolAbd();
        solve();
        testExplanationsFound(2);

    }

    @Test
    @Override
    void hstSymbolAbd() {

        super.hstSymbolAbd();
        solve();
        testExplanationsFound(2);

    }

    @Test
    @Override
    void rctSymbolAbd() {

        super.rctSymbolAbd();
        solve();
        testExplanationsFound(2);

    }

    @Test
    @Override
    void mxpSymbolAbd() {

        super.mxpSymbolAbd();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void mhsMxpSymbolAbd() {

        super.mhsMxpSymbolAbd();
        solve();
        testExplanationsFound(2);

    }

    @Test
    @Override
    void hstMxpSymbolAbd() {

        super.hstMxpSymbolAbd();
        solve();
        testExplanationsFound(2);

    }

    @Test
    @Override
    void rctMxpSymbolAbd() {

        super.rctMxpSymbolAbd();
        solve();
        testExplanationsFound(2);

    }

    @Test
    @Override
    void mhsSymbolAbdNoNeg() {

        super.mhsSymbolAbdNoNeg();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void hstSymbolAbdNoNeg() {

        super.hstSymbolAbdNoNeg();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void rctSymbolAbdNoNeg() {

        super.rctSymbolAbdNoNeg();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void mxpSymbolAbdNoNeg() {

        super.mxpSymbolAbdNoNeg();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void mhsMxpSymbolAbdNoNeg() {

        super.mhsMxpSymbolAbdNoNeg();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void hstMxpSymbolAbdNoNeg() {

        super.hstMxpSymbolAbdNoNeg();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void rctMxpSymbolAbdNoNeg() {

        super.rctMxpSymbolAbdNoNeg();
        solve();
        testExplanationsFound(0);

    }

//<<<<<<< HEAD
//    // ------- HS-DAG -------
//
//    @Test
//    @Override
//    void hsdag() {
//        super.hsdag();
//        solve();
//        testExplanationsFound(7);
//=======
//
//    @Test
//    @Override
//    void marco() {
//
//        super.marco();
//        solve();
//        testExplanationsFound(7);
//
//>>>>>>> 36210cb (MARCO with blocking using consistent superset/ inconsistent subset checking)
//    }
//
//    @Test
//    @Override
//<<<<<<< HEAD
//    void hsdagNoNeg() {
//        super.hsdagNoNeg();
//=======
//    void marcoNoNeg() {
//
//        super.marcoNoNeg();
//>>>>>>> 36210cb (MARCO with blocking using consistent superset/ inconsistent subset checking)
//        solve();
//        testExplanationsFound(0);
//
//    }
//
//    @Test
//    @Override
//<<<<<<< HEAD
//    void hsdagSymbolAbd() {
//        super.hsdagSymbolAbd();
//=======
//    void marcoSymbolAbd() {
//
//        super.marcoSymbolAbd();
//>>>>>>> 36210cb (MARCO with blocking using consistent superset/ inconsistent subset checking)
//        solve();
//        testExplanationsFound(2);
//
//    }
//
//    @Test
//    @Override
//<<<<<<< HEAD
//    void hsdagSymbolAbdNoNeg() {
//        super.hsdagSymbolAbdNoNeg();
//        solve();
//        testExplanationsFound(0);
//
//    }
//
//
//    // ------- HS-DAG-MXP -------
//
//    @Test
//    @Override
//    void hsdagMxp() {
//        super.hsdagMxp();
//        solve();
//        testExplanationsFound(7);
//    }
//
//    @Test
//    @Override
//    void hsdagMxpNoNeg() {
//        super.hsdagMxpNoNeg();
//        solve();
//        testExplanationsFound(0);
//
//    }
//
//    @Test
//    @Override
//    void hsdagMxpSymbolAbd() {
//        super.hsdagMxpSymbolAbd();
//        solve();
//        testExplanationsFound(2);
//
//    }
//
//    @Test
//    @Override
//    void hsdagMxpSymbolAbdNoNeg() {
//        super.hsdagMxpSymbolAbdNoNeg();
//=======
//    void marcoSymbolAbdNoNeg() {
//
//        super.marcoSymbolAbdNoNeg();
//>>>>>>> 36210cb (MARCO with blocking using consistent superset/ inconsistent subset checking)
//        solve();
//        testExplanationsFound(0);
//
//    }

    // ------- HS-DAG -------

    @Test
    @Override
    void hsdag() {
        super.hsdag();
        solve();
        testExplanationsFound(7);
    }

    @Test
    @Override
    void hsdagNoNeg() {
        super.hsdagNoNeg();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void hsdagSymbolAbd() {
        super.hsdagSymbolAbd();
        solve();
        testExplanationsFound(2);

    }

    @Test
    @Override
    void hsdagSymbolAbdNoNeg() {
        super.hsdagSymbolAbdNoNeg();
        solve();
        testExplanationsFound(0);

    }


    // ------- HS-DAG-MXP -------

    @Test
    @Override
    void hsdagMxp() {
        super.hsdagMxp();
        solve();
        testExplanationsFound(7);
    }

    @Test
    @Override
    void hsdagMxpNoNeg() {
        super.hsdagMxpNoNeg();
        solve();
        testExplanationsFound(0);

    }

    @Test
    @Override
    void hsdagMxpSymbolAbd() {
        super.hsdagMxpSymbolAbd();
        solve();
        testExplanationsFound(2);

    }

    @Test
    @Override
    void hsdagMxpSymbolAbdNoNeg() {
        super.hsdagMxpSymbolAbdNoNeg();
        solve();
        testExplanationsFound(0);

    }

}
