package jp.onolab.mop.nsga2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


public class TTournamentSelection {
    private Random fRandom;

    public TTournamentSelection(Random random) {
        fRandom = random;
    }

    public List<TIndividual> execute(final List<TIndividual> population, int noOfParent, int noOfCandidate) {
        assert noOfParent <= population.size();
        List<Integer> notSelectedIndex = IntStream.range(0, population.size())
                                                  .mapToObj(Integer::valueOf)
                                                  .collect(Collectors.toList());
        // output
        List<TIndividual> parent = new ArrayList<>();
        for(int i = 0; i < noOfParent; ++i) {
            Collections.shuffle(notSelectedIndex, fRandom);
            int bestIndivIdx = notSelectedIndex.get(0);
            TIndividual bestIndiv = population.get(bestIndivIdx);
            for(Integer idx : notSelectedIndex.subList(1, noOfCandidate)) {
                if(population.get(idx).compareTo(bestIndiv) < 0) {
                    bestIndivIdx = idx;
                    bestIndiv = population.get(idx);
                }
            }
            notSelectedIndex.remove(notSelectedIndex.indexOf(bestIndivIdx));
            parent.add(bestIndiv);
        }
        return parent;
    }
}
