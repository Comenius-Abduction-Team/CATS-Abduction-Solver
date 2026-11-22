package sk.uniba.fmph.dai.cats;

import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.*;
import org.semanticweb.owlapi.util.DefaultPrefixManager;
import sk.uniba.fmph.dai.abduction_api.abducer.IExplanation;
import sk.uniba.fmph.dai.cats.algorithms.Algorithm;
import sk.uniba.fmph.dai.cats.algorithms.AlgorithmSolver;
import sk.uniba.fmph.dai.cats.algorithms.AlgorithmSolverFactory;
import sk.uniba.fmph.dai.cats.api_implementation.CatsAbducer;
import sk.uniba.fmph.dai.cats.application.Application;
import sk.uniba.fmph.dai.cats.application.ExitCode;
import sk.uniba.fmph.dai.cats.common.Configuration;
import sk.uniba.fmph.dai.cats.common.ConsolePrinter;
import sk.uniba.fmph.dai.cats.parser.ArgumentParser;
import sk.uniba.fmph.dai.cats.metrics.MetricsThread;

import java.io.File;
import java.util.Set;
public class Main {

    /** whether the solver is being run from an IDE*/
    private static final boolean TESTING = true;
    /** whether the solver is being run from an IDE through the API*/
    private static final boolean API = false;

    // files often used for manual testing
    //private static final String FAMILY_MULTI = "in/multiple_obs/family.in";
    //private static final String TOOTHACHE = "in/toothache.in";
    private static final String TOOTHACHE = "in/toothache.in";

    //private static final String INPUT_FILE = "in/eval/lubm-0_1_0_noNeg.in";
    //private static final String INPUT_FILE = "in/eval/lubm-0_1_9_noNeg.in";
    //private static final String INPUT_FILE = "in/eval/lubm-0_2_0_noNeg.in";
    //private static final String INPUT_FILE = "in/eval/lubm-0_2_9_noNeg.in";
    //private static final String INPUT_FILE = "in/eval/lubm-0_3_0_noNeg.in";
    //private static final String INPUT_FILE = "in/eval/lubm-0_3_9_noNeg.in";
    //private static final String INPUT_FILE = "in/eval/lubm-0_4_0_noNeg.in";
    //private static final String INPUT_FILE = "in/eval/lubm-0_4_9_noNeg.in";
    //private static final String INPUT_FILE = "in/eval/lubm-0_5_0_noNeg.in";
    //private static final String INPUT_FILE = "in/eval/lubm-0_5_9_noNeg.in";

    //private static final String INPUT_FILE = "in/toothache.in";
    private static final String INPUT_FILE = "in/multiple_obs/family.in";

    public static void main(String[] args) throws Exception {


        if (TESTING){
            if (API){
                runApiTestingMain();
                return;
            }

            args = new String[]{INPUT_FILE};
        }

        MetricsThread metrics = new MetricsThread(10);

        try{
            runSolving(args, metrics);
        } catch(Throwable e) {
            e.printStackTrace();
            Application.finish(ExitCode.ERROR);
        } finally {
            metrics.terminate();
        }
        Application.finish(ExitCode.SUCCESS);

    }

    private static void runApiTestingMain() throws OWLOntologyCreationException {

        OWLOntology backgroundKnowledge;
        OWLAxiom observation;

        OWLOntologyManager ontologyManager = OWLManager.createOWLOntologyManager();

        File file = new File("files/toothache_ontology.rdf");
        backgroundKnowledge = ontologyManager.loadOntologyFromOntologyDocument(file);

        OWLDataFactory dataFactory = ontologyManager.getOWLDataFactory();
        String prefix = "http://www.semanticweb.org/janbo/ontologies/2024/4/toothache#";
        PrefixManager pm = new DefaultPrefixManager(prefix);
        OWLNamedIndividual john = dataFactory.getOWLNamedIndividual(":john", pm);
        OWLClass toothache = dataFactory.getOWLClass(":Toothache", pm);
        observation = dataFactory.getOWLClassAssertionAxiom(toothache, john);

        CatsAbducer abducer = new CatsAbducer(backgroundKnowledge, observation);
        abducer.setAlgorithm(Algorithm.MARCO);
        abducer.solveAbduction();
        Set<IExplanation> explanations = abducer.getExplanations();
        explanations.forEach(System.out::println);

    }

    public static void runSolving(String[] args, MetricsThread metrics) {

        try{

            ArgumentParser argumentParser = new ArgumentParser();
            argumentParser.parse(args);


            /*Configuration.ALGORITHM*/
            //Configuration.ALGORITHM =Algorithm.MARCO;
            //AlgorithmSolver solver = AlgorithmSolverFactory.createConsoleSolver(metrics, Configuration.ALGORITHM);
            //Configuration.ALGORITHM =Algorithm.MARCO_REVERSE_LINEAR;
            //System.out.println(Configuration.ALGORITHM);
            /*AlgorithmSolver solver = AlgorithmSolverFactory.createConsoleSolver(metrics, Algorithm.MARCO_REVERSE_QXP);
            Configuration.ALGORITHM =Algorithm.MARCO_REVERSE_QXP;
            System.out.println(Configuration.ALGORITHM);
            solver.solve();*/
            AlgorithmSolver solver = AlgorithmSolverFactory.createConsoleSolver(metrics, Algorithm.MARCO);
            Configuration.ALGORITHM =Algorithm.MARCO;
            System.out.println(Configuration.ALGORITHM);
            solver.solve();

        } catch(Throwable e){
            new ConsolePrinter().logError("An error occurred:", e);
            throw e;
        }

    }
}
