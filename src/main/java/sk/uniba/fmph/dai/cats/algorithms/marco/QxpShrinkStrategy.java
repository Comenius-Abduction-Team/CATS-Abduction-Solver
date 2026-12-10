package sk.uniba.fmph.dai.cats.algorithms.marco;

import org.semanticweb.owlapi.model.OWLAxiom;
import sk.uniba.fmph.dai.cats.algorithms.AlgorithmSolver;
import sk.uniba.fmph.dai.cats.algorithms.ConsistencyChecker;
import sk.uniba.fmph.dai.cats.algorithms.hst.MapArrayNumberedAxioms;
import sk.uniba.fmph.dai.cats.algorithms.mxp.QxpNodeProcessor;
import sk.uniba.fmph.dai.cats.data.Explanation;
import sk.uniba.fmph.dai.cats.common.StringFactory;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

//public class QxpShrinkStrategy implements ShrinkStrategy {
//
//    private final QxpNodeProcessor qxpProcessor;
//
//    public QxpShrinkStrategy(QxpNodeProcessor qxpProcessor) {
//        this.qxpProcessor = qxpProcessor ;
//    }
//
//    @Override
//    public Set<OWLAxiom> shrink(
//            Set<OWLAxiom> candidate,
//            MapArrayNumberedAxioms numbered,
//            Predicate<Set<OWLAxiom>> doesNotEntail) {
//
//        Explanation explanation =
//                qxpProcessor.runQxp(
//                        new HashSet<>(),
//                        new HashSet<>(),
//                        candidate,
//                        false
//                );
//
//        return new HashSet<>(explanation.getAxioms());
//    }
//}


public class QxpShrinkStrategy implements ShrinkStrategy {

    private final QxpNodeProcessor qxpProcessor;
    private final ConsistencyChecker consistencyChecker;

    public QxpShrinkStrategy(
            QxpNodeProcessor qxpProcessor,
            ConsistencyChecker consistencyChecker) {

        this.qxpProcessor = qxpProcessor;
        this.consistencyChecker = consistencyChecker;
    }

    @Override
    public Set<OWLAxiom> shrink(
            Set<OWLAxiom> candidate,
            MapArrayNumberedAxioms numbered,
            Predicate<Set<OWLAxiom>> doesNotEntail) {

        Set<OWLAxiom> minimalityPath = new HashSet<>();

        consistencyChecker.turnMinimalityCheckingOn(minimalityPath);

        //System.out.println("QXP shrink input: " + StringFactory.getRepresentation(candidate));

        try {
            Explanation explanation =
                    qxpProcessor.runQxp(
                            minimalityPath,
                            new HashSet<>(),
                            candidate,
                            false
                    );

            Set<OWLAxiom> result = new HashSet<>(explanation.getAxioms());
            //System.out.println("QXP shrink result: " + StringFactory.getRepresentation(result));
            //System.out.println("=================================================================");
            return new HashSet<>(explanation.getAxioms());
        }
        finally {
            consistencyChecker.turnMinimalityCheckingOff();
        }
    }
}