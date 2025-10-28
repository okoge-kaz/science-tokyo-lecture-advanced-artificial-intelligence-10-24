package jp.onolab.report;

import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import jp.onolab.matrix2017.TCMatrix;
import jp.onolab.mop.benchmark.IMProblem;
import jp.onolab.mop.benchmark.med.TMMed1;
import jp.onolab.mop.nsga2.TIndividual;
import jp.onolab.mop.nsga2.TRexNsga2;
import jp.onolab.random2013.ICRandom;
import jp.onolab.random2013.TCJava48BitLcg;


/**
 * Solves MED1 by REX/NSGA2.
 * @author isao
 *
 */
public class RexNsga2Med1 {

	/**
	 * Writes the evaluation values of the population.
	 * @param filename filename
	 * @param population the population
	 * @throws FileNotFoundException
	 */
    private static void writeEvaluationValues(String filename, List<TIndividual> population) throws FileNotFoundException {
        PrintWriter pw = new PrintWriter(filename);
        for (TIndividual ind: population) {
        	TCMatrix e = ind.getEvaluationValue();
            for (int i = 0; i < e.getDimension(); ++i) {
                pw.print(e.getValue(i));
                if (i == e.getDimension() - 1) {
                    pw.println();
                } else {
                    pw.print(",");
                }
            }
        }
        pw.close();
    }
    
    /**
     * Evaluates the population.
     * @param problem the problem
     * @param population the population
     */
    private static void evaluate(IMProblem problem, List<TIndividual> population) {
        population.forEach(ind -> ind.setEvaluationValue(problem.evaluate(ind.getX())));
    }
    
    /**
     * Makes an initial population.
     * @param problem the problem
     * @param populationSize the population size
     * @param random the random generator
     * @return an initial population
     */
    private static List<TIndividual> makeInitialPopulation(IMProblem problem, int populationSize, ICRandom random) {
    	ArrayList<TIndividual> population = new ArrayList<>();
    	int dimOfVars = problem.getDimensionOfVariableSpace();
    	int dimOfObjs = problem.getObjective();
    	TCMatrix min = problem.getMinOfDomains();
    	TCMatrix max = problem.getMaxOfDomains();
    	for(int i = 0; i < populationSize; ++i) {
            TIndividual indiv = new TIndividual(dimOfVars, dimOfObjs);
            for(int j = 0; j < indiv.getX().getDimension(); ++j) {
                indiv.getX().setValue(j, random.nextDouble(min.getValue(j), max.getValue(j)));
            }
            population.add(indiv);
        }
    	evaluate(problem, population);
    	return population;
    }

    /**
     * Main method
     * @param args none
     * @throws Exception
     */
    public static void main(String args[]) throws Exception {
        int populationSize = 300; // Population size
    	String filenameOfEvals = "evals_pop" + populationSize + ".csv"; //filename of evaluation values at last generation.
    	String filenameOfFrontSize = "frontSize_pop" + populationSize + ".csv"; //filename of the transition of the front size.
        int dimOfVars = 10; //Dimension of the variable space
        int dimOfObs = 2; //Dimension of the objective space, or the number of objectives.
        IMProblem function = new TMMed1(dimOfVars, dimOfObs); //Creates a problem.
        int noOfParents = dimOfVars + 1; // The number of parents
        int noOfOffspring = noOfParents * 4; // The number of offspring
        int maxNoOfEvals = 40000; // The maximum number of evaluations
        ICRandom random = new TCJava48BitLcg(); //Random generator
        List<TIndividual> population = makeInitialPopulation(function, populationSize, random); //Makes an initial population.
        int noOfEvaluations = populationSize; //Initializes the number of evaluations.   
        TRexNsga2 nsga2 = new TRexNsga2(random); //REX/NSGA2
        int generation = 0; //Initializes the generation counter.
        PrintWriter pw = new PrintWriter(filenameOfFrontSize); //Opens a log file of the front size.
        pw.println("generation,noOfEvaluasions,frontSize"); //Writes a header.
        while (true) {
        	List<TIndividual> offspring = nsga2.makeOffspring(population, noOfParents, noOfOffspring); //Makes offspring.
        	evaluate(function, offspring); //Evaluates offspring.
        	noOfEvaluations += noOfOffspring; //Updates the number of evaluations.
        	population = nsga2.nextGeneration(); //Advances the generation.
        	++generation; //Increments the generation counter.
            List<TCMatrix> front = nsga2.getNthFront(1); //Obtains the first front.
            pw.println(generation + "," + noOfEvaluations + "," + front.size()); // Writes the generation counter, the number of evaluations, and the front size to the log.        
            System.out.println(generation + " " + noOfEvaluations + " " + front.size()); //Prints the generation counter, the number of evaluations, and the front size.
            if (noOfEvaluations >= maxNoOfEvals) {
            	break;
            }
        }
        pw.close();
        writeEvaluationValues(filenameOfEvals, population); //Writes the evaluation values of the population.
    }
}
