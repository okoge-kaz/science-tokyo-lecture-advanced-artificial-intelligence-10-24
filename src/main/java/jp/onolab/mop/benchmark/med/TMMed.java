package jp.onolab.mop.benchmark.med;

import java.util.ArrayList;
import java.util.List;

import jp.onolab.matrix2017.TCMatrix;
import jp.onolab.mop.benchmark.TMAbstractProblem;
import jp.onolab.random2013.ICRandom;

public abstract class TMMed extends TMAbstractProblem {

	/** 定義域の最小値 */
	private TCMatrix fMinOfDomains;

	/** 定義域の最大値 */
	private TCMatrix fMaxOfDomains;

	/** 理想点 */
	private TCMatrix fUtopianPoint;

	/** 最悪点 */
	private TCMatrix fNadirPoint;

	/**
	 * コンストラクタ
	 * @param dimension 次元数
	 * @param objective 目的数
	 */
	public TMMed(int dimension, int objective) {
		super(dimension, objective);
		fMinOfDomains = new TCMatrix(dimension);
		fMaxOfDomains = new TCMatrix(dimension);
		fUtopianPoint = new TCMatrix(objective);
		fNadirPoint = new TCMatrix(objective);
		fMinOfDomains.fill(-5.0);
		fMaxOfDomains.fill(5.0);
		fUtopianPoint.fill(0.0);
//		fNadirPoint.fill(1.2);
		fNadirPoint.fill(1.1);
	}

	@Override
	public TCMatrix evaluate(TCMatrix x) {
		TCMatrix evalVec = new TCMatrix(fObjective);
		for(int i = 0; i < fObjective; i++) {
			evalVec.setValue(i, f(i, x));
		}
		return evalVec;
	}

	@Override
	public double f(int I, TCMatrix x) {
		double sum = 0.0;
		for(int i = 0; i < x.getDimension(); i++) {
			double tmp;
			if(i == I) {
				tmp = x.getValue(i) - 1.0;
			} else {
				tmp = x.getValue(i);
			}
			sum += tmp * tmp;
		}
		return Math.pow(0.5 * sum, 0.5 * p(I));
	}

	protected abstract double p(int i);

	@Override
	public TCMatrix getMinOfDomains() {
		return fMinOfDomains;
	}

	@Override
	public TCMatrix getMaxOfDomains() {
		return fMaxOfDomains;
	}

	@Override
	public TCMatrix getUtopianPoint() {
		return fUtopianPoint;
	}

	@Override
	public TCMatrix getNadirPoint() {
		return fNadirPoint;
	}

	@Override
	public List<TCMatrix> getRandomGeneratedParetoSet(int size, ICRandom random) {
		List<TCMatrix> paretoSet = new ArrayList<TCMatrix>(size);
		for(int i=0; i<size; i++) {
			TCMatrix x = new TCMatrix(fDimension);
			x.fill(0.0);
			for(int j=0; j<fDimension; j++) {
				x.setValue(j, random.nextDouble());
			}
			x.div(x.normL2());
			paretoSet.add(x);
		}
		return paretoSet;
	}

	@Override
	public List<TCMatrix> getRandomGeneratedParetoFront(int size, ICRandom random) {
		List<TCMatrix> paretoFront = new ArrayList<TCMatrix>();
		List<TCMatrix> paretoSet = getRandomGeneratedParetoSet(size, random);
		for(int i=0; i<size; i++) {
			TCMatrix x = paretoSet.get(i);
			TCMatrix f = evaluate(x);
			paretoFront.add(f);
		}
		return paretoFront;
	}


}
