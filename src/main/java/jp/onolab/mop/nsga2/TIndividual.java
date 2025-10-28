package jp.onolab.mop.nsga2;

import java.util.ArrayList;
import java.util.List;

import jp.onolab.matrix2017.TCMatrix;


public class TIndividual implements  Comparable<TIndividual> {
    private TCMatrix fX;
    private TCMatrix fEvaluationValue;
    private int fRank;
    private Double fCrowdedDistance;
    private List<Integer> fDomIndividualIndex;      // 優越している個体のインデックスの集合
    private int fNoOfDomedIndividual;               // 優越されている個体の数

    public TIndividual() {
        fX = new TCMatrix(0);
        fEvaluationValue = new TCMatrix(0);
        fRank = -1;
        fCrowdedDistance = Double.NaN;
        fDomIndividualIndex = new ArrayList<>();
        fNoOfDomedIndividual = -1;
    }

    public TIndividual(int dim, int objective) {
        fX = new TCMatrix(dim);
        fEvaluationValue = new TCMatrix(objective);
        fRank = -1;
        fCrowdedDistance = Double.NaN;
        fDomIndividualIndex = new ArrayList<>();
        fNoOfDomedIndividual = -1;
    }

    public TIndividual(TIndividual src) {
        fX = src.fX.clone();
        fEvaluationValue = src.fEvaluationValue.clone();
        fRank = src.fRank;
        fCrowdedDistance = src.fCrowdedDistance;
        fDomIndividualIndex = new ArrayList<>(src.fDomIndividualIndex);
        fNoOfDomedIndividual = src.fNoOfDomedIndividual;
    }

    @Override
    public TIndividual clone() {
        return new TIndividual(this);
    }

    public TIndividual copyFrom(TIndividual src) {
        fX.copyFrom(src.fX);
        fEvaluationValue.copyFrom(src.fEvaluationValue);
        fRank = src.fRank;
        fCrowdedDistance = src.fCrowdedDistance;
        fDomIndividualIndex.clear();
        for(int i = 0; i < src.fDomIndividualIndex.size(); ++i) {
            fDomIndividualIndex.add(src.fDomIndividualIndex.get(i));
        }
        fNoOfDomedIndividual = src.fNoOfDomedIndividual;
        return this;
    }

    // compare by CCO
    @Override
    public int compareTo(TIndividual other) {
        if(fRank < other.fRank) {
            return -1;
        }
        else if(fRank > other.fRank) {
            return 1;
        }
        else {
            return fCrowdedDistance.compareTo(other.fCrowdedDistance) * -1;
        }
    }

    public boolean isDominant(TIndividual other) {
        assert fEvaluationValue.getDimension() == other.fEvaluationValue.getDimension();
        boolean existFlag = false;
        for(int i = 0; i < fEvaluationValue.getDimension(); ++i) {
            if(fEvaluationValue.getValue(i) > other.fEvaluationValue.getValue(i)) {
                return false;
            }
            if(fEvaluationValue.getValue(i) < other.fEvaluationValue.getValue(i)) {
                existFlag = true;
            }
        }
        return existFlag;
    }

    public void setDimension(int dim) {
        if(fX.getDimension() != dim) {
            fX = new TCMatrix(dim);
        }
        else {
            fX.fill(0.0);
        }
    }

    public int getDimension() {
        return fX.getDimension();
    }

    public void setObjective(int objective) {
        if(fEvaluationValue.getDimension() != objective) {
            fEvaluationValue = new TCMatrix(objective);
        }
        else {
            fEvaluationValue.fill(0.0);
        }
    }

    public int getObjective() {
        return fEvaluationValue.getDimension();
    }

    public void setRank(int rank) {
        fRank = rank;
    }

    public int getRank() {
        return fRank;
    }

    public void setCrowdedDistance(Double crowdedDistance) {
        fCrowdedDistance = crowdedDistance;
    }

    public void addCrowdedDistance(Double crowdedDistance) {
        fCrowdedDistance += crowdedDistance;
    }

    public Double getCrowdedDistance() {
        return fCrowdedDistance;
    }

    public void setNoOfDomedIndividual(int num) {
        fNoOfDomedIndividual = num;
    }

    public int getNoOfDomedIndividual() {
        return fNoOfDomedIndividual;
    }

    public void setDomIndividualIndex(List<Integer> domIndividualIndex) {
        fDomIndividualIndex = domIndividualIndex;
    }

    public List<Integer> getDomIndividualIndex() {
        return fDomIndividualIndex;
    }

    public TCMatrix getX() {
        return fX;
    }

    public void setEvaluationValue(TCMatrix evaluationValue) {
        if(fEvaluationValue.getDimension() == evaluationValue.getDimension()) {
            fEvaluationValue.copyFrom(evaluationValue);
        }
        else {
            fEvaluationValue = evaluationValue.clone();
        }
    }

    public TCMatrix getEvaluationValue() {
        return fEvaluationValue;
    }
}
