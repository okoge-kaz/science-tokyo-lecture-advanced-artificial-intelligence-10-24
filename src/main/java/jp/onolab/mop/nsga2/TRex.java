package jp.onolab.mop.nsga2;

import java.util.ArrayList;
import java.util.List;

import jp.onolab.matrix2017.TCMatrix;
import jp.onolab.random2013.ICRandom;


public class TRex {
    private ICRandom fRandom;

    public TRex(ICRandom random) {
        fRandom = random;
    }

    public List<TIndividual> makeOffspring(final List<TIndividual> parents, int noOfOffspring) {
        int dim = parents.get(0).getDimension();
        int objective = parents.get(0).getObjective();
        // <x>の計算
        TCMatrix xMean = new TCMatrix(dim);
        parents.forEach(x -> xMean.add(x.getX()));
        xMean.div(parents.size());

        // 子個体の生成
        List<TIndividual> children = new ArrayList<>();
        final double sigma = Math.sqrt(1.0 / (parents.size() - 1.0));
        TCMatrix workVec = new TCMatrix(dim);
        for(int i = 0; i < noOfOffspring; ++i) {
            TIndividual child = new TIndividual(dim, objective);
            child.getX().add(xMean);
            parents.forEach(x ->
                child.getX().add(workVec.sub(x.getX(), xMean).times(sigma * fRandom.nextGaussian()))
            );
            children.add(child);
        }
        return children;
    }
}
