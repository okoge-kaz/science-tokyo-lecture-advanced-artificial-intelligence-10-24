package jp.onolab.mop.nsga2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import jp.onolab.matrix2017.TCMatrix;
import jp.onolab.random2013.ICRandom;


public class TRexNsga2 {
    private List<TIndividual> fPopulation;
    private int fPopulationSize;
    private List<List<TIndividual>> fPopulationOfEveryRank;
    private TTournamentSelection fTournament;
    private TRex fRex;

    public TRexNsga2(ICRandom random) {
        fTournament = new TTournamentSelection(new Random(random.nextLong()));
        fRex = new TRex(random);
        fPopulationOfEveryRank = new ArrayList<>();
    }

    public List<TIndividual> makeOffspring(List<TIndividual> population, int noOfParents, int noOfOffspring) {
    	fPopulation = population;
        fPopulationSize = fPopulation.size();
        assert fPopulation.size() >= noOfParents;
        nonDominantSort(fPopulation, fPopulationOfEveryRank);
        calculateCrowdedDistance(fPopulationOfEveryRank);
        List<TIndividual> parents = fTournament.execute(fPopulation, noOfParents, 2);
        List<TIndividual> offspring = fRex.makeOffspring(parents, noOfOffspring);
        fPopulation.addAll(offspring);
        return offspring;
    }
    
    public List<TIndividual> nextGeneration() {
        nonDominantSort(fPopulation, fPopulationOfEveryRank);
        calculateCrowdedDistance(fPopulationOfEveryRank);
        fPopulation = trancate(fPopulationSize, fPopulation);
        return fPopulation;
    }

    public List<TIndividual> reducePopulation(int populationSize) {
    	List<TIndividual> result = new ArrayList<>();
    	for (int i = 0; i < populationSize; ++i) {
    		result.add(fPopulation.get(i));
    	}
    	for (int i = populationSize; i < fPopulation.size(); ++i) {
    		result.add(fPopulation.get(i));
            nonDominantSort(result, fPopulationOfEveryRank);
            calculateCrowdedDistance(fPopulationOfEveryRank);
            result = trancate(populationSize, result);
    	}
        return result;    	
    }
    
    private int nonDominantSort(List<TIndividual> population, List<List<TIndividual>> populationOfEveryRank) {
        int noOfRank = 0;
        populationOfEveryRank.clear();
        List<TIndividual> populationOfEachRank = new ArrayList<>();    // 各フロントの個体を保存
        for(int i = 0; i < population.size(); ++i) {
            TIndividual x = population.get(i);
            int noOfDomedIndividual = 0;
            List<Integer> domIndividualIndex = x.getDomIndividualIndex();
            domIndividualIndex.clear();
            for(int j = 0; j < population.size(); ++j) {
                if(i == j) {
                    continue;
                }
                TIndividual y = population.get(j);
                if (x.isDominant(y)) {
                    domIndividualIndex.add(j);
                } else if (y.isDominant(x)) {
                    noOfDomedIndividual += 1;
                }
            }
            if(noOfDomedIndividual == 0) {
                populationOfEachRank.add(x);
                x.setRank(noOfRank);
            }
            x.setNoOfDomedIndividual(noOfDomedIndividual);
        }
        populationOfEveryRank.add(populationOfEachRank);
        while(true) {
            populationOfEachRank = new ArrayList<>();
            for(TIndividual x : populationOfEveryRank.get(noOfRank)) {
                for(Integer idx : x.getDomIndividualIndex()) {
                    TIndividual y = population.get(idx);
                    y.setNoOfDomedIndividual(y.getNoOfDomedIndividual() - 1);
                    if(y.getNoOfDomedIndividual() == 0) {
                        y.setRank(noOfRank + 1);
                        populationOfEachRank.add(y);
                    }
                }
            }
            noOfRank += 1;
            if(populationOfEachRank.isEmpty()) {
                break;
            }
            populationOfEveryRank.add(populationOfEachRank);
        }
        return noOfRank;
    }

    private void calculateCrowdedDistance(List<List<TIndividual>> populationOfEveryRank) {
        int objective = fPopulation.get(0).getObjective();
        populationOfEveryRank.forEach(pop -> {
            pop.forEach(indiv -> indiv.setCrowdedDistance(0.0));
            for(int i = 0; i < objective; ++i) {
                final int sortIdx = i;
                pop.sort(Comparator.comparing(x -> x.getEvaluationValue().getValue(sortIdx)));
                pop.get(0).setCrowdedDistance(Double.POSITIVE_INFINITY);
                pop.get(pop.size() - 1).setCrowdedDistance(Double.POSITIVE_INFINITY);
                for(int j = 1; j < pop.size() - 1; ++j) {
                    if(pop.get(j).getCrowdedDistance() != Double.POSITIVE_INFINITY) {
                        pop.get(j).addCrowdedDistance(Math.abs(pop.get(j + 1).getEvaluationValue().getValue(sortIdx)
                                                        - pop.get(j - 1).getEvaluationValue().getValue(sortIdx)));
                    }
                }
            }
        });
    }

    private List<TIndividual> trancate(int mu, List<TIndividual> population) {
        Collections.sort(population);
        return population.subList(0, mu);
    }

    public List<TCMatrix> getNthFront(int idx) {
        assert  idx > 0 && idx <= fPopulationOfEveryRank.size();
        nonDominantSort(fPopulation, fPopulationOfEveryRank);
        return fPopulationOfEveryRank.get(idx - 1)
                                     .stream()
                                     .map(TIndividual::getEvaluationValue)
                                     .collect(Collectors.toList());
    }
}
